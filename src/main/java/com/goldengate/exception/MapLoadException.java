package com.goldengate.exception;

/** Berkas peta dungeon tidak ditemukan atau formatnya salah. */
public class MapLoadException extends GameException {

    private static final long serialVersionUID = 1L;

    public MapLoadException(String message) {
        super(message);
    }

    public MapLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
