package service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import dao.UserDAO;
import model.UserModel;

public class UserService {

    private static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH_BITS = 256;

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Registers a new user after hashing their plain-text password.
     * The UserDAO receives only the hashed password.
     */
    public boolean registerUser(UserModel user) {
        if (user == null || user.getPassword() == null || user.getPassword().isEmpty()) {
            return false;
        }

        // Hash the plain-text password before passing the user to the DAO
        String hashedPassword = hashPassword(user.getPassword());
        user.setPassword(hashedPassword);

        return userDAO.registerUser(user);
    }

    /**
     * Authenticates a user using their email and plain-text password.
     * Returns the authenticated UserModel if credentials are valid, or null otherwise.
     */
    public UserModel loginUser(String email, String plainPassword) {
        if (email == null || email.trim().isEmpty()
                || plainPassword == null || plainPassword.isEmpty()) {
            return null;
        }

        UserModel user = userDAO.getUserByEmail(email.trim());
        if (user == null) {
            return null;
        }

        if (verifyPassword(plainPassword, user.getPassword())) {
            // Clear the password hash from the returned model after verification
            user.setPassword(null);
            return user;
        }

        return null;
    }

    /**
     * Hashes a plain-text password using PBKDF2WithHmacSHA256 with a unique random salt.
     * Stored format: iterations:saltBase64:hashBase64 (fits well within VARCHAR(255)).
     */
    public String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty.");
        }

        byte[] salt = generateSalt();
        byte[] hash = pbkdf2(plainPassword.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS);

        String saltBase64 = Base64.getEncoder().encodeToString(salt);
        String hashBase64 = Base64.getEncoder().encodeToString(hash);

        return ITERATIONS + ":" + saltBase64 + ":" + hashBase64;
    }

    /**
     * Verifies a plain-text password attempt against a stored "iterations:salt:hash" string.
     */
    public boolean verifyPassword(String plainPassword, String storedPassword) {
        if (plainPassword == null || plainPassword.isEmpty()
                || storedPassword == null || storedPassword.isEmpty()) {
            return false;
        }

        String[] parts = storedPassword.split(":", -1);
        if (parts.length != 3) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

            if (iterations <= 0 || salt.length == 0 || expectedHash.length == 0) {
                return false;
            }

            byte[] actualHash = pbkdf2(plainPassword.toCharArray(), salt, iterations, expectedHash.length * 8);

            // Constant-time comparison to prevent timing attacks
            return MessageDigest.isEqual(actualHash, expectedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        random.nextBytes(salt);
        return salt;
    }

    private byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLengthBits) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLengthBits);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(HASH_ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error hashing password", e);
        } finally {
            spec.clearPassword();
        }
    }
}
