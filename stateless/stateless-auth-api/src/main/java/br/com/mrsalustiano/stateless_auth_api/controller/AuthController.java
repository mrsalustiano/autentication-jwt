package br.com.mrsalustiano.stateless_auth_api.controller;

import br.com.mrsalustiano.stateless_auth_api.dto.AuthRequest;
import br.com.mrsalustiano.stateless_auth_api.dto.AuthResponse;
import br.com.mrsalustiano.stateless_auth_api.dto.TokenDto;
import br.com.mrsalustiano.stateless_auth_api.dto.TokenValidationResponse;
import br.com.mrsalustiano.stateless_auth_api.model.User;
import br.com.mrsalustiano.stateless_auth_api.service.AuthService;
import br.com.mrsalustiano.stateless_auth_api.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;



    @PostMapping("/login")
    public TokenDto login(@RequestBody AuthRequest request) {
        return authService.login(request);
    }

    @PostMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validate(@RequestHeader("Authorization") String token) {
        log.info("Validating token");

        boolean valid = jwtService.isTokenValid(token);
        log.info("Token is valid: {}", valid);

        boolean expired = jwtService.extractClaims(token).getExpiration().before(new java.util.Date());
        log.info("Token is Expíred: {}", expired);

        String jti = jwtService.extractClaims(token).getId();
        log.info("Extract JTI from Token: {}", jti);
        TokenValidationResponse response = new TokenValidationResponse(valid, expired, jti);
        log.info("Finish Validations");
        return  ResponseEntity.ok(response);


    }

    @PostMapping("/refresh")
    public TokenDto refresh(@RequestHeader("Authorization") String token) {
        var tokenReceived = token;
        return authService.validateToken(tokenReceived);
    }


    @GetMapping("/profile")
    public AuthResponse getProfile(@RequestHeader("Authorization") String token) {
        return jwtService.extractProfile(token);

    }

}
