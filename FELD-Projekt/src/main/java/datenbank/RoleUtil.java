package datenbank;

/**
 * Normalisiert den Anmeldenamen und bestimmt die Benutzerrolle anhand des HFT-E-Mail-Präfixes.
 */
public final class RoleUtil {

	public enum Role {
		PPA,
		STUDENT,
		SEKRETARIAT,
		PROFESSOR,
		INVALID
	}

	private static final String HFT_DOMAIN = "@hft-stuttgart.de";

	private RoleUtil() {
	}

	/**
	 * Entfernt Leerzeichen und optional eine versehentlich mit eingegebene HFT-Domain.
	 */
	public static String normalizeLoginName(String rawInput) {
		if (rawInput == null) {
			return "";
		}
		String trimmed = rawInput.trim();
		if (trimmed.toLowerCase().endsWith(HFT_DOMAIN)) {
			trimmed = trimmed.substring(0, trimmed.length() - HFT_DOMAIN.length());
		}
		return trimmed;
	}

	/**
	 * Erkennt die Rolle anhand des Präfix-Schemas:
	 * - PPA: Punkt an zweiter Stelle (z. B. p.mueller)
	 * - Studierendensekretariat: enthält Bindestrich (z. B. studien-sekretariat)
	 * - Professor: enthält Punkt (z. B. max.mustermann)
	 * - Student: weder Punkt noch Bindestrich (z. B. 22mulu1bwi)
	 */
	public static Role detectRole(String rawInput) {
		String name = normalizeLoginName(rawInput);
		if (name.isEmpty() || name.contains(" ") || name.contains("@")) {
			return Role.INVALID;
		}
		if (name.length() >= 2 && name.charAt(1) == '.') {
			return Role.PPA;
		}
		if (name.indexOf('-') >= 0) {
			return Role.SEKRETARIAT;
		}
		if (name.indexOf('.') >= 0) {
			return Role.PROFESSOR;
		}
		return Role.STUDENT;
	}
}
