package br.com.mrsalustiano.stateless_auth_api.service;

import br.com.mrsalustiano.stateless_auth_api.dto.AuthRequest;
import br.com.mrsalustiano.stateless_auth_api.dto.TokenDto;
import br.com.mrsalustiano.stateless_auth_api.exception.ValidationException;
import br.com.mrsalustiano.stateless_auth_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final JwtService service;
    private final UserRepository repository;

    public TokenDto login(AuthRequest request) {
        var user = repository
                .findByUsername(request.getUsername())
                .orElseThrow(() -> new ValidationException("Invalid username or password"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ValidationException("Invalid username or password");

        }
        return TokenDto.builder()
                .accessToken(service.generateToken(user))
                .build();
    }


    public TokenDto validateToken(String token) {
        if (token == null || token.isBlank()) {
            throw new ValidationException("Token is required");
        }
        service.validateToken(token);
        log.info("Token is valid");
        return new TokenDto(service.normalizeToken(token));

    }

}

