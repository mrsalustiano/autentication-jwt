package br.com.mrsalustiano.stateless_auth_api.dto;

import java.util.Date;

public record AuthResponse(
        String jti,
        String username,
        String issuer,
        Date issuedAt,
        Date expiration
) {

}
