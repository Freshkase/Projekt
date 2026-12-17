package datenbank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatenabrufStatus {

	/**
	 * Methode, um den Status der Zuteilung aus der Datenbank auszulesen (Während
	 * Zuteilung = 0, Nach Zuteilung = 1) je nach Status der Zuteilung werden auf
	 * unterschiedliche GUI's zugegriffen ("...WaehrendGUI" oder "...NachGUI")
	 * 
	 * @return int
	 */
	public int ausgeben() {

		int ausgabe = 0;
		try (Connection conn = DatabaseConfig.getConnection();
				Statement anweisung = conn.createStatement();
				ResultSet rs = anweisung.executeQuery("SELECT Zuteilung FROM status")) {

			while (rs.next()) {
				ausgabe = Integer.parseInt(rs.getString(1));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return ausgabe;

	}

	/**
	 * Methode, um den Status in der Tabelle "Zuteilung" in der Datenbank zu ändern
	 * diese Methode wird ausgeführt, wenn in "PPAWaehrendGUI" der "Zuteilung
	 * beenden" Button gedrückt wird
	 * 
	 * @param wert (Status der Zuteilung 0 oder 1)
	 */
	public void aendern(int wert) {

		String sql = "UPDATE status SET Zuteilung = ?";
		try (Connection conn = DatabaseConfig.getConnection();
				PreparedStatement anweisung = conn.prepareStatement(sql)) {

			anweisung.setInt(1, wert);
			anweisung.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}
