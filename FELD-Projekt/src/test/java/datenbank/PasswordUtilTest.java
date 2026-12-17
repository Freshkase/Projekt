package datenbank;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

	@Test
	void hashAndVerifyWorksWithSaltedPbkdf2() {
		String hash1 = PasswordUtil.hash("geheim123");
		String hash2 = PasswordUtil.hash("geheim123");

		assertTrue(hash1.startsWith("pbkdf2$"));
		assertNotEquals(hash1, hash2, "Jeder Hash muss einen eigenen Salt verwenden");
		assertTrue(PasswordUtil.verify("geheim123", hash1));
		assertTrue(PasswordUtil.verify("geheim123", hash2));
		assertFalse(PasswordUtil.verify("falsch", hash1));
	}

	@Test
	void verifySupportsLegacyPlaintextPasswords() {
		assertTrue(PasswordUtil.verify("test1234", "test1234"));
		assertFalse(PasswordUtil.verify("wrong", "test1234"));
	}

	@Test
	void verifyHandlesNullAndMalformedHashesSafely() {
		assertFalse(PasswordUtil.verify(null, "test1234"));
		assertFalse(PasswordUtil.verify("test1234", null));
		assertFalse(PasswordUtil.verify("test1234", "pbkdf2$broken"));
		assertFalse(PasswordUtil.verify("test1234", "pbkdf2$not-base64!$also-bad!"));
	}
}
