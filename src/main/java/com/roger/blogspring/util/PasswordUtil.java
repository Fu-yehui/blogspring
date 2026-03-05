package com.roger.blogspring.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public static String encrypt(String password){
        return encoder.encode(password);
    }
    public static boolean check(String password,String encryptPassword){
        return encoder.matches(password,encryptPassword);
    }

    public static void main(String[] args) {
        System.out.println(encrypt("123456"));
    }


}
