package edu.univ.erp.security;
import org.mindrot.jbcrypt.BCrypt;

public class PasswordHashing {
        // The function generates a bcrypt hash from the inputed plain password
        public static String hashPassword(String plainPassword){
            return BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
        }
        // Check if a plaintext password matches a stored hash
        public static boolean checkPassword(String plainPassword, String hashedPassword){
            return BCrypt.checkpw(plainPassword, hashedPassword);
        }
}
