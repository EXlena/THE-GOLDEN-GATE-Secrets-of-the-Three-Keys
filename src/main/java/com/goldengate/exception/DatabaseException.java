package com.goldengate.exception;

/** Masalah saat berhubungan dengan database MySQL. */
public class DatabaseException extends GameException {

    private static final long serialVersionUID = 1L;

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
