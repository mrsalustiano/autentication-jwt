package br.com.mrsalustiano.statefull_auth_api.exception;

public record ExceptionDetails(
        Integer status,
        String message
) {}
