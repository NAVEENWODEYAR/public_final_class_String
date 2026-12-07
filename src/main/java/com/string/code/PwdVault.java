/**
 * @author Naveen K Wodeyar
 * @date 02-Dec-2026
 */
package com.string.code;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class PwdVault {

    private static final Logger log = Logger.getLogger(PwdVault.class.getName());

    private static final String cipherAlg = "AES/GCM/NoPadding";
    private static final String kdfAlg = "PBKDF2WithHmacSHA256";
    private static final int minLen = 4;
    private static final int saltLen = 16;
    private static final int ivLen = 12;
    private static final int tagBits = 128;
    private static final int iters = 210_000;
    private static final int keyBits = 256;

    private static final SecureRandom rng = new SecureRandom();

    public static String gen(int len) {
        if (len < minLen) {
            log.warning(() -> "Rejected password generation: length " + len + " is below minimum " + minLen);
            throw new IllegalArgumentException("Length must be at least " + minLen + ".");
        }

        try {
            StringBuilder sb = new StringBuilder(len);
            sb.append(pickUpper());
            sb.append(pickLower());
            sb.append(pickDigit());
            sb.append(pickSymbol());

            for (int i = minLen; i < len; i++) {
                sb.append(pickAny());
            }

            String pwd = shuffle(sb.toString());
            log.fine(() -> "Generated password of length " + pwd.length());
            return pwd;
        } catch (RuntimeException ex) {
            log.log(Level.SEVERE, "Password generation failed", ex);
            throw ex;
        }
    }

    public static String enc(String plain, String secret) {
        validateText(plain, "plain");
        validateText(secret, "secret");

        try {
            byte[] salt = new byte[saltLen];
            byte[] iv = new byte[ivLen];
            rng.nextBytes(salt);
            rng.nextBytes(iv);

            SecretKey key = deriveKey(secret, salt);
            Cipher cipher = Cipher.getInstance(cipherAlg);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(tagBits, iv));

            byte[] data = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            Base64.Encoder b64 = Base64.getEncoder();
            String token = b64.encodeToString(salt) + ":" + b64.encodeToString(iv) + ":" + b64.encodeToString(data);

            log.fine("Encrypted payload successfully");
            return token;
        } catch (GeneralSecurityException ex) {
            log.log(Level.SEVERE, "Encryption operation failed", ex);
            throw new IllegalStateException("Unable to encrypt data.", ex);
        }
    }

    public static String dec(String packed, String secret) {
        validateText(packed, "packed");
        validateText(secret, "secret");

        String[] parts = packed.split(":");
        if (parts.length != 3) {
            log.warning("Rejected decryption: payload does not contain 3 colon-separated parts");
            throw new IllegalArgumentException("Invalid encrypted format.");
        }

        try {
            Base64.Decoder b64 = Base64.getDecoder();
            byte[] salt = b64.decode(parts[0]);
            byte[] iv = b64.decode(parts[1]);
            byte[] data = b64.decode(parts[2]);

            if (salt.length != saltLen || iv.length != ivLen || data.length == 0) {
                log.warning("Rejected decryption: invalid salt, IV, or ciphertext length");
                throw new IllegalArgumentException("Malformed encrypted payload segments.");
            }

            SecretKey key = deriveKey(secret, salt);
            Cipher cipher = Cipher.getInstance(cipherAlg);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(tagBits, iv));

            byte[] plain = cipher.doFinal(data);
            log.fine("Decrypted payload successfully");
            return new String(plain, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            log.warning(() -> "Invalid Base64 or malformed payload during decryption: " + ex.getMessage());
            throw new IllegalArgumentException("Invalid encrypted payload.", ex);
        } catch (GeneralSecurityException ex) {
            log.warning("Decryption failed (wrong secret or tampered payload)");
            throw new IllegalStateException("Unable to decrypt data.", ex);
        }
    }

    private static void validateText(String val, String name) {
        Objects.requireNonNull(val, name + " must not be null.");
        if (val.isBlank()) {
            log.warning(() -> "Rejected empty/blank input for parameter '" + name + "'");
            throw new IllegalArgumentException(name + " must not be blank.");
        }
    }

    private static SecretKey deriveKey(String secret, byte[] salt) throws GeneralSecurityException {
        KeySpec spec = new PBEKeySpec(secret.toCharArray(), salt, iters, keyBits);
        SecretKeyFactory skf = SecretKeyFactory.getInstance(kdfAlg);
        byte[] raw = skf.generateSecret(spec).getEncoded();
        return new SecretKeySpec(raw, "AES");
    }

    private static String shuffle(String raw) {
        char[] arr = raw.toCharArray();
        for (int i = arr.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            char tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
        return new String(arr);
    }

    private static char pickAny() {
        return switch (rng.nextInt(4)) {
            case 0 -> pickUpper();
            case 1 -> pickLower();
            case 2 -> pickDigit();
            default -> pickSymbol();
        };
    }

    private static char pickUpper() {
        return (char) ('A' + rng.nextInt(26));
    }

    private static char pickLower() {
        return (char) ('a' + rng.nextInt(26));
    }

    private static char pickDigit() {
        return (char) ('0' + rng.nextInt(10));
    }

    private static char pickSymbol() {
        int idx = rng.nextInt(32);
        if (idx < 15) {
            return (char) (33 + idx);
        }
        if (idx < 22) {
            return (char) (58 + (idx - 15));
        }
        if (idx < 28) {
            return (char) (91 + (idx - 22));
        }
        return (char) (123 + (idx - 28));
    }

    public static void main(String[] args) {
        String secret = "secretKey123";
        String pwd = gen(16);
        String token = enc(pwd, secret);
        String orig = dec(token, secret);

        System.out.println("pwd   : " + pwd);
        System.out.println("token : " + token);
        System.out.println("orig  : " + orig);
    }
}