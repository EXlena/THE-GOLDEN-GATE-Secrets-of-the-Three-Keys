package com.goldengate.view;

/** Layar yang bisa tahu kapan ditampilkan atau disembunyikan (untuk memulai/menghentikan thread dan musik). */
public interface Screen {

    default void onShow() {
    }

    default void onHide() {
    }
}
