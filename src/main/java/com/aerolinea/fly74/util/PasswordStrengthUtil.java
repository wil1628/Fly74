package com.aerolinea.fly74.util;

import java.util.regex.Pattern;

public final class PasswordStrengthUtil {

    private static final Pattern COMPLEXITY_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).{8,}$");

    private PasswordStrengthUtil() {
    }

    public static boolean isStrong(String password) {
        return password != null && COMPLEXITY_PATTERN.matcher(password).matches();
    }

    public static String getMessage(String password) {
        if (password == null || password.isBlank()) {
            return "";
        }

        if (!isStrong(password)) {
            return "La contraseña debe tener al menos 8 caracteres e incluir mayúsculas, minúsculas, números y símbolos.";
        }

        return "Contraseña segura ✓";
    }
}
