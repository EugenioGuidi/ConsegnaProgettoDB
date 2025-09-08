package view.instructor;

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
import data.Group;
import queries.group.GroupQueries;

public class ListOfGroupForInstructorGUI {

    private JDialog dialog;
    private Connection conn;

    public ListOfGroupForInstructorGUI(final Connection conn, final JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista di gruppi che devono ancora fissare tutti gli allenamenti", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        List<Group> gruppi = null;

        try (var stmt = DAOUtils.prepare(conn, GroupQueries.SQL_SELEZIONA_GRUPPI_CHE_DEVONO_ANCORA_FISSARE_ALLENAMENTI);) {
            var rs = stmt.executeQuery();
            gruppi = createListOfGroup(rs);
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        String[] colonne = {"id gruppo", "data creazione", "allenamenti da fissare", "importo aspettato", "importo pagato", "id pacchetto"};
        Object[][] dati = new Object[gruppi.size()][colonne.length];

        for (int i = 0; i < gruppi.size(); i++) {
            Group g = gruppi.get(i);
            dati[i][0] = g.getGruppoID();
            dati[i][1] = g.getDataCreazioneGruppo();
            dati[i][2] = g.getAllenamentiDaFissare();
            dati[i][3] = g.getImportoTotaleAspettato();
            dati[i][4] = g.getImportoPagatoTotale();
            dati[i][5] = g.getPacchettoID();
        }

        JTable table = new JTable(dati, colonne);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(scrollPane);
        dialog.add(panel);
    }

    private List<Group> createListOfGroup(ResultSet rs) {
        List<Group> gruppi = new ArrayList<>();
        try {
            while (rs.next()) {
                Group g = Group.DAO.forGroup(conn, rs.getInt("gruppoID")).get();
                gruppi.add(g);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return gruppi;
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(750, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
