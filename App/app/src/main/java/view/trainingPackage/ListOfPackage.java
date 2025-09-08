package view.trainingPackage;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import data.DAOException;
import data.DAOUtils;
import data.TrainingPackage;
import queries.training_package.TrainingPackageQueries;

public class ListOfPackage {

    private JDialog dialog;

    public ListOfPackage(final Connection conn, final JDialog parent, final int type) {
        String dialogName = "";
        if (type == 0) {
            dialogName = "Lista dei pacchetti";
        } else if (type == 1) {
            dialogName = "Lista dei pacchetti attivi";
        } else {
            JOptionPane.showMessageDialog(dialog, "Attenzione l'intero inserito non è corretto", "Errore", JOptionPane.ERROR_MESSAGE);
        }

        dialog = new JDialog(parent, dialogName, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        List<TrainingPackage> pacchetti = null;
        if (type == 0) {
            try (var stmt = DAOUtils.prepare(conn, TrainingPackageQueries.SQL_SELEZIONARE_TUTTI_I_PACCHETTI);) {
                var rs = stmt.executeQuery();
                pacchetti = createListOfTrainingPackage(rs);
            } catch (SQLException ex) {
                throw new DAOException(ex);
            }
        } else if (type == 1) {
            try (var stmt = DAOUtils.prepare(conn, TrainingPackageQueries.SQL_SELEZIONARE_PACCHETTI_ATTIVI);) {
                var rs = stmt.executeQuery();
                pacchetti = createListOfTrainingPackage(rs);
            } catch (SQLException ex) {
                throw new DAOException(ex);
            }
        }

        String[] colonne = {"pacchettoID", "tipo", "attivo", "numero lezioni", "costo singola lezione"};
        @SuppressWarnings("null")
        Object[][] dati = new Object[pacchetti.size()][colonne.length];

        for (int i = 0; i < pacchetti.size(); i++) {
            TrainingPackage p = pacchetti.get(i);
            dati[i][0] = p.getPacchettoID();
            dati[i][1] = p.getTipo();
            dati[i][2] = p.isAttivo();
            dati[i][3] = p.getNumeroLezioni();
            dati[i][4] = p.getCostoSingolaLezione();
        }

        JTable table = new JTable(dati, colonne);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(scrollPane);
        dialog.add(panel);
    }

    private List<TrainingPackage> createListOfTrainingPackage(ResultSet rs) {
        List<TrainingPackage> pacchetti = new ArrayList<>();
        try {
            while (rs.next()) {
                TrainingPackage p = new TrainingPackage(
                                        rs.getString("pacchettoID"),
                                        rs.getBoolean("singolo"),
                                        rs.getBoolean("coppia"),
                                        rs.getBoolean("terzetto"),
                                        rs.getBoolean("attivo"),
                                        Double.parseDouble(rs.getString("numeroLezioni")),
                                        Double.parseDouble(rs.getString("costoSingolaLezione"))
                );
                pacchetti.add(p);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return pacchetti;
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(900, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

}
