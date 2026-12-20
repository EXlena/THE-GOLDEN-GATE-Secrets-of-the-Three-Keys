package com.goldengate.exception;

/**
 * Induk semua eksepsi buatan sendiri. Pesannya ditulis dalam bahasa yang mudah
 * dipahami pemain awam, jadi aman langsung ditampilkan di dialog.
 */
public class GameException extends Exception {

    private static final long serialVersionUID = 1L;

    public GameException(String message) {
        super(message);
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
