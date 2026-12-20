package com.goldengate.dao;

import java.time.LocalDateTime;

/** Profil pemain terdaftar. */
public record PlayerProfile(int id, String nickname, LocalDateTime createdAt) {

    @Override
    public String toString() {
        return nickname;
    }
}
