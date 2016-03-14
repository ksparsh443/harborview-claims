package com.harborview.services.security;

import java.security.MessageDigest;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;

/** Business tier: password hashing and the sign-in token. Unchanged since 2014. */
public final class TokenCipher {

    // Sample value: the same key on every server, kept in the source.
    private static final byte[] KEY = "hv2014k!".getBytes();

    private TokenCipher() {
    }

    /** Unsalted MD5, so equal passwords have equal hashes. */
    public static String hashPassword(String password) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        return DatatypeConverter.printHexBinary(md.digest(password.getBytes("UTF-8"))).toLowerCase();
    }

    /** Single DES in ECB mode with the fixed key above. */
    public static String encrypt(String value) throws Exception {
        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KEY, "DES"));
        return DatatypeConverter.printBase64Binary(cipher.doFinal(value.getBytes("UTF-8")));
    }

    public static String decrypt(String token) throws Exception {
        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(KEY, "DES"));
        return new String(cipher.doFinal(DatatypeConverter.parseBase64Binary(token)), "UTF-8");
    }
}
