package it.turing.rubrica.service;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * EXTRA 2: calcolo dell'hash della password
 */

//! NOTE: sul file (o sul database) non finisce mai la password in chiaro, ma il suo hash SHA-256 (qui non usato PBKDF2 perchè overkill per questo esercizio [in prod andrebbe usato PBKDF2 o bcrypt])

public final class PasswordHasher {

    private static final String ALGORITHM = "SHA-256";
    private static final String CHARSET = "UTF-8";

    private PasswordHasher() {
    }

    public static String hash(String password) {
        try {
            // algoritmo scelto di digest
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            // converto la password in bytes con codifica UTF-8 e calcolo l'hash
            byte[] bytes = digest.digest(password.getBytes(CHARSET));
            return toHexString(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo " + ALGORITHM + " non disponibile", e);
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("Charset " + CHARSET + " non disponibile", e);
        }
    }

    // byte[] -> stringa esadecimale di 64 caratteri
    private static String toHexString(byte[] bytes) {
        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            //! il & 0xFF è obbligatorio: in Java il byte è CON SEGNO, quindi il mascheramento lo riporta a 0..255
            String digits = Integer.toHexString(value & 0xFF);
            if (digits.length() == 1) {
                hex.append('0'); // "5" -> "05", altrimenti l'hash perde una cifra
            }
            hex.append(digits);
        }
        return hex.toString();
    }
}
