package com.javatraining.weekone.wallet.service;

import com.javatraining.weekone.exception.BadRequestException;
import com.javatraining.weekone.security.JwtUtil;
import com.javatraining.weekone.wallet.dto.LoginResponse;
import com.javatraining.weekone.wallet.entity.Role;
import com.javatraining.weekone.wallet.entity.UserAccount;
import com.javatraining.weekone.wallet.repository.UserAccountRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthService(UserAccountRepository userAccountRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(String username, String password) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );
        var roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        String token = jwtUtil.generateToken(auth.getName(), List.copyOf(roles));
        return new LoginResponse(token, auth.getName(), roles);
    }

    @Transactional
    public UserAccount register(String username, String password) {
        if (userAccountRepository.existsByUsername(username)) {
            throw new BadRequestException("Username already exists: " + username);
        }
        String hash = passwordEncoder.encode(password);
        UserAccount user = new UserAccount(null, username, hash, Set.of(Role.ROLE_USER));
        return userAccountRepository.save(user);
    }
}
