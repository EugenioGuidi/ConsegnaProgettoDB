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
import data.Payment;
import queries.payment.PaymentQueries;

public class ListOfPaymentOfClientForHolder {

    private JDialog dialog;
    private Connection conn;

    public  ListOfPaymentOfClientForHolder(final Connection conn, JDialog parent, String idCliente) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista pagamenti effettuati da un cliente", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        try (var stmt = DAOUtils.prepare(conn, PaymentQueries.SQL_VISUALIZZA_LISTA_PAGAMENTI_EFFETTUATI_DA_UN_CLIENTE, idCliente)) {
            var rs = stmt.executeQuery();
            List<Payment> pagamenti = new ArrayList<>();

            pagamenti = createListOfPayment(rs);

            String[] colonne = {"pagamento pacchetto id", "gruppo id", "cliente id", "numero carta", "data pagamento", "importo"};
            Object[][] dati = new Object[pagamenti.size()][colonne.length];


            for (int i = 0; i < pagamenti.size(); i++) {
                Payment p = pagamenti.get(i);
                dati[i][0] = p.getPagamentoPacchettoID();
                dati[i][1] = p.getGruppoID();
                dati[i][2] = p.getClienteID();
                dati[i][3] = p.getNumeroCarta();
                dati[i][4] = p.getDataDiPagamento();
                dati[i][5] = p.getImporto();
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

    private List<Payment> createListOfPayment(ResultSet rs) {
        List<Payment> listOfPayment = new ArrayList<>();

        try {
            while (rs.next()) {
                Payment p = Payment.DAO.forPayment(conn, rs.getInt("pagamentoPacchettoID")).get();
                listOfPayment.add(p);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return listOfPayment;
    }
}
