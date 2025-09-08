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
import data.Group;
import queries.client.ClientQueries;

public class ListOfGroupForClientsForHolder {

    private JDialog dialog;
    private Connection conn;

    public  ListOfGroupForClientsForHolder(final Connection conn, JDialog parent, String idCliente) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista gruppi di un cliente", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_VISUALIZZA_TUTTI_GRUPPI_DI_CLIENTE, idCliente)) {
            var rs = stmt.executeQuery();
            List<Group> gruppi = new ArrayList<>();

            gruppi = createListOfGroup(rs);

            String[] colonne = {"id gruppo", "data creazione", "importo aspettato", "importo pagato", "allenamenti da fissare", "id pacchetto"};
            Object[][] dati = new Object[gruppi.size()][colonne.length];


            for (int i = 0; i < gruppi.size(); i++) {
                Group g = gruppi.get(i);
                dati[i][0] = g.getGruppoID();
                dati[i][1] = g.getDataCreazioneGruppo();
                dati[i][2] = g.getImportoTotaleAspettato();
                dati[i][3] = g.getImportoPagatoTotale();
                dati[i][4] = g.getAllenamentiDaFissare();
                dati[i][5] = g.getPacchettoID();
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

    private List<Group> createListOfGroup(ResultSet rs) {
        List<Group> listOfGroup = new ArrayList<>();

        try {
            while (rs.next()) {
                Group g = Group.DAO.forGroup(conn, rs.getInt("gruppoID")).get();
                listOfGroup.add(g);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return listOfGroup;
    }
}
