package utils;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {
    public static String hash(String plain) {
        if (plain == null) return null;
        return BCrypt.hashpw(plain, BCrypt.gensalt(10));
    }
    public static boolean isHashed(String value) {
        if (value == null) return false;
        // BCrypt hashes start with $2a$, $2b$, or $2y$
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }
    public static boolean verify(String plain, String hashed) {
        if (plain == null || hashed == null) return false;
        if (!isHashed(hashed)) return plain.equals(hashed);
        return BCrypt.checkpw(plain, hashed);
    }
}
