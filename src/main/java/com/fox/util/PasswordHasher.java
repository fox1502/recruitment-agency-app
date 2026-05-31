package com.fox.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordHasher {

    /**
     * Створює безпечний хеш із чистого тексту пароля.
     * Викликається під час РЕЄСТРАЦІЇ.
     */
    public static String hash(String plainPassword) {
        // gensalt() створює випадкову "сіль", що робить хеш унікальним
        // навіть для однакових паролів
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    /**
     * Перевіряє, чи введений пароль збігається із хешем у базі даних.
     * Викликається під час ВХОДУ (Login).
     */
    public static boolean check(String plainPassword, String hashedPassword) {
        if (hashedPassword == null || !hashedPassword.startsWith("$2a$")) {
            // Якщо в базі лежить не хеш, а звичайний текст — перевірка не пройде
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}