package view.instructor;

import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import data.DAOException;
import data.DAOUtils;
import data.TrainingPackage;
import data.User;
import queries.client.ClientQueries;
import queries.training_package.TrainingPackageQueries;
import view.trainingPackage.ListOfPackage;

public class CreateGroupGUI {

    private JDialog dialog;
    private Connection conn;

    public CreateGroupGUI (final Connection conn, JDialog parent, User user) {
        this.conn = conn;
        dialog = new JDialog(parent, "Creare gruppo nuovo", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton buttonVisualizzaPacchettiDisponibili = new JButton("Visualizza pacchetti disponibili");
        panel.add(buttonVisualizzaPacchettiDisponibili);

        JTextField textIdPacchetto = new JTextField();
        panel.add(new JLabel("id pacchetto scelto:"));
        panel.add(textIdPacchetto);

        JButton buttonVisualizzaClientiLiberi = new JButton("Visualizza clienti liberi");
        panel.add(buttonVisualizzaClientiLiberi);

        JTextField textIdPrimoCliente = new JTextField();
        panel.add(new JLabel("id primo cliente:"));
        panel.add(textIdPrimoCliente);
        
        JTextField textIdSecondoCliente = new JTextField();
        panel.add(new JLabel("id secondo cliente:"));
        panel.add(textIdSecondoCliente);

        JTextField textIdTerzoCliente = new JTextField();
        panel.add(new JLabel("id terzo cliente:"));
        panel.add(textIdTerzoCliente);

        JButton buttonCreaGruppo = new JButton("Crea gruppo");
        panel.add(buttonCreaGruppo);

        buttonVisualizzaPacchettiDisponibili.addActionListener(e -> {
            ListOfPackage listOfAllPackageActive = new ListOfPackage(conn, parent, 1);
            listOfAllPackageActive.show(dialog);
            dialog.setVisible(true);
        });

        buttonVisualizzaClientiLiberi.addActionListener(e -> {
            ListOfFreeClients listOfFreeClients = new ListOfFreeClients(conn, dialog);
            listOfFreeClients.show(dialog);
            dialog.setVisible(true);
        });

        buttonCreaGruppo.addActionListener(e -> {
            String textIdPacchettoString = textIdPacchetto.getText();
            String textIdPrimoClienteString = textIdPrimoCliente.getText();
            String textIdSecondoClienteString = textIdSecondoCliente.getText();
            String textIdTerzoClienteString = textIdTerzoCliente.getText();
            if (idPacchettoIsValid(textIdPacchettoString)) {
                String tipoPacchetto = getTipoPacchetto(textIdPacchettoString);
                switch (tipoPacchetto) {
                    case "singolo":
                        if (idUtenteValido(textIdPrimoClienteString)) {
                            new CreateGroup(conn, dialog, textIdPacchettoString, textIdPrimoClienteString, null, null);
                        }
                    break;

                    case "coppia":
                        if (textIdPrimoClienteString.equals(textIdSecondoClienteString)) {
                            JOptionPane.showMessageDialog(dialog, "Inserire id clienti differenti", "Errore", JOptionPane.ERROR_MESSAGE);
                        }else if (idUtenteValido(textIdPrimoClienteString) 
                                  && idUtenteValido(textIdSecondoClienteString)) {
                            new CreateGroup(conn, dialog, textIdPacchettoString, textIdPrimoClienteString, textIdSecondoClienteString, null);
                        }
                    break;

                    case "terzetto":
                        if (textIdPrimoClienteString.equals(textIdSecondoClienteString)
                            || textIdPrimoClienteString.equals(textIdTerzoClienteString)
                            || textIdTerzoClienteString.equals(textIdSecondoClienteString)) {
                                JOptionPane.showMessageDialog(dialog, "Inserire id clienti differenti", "Errore", JOptionPane.ERROR_MESSAGE);
                            } else if (idUtenteValido(textIdPrimoClienteString) 
                                       && idUtenteValido(textIdSecondoClienteString)
                                       && idUtenteValido(textIdTerzoClienteString)) {
                                new CreateGroup(conn, dialog, textIdPacchettoString, textIdPrimoClienteString, textIdSecondoClienteString, textIdTerzoClienteString);
                            }
                    break;

                    default:
                    break;
                }
            }
        });

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

    private boolean idPacchettoIsValid(String textIdPacchettoString) {
        if (textIdPacchettoString == null || textIdPacchettoString.isBlank()) {
            JOptionPane.showMessageDialog(dialog, "Non lasciare vuoto l'id pacchetto", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!textIdPacchettoString.matches("\\d+")) {
            JOptionPane.showMessageDialog(dialog, "L'id pacchetto deve essere un numero intero positivo", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try (var stmt = DAOUtils.prepare(conn, TrainingPackageQueries.SQL_SELEZIONA_PACCHETTO_VIA_ID, textIdPacchettoString)) {
            var rs = stmt.executeQuery();
            if(rs.next() && rs.getBoolean("attivo")) {
                return true;
            } else {
                JOptionPane.showMessageDialog(dialog, "L'id pacchetto inserito non corrisponde ad un pacchetto esistente oppure non è attivo", 
                                        "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }

    private String getTipoPacchetto(String textIdPacchettoString) {
        try (var stmt = DAOUtils.prepare(conn, TrainingPackageQueries.SQL_SELEZIONA_PACCHETTO_VIA_ID, textIdPacchettoString)) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                TrainingPackage trainingPackage = TrainingPackage.DAO.forTrainingPackage(conn, Integer.parseInt(textIdPacchettoString)).get();
                return trainingPackage.getTipo();
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        return "";
    }

    private boolean idUtenteValido(String idUtenteString) {
        if (idUtenteString == null || idUtenteString.isBlank()) {
            JOptionPane.showMessageDialog(dialog, "Non lasciare vuoto l'id cliente", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!idUtenteString.matches("\\d+")) {
            JOptionPane.showMessageDialog(dialog, idUtenteString + " non è valido, l'id cliente deve essere un numero intero positivo", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_VISUALIZZA_TUTTI_I_CLIENTI_LIBERI)) {
            var rs = stmt.executeQuery();
            int idUtente = Integer.parseInt(idUtenteString);
            while (rs.next()) {
                User user = User.DAO.forUser(conn, rs.getString("e_mail")).get();
                if (user.getUtenteID() == idUtente) {
                    return true;
                }
            }
            JOptionPane.showMessageDialog(dialog, "L'id utente " + idUtenteString + " non esiste oppure non corrisponde ad un cliente libero", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }
}
