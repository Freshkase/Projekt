package datenbank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;

import objekte.Professor;
import objekte.Student;
import objekte.Unternehmen;
import sortierung.MyComparator2;

public class DatenabrufStudent {

	/**
	 * Methode, um Informationen über aus der Tabelle "Student" aus der Datenbank
	 * auszulesen (jegliche Informationen über den Student + Informationen über den
	 * zugeteilten Professor mittels Fremdschlüssel)
	 * 
	 * @return ArrayList vom Typ Student
	 */
	public ArrayList<Student> ausgeben() {

		ArrayList<Student> ausgabe = new ArrayList<>();
		String sql = "SELECT studenten.Anmeldename, studenten.Nachname, studenten.Vorname, studenten.Matrikelnummer, studenten.E_Mail, studenten.Name_Unternehmen, studenten.Bericht, studenten.Tätigkeitsnachweis, studenten.BPS_Vortrag, professoren.Professoren_ID, professoren.Nachname, professoren.Vorname, studenten.kennwort, studenten.Beginn_BPS, studenten.Ende_BPS, studenten.Besuchsbericht, professoren.Anmeldename FROM studenten, professoren WHERE studenten.Professoren_ID=professoren.Professoren_ID";
		try (Connection conn = DatabaseConfig.getConnection();
				Statement anweisung = conn.createStatement();
				ResultSet rs = anweisung.executeQuery(sql)) {

			while (rs.next()) {
				ausgabe.add(new Student(rs.getString(1), rs.getString(2), rs.getString(3),
						Integer.parseInt(rs.getString(4)), rs.getString(5), new Unternehmen(rs.getString(6)),
						rs.getString(7), rs.getString(8), rs.getString(9),
						new Professor(Integer.parseInt(rs.getString(10)), rs.getString(11), rs.getString(12),
								rs.getString(17)),
						rs.getString(13), rs.getString(14), rs.getString(15), rs.getString(16)));
			}

			Collections.sort(ausgabe, new MyComparator2());

		} catch (Exception e) {
			e.printStackTrace();
		}

		return ausgabe;

	}

	/**
	 * Methode, um Informationen über den Studenten in die Datenbank (Tabelle
	 * "Student") einzulesen dies findet bei der Registrierung statt, da sich der
	 * Student selbstständig mit seinem BPS registriert
	 * 
	 * @param mtrn
	 * @param nachname
	 * @param vorname
	 * @param mail
	 * @param anmeldename
	 * @param kennwort
	 * @param unternehmen
	 * @param firmenanschrift
	 * @param url
	 * @param emailu          (Email des Unternehmens)
	 * @param betreuer
	 * @param telefon
	 * @param abteilung
	 * @param beginn
	 * @param ende
	 * @param themenbereich
	 * @param stelle
	 * @return
	 */
	public ArrayList<Student> einlesen(String mtrn, String nachname, String vorname, String mail, String anmeldename,
			String kennwort, String unternehmen, String firmenanschrift, String url, String emailu, String betreuer,
			String telefon, String abteilung, String beginn, String ende, String themenbereich, String stelle) {
		einlesenMitErgebnis(mtrn, nachname, vorname, mail, anmeldename, kennwort, unternehmen, firmenanschrift, url,
				emailu, betreuer, telefon, abteilung, beginn, ende, themenbereich, stelle);
		return new ArrayList<>();
	}

	/**
	 * Speichert einen neu registrierten Studenten mit gehashtem Passwort.
	 * Gibt {@code null} bei Erfolg zurück, ansonsten eine Fehlermeldung.
	 */
	public String einlesenMitErgebnis(String mtrn, String nachname, String vorname, String mail, String anmeldename,
			String kennwort, String unternehmen, String firmenanschrift, String url, String emailu, String betreuer,
			String telefon, String abteilung, String beginn, String ende, String themenbereich, String stelle) {

		String sql = "INSERT INTO studenten (Matrikelnummer, Nachname, Vorname, E_Mail, Anmeldename, Kennwort, Name_Unternehmen, Firmenanschrift, URL_Unternehmen, E_Mail_Unternehmen, Firmenbetreuer, Telefonnummer_Unternehmen, Abteilung, Beginn_BPS, Ende_BPS, Themenbereich_BPS, Stellenbeschreibung, Professoren_ID, Bericht, Tätigkeitsnachweis, BPS_Vortrag, Besuchsbericht) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 'nein', 'nein', 'nein', ' ')";
		try (Connection conn = DatabaseConfig.getConnection();
				PreparedStatement anweisung = conn.prepareStatement(sql)) {

			anweisung.setInt(1, Integer.parseInt(mtrn.trim()));
			anweisung.setString(2, nachname.trim());
			anweisung.setString(3, vorname.trim());
			anweisung.setString(4, mail.trim());
			anweisung.setString(5, anmeldename.trim());
			anweisung.setString(6, PasswordUtil.hash(kennwort));
			anweisung.setString(7, unternehmen.trim());
			anweisung.setString(8, firmenanschrift.trim());
			anweisung.setString(9, url.trim());
			anweisung.setString(10, emailu.trim());
			anweisung.setString(11, betreuer.trim());
			anweisung.setString(12, telefon.trim());
			anweisung.setString(13, abteilung.trim());
			anweisung.setString(14, beginn.trim());
			anweisung.setString(15, ende.trim());
			anweisung.setString(16, themenbereich.trim());
			anweisung.setString(17, stelle.trim());
			anweisung.executeUpdate();
			return null;

		} catch (Exception e) {
			e.printStackTrace();
			return e.getMessage() != null ? e.getMessage() : "Unbekannter Datenbankfehler";
		}

	}

