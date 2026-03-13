package com.example.attendance;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncoderTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String rawPassword = "test123";
        String encodedPassword = encoder.encode(rawPassword);

        System.out.println("平文: " + rawPassword);
        System.out.println("BCrypt: " + encodedPassword);
    }
}