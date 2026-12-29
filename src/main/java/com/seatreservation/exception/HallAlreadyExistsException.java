package com.seatreservation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class HallAlreadyExistsException extends RuntimeException {
    public HallAlreadyExistsException(String message) {
        super(message);
    }
}
