package view.user;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import data.DAOException;
import data.DAOUtils;
import data.User;
import queries.holder.HolderQueries;

public class VisualizeCurrentHolder {
    private JDialog dialog;

    @SuppressWarnings("null")
    public VisualizeCurrentHolder (final Connection conn, JDialog parent) {
        dialog = new JDialog(parent, "Visualizza titolare corrente", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        User titolare = null;
        LocalDate oggi = LocalDate.now();
        int anno = oggi.getYear();
        int mese = oggi.getMonthValue();
        try (var stmt = DAOUtils.prepare(conn, HolderQueries.SQL_VISUALIZZA_TITOLARE_IN_CARICA, anno, mese);) {
            var rs = stmt.executeQuery();
            if(rs.next()) {
                titolare = User.DAO.forUser(conn, rs.getString("e_mail")).get();
            } else {
                JOptionPane.showMessageDialog(dialog, "Errore nel codice per avere il titolare corrente", "Errore", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        String[] colonne = {"nome", "cognome", "e-mail", "numero di telefono"};
        Object[][] dati = new Object[1][colonne.length];

        dati[0][0] = titolare.getNome();
        dati[0][1] = titolare.getCognome();
        dati[0][2] = titolare.getE_mail();
        dati[0][3] = titolare.getTelefono();

        JTable table = new JTable(dati, colonne);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(scrollPane);
        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(650, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
