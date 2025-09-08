package view.training;

import java.sql.Connection;
import java.sql.ResultSet;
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
import data.Training;
import queries.training.TrainingQueries;

public class ListOfTrainingPerDayGUI {

    private JDialog dialog;
    private final Connection conn;

    public ListOfTrainingPerDayGUI(final Connection conn, final JDialog parent, final String data) {

        this.conn = conn;
        dialog = new JDialog(parent, "Lista allenamenti in un giorno", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        List<Training> allenamenti = null;
        try (var stmt = DAOUtils.prepare(conn, TrainingQueries.SQL_VISUALIZZA_ALLENAMENTO_IN_UN_GIORNO, data);) {
            var rs = stmt.executeQuery();
            allenamenti = createListOfTraining(rs);
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        String[] colonne = {"allenamentoID", "numero progressivo", "data allenamento", "disponibilita oraria id", "gruppo id", "numero stanza"};
        Object[][] dati = new Object[allenamenti.size()][colonne.length];

        for (int i = 0; i < allenamenti.size(); i++) {
            Training t = allenamenti.get(i);
            dati[i][0] = t.getAllenamentoID();
            dati[i][1] = t.getNumeroProgressivo();
            dati[i][2] = t.getDataAllenamento();
            dati[i][3] = t.getDisponibilitaOrariaID();
            dati[i][4] = t.getGruppoID();
            dati[i][5] = t.getStanzaID();
        }

        JTable table = new JTable(dati, colonne);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(scrollPane);
        dialog.add(panel);
    }

    private List<Training> createListOfTraining(ResultSet rs) {
        List<Training> allenamenti = new ArrayList<>();
        try {
            while (rs.next()) {
                Training t = Training.DAO.forTraining(conn, rs.getInt("allenamentoID")).get();
                allenamenti.add(t);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return allenamenti;
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(900, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
