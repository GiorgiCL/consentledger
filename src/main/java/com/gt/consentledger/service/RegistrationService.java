package com.gt.consentledger.service;

import com.gt.consentledger.domain.UserAccount;
import com.gt.consentledger.repo.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final UserAccountRepository users;
    private final PasswordEncoder encoder;

    public RegistrationService(UserAccountRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public void register(String email, String rawPassword) {
        String normalized = email.trim().toLowerCase();

        if (users.existsByEmail(normalized)) {
            throw new IllegalArgumentException("Email already in use");
        }
        if (rawPassword == null || rawPassword.length() < 10) {
            throw new IllegalArgumentException("Password must be at least 10 characters");
        }

        UserAccount u = new UserAccount();
        u.setEmail(normalized);
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setRoles("USER");
        u.setEnabled(true);

        users.save(u);
    }
}