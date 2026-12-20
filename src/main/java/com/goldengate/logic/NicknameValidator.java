package com.goldengate.logic;

import com.goldengate.exception.InvalidNicknameException;

import java.util.regex.Pattern;

/** Aturan nickname: 3-16 karakter, huruf/angka di awal dan akhir, boleh spasi, _ dan -. */
public final class NicknameValidator {

    private static final Pattern RULE = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9 _-]{1,14}[A-Za-z0-9]$");

    private NicknameValidator() {
    }

    /** @return nickname yang sudah dirapikan (trim). */
    public static String validate(String raw) throws InvalidNicknameException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidNicknameException("Nickname tidak boleh kosong.");
        }
        String n = raw.trim();
        if (n.length() < 3 || n.length() > 16) {
            throw new InvalidNicknameException("Nickname harus 3 sampai 16 karakter.");
        }
        if (!RULE.matcher(n).matches()) {
            throw new InvalidNicknameException(
                    "Nickname hanya boleh huruf, angka, spasi, _ dan -, dan harus diawali/diakhiri huruf atau angka.");
        }
        return n;
    }
}
