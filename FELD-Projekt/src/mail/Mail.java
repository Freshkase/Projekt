package mail;

import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.util.ArrayList;
import objekte.Person;
import datenbank.DatabaseConfig;
import datenbank.DatenbankabrufGesamt;

/**
 * diese Klasse Mail erstellt und versendet eine E-Mail an alle Personen aus der
 * Datenbank, wenn der Zuteilungsprozess durch das PPA beendet wurde
 *
 */
public class Mail {

	private static final String SUBJECT = "FELD";
	private static final String BODY = "Sehr geehrte Professoren,\nsehr geehrte Mitarbeiter des Projektprüfungsamts,\nsehr geehrte Studierende,\nsehr geehrte Mitarbeiter des Studierendensekretariats,\n\ndie Zuteilung der Professoren zu den Studierenden ist nun beendet und es wurden neue Funktionen freigeschalten.\nMelden Sie sich im FELD-System an, um die endgültige Zuteilung zu sehen.\n\nMit freundlichen Grüßen\ndas FELD-Team\n\nDiese E-Mail wurde autogeneriert.";

	private static Message prepareMessage(Session session, String myAccount, ArrayList<Person> empfaenger)
			throws Exception {
		Message message = new MimeMessage(session);

		message.setFrom(new InternetAddress(myAccount));

		// Empfänger der Mail festlegen
		for (int i = 0; i < empfaenger.size(); i++) {
			message.addRecipient(Message.RecipientType.TO, new InternetAddress(empfaenger.get(i).getEmail()));
		}
		message.setSubject(SUBJECT);

		// Multipart-Message ("Wrapper") erstellen
		Multipart multipart = new MimeMultipart();

		// Body-Part setzen:
		BodyPart messageBodyPart = new MimeBodyPart();

		// Textteil des Body-Parts
		messageBodyPart.setText(BODY);

		// Body-Part dem Multipart-Wrapper hinzufügen
		multipart.addBodyPart(messageBodyPart);

		// Message fertigstellen, indem sie mit dem Multipart-Content ausgestattet wird
		message.setContent(multipart);

		return message;
	}

	public void send() {

		// aus der Datenbank die Empfänger einlesen
		DatenbankabrufGesamt db = new DatenbankabrufGesamt();
		ArrayList<Person> empfaenger = db.ausgeben();

		boolean mailEnabled = Boolean.parseBoolean(
				DatabaseConfig.getProperty("mail.enabled", "FELD_MAIL_ENABLED", "false"));
		if (!mailEnabled) {
			System.out.println("=== [SIMULIERTER E-MAIL-VERSAND] ===");
			System.out.println("Betreff: " + SUBJECT);
			System.out.print("Empfänger: ");
			for (int i = 0; i < empfaenger.size(); i++) {
				if (i > 0) {
					System.out.print(", ");
				}
				System.out.print(empfaenger.get(i).getEmail());
			}
			System.out.println();
			System.out.println("Text:\n" + BODY);
			System.out.println("====================================");
			return;
		}

		String smtpHost = DatabaseConfig.getProperty("mail.smtp.host", "FELD_MAIL_HOST", "");
		String smtpPort = DatabaseConfig.getProperty("mail.smtp.port", "FELD_MAIL_PORT", "587");
		String myAccount = DatabaseConfig.getProperty("mail.username", "FELD_MAIL_USER", "");
		String myPassword = DatabaseConfig.getProperty("mail.password", "FELD_MAIL_PASSWORD", "");

		Properties properties = new Properties();
		properties.put("mail.smtp.auth", "true");
		properties.put("mail.smtp.starttls.enable", "true");
		properties.put("mail.smtp.host", smtpHost);
		properties.put("mail.smtp.port", smtpPort);

		Session session = Session.getInstance(properties, new Authenticator() {
			@Override
			protected PasswordAuthentication getPasswordAuthentication() {
				return new PasswordAuthentication(myAccount, myPassword);
			}
		});

		// Message-Objekt erzeugen und senden!
		try {
			Message message = prepareMessage(session, myAccount, empfaenger);
			Transport.send(message); // E-Mail senden!
			System.out.println("E-Mail erfolgreich versendet!");
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}
}