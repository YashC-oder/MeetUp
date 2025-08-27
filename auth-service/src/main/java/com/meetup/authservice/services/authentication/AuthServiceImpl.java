package com.meetup.authservice.services.authentication;

import com.meetup.authservice.dto.authentication.SignInRequest;
import com.meetup.authservice.dto.common.ApiResponse;
import com.meetup.authservice.entity.UserEntity;
import com.meetup.authservice.dto.authentication.SignUpRequest;
import com.meetup.authservice.enums.authentication.EmailVerificationStatus;
import com.meetup.authservice.repository.UserRepository;
import com.meetup.authservice.utils.EmailTokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Override
    public ApiResponse<Void> signup(SignUpRequest request) {

        // check if user with same email exists
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        String hashPW = passwordEncoder.encode(request.password());
        String emailVerificationToken = EmailTokenUtil.generateToken();

        UserEntity user = UserEntity.builder()
                .email(request.email())
                .name(request.name())
                .password(hashPW)
                .emailVerificationToken(emailVerificationToken)
                .build();

        userRepository.save(user);

        return ApiResponse.<Void>builder()
                .error(false)
                .message("User created successfully.")
                .build();
    }


    @Override
    public ApiResponse<UserEntity> signin(SignInRequest request) {
        UserEntity userEntity = userRepository
                .findByEmail(request.email())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User with email " + request.email() + " not found.")
                );
        if(userEntity.getEmailVerificationStatus().equals(EmailVerificationStatus.PENDING)){
            return ApiResponse
                    .<UserEntity>builder()
                    .error(true)
                    .message("email not verified.")
                    .data(null)
                    .build();
        }

        // Authenticate user
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        return ApiResponse.<UserEntity>builder()
                .message("User logged in successfully")
                .error(false)
                .data(userEntity)
                .build();
    }

    @Override
    public ApiResponse<Void> validateEmail(String token) {
        UserEntity userEntity = userRepository
                .findByEmailVerificationToken(token)
                .orElseThrow(() ->
                        new UsernameNotFoundException("invalid email token.")
                );
        userEntity.setEmailVerificationStatus(EmailVerificationStatus.VERIFIED);
        userRepository.save(userEntity);
        return ApiResponse
                .<Void>builder()
                .error(false)
                .message("email verified.")
                .build();
    }

}
