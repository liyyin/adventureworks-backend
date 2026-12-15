package com.refresh.customer_api;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String password = "Ken12345";
        String hashedPassword = encoder.encode(password);

        System.out.println(hashedPassword);
    }
}