package datenbank;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Zentrale Konfiguration für Datenbank- und Mail-Einstellungen.
 * Lädt Werte aus db.properties (im Arbeitsverzeichnis oder im Unterordner FELD-Projekt)
 * und erlaubt optionale Überschreibung per Umgebungsvariablen.
 */
public class DatabaseConfig {

	private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
	private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/feld_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
	private static final String DEFAULT_USER = "feld";
	private static final String DEFAULT_PASSWORD = "feld";

	private static final Properties PROPERTIES = loadProperties();

	private static Properties loadProperties() {
		Properties props = new Properties();
		Path[] candidates = new Path[] {
				Paths.get("db.properties"),
				Paths.get("FELD-Projekt", "db.properties")
		};
		for (Path path : candidates) {
			if (Files.isRegularFile(path)) {
				try (InputStream in = new FileInputStream(path.toFile())) {
					props.load(in);
					break;
				} catch (IOException e) {
					System.err.println("Konnte " + path + " nicht laden, verwende Standardwerte: " + e.getMessage());
				}
			}
		}
		return props;
	}

	public static String getProperty(String key, String envVar, String defaultValue) {
		String env = System.getenv(envVar);
		if (env != null && !env.isEmpty()) {
			return env;
		}
		String prop = PROPERTIES.getProperty(key);
		if (prop != null && !prop.isEmpty()) {
			return prop.trim();
		}
		return defaultValue;
	}

	public static Connection getConnection() throws SQLException, ClassNotFoundException {
		Class.forName(DRIVER);
		String url = getProperty("db.url", "FELD_DB_URL", DEFAULT_URL);
		String user = getProperty("db.user", "FELD_DB_USER", DEFAULT_USER);
		String password = getProperty("db.password", "FELD_DB_PASSWORD", DEFAULT_PASSWORD);
		return DriverManager.getConnection(url, user, password);
	}

	/**
	 * Prüft, ob die Datenbank erreichbar ist. Gibt {@code null} bei Erfolg zurück,
	 * ansonsten eine verständliche Fehlermeldung.
	 */
	public static String checkConnection() {
		try (Connection conn = getConnection()) {
			return conn.isValid(3) ? null : "Datenbankverbindung ungültig.";
		} catch (Exception e) {
			return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
		}
	}
}
