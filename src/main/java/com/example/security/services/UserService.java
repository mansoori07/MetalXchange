package com.example.security.services;

import com.example.security.models.User;
import com.example.security.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Transactional
    public User findOrCreateByEmail(String email, String name){
        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User user = new User();
                    user.setEmail(email);
                    user.setName(name);
                    user.setVerified(true);
                    return userRepository.save(user);
                });
    }

    @Transactional
    public Optional<User> findByPhone(String phone){
        return userRepository.findByPhone(phone);
    }

    @Transactional
    public Optional<User> findByEmail(String email){
        return userRepository.findByEmail(email);
    }

    @Transactional
    public boolean checkPassword(String raw, String encoded){
        return encoder.matches(raw, encoded);
    }

    @Transactional
    public User registerUser(String email, String password, String name, String phone){
        User user = new User();
        user.setEmail(email);
        user.setPassword(encoder.encode(password));
        user.setName(name);
        user.setPhone(phone);
        user.setVerified(true);
        return userRepository.save(user);
    }
}
