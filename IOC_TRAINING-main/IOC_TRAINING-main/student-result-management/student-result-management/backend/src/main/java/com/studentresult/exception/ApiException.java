package com.studentresult.exception;

public class ApiException extends RuntimeException {
    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() { return status; }

    public static ApiException bad(String m) { return new ApiException(400, m); }
    public static ApiException notFound(String m) { return new ApiException(404, m); }
    public static ApiException forbidden(String m) { return new ApiException(403, m); }
}
