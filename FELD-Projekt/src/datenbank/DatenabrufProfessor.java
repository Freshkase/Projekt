package datenbank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import objekte.Professor;

public class DatenabrufProfessor {

	/**
	 * Methode, um Informationen aus der Tabelle "Professoren" aus der Datenbank
	 * auszulesen
	 * 
	 * @return eine ArrayList vom Typ Professor
	 */
	public ArrayList<Professor> ausgeben() {

		ArrayList<Professor> ausgabe = new ArrayList<>();
		try (Connection conn = DatabaseConfig.getConnection();
				Statement anweisung = conn.createStatement();
				ResultSet rs = anweisung.executeQuery(
						"SELECT Professoren_ID, Nachname, Vorname, E_Mail, Kennwort, Anmeldename FROM professoren")) {

			while (rs.next()) {
				ausgabe.add(new Professor(Integer.parseInt(rs.getString(1)), rs.getString(2), rs.getString(3),
						rs.getString(4), rs.getString(5), rs.getString(6)));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return ausgabe;

	}

	/**
	 * Methode, um den Besuchsbericht in die Tabelle "Studenten" in die Datenbank
	 * einzulesen
	 * 
	 * @param Besuchsbericht
	 * @param nummer         ist die Matrikelnummer des Studenten
	 */
	public void BesuchsberichtErstellen(String Besuchsbericht, int nummer) {

		String sql = "UPDATE studenten SET Besuchsbericht = ? WHERE Matrikelnummer = ?";
		try (Connection conn = DatabaseConfig.getConnection();
				PreparedStatement anweisung = conn.prepareStatement(sql)) {

			anweisung.setString(1, Besuchsbericht);
			anweisung.setInt(2, nummer);
			anweisung.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}
