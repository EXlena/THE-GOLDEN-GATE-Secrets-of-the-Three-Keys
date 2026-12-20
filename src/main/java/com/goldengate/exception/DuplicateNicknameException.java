package com.goldengate.exception;

/** Nickname sudah dipakai pemain lain. */
public class DuplicateNicknameException extends GameException {

    private static final long serialVersionUID = 1L;

    public DuplicateNicknameException(String message) {
        super(message);
    }

    public DuplicateNicknameException(String message, Throwable cause) {
        super(message, cause);
    }
}
