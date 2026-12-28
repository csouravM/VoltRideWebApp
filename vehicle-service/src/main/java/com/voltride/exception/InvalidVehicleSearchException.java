package com.voltride.exception;

public class InvalidVehicleSearchException extends RuntimeException {
    public InvalidVehicleSearchException(String message) {
        super(message);
    }
}
