package com.goldengate.exception;

/** Tas sudah penuh sehingga item tidak bisa disimpan. */
public class InventoryFullException extends GameException {

    private static final long serialVersionUID = 1L;

    public InventoryFullException(String message) {
        super(message);
    }

    public InventoryFullException(String message, Throwable cause) {
        super(message, cause);
    }
}
