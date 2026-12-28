package com.nahuel.backlog.exception;

public class InvalidGameDataException extends RuntimeException{
    public InvalidGameDataException(String message) {
        super(message);
    }
}
