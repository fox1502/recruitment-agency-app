package com.fox.validation;


import java.util.regex.Pattern;

public class Validator {


    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 8;
    }

    /**
     * Перевірка формату електронної пошти
     */


    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }
}