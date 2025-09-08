package view.instructor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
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
import queries.group.GroupQueries;
import queries.instructor.InstructorQueries;
import queries.training.TrainingQueries;
import queries.training_room.TrainingRoomQueries;
import queries.working_hours.WorkingHoursQueries;
import view.training_room.TrainingRoomGUI;

public class AddTrainingGUI {

    private JDialog dialog;
    private Connection conn;

    public AddTrainingGUI (final Connection conn, JDialog parent, User user) {
        this.conn = conn;
        dialog = new JDialog(parent, "Aggiungi allenamenti", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton visualizzaStanze = new JButton("Visualizza stanze attive");
        panel.add(visualizzaStanze);

        JButton visualizzaGruppiDaAllenare = new JButton("Visualizza gruppi da allenare");
        panel.add(visualizzaGruppiDaAllenare);

        JTextField idStanza = new JTextField();
        panel.add(new JLabel("id stanza:"));
        panel.add(idStanza);

        JTextField dataAllenamento = new JTextField();
        panel.add(new JLabel("data allenamento:"));
        panel.add(dataAllenamento);

        JTextField oraInizioAllenamento = new JTextField();
        panel.add(new JLabel("ora inizio allenamento:"));
        panel.add(oraInizioAllenamento);

        JTextField idGruppoAllenamento = new JTextField();
        panel.add(new JLabel("id gruppo:"));
        panel.add(idGruppoAllenamento);

        JTextField noteAllenamento = new JTextField();
        panel.add(new JLabel("note allenamento < 1000 caratteri:"));
        panel.add(noteAllenamento);

        JButton aggiungiAllenamento = new JButton("Aggiungi allenamento");
        panel.add(aggiungiAllenamento);

        visualizzaStanze.addActionListener(e -> {
            TrainingRoomGUI trainingRoomGUI = new TrainingRoomGUI(conn, dialog);
            trainingRoomGUI.show(dialog);
            dialog.setVisible(true);
        });

        visualizzaGruppiDaAllenare.addActionListener(e -> {
            ListOfGroupForInstructorGUI listOfGroupForInstructorGUI = new ListOfGroupForInstructorGUI(conn, dialog);
            listOfGroupForInstructorGUI.show(dialog);
            dialog.setVisible(true);
        });

        aggiungiAllenamento.addActionListener(e -> {
            String idStanzaString = idStanza.getText();
            String dataAllenamentoString = dataAllenamento.getText();
            String oraInizioAllenamentoString = oraInizioAllenamento.getText();
            String idGruppoAllenamentoString = idGruppoAllenamento.getText();
            String noteAllenamentoString = noteAllenamento.getText();
            int idIstruttore = user.getUtenteID();

            if(idStanzaIsValid(idStanzaString)
                    && idGruppoIsValid(idGruppoAllenamentoString)
                    && dataAllenamentoIsValid(dataAllenamentoString, idGruppoAllenamentoString)
                    && oraInizioIsValid(oraInizioAllenamentoString)
                    && noteAllenamentoIsValid(noteAllenamentoString)
                    && stanzaLiberaInQuellaOraEData(idStanzaString, dataAllenamentoString, oraInizioAllenamentoString)
                    && istruttoreLiberoInQuellaOraEData(idIstruttore, dataAllenamentoString, oraInizioAllenamentoString)) {
                int idDisponibilitaOraria = getIdDisponibilitaOraria(idIstruttore, dataAllenamentoString, oraInizioAllenamentoString);
                int idGruppo = Integer.parseInt(idGruppoAllenamentoString);
                int idNumeroStanza = Integer.parseInt(idStanzaString);
                int numeroProgressivoNuovo = getNumeroProgressivoNuovo(idGruppo);
                Date data = getDate(dataAllenamentoString);
                String note = getNoteAllenamento(noteAllenamentoString);
                try (var stmt = DAOUtils.prepare(conn, TrainingQueries.SQL_INSERISCI_ALLENAMENTO, 
                                            numeroProgressivoNuovo,
                                            note,
                                            data,
                                            idDisponibilitaOraria,
                                            idGruppo,
                                            idNumeroStanza)) {
                    var rs = stmt.executeUpdate();
                    if(rs != 1) {
                        JOptionPane.showMessageDialog(dialog, "Errore nel codice per aggiungere allenamento", "Errore", JOptionPane.ERROR_MESSAGE);
                    } else {
                        updateAllenamentiDaFissareGruppo(idGruppo);
                    }

                }catch (SQLException ex) {
                    throw new DAOException(ex);
                }
            }
        });

        dialog.add(panel);
    }

    private void updateAllenamentiDaFissareGruppo(int idGruppo) {
        try (var stmt = DAOUtils.prepare(conn, GroupQueries.SQL_AGGIORNA_ALLENAMENTI_DA_FISSARE, idGruppo)) {
            var rs = stmt.executeUpdate();
            if (rs != 1) {
                JOptionPane.showMessageDialog(dialog, "ATTENZIONE PRIMA DI CONTINUARE CON ALTRE OPERAZIONI, errore nell'aggiornare allenamenti da fissare", "Errore", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dialog, "Allenamento aggiunto con successo e gruppo aggiornato con successo", null, rs);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }

    private Date getDate(String dataAllenamentoString) {
        return java.sql.Date.valueOf(dataAllenamentoString);
    }

    private String getNoteAllenamento(String noteAllenamentoString) {
        if (noteAllenamentoString == null || noteAllenamentoString.isBlank()) {
            return "Nessuna nota";
        }
        return noteAllenamentoString;
    }

    private int getNumeroProgressivoNuovo(int idGruppo) {
        int numeroProgressivo = 1;
        try (var stmt = DAOUtils.prepare(conn, GroupQueries.SQL_CALCOLA_NUMERO_PROGRESSIVO_PROSSIMO_ALLENAMENTO, idGruppo)) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                numeroProgressivo = rs.getInt(1) + 1;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return numeroProgressivo;
    }

    private int getIdDisponibilitaOraria(int idIstruttore, String dataAllenamentoString, String oraInizioAllenamentoString) {
        int oraInizio = Integer.parseInt(oraInizioAllenamentoString);
        java.sql.Date dataAllenamento = java.sql.Date.valueOf(dataAllenamentoString);
        try (var stmt = DAOUtils.prepare(conn, WorkingHoursQueries.SQL_VERIFICA_ESISTENZA_DISPONIBILITA_ORARIA, idIstruttore, dataAllenamento, oraInizio)) {
            var rs = stmt.executeQuery();
            if(rs.next()) {
                return rs.getInt("disponibilitaOrariaID");
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        JOptionPane.showMessageDialog(dialog, "Qualche errore nel codice nel metodo getIdDisponibilitaOraria", "Errore", JOptionPane.ERROR_MESSAGE);
        return -1;
    }

    private boolean istruttoreLiberoInQuellaOraEData(int idIstruttore, String dataAllenamentoString, String oraInizioAllenamentoString) {
        java.sql.Date dataAllenamento = java.sql.Date.valueOf(dataAllenamentoString);
        int oraInizio = Integer.parseInt(oraInizioAllenamentoString);
        try (var stmt = DAOUtils.prepare(conn, WorkingHoursQueries.SQL_VERIFICA_ESISTENZA_DISPONIBILITA_ORARIA, idIstruttore, dataAllenamento, oraInizio)) {
            var rs = stmt.executeQuery();
            if (!rs.next()) {
                JOptionPane.showMessageDialog(dialog, "Risulta che in quella ora e data non hai disponibilità orarie", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        try (var stmt = DAOUtils.prepare(conn, InstructorQueries.SQL_VERIFICA_ISTRUTTORE_LIBERO_IN_QUELLA_ORA_E_DATA, idIstruttore, dataAllenamento, oraInizio)) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(dialog, "Risulta che in quella ora e data per quell'istruttore è gia presente un allenamento", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return true;
    }

    private boolean stanzaLiberaInQuellaOraEData(String idStanzaString, String dataAllenamentoString, String oraInizioAllenamentoString) {
        int idStanza = Integer.parseInt(idStanzaString);
        int oraInizio = Integer.parseInt(oraInizioAllenamentoString);
        java.sql.Date dataAllenamento = java.sql.Date.valueOf(dataAllenamentoString);
        try (var stmt = DAOUtils.prepare(conn, InstructorQueries.SQL_VERIFICA_STANZA_LIBERA_IN_QUELLA_ORA_E_DATA, idStanza, dataAllenamento, oraInizio)) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(dialog, "Risulta che in quella stanza a quell'ora e data è gia presente un altro allenamento", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return true;
    }

    private boolean noteAllenamentoIsValid(String noteAllenamentoString) {
        if (noteAllenamentoString.length() > 1000) {
            JOptionPane.showMessageDialog(dialog, "Le note non possono superare i 1000 caratteri", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean idGruppoIsValid(String idGruppoAllenamentoString) {
        if (idGruppoAllenamentoString == null || idGruppoAllenamentoString.isBlank()) {
            JOptionPane.showMessageDialog(dialog, "Non lasciare vuoto il campo id grupppo", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        int idGruppo;
        try {
            idGruppo = Integer.parseInt(idGruppoAllenamentoString);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialog, "L'id gruppo deve essere un numero intero", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try (var stmt = DAOUtils.prepare(conn, GroupQueries.SQL_VERIFICA_GRUPPO_ALLENAMENTI_DA_FISSARE_VIA_GRUPPO_ID, idGruppo)) {
            var rs = stmt.executeQuery();
            if (!rs.next()) {
                JOptionPane.showMessageDialog(dialog, "L'id corrisponde ad un gruppo che ha gia fissato tutti gli allenamenti oppure non ha ancora saldato l'importo", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return true;
    }

    private boolean oraInizioIsValid(String oraInizioAllenamentoString) {
        if (oraInizioAllenamentoString == null || oraInizioAllenamentoString.isBlank()) {
            JOptionPane.showMessageDialog(dialog, "Non lasciare vuoto il campo ora", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        int ora;
        try {
            ora = Integer.parseInt(oraInizioAllenamentoString);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialog, "L'ora deve essere un numero intero", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (ora < 8 || ora > 17) {
            JOptionPane.showMessageDialog(dialog, "L'ora deve essere compresa tra 8 e 17 inclusi", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private boolean dataAllenamentoIsValid(String dataAllenamentoString, String idGruppo) {
        if (dataAllenamentoString == null || dataAllenamentoString.isBlank()) {
            JOptionPane.showMessageDialog(dialog, "Non lasciare vuoto il campo data", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        LocalDate dataAllenamento;
        try {
            dataAllenamento = LocalDate.parse(dataAllenamentoString, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(dialog, "Formato data non valido. Usa yyyy-MM-dd", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!dataAllenamento.isAfter(LocalDate.now())) {
            JOptionPane.showMessageDialog(dialog, "La data deve essere futura rispetto ad oggi", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }


        int idGruppoAllenamento = Integer.parseInt(idGruppo);
        Date dataAllenamentoGiusta = Date.valueOf(dataAllenamentoString);
        try (var stmt = DAOUtils.prepare(conn, GroupQueries.SQL_VERIFICA_ALLENAMENTI_DI_GRUPPO_PRESENTI_PRECENDENTI_A_DATA_SCELTA, idGruppoAllenamento, dataAllenamentoGiusta)) {
            var rs = stmt.executeQuery();
            if(rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(dialog, "Inserire una data futura a tutti gli allenamenti del gruppo presenti", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        return true;
    }

    private boolean idStanzaIsValid(String idStanzaString) {
        if (idStanzaString == null || idStanzaString.isBlank()) {
            JOptionPane.showMessageDialog(dialog, "Non lasciare vuoto l'id stanza", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!idStanzaString.matches("\\d+")) {
            JOptionPane.showMessageDialog(dialog, "L'id stanza deve essere un numero intero positivo", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try (var stmt = DAOUtils.prepare(conn, TrainingRoomQueries.SQL_SELEZIONA_STANZA_VIA_NUMERO, idStanzaString)) {
            var rs = stmt.executeQuery();
            if (!rs.next()) {
                JOptionPane.showMessageDialog(dialog, "L'id stanza non corrisponde ad una stanza esistente", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            } else {
                try (var stmt1 = DAOUtils.prepare(conn, TrainingRoomQueries.SQL_VERIFICA_STANZA_ATTIVA_VIA_NUMERO, idStanzaString)) {
                    var rs1 = stmt1.executeQuery();
                    if (!rs1.next()) {
                        JOptionPane.showMessageDialog(dialog, "L'id stanza non è attiva", "Errore", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                } catch (SQLException ex) {
                    throw new DAOException(ex);
                }
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        
        return true;
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
