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
import data.TrainingPackagePayment;
import data.User;
import queries.training_package_payment.TrainingPackagePaymentQueries;

public class ListOfTrainingPackagePayment {

    private JDialog dialog;
    private Connection conn;

    public ListOfTrainingPackagePayment (final Connection conn, JDialog parent, User user) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista pagamenti effettuati", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        List<TrainingPackagePayment> pagamenti = null;
        try (var stmt = DAOUtils.prepare(conn, TrainingPackagePaymentQueries.SQL_VISUALIZZA_TUTTI_PAGAMENTI_DI_CLIENTE_EFFETTUATI, user.getUtenteID());) {
            var rs = stmt.executeQuery();
            pagamenti = createListOfTrainingPackagePayment(rs);
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        String[] colonne = {"id pagamento", "id gruppo", "id cliente", "data", "importo"};
        Object[][] dati = new Object[pagamenti.size()][colonne.length];

        for (int i = 0; i < pagamenti.size(); i++) {
            TrainingPackagePayment t = pagamenti.get(i);
            dati[i][0] = t.getPagamentoPacchettoID();
            dati[i][1] = t.getGruppoID();
            dati[i][2] = t.getClienteID();
            dati[i][3] = t.getDataPagamento();
            dati[i][4] = t.getImporto();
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

    private List<TrainingPackagePayment> createListOfTrainingPackagePayment(ResultSet rs) {
        List<TrainingPackagePayment> pagamenti = new ArrayList<>();

        try {
            while (rs.next()) {
                TrainingPackagePayment t = TrainingPackagePayment.DAO.forTrainingPackagePayment(conn, rs.getInt("pagamentoPacchettoID")).get();
                pagamenti.add(t);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }

        return pagamenti;
    }
}
