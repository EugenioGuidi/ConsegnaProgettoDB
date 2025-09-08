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
import data.User;
import queries.client.ClientQueries;

public class ListOfClients {

    private JDialog dialog;
    private Connection conn;

    public ListOfClients (final Connection conn, JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista di clienti", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        List<User> clienti = null;
        try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_VISUALIZZA_LISTA_CLIENTI);) {
            var rs = stmt.executeQuery();
            clienti = createListOfClient(rs);
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        String[] colonne = {"id cliente", "nome", "cognome", "e-mail"};
        Object[][] dati = new Object[clienti.size()][colonne.length];

        for (int i = 0; i < clienti.size(); i++) {
            User u = clienti.get(i);
            dati[i][0] = u.getUtenteID();
            dati[i][1] = u.getNome();
            dati[i][2] = u.getCognome();
            dati[i][3] = u.getE_mail();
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

    private List<User> createListOfClient(ResultSet rs) {
        List<User> clienti = new ArrayList<>();

        try {
            while (rs.next()) {
                User u = User.DAO.forUser(conn, rs.getString("e_mail")).get();
                clienti.add(u);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        return clienti;
    }
}
