package view.holder;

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
import queries.group.GroupQueries;

public class ListOfTrainingForGroupsForHolder {

    private JDialog dialog;
    private Connection conn;

    public  ListOfTrainingForGroupsForHolder(final Connection conn, JDialog parent, String idGruppo) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista allenamenti da fare di un gruppo", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        try (var stmt = DAOUtils.prepare(conn, GroupQueries.SQL_VISUALIZZA_LISTA_ALLENAMENTI_DA_FARE_DEL_GRUPPO, idGruppo)) {
            var rs = stmt.executeQuery();
            List<Training> allenamenti = new ArrayList<>();

            allenamenti = createListOfTraining(rs);

            String[] colonne = {"numero progressivo", "data", "disponibilita oraria id", "numero stanza"};
            Object[][] dati = new Object[allenamenti.size()][colonne.length];


            for (int i = 0; i < allenamenti.size(); i++) {
                Training t = allenamenti.get(i);
                dati[i][0] = t.getNumeroProgressivo();
                dati[i][1] = t.getDataAllenamento();
                dati[i][2] = t.getDisponibilitaOrariaID();
                dati[i][3] = t.getStanzaID();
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

    private List<Training> createListOfTraining(ResultSet rs) {
        List<Training> listOfTraining = new ArrayList<>();

        try {
            while (rs.next()) {
                Training t = Training.DAO.forTraining(conn, rs.getInt("allenamentoID")).get();
                listOfTraining.add(t);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return listOfTraining;
    }
}
