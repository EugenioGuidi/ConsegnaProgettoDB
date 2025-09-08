package view;

import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import data.DAOException;
import data.DAOUtils;
import queries.common.CommonQueries;

public class RegistrationGUI {

    private JDialog dialog;
    private Connection conn;

    public RegistrationGUI (final Connection conn, JFrame parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Registrare nuovo utente", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField telefono = new JTextField();
        panel.add(new JLabel("Numero di telefono:"));
        panel.add(telefono);

        JTextField nome = new JTextField();
        panel.add(new JLabel("Nome:"));
        panel.add(nome);

        JTextField cognome = new JTextField();
        panel.add(new JLabel("Cognome:"));
        panel.add(cognome);

        JTextField eMail = new JTextField();
        panel.add(new JLabel("e-mail:"));
        panel.add(eMail);

        JTextField cF = new JTextField();
        panel.add(new JLabel("Codice fiscale:"));
        panel.add(cF);

        JTextField pw = new JTextField();
        panel.add(new JLabel("password:"));
        panel.add(pw);
        
        JTextField pwConferma = new JTextField();
        panel.add(new JLabel("conferma password:"));
        panel.add(pwConferma);

        JButton button = new JButton("Inserisci");
        panel.add(button);

        button.addActionListener(e -> {
            String telefonoString = telefono.getText();
            String nomeString = nome.getText();
            String cognomeString = cognome.getText();
            String eMailString = eMail.getText();
            String cFString = cF.getText();
            String pwString = pw.getText();
            String pwConfermaString = pwConferma.getText();

            if (numeroDiTelefonoValido(telefonoString) &&
                nomeOCognomeValidi(nomeString) &&
                nomeOCognomeValidi(cognomeString) &&
                e_mailValida(eMailString) &&
                codiceFiscaleValido(cFString) &&
                passwordValida(pwString, pwConfermaString)
                ) {

                String cFStringUpper = cFString.toUpperCase();
                boolean flag = true;
                
                try (
                    var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_CODICE_FISCALE, cFStringUpper);
                    var rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            JOptionPane.showMessageDialog(dialog, "Il codice fiscale che stai inserendo è gia usato", "Errore", JOptionPane.ERROR_MESSAGE);
                            flag = false;
                        }
                } catch (SQLException ex) {
                    throw new DAOException(ex);
                }

                try (var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_E_MAIL, eMailString);) {
                    var rs = stmt.executeQuery();
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(dialog, "L'e-mail che stai inserendo è gia usata", "Errore", JOptionPane.ERROR_MESSAGE);
                        flag = false;
                    }
                } catch (SQLException ex) {
                    throw new DAOException(ex);
                }

                if (flag) {
                    try (var ps = DAOUtils.prepare(
                            this.conn,
                            CommonQueries.SQL_INSERISCI_UTENTE,
                            telefonoString,
                            nomeString,
                            cognomeString,
                            eMailString,
                            cFStringUpper,
                            pwString,
                            new java.sql.Date(System.currentTimeMillis())
                    )){
                        
                        int righeInserite = ps.executeUpdate();

                        if (righeInserite > 0) {
                            JOptionPane.showMessageDialog(dialog, "Nuovo utente registrato con successo!", "Successo", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Errore durante la registrazione dell'utente.", "Errore", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });

        dialog.add(panel);
    }

    public void show(JFrame frame) {
        dialog.setSize(230, 315);
        dialog.setLocationRelativeTo(frame);
        frame.setVisible(false);
        dialog.setVisible(true);
        
    }

    public JDialog getDialog() {
        return dialog;
    }

    private boolean numeroDiTelefonoValido(String str) {
        if (str.length() > 15 || str.length() < 8) {
            JOptionPane.showMessageDialog(dialog, "Inserire numero di telefono tra le 8 e 15 cifre", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            Long.parseLong(str);
            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialog, "Inserire numero di telefono valido", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean nomeOCognomeValidi(String str) {
        if (str == null || str.length() > 50 || str.trim().isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Inserire nome e cognome validi", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean e_mailValida (String str) {
        if (str == null || str.length() > 100 || str.trim().isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Inserire e-mail valida", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        int atPos = str.indexOf('@');
        int dotPos = str.lastIndexOf('.');

        if (atPos <= 0 || dotPos <= atPos + 1 || dotPos == str.length() - 1) {
            JOptionPane.showMessageDialog(dialog, "Inserire e-mail valida", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private boolean codiceFiscaleValido (String str) {
        if (str == null || str.trim().isEmpty() || str.length() != 16) {
            JOptionPane.showMessageDialog(dialog, "Inserire un codice fiscale valido", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private boolean passwordValida (String str1, String str2) {
        if (str1.trim().isEmpty() || str2.trim().isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Inserire una password valida", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (str1.length() > 20 || str1.length() < 8) {
            JOptionPane.showMessageDialog(dialog, "La password deve essere lunga da 8 a 20 caratteri", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (str1.contains(" ")) {
            JOptionPane.showMessageDialog(dialog, "La password non può contenere spazi", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!str1.equals(str2)) {
            JOptionPane.showMessageDialog(dialog, "Le password non coincidono", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

}
