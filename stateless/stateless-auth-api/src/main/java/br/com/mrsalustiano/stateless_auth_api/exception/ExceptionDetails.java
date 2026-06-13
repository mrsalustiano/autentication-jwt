package br.com.mrsalustiano.stateless_auth_api.exception;

public record ExceptionDetails(
        Integer status,
        String message
) {}
