package com.innowise.demo.authservice.service;

import com.innowise.demo.authservice.model.User;
import com.innowise.demo.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public User saveUser(String login, String rawPassword, Set<User.Role> roles) {
        String hashedPassword = encoder.encode(rawPassword);
        User user = new User();
        user.setLogin(login);
        user.setPassword(hashedPassword);
        user.setRoles(roles);
        return userRepository.save(user);
    }

    public Optional<User> findByLogin(String login) {
        return userRepository.findByLogin(login);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}