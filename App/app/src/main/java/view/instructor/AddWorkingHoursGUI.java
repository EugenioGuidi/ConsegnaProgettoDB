package view.instructor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import data.DAOException;
import data.DAOUtils;
import data.User;
import queries.time_slot.TimeSlot;
import queries.working_hours.WorkingHoursQueries;

public class AddWorkingHoursGUI {

    private JDialog dialog;
    private Connection conn;

    public AddWorkingHoursGUI (final Connection conn, JDialog parent, User user) {
        this.conn = conn;
        dialog = new JDialog(parent, "Aggiungere disponibilità orarie", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField textDataDisponibilita = new JTextField();
        panel.add(new JLabel("data:"));
        panel.add(textDataDisponibilita);

        JTextField textOraInizio = new JTextField();
        panel.add(new JLabel("ora inizio:"));
        panel.add(textOraInizio);

        JTextField textOraFine = new JTextField();
        panel.add(new JLabel("ora fine:"));
        panel.add(textOraFine);

        JButton buttonAggiungiDisponibilita = new JButton("Aggiungi");
        panel.add(buttonAggiungiDisponibilita);

        buttonAggiungiDisponibilita.addActionListener(e -> {
            String textDataDisponibilitaString = textDataDisponibilita.getText();
            String textOraInizioString = textOraInizio.getText();
            String textOraFineString = textOraFine.getText();

            if (dateIsValid(textDataDisponibilitaString) && oraInizioAndFineIsValid(textOraInizioString, textOraFineString)) {
                int oraInizio = Integer.parseInt(textOraInizioString);
                int oraFine = Integer.parseInt(textOraFineString);
                Date date = Date.valueOf(textDataDisponibilitaString);

                boolean flag1 = false;

                for (int i = oraInizio; i < oraFine; i++) {
                    if (!fasciaIsPresent(i, date)) {
                        addFascia(i, date);
                        if (!disponibilitaIsPresent(i, date, user)) {
                            addDisponibilitaOraria(i, date, user);
                            flag1 = true;
                        }
                    } else {
                        if (!disponibilitaIsPresent(i, date, user)) {
                            addDisponibilitaOraria(i, date, user);
                            flag1 = true;
                        }
                    }
                }

                if (flag1) {
                    JOptionPane.showMessageDialog(dialog, "Alcune disponibilità aggiunte", "Informazione", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog, "Le disponibilità erano già tutte presenti", "Informazione", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 200);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

    private boolean fasciaIsPresent(int oraInizio, Date data) {
        try (var stmt = DAOUtils.prepare(conn, TimeSlot.SQL_VERIFICA_ESISTENZA_FASCIA_ORARIA, data, oraInizio)) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return true;
            } else {
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }

    private void addFascia(int oraInizio, Date date) {
        try (var stmt = DAOUtils.prepare(conn, TimeSlot.SQL_INSERISCI_FASCIA_ORARIA, date, oraInizio)) {
            var rs = stmt.executeUpdate();
            if (rs != 1) {
                JOptionPane.showMessageDialog(dialog, "Errore nel codice per inserire la fascia oraria", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }

    private boolean disponibilitaIsPresent(int oraInizio, Date date, User istruttore) {
        try (var stmt = DAOUtils.prepare(conn, WorkingHoursQueries.SQL_VERIFICA_ESISTENZA_DISPONIBILITA_ORARIA, istruttore.getUtenteID(), date, oraInizio)) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return true;
            } else {
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }

    private void addDisponibilitaOraria(int oraInizio, Date date, User istruttore) {
        try (var stmt = DAOUtils.prepare(conn, WorkingHoursQueries.SQL_INSERISCI_DISPONIBILITA_ORARIA, date, oraInizio, istruttore.getUtenteID())) {
            var rs = stmt.executeUpdate();
            if(rs != 1) {
                JOptionPane.showMessageDialog(dialog, "Errore nell'inserimento di disponibilità oraria", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }

    private boolean dateIsValid(String date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try {
            LocalDate parsedDate = LocalDate.parse(date, formatter);

            if (!parsedDate.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(dialog, "La data deve essere nel futuro", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            if (parsedDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
                JOptionPane.showMessageDialog(dialog, "Non puoi inserire una data che cade di domenica", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            return true;
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(dialog, "Inserire una data valida in formato yyyy-MM-dd", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean oraInizioAndFineIsValid(String oraInizio, String oraFine) {
        try {
            int inizio = Integer.parseInt(oraInizio);
            int fine = Integer.parseInt(oraFine);

            if (inizio < 8 || inizio > 17) {
                JOptionPane.showMessageDialog(dialog, "L'ora di inizio deve essere compresa tra 8 e 17.", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            } else {
                if (fine < 9 || fine > 18) {
                    JOptionPane.showMessageDialog(dialog, "L'ora di fine deve essere compresa tra 9 e 18.", "Errore", JOptionPane.ERROR_MESSAGE);
                    return false;
                } else {
                    if (inizio >= fine) {
                        JOptionPane.showMessageDialog(dialog, "L'ora di inizio deve essere minore dell'ora di fine.", "Errore", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                }
            }
            return true;

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialog, "Inserire ore valide come numeri interi.", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
