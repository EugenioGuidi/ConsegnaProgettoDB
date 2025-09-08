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
import data.User;
import queries.client.ClientQueries;

public class ListOfFreeClients {

    private JDialog dialog;
    private Connection conn;

    public ListOfFreeClients (final Connection conn, JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista di clienti liberi", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        List<User> clientiLiberi = null;
        try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_VISUALIZZA_TUTTI_I_CLIENTI_LIBERI);) {
            var rs = stmt.executeQuery();
            clientiLiberi = createListOfFreeClients(rs);
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        String[] colonne = {"id cliente", "telefono", "nome", "cognome", "e-mail"};
        Object[][] dati = new Object[clientiLiberi.size()][colonne.length];

        for (int i = 0; i < clientiLiberi.size(); i++) {
            User u = clientiLiberi.get(i);
            dati[i][0] = u.getUtenteID();
            dati[i][1] = u.getTelefono();
            dati[i][2] = u.getNome();
            dati[i][3] = u.getCognome();
            dati[i][4] = u.getE_mail();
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

    private List<User> createListOfFreeClients(ResultSet rs) {
        List<User> clientiLiberi = new ArrayList<>();

        try {
            while (rs.next()) {
                User u = User.DAO.forUser(conn, rs.getString("e_mail")).get();
                clientiLiberi.add(u);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        return clientiLiberi;
    }
}
