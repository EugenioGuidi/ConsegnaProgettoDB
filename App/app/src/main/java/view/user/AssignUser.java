package view.user;

import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import data.DAOException;
import data.DAOUtils;
import queries.client.ClientQueries;
import queries.common.CommonQueries;
import queries.holder.HolderQueries;
import queries.instructor.InstructorQueries;

public class AssignUser {

    private JDialog dialog;
    private final Connection conn;

    public AssignUser(final Connection conn, final JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Assegna utente", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton buttonListOfUnassignedUser = new JButton("Lista di utenti non assegnati");
        panel.add(buttonListOfUnassignedUser);

        JTextField textIdUser = new JTextField();
        panel.add(new JLabel("Id utente:"));
        panel.add(textIdUser);

        String[] usersTypes = { "Titolare", "Istruttore", "Cliente" };
        @SuppressWarnings("rawtypes")
        JComboBox comboSelectTypeOfUser = new JComboBox<>(usersTypes);
        panel.add(new JLabel("Tipo utente:"));
        panel.add(comboSelectTypeOfUser);

        JTextField textHourlyCompensation = new JTextField();
        panel.add(new JLabel("Compenso orario istruttore:"));
        panel.add(textHourlyCompensation);

        String[] instructorActive = { "Attivo", "Inattivo" };
        @SuppressWarnings("rawtypes")
        JComboBox comboSelectInstructorActive = new JComboBox<>(instructorActive);
        panel.add(new JLabel("Stato istruttore:"));
        panel.add(comboSelectInstructorActive);

        JButton buttonAssign = new JButton("Assegna");
        panel.add(buttonAssign);

        buttonAssign.addActionListener(e -> {
            String textIdUserString = textIdUser.getText();
            String comboSelectTypeOfUserString = comboSelectTypeOfUser.getSelectedItem().toString();
            String textHourlyCompensationString = textHourlyCompensation.getText();
            String comboSelectInstructorActiveString = comboSelectInstructorActive.getSelectedItem().toString();

            if (utenteIdValid(textIdUserString)) {
                if (comboSelectTypeOfUserString.equals("Titolare")) {
                    try (var stmt = DAOUtils.prepare(conn, HolderQueries.SQL_AGGIUNGI_TITOLARE_A_UTENTE, textIdUserString)) {
                        int rs = stmt.executeUpdate();
                        if (rs == 1) {
                            JOptionPane.showMessageDialog(dialog, "Titolare aggiunto con successo", "Informazione", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Errore nell'aggiunta del titolare", "Errore", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (SQLException ex) {
                        throw new DAOException(ex);
                    }
                } else if (comboSelectTypeOfUserString.equals("Istruttore")) {
                    if (compensationIsValid(textHourlyCompensationString)) {
                        boolean stato = false;
                        if (comboSelectInstructorActiveString.equals("Attivo")) {
                            stato = true;
                        } else if (comboSelectInstructorActiveString.equals("Inattivo")) {
                            stato = false;
                        } else {
                            return;
                        }
                        try (var stmt = DAOUtils.prepare(conn, InstructorQueries.SQL_AGGIUNGI_ISTRUTTORE_A_UTENTE, textIdUserString, textHourlyCompensationString, stato)) {
                            int rs = stmt.executeUpdate();
                            if (rs == 1) {
                                JOptionPane.showMessageDialog(dialog, "Istruttore aggiunto con successo", "Informazione", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(dialog, "Errore nell'aggiunta dell'istruttore", "Errore", JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (SQLException ex) {
                            throw new DAOException(ex);
                        }
                    }
                } else if (comboSelectTypeOfUserString.equals("Cliente")) {
                    try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_AGGIUNGI_CLIENTE_A_UTENTE, textIdUserString)) {
                        int rs = stmt.executeUpdate();
                        if (rs == 1) {
                            JOptionPane.showMessageDialog(dialog, "Cliente aggiunto con successo", "Informazione", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Errore nell'aggiunta del cliente", "Errore", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (SQLException ex) {
                        throw new DAOException(ex);
                    }
                }
            }
        });

        buttonListOfUnassignedUser.addActionListener(e -> {
            ListOfNotAssignedUser listOfNotAssignedUser = new ListOfNotAssignedUser(conn, dialog);
            listOfNotAssignedUser.show(dialog);
            dialog.setVisible(true);
        });

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 350);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

    private boolean utenteIdValid(String utenteID) {
        if(utenteID.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Non lasciare il campo Id utente vuoto", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        try (
            var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_TITOLARE_ID, utenteID);
            var stmtHolder = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_TITOLARE, utenteID);
            var stmtInstructor = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_ISTRUTTORE, utenteID);
            var stmtClient = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_CLIENTE, utenteID);) {
            
            var rs = stmt.executeQuery();
            var rsHolder = stmtHolder.executeQuery();
            var rsInstructor = stmtInstructor.executeQuery();
            var rsClient = stmtClient.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(dialog, "L'utente non è ancora registrato", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (rsHolder.next()) {
                JOptionPane.showMessageDialog(dialog, "L'utente è già un titolare", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            } else if (rsInstructor.next()) {
                JOptionPane.showMessageDialog(dialog, "L'utente è già un istruttore", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            } else if (rsClient.next()) {
                JOptionPane.showMessageDialog(dialog, "L'utente è già un cliente", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        return true;
    }

    private boolean compensationIsValid(String textHourlyCompensationString) {
        if (textHourlyCompensationString == null || 
            textHourlyCompensationString.isBlank() || 
            !textHourlyCompensationString.matches("^(?:\\d{1,2})(?:\\.\\d{1,2})?$")) {
            JOptionPane.showMessageDialog(dialog, "Inserire un compenso orario positivo non più grande di 100", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }
}
