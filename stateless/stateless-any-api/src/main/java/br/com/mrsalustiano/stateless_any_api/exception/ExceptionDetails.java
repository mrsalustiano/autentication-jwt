package br.com.mrsalustiano.stateless_any_api.exception;

public record ExceptionDetails(
        Integer status,
        String message
) {}
