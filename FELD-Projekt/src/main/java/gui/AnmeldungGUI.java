package gui;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.GroupLayout;
import javax.swing.GroupLayout.Alignment;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.LayoutStyle.ComponentPlacement;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

import datenbank.DatabaseConfig;
import datenbank.DatenabrufPPA;
import datenbank.DatenabrufProfessor;
import datenbank.DatenabrufStatus;
import datenbank.DatenabrufStudent;
import datenbank.DatenabrufStudierendensekretariat;
import datenbank.PasswordUtil;
import datenbank.RoleUtil;
import datenbank.RoleUtil.Role;
import objekte.Person;

/**
 * Anmeldungsmaske
 */
public class AnmeldungGUI {

	private JFrame frame;
	private JTextField textField;
	private JPasswordField passwordField;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			FlatLightLaf.setup();
		} catch (Exception e) {
			try {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (Exception fallbackEx) {
				fallbackEx.printStackTrace();
			}
		}
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					AnmeldungGUI window = new AnmeldungGUI();
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public AnmeldungGUI() {
		initialize();
	}

	private static boolean authenticate(List<? extends Person> users, String loginName, String password) {
		for (Person user : users) {
			if (loginName.equals(user.getAnmeldename()) && PasswordUtil.verify(password, user.getKennwort())) {
				return true;
			}
		}
		return false;
	}

	private void showError(JLabel statusLabel, String message) {
		textField.setText(null);
		passwordField.setText(null);
		statusLabel.setText(message);
		statusLabel.setForeground(Color.RED);
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame("FELD");

		/*
		 * Logo einfügen und Logo als Icon
		 */
		frame.setIconImage(Toolkit.getDefaultToolkit().getImage(AnmeldungGUI.class.getResource("/gui/Logo.png")));
		frame.setBounds(100, 100, 480, 300);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JPanel panel_1 = new JPanel();
		GroupLayout groupLayout = new GroupLayout(frame.getContentPane());
		groupLayout.setHorizontalGroup(groupLayout.createParallelGroup(Alignment.LEADING)
				.addGroup(groupLayout.createSequentialGroup()
						.addComponent(panel_1, GroupLayout.DEFAULT_SIZE, 464, Short.MAX_VALUE)
						.addContainerGap()));
		groupLayout.setVerticalGroup(groupLayout.createParallelGroup(Alignment.LEADING)
				.addGroup(groupLayout.createSequentialGroup()
						.addComponent(panel_1, GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
						.addContainerGap()));

		JPanel panel = new JPanel();
		panel_1.add(panel);

		JLabel lblNewLabel = new JLabel("Anmeldung");
		lblNewLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

		textField = new JTextField();
		textField.setColumns(16);
		passwordField = new JPasswordField();
		passwordField.setColumns(16);

		JLabel lblNewLabel_1 = new JLabel("E-Mail:");
		lblNewLabel_1.setFont(new Font("SansSerif", Font.PLAIN, 12));

		JLabel lblNewLabel_2 = new JLabel("Kennwort:");
		lblNewLabel_2.setFont(new Font("SansSerif", Font.PLAIN, 12));

		JButton btnNewButton = new JButton("Registrieren");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String dbError = DatabaseConfig.checkConnection();
				if (dbError != null) {
					JOptionPane.showMessageDialog(frame,
							"Keine Verbindung zur Datenbank möglich:\n" + dbError,
							"Datenbankfehler", JOptionPane.ERROR_MESSAGE);
					return;
				}

				DatenabrufStatus dbstatus = new DatenabrufStatus();

				/*
				 * wenn der Status "während der Zuteilung" ist, besteht die Möglichkeit der
				 * Registrierung für den Studenten öffnen der Registrierungsmaske + schließen
				 * der Anmeldungsmaske
				 */
				if (dbstatus.ausgeben() == 0) {
					RegistrierungGUI registrieren = new RegistrierungGUI();
					registrieren.setVisible(true);
					frame.dispose();

					/*
					 * ist der Zuteilungsprozess beendet, ist keine nachträgliche Registrierung mehr
					 * möglich
					 */
				} else {
					showError(lblNewLabel, "Der Registrierungsprozess ist leider schon vorbei.");
				}
			}
		});

		btnNewButton.setFont(new Font("SansSerif", Font.PLAIN, 13));

		JButton btnAnmelden = new JButton("Anmelden");
		btnAnmelden.setFont(new Font("SansSerif", Font.BOLD, 13));
		btnAnmelden.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String name = RoleUtil.normalizeLoginName(textField.getText());
				String passwort = new String(passwordField.getPassword());

				if (name.isEmpty() || passwort.isEmpty()) {
					lblNewLabel.setText("Bitte E-Mail-Präfix und Kennwort eingeben.");
					lblNewLabel.setForeground(Color.RED);
					return;
				}

				Role role = RoleUtil.detectRole(name);
				if (role == Role.INVALID) {
					showError(lblNewLabel, "Ungültiges E-Mail-Format!");
					return;
				}

				String dbError = DatabaseConfig.checkConnection();
				if (dbError != null) {
					JOptionPane.showMessageDialog(frame,
							"Keine Verbindung zur Datenbank möglich:\n" + dbError,
							"Datenbankfehler", JOptionPane.ERROR_MESSAGE);
					return;
				}

				boolean zuteilungLaeuft = new DatenabrufStatus().ausgeben() == 0;

				switch (role) {
				case PPA:
					if (authenticate(new DatenabrufPPA().ausgeben(), name, passwort)) {
						if (zuteilungLaeuft) {
							new PPAWaehrendGUI(name);
							PPAWaehrendGUI.main(null);
						} else {
							new PPANachGUI(name);
							PPANachGUI.main(null);
						}
						frame.dispose();
					} else {
						showError(lblNewLabel, "Falsche Eingabe!");
					}
					break;

				case STUDENT:
					if (authenticate(new DatenabrufStudent().ausgeben(), name, passwort)) {
						new StudentGUI(name);
						StudentGUI.main(null);
						frame.dispose();
					} else {
						showError(lblNewLabel, "Falsche Eingabe!");
					}
					break;

				case SEKRETARIAT:
					if (zuteilungLaeuft) {
						showError(lblNewLabel, "Zuteilungsprozess noch nicht beendet. Noch kein Zugriff.");
					} else if (authenticate(new DatenabrufStudierendensekretariat().ausgeben(), name, passwort)) {
						new StudierendensekretariatGUI(name);
						StudierendensekretariatGUI.main(null);
						frame.dispose();
					} else {
						showError(lblNewLabel, "Falsche Eingabe!");
					}
					break;

				case PROFESSOR:
					if (authenticate(new DatenabrufProfessor().ausgeben(), name, passwort)) {
						if (zuteilungLaeuft) {
							new ProfessorenWaehrendGUI(name);
							ProfessorenWaehrendGUI.main(null);
						} else {
							new ProfessorenNachGUI(name);
							ProfessorenNachGUI.main(null);
						}
						frame.dispose();
					} else {
						showError(lblNewLabel, "Falsche Eingabe!");
					}
					break;

				default:
					showError(lblNewLabel, "Falsche Eingabe!");
					break;
				}
			}
		});

		// Enter-Taste löst direkt den Anmelden-Button aus
		frame.getRootPane().setDefaultButton(btnAnmelden);

		JLabel lblNewLabel_3 = new JLabel("@hft-stuttgart.de");
		lblNewLabel_3.setFont(new Font("SansSerif", Font.PLAIN, 12));

		GroupLayout gl_panel = new GroupLayout(panel);
		gl_panel.setHorizontalGroup(gl_panel.createParallelGroup(Alignment.LEADING).addGroup(gl_panel
				.createSequentialGroup().addGap(19)
				.addGroup(gl_panel.createParallelGroup(Alignment.LEADING)
						.addComponent(lblNewLabel, GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
						.addComponent(lblNewLabel_1)
						.addComponent(lblNewLabel_2)
						.addGroup(gl_panel.createSequentialGroup()
								.addGroup(gl_panel.createParallelGroup(Alignment.LEADING, false)
										.addComponent(passwordField, GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
										.addComponent(textField, GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
										.addComponent(btnNewButton))
								.addPreferredGap(ComponentPlacement.RELATED)
								.addGroup(gl_panel.createParallelGroup(Alignment.TRAILING)
										.addComponent(lblNewLabel_3)
										.addComponent(btnAnmelden))))
				.addGap(20)));
		gl_panel.setVerticalGroup(gl_panel.createParallelGroup(Alignment.LEADING)
				.addGroup(gl_panel.createSequentialGroup().addContainerGap()
						.addComponent(lblNewLabel)
						.addPreferredGap(ComponentPlacement.UNRELATED)
						.addComponent(lblNewLabel_1).addGap(5)
						.addGroup(gl_panel.createParallelGroup(Alignment.BASELINE)
								.addComponent(textField, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE,
										GroupLayout.PREFERRED_SIZE)
								.addComponent(lblNewLabel_3))
						.addPreferredGap(ComponentPlacement.UNRELATED)
						.addComponent(lblNewLabel_2).addGap(5)
						.addComponent(passwordField, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE,
								GroupLayout.PREFERRED_SIZE)
						.addGap(32)
						.addGroup(gl_panel.createParallelGroup(Alignment.BASELINE)
								.addComponent(btnNewButton)
								.addComponent(btnAnmelden))
						.addGap(20)));
		panel.setLayout(gl_panel);
		frame.getContentPane().setLayout(groupLayout);
	}
}
