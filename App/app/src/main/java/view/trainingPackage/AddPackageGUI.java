package view.trainingPackage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import queries.training_package.TrainingPackageQueries;

public class AddPackageGUI {

    private JDialog dialog;
    private Connection conn;

    public AddPackageGUI(final Connection conn, final JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Aggiungi pacchetto", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        String[] pacchetti = { "Singolo", "Coppia", "Terzetto" };

        @SuppressWarnings("rawtypes")
        JComboBox comboPacchetto = new JComboBox<>(pacchetti);
        panel.add(new JLabel("Tipo pacchetto:"));
        panel.add(comboPacchetto);

        String[] stati = { "Attivo", "Non attivo" };
        @SuppressWarnings("rawtypes")
        JComboBox comboStato = new JComboBox<>(stati);
        panel.add(new JLabel("Stato pacchetto:"));
        panel.add(comboStato);

        JTextField numeroLezioni = new JTextField(2);
        panel.add(new JLabel("Numero lezioni:"));
        panel.add(numeroLezioni);

        JTextField costoSingolaLezione = new JTextField(5);
        panel.add(new JLabel("Costo singola lezione:"));
        panel.add(costoSingolaLezione);

        JButton button = new JButton("Inserisci");
        panel.add(button);

        button.addActionListener(e -> {
            String tipoPacchetto = (String) comboPacchetto.getSelectedItem();
            String statoPacchetto = (String) comboStato.getSelectedItem();
            String lezioni = numeroLezioni.getText();
            String costo = costoSingolaLezione.getText();

            if (isNumeric(costo) && isNumeric(lezioni)) {
                double l = Double.parseDouble(lezioni);
                double c = Double.parseDouble(costo);
                if (c > 0 && l > 0) {
                    if (l == (int) l) {
                        boolean singolo = false;
                        boolean coppia = false;
                        boolean terzetto = false;
                        boolean attivo = false;
                        boolean flag = false;
                        switch (tipoPacchetto) {
                            case "Singolo" -> {
                                singolo = true;
                            }
                            case "Coppia" -> {
                                coppia = true;
                            }
                            case "Terzetto" -> {
                                terzetto = true;
                            }
                        }

                        try (PreparedStatement ps = this.conn.prepareStatement(TrainingPackageQueries.SQL_VERIFICA_PACCHETTO_GIA_ESISTENTE)) {
                            ps.setBoolean(1, singolo);
                            ps.setBoolean(2, coppia);
                            ps.setBoolean(3, terzetto);
                            ps.setInt(4, (int) l);
                            ps.setDouble(5, c);

                            try (var rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    JOptionPane.showMessageDialog(dialog, "Il pacchetto che cerchi di inserire è gia presente", "Errore", JOptionPane.ERROR_MESSAGE);
                                } else {
                                    flag = true;
                                }
                            }

                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }

                        if (flag) {
                            switch (statoPacchetto) {
                                case "Attivo" -> attivo = true;
                                case "Non attivo" -> attivo = false;
                            }

                            try (PreparedStatement insertPS = conn.prepareStatement(TrainingPackageQueries.SQL_INSERIRE_PACCHETTO)) {
                                insertPS.setBoolean(1, singolo);
                                insertPS.setBoolean(2, coppia);
                                insertPS.setBoolean(3, terzetto);
                                insertPS.setBoolean(4, attivo);
                                insertPS.setInt(5, (int) l);
                                insertPS.setDouble(6, c);

                                int righeInserite = insertPS.executeUpdate();
                                if (righeInserite > 0) {
                                    JOptionPane.showMessageDialog(dialog, "Pacchetto inserito con successo!");
                                } else {
                                    JOptionPane.showMessageDialog(dialog, "Errore nell'inserimento del pacchetto.", "Errore", JOptionPane.ERROR_MESSAGE);
                                }
                            } catch (SQLException ex) {
                                ex.printStackTrace();
                                JOptionPane.showMessageDialog(dialog, "Errore SQL: " + ex.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
                            }
                        }
                        

                    } else {
                        JOptionPane.showMessageDialog(dialog, "Per favore per le lezioni inserisci un numero intero positivo", "Errore", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(dialog, "Per favore inserisci un numero positivo", "Errore", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Per favore inserisci un numero valido e non lettere!", "Errore", JOptionPane.ERROR_MESSAGE);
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

    private boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }


}
