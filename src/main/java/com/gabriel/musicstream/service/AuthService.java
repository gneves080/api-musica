package com.gabriel.musicstream.service;

import com.gabriel.musicstream.domain.AppUser;
import com.gabriel.musicstream.domain.Plan;
import com.gabriel.musicstream.dto.Dtos.*;
import com.gabriel.musicstream.dto.Mapper;
import com.gabriel.musicstream.exception.BusinessRuleException;
import com.gabriel.musicstream.exception.ResourceNotFoundException;
import com.gabriel.musicstream.repository.AppUserRepository;
import com.gabriel.musicstream.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwt;

    @Transactional
    public ProfileResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        AppUser user = new AppUser();
        user.setName(request.name());
        user.setEmail(email);
        user.setPassword(encoder.encode(request.password()));
        return Mapper.toProfile(users.save(user));
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        String email = request.email().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        AppUser user = findByEmail(email);
        return new TokenResponse(jwt.generate(user.getEmail(), user.getRole().name()), "Bearer", jwt.getExpirationMs());
    }

    @Transactional(readOnly = true)
    public ProfileResponse profile(String email) {
        return Mapper.toProfile(findByEmail(email));
    }

    @Transactional
    public ProfileResponse changePlan(String email, Plan plan) {
        AppUser user = findByEmail(email);
        user.setPlan(plan);
        return Mapper.toProfile(user);
    }

    private AppUser findByEmail(String email) {
        return users.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
    }
}
