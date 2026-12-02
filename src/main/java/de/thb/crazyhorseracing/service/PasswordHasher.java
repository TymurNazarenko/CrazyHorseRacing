package de.thb.crazyhorseracing.service;

import lombok.Getter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordHasher {
    @Getter
    private static final PasswordEncoder encoder = new BCryptPasswordEncoder();

    public static String encode(String str) {
        return encoder.encode(str);
    }

    public static boolean matches(String str, String hashed) {
        return encoder.matches(str, hashed);
    }
}
