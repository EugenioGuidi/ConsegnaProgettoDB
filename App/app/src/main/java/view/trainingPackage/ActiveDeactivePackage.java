package view.trainingPackage;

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

import data.DAOUtils;
import queries.training_package.TrainingPackageQueries;

public class ActiveDeactivePackage {

    private JDialog dialog;

    public ActiveDeactivePackage(final Connection conn, final JDialog parent) {
        dialog = new JDialog(parent, "Attiva o disattiva un pacchetto", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField idPacchetto = new JTextField();
        panel.add(new JLabel("id pacchetto:"));
        panel.add(idPacchetto);

        String[] scelta = { "attiva", "disattiva" };
        @SuppressWarnings("rawtypes")
        JComboBox comboPacchetto = new JComboBox<>(scelta);
        panel.add(new JLabel("attiva o disattiva:"));
        panel.add(comboPacchetto);

        JButton aggiorna = new JButton("aggiorna");
        panel.add(aggiorna);

        idPacchetto.setAlignmentX(JButton.CENTER_ALIGNMENT);
        comboPacchetto.setAlignmentX(JButton.CENTER_ALIGNMENT);
        aggiorna.setAlignmentX(JButton.CENTER_ALIGNMENT);

        aggiorna.addActionListener(e -> {
            String idPacchettoString = idPacchetto.getText();

            try (var stmt1 = DAOUtils.prepare(conn, TrainingPackageQueries.SQL_SELEZIONA_PACCHETTO_VIA_ID, idPacchettoString);) {
                var rs1 = stmt1.executeQuery();
                if (rs1.next()) {
                    boolean stato;
                    if (comboPacchetto.getSelectedItem().equals("attiva")) {
                        stato = true;
                    } else {
                        stato = false;
                    }
                    try (var stmt2 = DAOUtils.prepare(conn, TrainingPackageQueries.SQL_AGGIORNA_STATO_PACCHETTO, stato, idPacchettoString);) {
                        int rs2 = stmt2.executeUpdate();
                        if (rs2 == 1) {
                            JOptionPane.showMessageDialog(dialog, "Pacchetto modificato correttamente", "Informazione", JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (SQLException exx) {
                        exx.printStackTrace();
                    }
                } else {
                    JOptionPane.showMessageDialog(dialog, "l'id inserito non esiste", "Errore", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            } 
        });

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 150);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

}
