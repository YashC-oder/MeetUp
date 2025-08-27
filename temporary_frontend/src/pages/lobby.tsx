import { type FormEvent } from "react";

const LobbyScreen = () => {
  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const formData = new FormData(event.currentTarget);
    const entries = Object.fromEntries(formData.entries());
    console.log(entries);
  };

  return (
    <div>
      <form onSubmit={handleSubmit}>
        <label htmlFor="email">Email Id</label>
        <input id="email" type="email" name="email" required />
        <br />
        <label htmlFor="roomId">Room Id</label>
        <input id="roomId" type="text" name="roomId" required />
        <br />
        <button type="submit">Join</button>
      </form>
    </div>
  );
};

export default LobbyScreen;
