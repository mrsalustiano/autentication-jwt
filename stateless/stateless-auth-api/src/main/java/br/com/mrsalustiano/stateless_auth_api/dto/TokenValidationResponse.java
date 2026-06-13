package br.com.mrsalustiano.stateless_auth_api.dto;

public record TokenValidationResponse(
        boolean valid,
        boolean expired,
        String jti
) {
}
