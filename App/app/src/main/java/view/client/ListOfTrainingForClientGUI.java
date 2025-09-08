package view.client;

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
import data.User;
import queries.client.ClientQueries;

public class ListOfTrainingForClientGUI {

    private JDialog dialog;
    private Connection conn;

    public ListOfTrainingForClientGUI (final Connection conn, JDialog parent, User user, int tipo) {
        this.conn = conn;
        String nomeDialog;
        if (tipo == 0) {
            nomeDialog = "Lista allenamenti effettuati";
        } else {
            nomeDialog = "Lista allenamenti da effettuare";
        }
        dialog = new JDialog(parent, nomeDialog, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        List<Training> allenamenti = null;
        if (tipo == 0) {
            try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_VISUALIZZA_TUTTI_ALLENAMENTI_DI_CLIENTE_EFFETTUATI, user.getUtenteID());) {
                var rs = stmt.executeQuery();
                allenamenti = createListOfTraining(rs);
            } catch (SQLException ex) {
                throw new DAOException(ex);
            }
        } else {
            try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_VISUALIZZA_TUTTI_ALLENAMENTI_DI_CLIENTE_DA_EFFETTUARE, user.getUtenteID());) {
                var rs = stmt.executeQuery();
                allenamenti = createListOfTraining(rs);
            } catch (SQLException ex) {
                throw new DAOException(ex);
            }
        }

        String[] colonne = {"id allenamento", "numero progressivo", "data allenamento", "id gruppo"};
        Object[][] dati = new Object[allenamenti.size()][colonne.length];

        for (int i = 0; i < allenamenti.size(); i++) {
            Training t = allenamenti.get(i);
            dati[i][0] = t.getAllenamentoID();
            dati[i][1] = t.getNumeroProgressivo();
            dati[i][2] = t.getDataAllenamento();
            dati[i][3] = t.getGruppoID();
        }

        JTable table = new JTable(dati, colonne);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(scrollPane);
        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(700, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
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
}
