package br.com.mrsalustiano.statefull_any_api.exception;

public record ExceptionDetails(
        Integer status,
        String message
) {}
