package com.example.invnetoryapp;
import android.util.Base64;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;


public class PasswordHelper {
    private static final int ITERATIONS = 600_000;

    public static String createHash(String password)
        throws GeneralSecurityException{
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            byte[] hash = calculateHash(password, salt);

            return Base64.encodeToString(salt, Base64.NO_WRAP) + ":" + Base64.encodeToString(hash,
                    Base64.NO_WRAP);
        }
        public static boolean matches(String password, String savedHash){
            if(savedHash == null){
                return false;
            }

            String[] parts = savedHash.split(":", -1);
            if(parts.length != 2){
                return false;
        }

            try{
                byte[] salt = Base64.decode(parts[0], Base64.NO_WRAP);
                byte[] expectedHash = Base64.decode(parts[1], Base64.NO_WRAP);
                byte[] actualHash = calculateHash(password, salt);
                return MessageDigest.isEqual(expectedHash, actualHash);
            } catch(IllegalArgumentException | GeneralSecurityException e){
                return false;
            }
    }
    private static byte[] calculateHash(String password, byte[] salt)
        throws GeneralSecurityException{
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, ITERATIONS, 256);
        try{
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        }finally{
            spec.clearPassword();
        }

    }
}
