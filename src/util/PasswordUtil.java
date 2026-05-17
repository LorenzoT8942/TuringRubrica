package util;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int SALT_LENGTH  = 16;       // 128 bit
    private static final int ITERAZIONI   = 100_000;
    private static final int LUNGHEZZA_HASH = 256;    // bit
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";

    /**
     * Calcola l'hash di una password. Il risultato include iterazioni e
     * salt, così è autocontenuto: basta salvare una stringa nel db.
     */
    public static String hash(String password) {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(password.toCharArray(), salt, ITERAZIONI, LUNGHEZZA_HASH);

        return ITERAZIONI + ":" +
                Base64.getEncoder().encodeToString(salt) + ":" +
                Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifica una password contro un hash precedentemente generato.
     */
    public static boolean verifica(String password, String hashCompleto) {
        try {
            String[] parti = hashCompleto.split(":");
            if (parti.length != 3) return false;

            int iterazioni    = Integer.parseInt(parti[0]);
            byte[] salt       = Base64.getDecoder().decode(parti[1]);
            byte[] hashAtteso = Base64.getDecoder().decode(parti[2]);

            byte[] hashCalcolato = pbkdf2(
                    password.toCharArray(), salt, iterazioni, hashAtteso.length * 8);

            return confrontoSicuro(hashAtteso, hashCalcolato);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterazioni, int lunghezzaBit) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterazioni, lunghezzaBit);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
            return skf.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new RuntimeException("Errore nel calcolo dell'hash", e);
        }
    }

    private static boolean confrontoSicuro(byte[] a, byte[] b) {
        if (a.length != b.length) return false;
        int diff = 0;
        for (int i = 0; i < a.length; i++) {
            diff |= a[i] ^ b[i];
        }
        return diff == 0;
    }
}