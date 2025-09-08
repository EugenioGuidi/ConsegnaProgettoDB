package view.instructor;

import java.sql.Connection;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import data.DAOException;
import data.DAOUtils;
import data.User;
import queries.training.TrainingQueries;

public class ListOFTrainingForInstructor {
    private JDialog dialog;

    public  ListOFTrainingForInstructor(final Connection conn, JDialog parent, User user) {
        dialog = new JDialog(parent, "Lista allenamenti supervisionati personalmente", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        try (var stmt = DAOUtils.prepare(conn, TrainingQueries.SQL_LISTA_ALLENAMENTI_DI_ISTRUTTORE_VIA_ID_ISTRUTTORE, user.getUtenteID())) {
            var rs = stmt.executeQuery();

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
            String[] colonne = new String[columnCount];
            for (int i = 0; i < columnCount; i++) {
                colonne[i] = meta.getColumnLabel(i + 1);
            }

            List<Object[]> righe = new ArrayList<>();
            while (rs.next()) {
                Object[] riga = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    riga[i] = rs.getObject(i + 1);
                }
                righe.add(riga);
            }

            Object[][] dati = righe.toArray(new Object[0][]);

            JTable table = new JTable(dati, colonne);
            JScrollPane scrollPane = new JScrollPane(table);

            panel.add(scrollPane);
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        dialog.add(panel);
                
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(700, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
