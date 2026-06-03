package ru.kr.schoolcatering.tools;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

 //SHA-256.

public class PasswordHasher {

    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return bytesToHex(hash); //хеш в виде шестнадцатеричной строки
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка хеширования пароля", e);
        }
    }

    //соответствует ли пароль хешу.
    public static boolean check(String password, String hashedPassword) {
        return hash(password).equals(hashedPassword);
    }

    //массив байтов в шестнадцатеричную строку.
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}