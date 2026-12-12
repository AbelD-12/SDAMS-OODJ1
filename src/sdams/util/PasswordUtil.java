package sdams.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordUtil {

    private static final String ALGORITHM =
            "PBKDF2WithHmacSHA256";

    private static final int ITERATIONS = 120000;

    private static final int SALT_LENGTH = 16;

    private static final int KEY_LENGTH = 256;

    private static final String PREFIX = "PBKDF2";

    private PasswordUtil() {
    }

    public static String hashPassword(String password) {

        if (password == null) {
            throw new IllegalArgumentException(
                    "Password cannot be null."
            );
        }

        byte[] salt = new byte[SALT_LENGTH];

        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(salt);

        byte[] hash = generateHash(
                password.toCharArray(),
                salt
        );

        return PREFIX + "$"
                + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt)
                + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifyPassword(
            String password,
            String storedPassword) {

        if (password == null || storedPassword == null) {
            return false;
        }

        if (!isHashed(storedPassword)) {
            return false;
        }

        try {

            String[] parts =
                    storedPassword.split("\\$");

            if (parts.length != 4) {
                return false;
            }

            int iterations =
                    Integer.parseInt(parts[1]);

            byte[] salt =
                    Base64.getDecoder().decode(parts[2]);

            byte[] expectedHash =
                    Base64.getDecoder().decode(parts[3]);

            byte[] actualHash =
                    generateHash(
                            password.toCharArray(),
                            salt,
                            iterations
                    );

            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } catch (Exception e) {

            return false;
        }
    }

    public static boolean isHashed(
            String password) {

        return password != null
                && password.startsWith(PREFIX + "$");
    }

    private static byte[] generateHash(
            char[] password,
            byte[] salt) {

        return generateHash(
                password,
                salt,
                ITERATIONS
        );
    }

    private static byte[] generateHash(
            char[] password,
            byte[] salt,
            int iterations) {

        try {

            PBEKeySpec spec =
                    new PBEKeySpec(
                            password,
                            salt,
                            iterations,
                            KEY_LENGTH
                    );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            ALGORITHM
                    );

            byte[] hash =
                    factory.generateSecret(spec)
                            .getEncoded();

            spec.clearPassword();

            return hash;

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to hash password.",
                    e
            );
        }
    }
}