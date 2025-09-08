package view.holder;

import java.sql.Connection;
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
import queries.client.ClientQueries;

public class ListOfTrainingForClientsForHolder {

    private JDialog dialog;

    public ListOfTrainingForClientsForHolder (final Connection conn, JDialog parent, String idCliente) {
        dialog = new JDialog(parent, "Lista allenamenti di un cliente", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_VISUALIZZA_TUTTI_ALLENAMENTI_DI_CLIENTE, idCliente)) {
            var rs = stmt.executeQuery();
            boolean flag = true;
            List<Object[]> datiList = new ArrayList<>();

            while (rs.next()) {
                flag = false;
                Object[] row = new Object[7];
                row[0] = rs.getInt("gruppoID");
                row[1] = rs.getInt("allenamentoID");
                row[2] = rs.getDate("dataAllenamento");
                row[3] = rs.getInt("oraInizio");
                row[4] = rs.getInt("numeroStanza");
                row[5] = rs.getString("nomeIstruttore");
                row[6] = rs.getString("cognomeIstruttore");
                datiList.add(row);
            }
            if (flag) {
                JOptionPane.showMessageDialog(dialog, "Il cliente non ha nessun allenamento associato ancora", "Errore", JOptionPane.ERROR_MESSAGE);
            }

            String[] colonne = {"id gruppo", "id allenamento", "data all.", "ora inizio", "stanza", "nome istr.", "cognome istr."};
            Object[][] dati = new Object[datiList.size()][colonne.length];

            for (int i = 0; i < datiList.size(); i++) {
                dati[i] = datiList.get(i);
            }

            JTable table = new JTable(dati, colonne);
            JScrollPane scrollPane = new JScrollPane(table);

            panel.add(scrollPane);
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        dialog.add(panel);
                
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(500, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
