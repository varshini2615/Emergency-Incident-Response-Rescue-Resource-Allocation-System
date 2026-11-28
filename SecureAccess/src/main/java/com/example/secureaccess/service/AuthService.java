
package com.example.secureaccess.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.secureaccess.entity.User;
import com.example.secureaccess.repository.UserRepository;
import com.example.secureaccess.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public User register(String username, String password, String role) {

    	if (userRepository.existsByUsername(username)) {
    	    throw new org.springframework.web.server.ResponseStatusException(
    	            org.springframework.http.HttpStatus.CONFLICT,
    	            "Username already exists"
    	    );
    	}

        if (!role.equals("ADMIN") && !role.equals("CITIZEN")) {
            throw new RuntimeException("Invalid role");
        }

        User user = new User(
                username,
                passwordEncoder.encode(password),
                role
        );

        return userRepository.save(user);
    }

    public String login(String username, String password) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("Invalid username or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        return jwtService.generateToken(
                user.getUsername(),
                user.getRole()
        );
    }
}
