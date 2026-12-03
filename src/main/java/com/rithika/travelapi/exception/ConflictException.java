package com.rithika.travelapi.exception;

/** Thrown when a request is valid but conflicts with current state -- for
 *  example booking more seats than remain. Maps to HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
