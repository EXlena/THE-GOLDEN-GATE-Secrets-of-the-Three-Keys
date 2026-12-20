package com.goldengate.exception;

/** Nickname kosong, terlalu panjang, atau memuat karakter yang tidak diizinkan. */
public class InvalidNicknameException extends GameException {

    private static final long serialVersionUID = 1L;

    public InvalidNicknameException(String message) {
        super(message);
    }

    public InvalidNicknameException(String message, Throwable cause) {
        super(message, cause);
    }
}
