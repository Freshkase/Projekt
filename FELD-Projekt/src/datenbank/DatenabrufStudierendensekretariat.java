package datenbank;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

import objekte.Sekretaerin;

public class DatenabrufStudierendensekretariat {

	/**
	 * Methode, um Informationen aus der Tabelle "Studierendensekretariat" aus der
	 * Datenbank auszulesen
	 * 
	 * @return ArrayList vom Typ Sekretaerin
	 */
	public ArrayList<Sekretaerin> ausgeben() {

		ArrayList<Sekretaerin> ausgabe = new ArrayList<>();
		try (Connection conn = DatabaseConfig.getConnection();
				Statement anweisung = conn.createStatement();
				ResultSet rs = anweisung.executeQuery(
						"SELECT ID, Nachname, Vorname, E_Mail, Kennwort, Anmeldename FROM studierendensekretariat")) {

			while (rs.next()) {
				ausgabe.add(new Sekretaerin(Integer.parseInt(rs.getString(1)), rs.getString(2), rs.getString(3),
						rs.getString(4), rs.getString(5), rs.getString(6)));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return ausgabe;

	}

}
