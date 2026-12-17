package datenbank;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import objekte.Professor;

public class DatenabrufPPA {
	
	/**
	 * Methode, um Informationen aus der Tabelle "PPA" aus der Datenbank auszulesen
	 */
	public ArrayList<Professor> ausgeben() {

		ArrayList<Professor> ausgabe = new ArrayList<>();
		try (Connection conn = DatabaseConfig.getConnection();
				Statement anweisung = conn.createStatement();
				ResultSet rs = anweisung
						.executeQuery("SELECT Professoren_ID, Nachname, Vorname, E_Mail, Kennwort, Anmeldename FROM ppa")) {

			while (rs.next()) {
				ausgabe.add(new Professor(Integer.parseInt(rs.getString(1)), rs.getString(2), rs.getString(3),
						rs.getString(4), rs.getString(5), rs.getString(6)));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return ausgabe;

	}

}
