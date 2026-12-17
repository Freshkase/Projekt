package objekte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import gui.RegistrierungGUI;

class StudentAndRegistrationTest {

	@Test
	void formatsIsoDatesSafely() {
		assertEquals("01.03.2025", Student.formatDate("2025-03-01"));
		assertEquals("31.08.2025", Student.formatDate(" 2025-08-31 "));
		assertEquals("", Student.formatDate(null));
		assertEquals("", Student.formatDate("   "));
		assertEquals("01.03.2025", Student.formatDate("01.03.2025"));
	}

	@Test
	void studentConstructorFormatsDatesAndComparesByMatrikelnummer() {
		Student s1 = new Student("22mulu1bwi", "Muster", "Lukas", 123456, "22mulu1bwi@hft-stuttgart.de",
				new Unternehmen("Test GmbH"), "nein", "nein", "nein", new Professor(0, null, null, null),
				"pw", "2025-03-01", "2025-08-31", " ");
		Student s2 = new Student("other", "Andere", "Anna", 123456, "other@hft-stuttgart.de",
				new Unternehmen("Andere AG"), "ja", "ja", "ja", new Professor(1, "Prof", "Max", "max.prof"),
				"pw2", "2025-04-01", "2025-09-30", "Gut");

		assertEquals("01.03.2025", s1.getBeginn());
		assertEquals("31.08.2025", s1.getEnde());
		assertEquals(s1, s2);
		assertEquals(s1.hashCode(), s2.hashCode());
	}

	@Test
	void registrationValidationAcceptsValidInputAndRejectsErrors() {
		assertNull(RegistrierungGUI.validateInputs(
				"Muster", "Lukas", "123456", "22mulu1bwi", "secret123",
				"Beispiel GmbH", "Strasse 1", "https://beispiel.de", "info@beispiel.de",
				"Herr Meier", "0711-1234", "IT", "2025-03-01", "2025-08-31",
				"Java", "Entwicklung"));

		// Nicht-numerische Matrikelnummer
		assertNotNull(RegistrierungGUI.validateInputs(
				"Muster", "Lukas", "abc", "22mulu1bwi", "secret123",
				"Beispiel GmbH", "Strasse 1", "https://beispiel.de", "info@beispiel.de",
				"Herr Meier", "0711-1234", "IT", "2025-03-01", "2025-08-31",
				"Java", "Entwicklung"));

		// Ungültiger Studenten-Präfix (Punkt)
		assertNotNull(RegistrierungGUI.validateInputs(
				"Muster", "Lukas", "123456", "lukas.muster", "secret123",
				"Beispiel GmbH", "Strasse 1", "https://beispiel.de", "info@beispiel.de",
				"Herr Meier", "0711-1234", "IT", "2025-03-01", "2025-08-31",
				"Java", "Entwicklung"));

		// Enddatum vor Beginndatum
		assertNotNull(RegistrierungGUI.validateInputs(
				"Muster", "Lukas", "123456", "22mulu1bwi", "secret123",
				"Beispiel GmbH", "Strasse 1", "https://beispiel.de", "info@beispiel.de",
				"Herr Meier", "0711-1234", "IT", "2025-09-01", "2025-03-01",
				"Java", "Entwicklung"));

		// Ungültiges Datumsformat
		assertNotNull(RegistrierungGUI.validateInputs(
				"Muster", "Lukas", "123456", "22mulu1bwi", "secret123",
				"Beispiel GmbH", "Strasse 1", "https://beispiel.de", "info@beispiel.de",
				"Herr Meier", "0711-1234", "IT", "JJJJ-MM-TT", "2025-08-31",
				"Java", "Entwicklung"));
	}
}
