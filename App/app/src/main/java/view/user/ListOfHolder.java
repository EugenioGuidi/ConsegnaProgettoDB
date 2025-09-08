package view.user;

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
import queries.holder.HolderQueries;

public class ListOfHolder {

    private JDialog dialog;
    private Connection conn;

    public ListOfHolder (final Connection conn, JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista di titolari", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        List<User> titolari = null;
        try (var stmt = DAOUtils.prepare(conn, HolderQueries.SQL_VISUALIZZA_TITOLARI);) {
            var rs = stmt.executeQuery();
            titolari = createListOfHolder(rs);
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        String[] colonne = {"id titolare", "nome", "cognome", "e-mail"};
        Object[][] dati = new Object[titolari.size()][colonne.length];

        for (int i = 0; i < titolari.size(); i++) {
            User u = titolari.get(i);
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

    private List<User> createListOfHolder(ResultSet rs) {
        List<User> titolari = new ArrayList<>();

        try {
            while (rs.next()) {
                User u = User.DAO.forUser(conn, rs.getString("e_mail")).get();
                titolari.add(u);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        return titolari;
    }
}