	/**
	 * Methode, um einem Studenten einen Professor zuzuordnen dies geschieht während
	 * des Zuteilungsprozesses entweder durch den Professor selbst oder durch das
	 * PPA
	 * 
	 * @param id     (ID des Professors)
	 * @param nummer (Matrikelnummer)
	 */
	public void aendern(int id, int nummer) {

		String sql = "UPDATE studenten SET Professoren_ID = ? WHERE Matrikelnummer = ?";
		try (Connection conn = DatabaseConfig.getConnection();
				PreparedStatement anweisung = conn.prepareStatement(sql)) {

			anweisung.setInt(1, id);
			anweisung.setInt(2, nummer);
			anweisung.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/**
	 * Methode, um Informationen über das Unternehmen und das BPS aus der Tabelle
	 * "Student" aus der Datenbank auszulesen
	 * 
	 * @return ArrayList vom Typ Unternehmen
	 */
	public ArrayList<Unternehmen> ausUnternehmen() {
		ArrayList<Unternehmen> ausgaben = new ArrayList<>();
		String sql = "SELECT studenten.Name_Unternehmen, studenten.Firmenanschrift, studenten.URL_Unternehmen, studenten.E_Mail_Unternehmen, studenten.Firmenbetreuer, studenten.Telefonnummer_Unternehmen, studenten.Abteilung, studenten.Beginn_BPS, studenten.Ende_BPS, studenten.Themenbereich_BPS, studenten.Stellenbeschreibung, studenten.Anmeldename FROM studenten";
		try (Connection conn = DatabaseConfig.getConnection();
				Statement anweisung = conn.createStatement();
				ResultSet rs = anweisung.executeQuery(sql)) {

			while (rs.next()) {
				ausgaben.add(new Unternehmen(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
						rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9),
						rs.getString(10), rs.getString(11), rs.getString(12)));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return ausgaben;
	}

	/**
	 * Methode, um den Status des Berichts, den der Student über sein BPS schreiben
	 * muss, in der Datenbank zu ändern diese Funktion (den Status zu ändern)
	 * besitzt der Professor
	 * 
	 * @param nummer (Matrikelnummer)
	 */
	public void einlesenbericht(int nummer) {

		String sql = "UPDATE studenten SET Bericht = 'ja' WHERE Matrikelnummer = ?";
		try (Connection conn = DatabaseConfig.getConnection();
				PreparedStatement anweisung = conn.prepareStatement(sql)) {

			anweisung.setInt(1, nummer);
			anweisung.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/**
	 * Methode, um den Status des Vortrags, den der Student halten muss, in der
	 * Datenbank zu ändern diese Funktion (den Status zu ändern) besitzt das PPA
	 * 
	 * @param nummer (Matrikelnummer)
	 */
	public void aendernVortrag(int nummer) {

		String sql = "UPDATE studenten SET BPS_Vortrag = 'ja' WHERE Matrikelnummer = ?";
		try (Connection conn = DatabaseConfig.getConnection();
				PreparedStatement anweisung = conn.prepareStatement(sql)) {

			anweisung.setInt(1, nummer);
			anweisung.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/**
	 * Methode, um den Status der Abgabe des Tätigkeitsnachweises in der Datenbank
	 * zu ändern diese Funktion (den Status zu ändern) besitzt das
	 * Studierendensekretariat
	 * 
	 * @param nummer (Matrikelnummer)
	 */
	public void einlesentätigkeitsnachweis(int nummer) {

		String sql = "UPDATE studenten SET Tätigkeitsnachweis = 'ja' WHERE Matrikelnummer = ?";
		try (Connection conn = DatabaseConfig.getConnection();
				PreparedStatement anweisung = conn.prepareStatement(sql)) {

			anweisung.setInt(1, nummer);
			anweisung.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}
