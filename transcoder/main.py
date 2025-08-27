import os
from pathlib import Path
import requests
from secrets_1 import SecretKeys as Secrets
import subprocess
import cloudinary
import cloudinary.uploader
import redis
import json

secrets = Secrets()
redis_client = redis.Redis(host=os.getenv("REDIS_HOST", "localhost"), port=6379, db=0)

class VideoTranscoder:
    def __init__(self):
        cloudinary.config(
            cloud_name=secrets.CLOUDINARY_CLOUD_NAME,
            api_key=secrets.CLOUDINARY_API_KEY,
            api_secret=os.getenv("CLOUDINARY_API_SECRET"),
            secure=True
        )

    def _get_content_type(self, file_path: str):
        if file_path.endswith(".m3u8"):
            return "application/vnd.apple.mpegurl"
        elif file_path.endswith(".ts"):
            return "video/MP2T"
        elif file_path.endswith(".mpd"):
            return "application/dash+xml"
        elif file_path.endswith(".m4s"):
            return "video/mp4"

    def download_video(self, local_path):
        video_url = os.getenv("VIDEO_URL")
        if not video_url:
            raise Exception("VIDEO_URL not set in env vars")
        resp = requests.get(video_url, stream=True)
        if resp.status_code != 200:
            raise Exception(f"Failed to download video: {resp.status_code}")
        with open(local_path, "wb") as f:
            for chunk in resp.iter_content(chunk_size=8192):
                f.write(chunk)

    def transcode_video(self, input_path, output_dir):
        # DASH
        cmd = [
            "ffmpeg",
            "-i",
            input_path,
            "-filter_complex",
            "[0:v]split=3[v1][v2][v3];"
            "[v1]scale=640:360:flags=fast_bilinear[360p];"
            "[v2]scale=1280:720:flags=fast_bilinear[720p];"
            "[v3]scale=1920:1080:flags=fast_bilinear[1080p]",
            # 360p video stream
            "-map",
            "[360p]",
            "-c:v:0",
            "libx264",
            "-b:v:0",
            "1000k",
            "-preset",
            "veryfast",
            "-profile:v",
            "high",
            "-level:v",
            "4.1",
            "-g",
            "48",
            "-keyint_min",
            "48",
            # 720p video stream
            "-map",
            "[720p]",
            "-c:v:1",
            "libx264",
            "-b:v:1",
            "4000k",
            "-preset",
            "veryfast",
            "-profile:v",
            "high",
            "-level:v",
            "4.1",
            "-g",
            "48",
            "-keyint_min",
            "48",
            # 1080p video stream
            "-map",
            "[1080p]",
            "-c:v:2",
            "libx264",
            "-b:v:2",
            "8000k",
            "-preset",
            "veryfast",
            "-profile:v",
            "high",
            "-level:v",
            "4.1",
            "-g",
            "48",
            "-keyint_min",
            "48",
            # Audio stream
            "-map",
            "0:a",
            "-c:a",
            "aac",
            "-b:a",
            "128k",
            # DASH specific settings
            "-use_timeline",
            "1",
            "-use_template",
            "1",
            "-window_size",
            "5",
            "-adaptation_sets",
            "id=0,streams=v id=1,streams=a",
            "-f",
            "dash",
            f"{output_dir}/manifest.mpd",
        ]
        process = subprocess.run(cmd)

        if process.returncode != 0:
            self.push_result(secrets.VIDEO_ID, "SUSPENDED",None)
            raise Exception("Transcoding failed!")

    def upload_files(self, prefix: str, local_dir):

        manifest_url = None
        for root, _, files in os.walk(local_dir):
            for file in files:
                local_path = os.path.join(root, file)
                public_id = f"{prefix}/{file}"
                result = cloudinary.uploader.upload(
                    local_path,
                    resource_type="auto",
                    public_id=public_id,
                    overwrite=True
                )
                if file.endswith("manifest.mpd"):
                    manifest_url = result["secure_url"]

        return manifest_url

                

    def process_video(self):
        work_dir = Path("/tmp/workspace")
        work_dir.mkdir(exist_ok=True)
        input_path = work_dir / "input.mp4"
        output_path = work_dir / "output"
        output_path.mkdir(exist_ok=True)
        try:
            self.download_video(input_path)
            self.transcode_video(str(input_path), str(output_path))
            manifest_url = self.upload_files(secrets.VIDEO_ID, str(output_path))
            self.push_result(secrets.VIDEO_ID, "PROCESSED", manifest_url)
        finally:
            if input_path.exists():
                input_path.unlink()
            if output_path.exists():
                import shutil
                shutil.rmtree(str(output_path))

    def push_result(self, video_id, status, manifest_url):
        message = {
            "videoId": video_id,
            "status": status,
            "processedVideoUrl": manifest_url
        }
        redis_client.lpush("video_results", json.dumps(message))


VideoTranscoder().process_video()