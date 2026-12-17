package datenbank;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hilfsklasse für sicheres Passwort-Hashing mit PBKDF2WithHmacSHA256.
 * Unterstützt zusätzlich den Abgleich älterer Klartext-Passwörter aus bestehenden Datenbanken.
 */
public final class PasswordUtil {

	private static final String PREFIX = "pbkdf2$";
	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final int ITERATIONS = 65536;
	private static final int SALT_BYTES = 16;
	private static final int KEY_BITS = 256;
	private static final SecureRandom RANDOM = new SecureRandom();

	private PasswordUtil() {
	}

	/**
	 * Erzeugt einen gesalzenen PBKDF2-Hash im Format {@code pbkdf2$<saltBase64>$<hashBase64>}.
	 */
	public static String hash(String plainPassword) {
		if (plainPassword == null) {
			throw new IllegalArgumentException("Passwort darf nicht null sein.");
		}
		byte[] salt = new byte[SALT_BYTES];
		RANDOM.nextBytes(salt);
		byte[] derived = pbkdf2(plainPassword.toCharArray(), salt);
		return PREFIX + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(derived);
	}

	/**
	 * Prüft ein eingegebenes Passwort gegen einen gespeicherten PBKDF2-Hash
	 * (oder abwärtskompatibel gegen ein bestehendes Klartext-Passwort).
	 */
	public static boolean verify(String plainPassword, String storedPassword) {
		if (plainPassword == null || storedPassword == null) {
			return false;
		}
		if (storedPassword.startsWith(PREFIX)) {
			String[] parts = storedPassword.split("\\$");
			if (parts.length != 3) {
				return false;
			}
			try {
				byte[] salt = Base64.getDecoder().decode(parts[1]);
				byte[] expected = Base64.getDecoder().decode(parts[2]);
				byte[] actual = pbkdf2(plainPassword.toCharArray(), salt);
				return MessageDigest.isEqual(expected, actual);
			} catch (IllegalArgumentException e) {
				return false;
			}
		}
		// Abwärtskompatibilität für bestehende Klartext-Testdaten
		return MessageDigest.isEqual(
				plainPassword.getBytes(StandardCharsets.UTF_8),
				storedPassword.getBytes(StandardCharsets.UTF_8));
	}

	private static byte[] pbkdf2(char[] password, byte[] salt) {
		PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
		try {
			SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
			return skf.generateSecret(spec).getEncoded();
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new IllegalStateException("PBKDF2-Hashing nicht verfügbar.", e);
		} finally {
			spec.clearPassword();
		}
	}
}
