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
import queries.common.CommonQueries;

public class ListOfNotAssignedUser {

    private JDialog dialog;
    private Connection conn;

    public ListOfNotAssignedUser (final Connection conn, JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista di utenti non assegnati", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        List<User> utenti = null;
        try (var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VISUALIZZA_UTENTI_NON_ASSEGNATI)) {
            var rs = stmt.executeQuery();
            utenti = createListOfUser(rs);
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        String[] colonne = {"id utente", "nome", "cognome", "e-mail"};
        Object[][] dati = new Object[utenti.size()][colonne.length];

        for (int i = 0; i < utenti.size(); i++) {
            User u = utenti.get(i);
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

    private List<User> createListOfUser(ResultSet rs) {
        List<User> utenti = new ArrayList<>();

        try {
            while (rs.next()) {
                User u = User.DAO.forUser(conn, rs.getString("e_mail")).get();
                utenti.add(u);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        return utenti;
    }

}
