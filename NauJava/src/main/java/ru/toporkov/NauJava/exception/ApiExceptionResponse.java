package ru.toporkov.NauJava.exception;

public class ApiExceptionResponse {

    private String message;

    private ApiExceptionResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static ApiExceptionResponse create(Throwable e) {
        return new ApiExceptionResponse(e.getMessage());
    }

    public static ApiExceptionResponse create(String message) {
        return new ApiExceptionResponse(message);
    }
}
