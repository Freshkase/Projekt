package datenbank;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import objekte.Professor;
import objekte.Student;
import objekte.Person;

public class DatenbankabrufGesamt {

	/**
	 * Methode, um alle E-Mail Adressen aus den Tabellen (Studenten, Professoren,
	 * PPA, Studierendensekretariat) aus der Datenbank auszulesen diese
	 * Informationen werden für den Versand der autogenerierten E-Mail benötigt,
	 * wenn der Button "Zuteilung beenden" gedrückt wird
	 * 
	 * @return ArrayList vom Typ Person
	 */
	public ArrayList<Person> ausgeben() {

		ArrayList<Person> ausgabe = new ArrayList<>();
		try (Connection conn = DatabaseConfig.getConnection();
				Statement anweisung = conn.createStatement()) {

			try (ResultSet rs = anweisung.executeQuery("SELECT E_Mail FROM studenten")) {
				while (rs.next()) {
					ausgabe.add(new Student(rs.getString(1)));
				}
			}

			try (ResultSet rs2 = anweisung.executeQuery("SELECT E_Mail FROM professoren")) {
				while (rs2.next()) {
					if (rs2.getString(1) != null) {
						ausgabe.add(new Professor(rs2.getString(1)));
					}
				}
			}

			try (ResultSet rs3 = anweisung.executeQuery("SELECT E_Mail FROM ppa")) {
				while (rs3.next()) {
					ausgabe.add(new Professor(rs3.getString(1)));
				}
			}

			try (ResultSet rs4 = anweisung.executeQuery("SELECT E_Mail FROM studierendensekretariat")) {
				while (rs4.next()) {
					ausgabe.add(new Professor(rs4.getString(1)));
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return ausgabe;

	}
}
