package com.goldengate.model;

/** Keadaan input pemain saat ini. Diisi oleh controller, dibaca oleh Player. */
public class InputState {
    public double moveX;
    public double moveY;
    public boolean sprint;
    public boolean guardHeld;
    /** Sudut bidik (radian, sistem koordinat layar) menuju kursor mouse. */
    public double aimAngle = Math.PI / 2;

    public void clear() {
        moveX = 0;
        moveY = 0;
        sprint = false;
        guardHeld = false;
    }
}
