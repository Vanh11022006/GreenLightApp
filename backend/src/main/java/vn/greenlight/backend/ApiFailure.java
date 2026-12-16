package vn.greenlight.backend;

import org.springframework.http.HttpStatus;

final class ApiFailure extends RuntimeException {
    final HttpStatus status;

    ApiFailure(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    static void require(boolean condition, String message) {
        if (!condition) throw new ApiFailure(HttpStatus.BAD_REQUEST, message);
    }

    static ApiFailure missing(String message) {
        return new ApiFailure(HttpStatus.NOT_FOUND, message);
    }
}
