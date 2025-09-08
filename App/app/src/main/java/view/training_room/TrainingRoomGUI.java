package view.training_room;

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
import data.TrainingRoom;
import queries.training_room.TrainingRoomQueries;

public class TrainingRoomGUI {

    private JDialog dialog;
    private Connection conn;

    public  TrainingRoomGUI(final Connection conn, JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista stanze attive", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        try (var stmt = DAOUtils.prepare(conn, TrainingRoomQueries.SQL_VISUALIZZA_STANZE_ATTIVE)) {
            var rs = stmt.executeQuery();
            List<TrainingRoom> stanze = new ArrayList<>();

            stanze = createListOfTrainingRoom(rs);

            String[] colonne = {"numero stanza", "stato"};
            Object[][] dati = new Object[stanze.size()][colonne.length];


            for (int i = 0; i < stanze.size(); i++) {
                TrainingRoom s = stanze.get(i);
                dati[i][0] = s.getNumero();
                dati[i][1] = "attiva";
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
        this.dialog.setSize(500, 160);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

    private List<TrainingRoom> createListOfTrainingRoom(ResultSet rs) {
        List<TrainingRoom> listOfTrainingRoom = new ArrayList<>();

        try {
            while (rs.next()) {
                TrainingRoom t = TrainingRoom.DAO.forTrainingRoom(conn, rs.getInt("numero")).get();
                listOfTrainingRoom.add(t);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return listOfTrainingRoom;
    }
}
