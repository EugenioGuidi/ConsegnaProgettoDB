package view.training;

import java.sql.Connection;
import java.sql.SQLException;

import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

import data.DAOException;
import data.DAOUtils;
import queries.training.TrainingQueries;

public class MonthlyTrainingFrequency {

    private JDialog dialog;

    public MonthlyTrainingFrequency (final Connection conn, JDialog parent) {
        dialog = new JDialog(parent, "Frequenza mensile degli allenamenti", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel labelFrequenza = null;

        try (var stmt = DAOUtils.prepare(conn, TrainingQueries.SQL_VISUALIZZA_NUMERO_MESI_DIVERSI_DI_ALLENAMENTI_E_NUMERO_ALLENAMENTI)) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                int totaleAllenamenti = Integer.parseInt(rs.getString("totaleAllenamenti"));
                int mesiDifferenti = Integer.parseInt(rs.getString("mesiDifferenti"));
                double frequenzaMedia = 0;
                if (mesiDifferenti > 0) {
                    frequenzaMedia = (double) totaleAllenamenti / mesiDifferenti;
                }
                labelFrequenza = new JLabel("In media per mese sono presenti: " + String.format("%.2f", frequenzaMedia) + " allenamenti");
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        Font font = new Font("Arial", Font.BOLD, 18);
        if (labelFrequenza != null) {
            labelFrequenza.setFont(font);
            panel.add(labelFrequenza);
        }

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.pack();
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
