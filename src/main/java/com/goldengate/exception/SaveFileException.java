package com.goldengate.exception;

/** Berkas simpanan tidak bisa ditulis atau dibaca (hilang, rusak, atau tidak lengkap). */
public class SaveFileException extends GameException {

    private static final long serialVersionUID = 1L;

    public SaveFileException(String message) {
        super(message);
    }

    public SaveFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
