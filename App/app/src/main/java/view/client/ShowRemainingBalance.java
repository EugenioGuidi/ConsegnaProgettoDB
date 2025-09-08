package view.client;

import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.JDialog;
import javax.swing.JOptionPane;

import data.DAOException;
import data.DAOUtils;
import data.User;
import queries.client.ClientQueries;

public class ShowRemainingBalance {

    public ShowRemainingBalance (final Connection conn, JDialog parent, User user) {
        
        try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_SELEZIONA_SALDO_DA_PAGARE_VIA_CLIENTE_ID, user.getUtenteID())) {
            var rs = stmt.executeQuery();
            if(rs.next()) {
                JOptionPane.showMessageDialog(parent, "L'importo ancora da pagare è: " + rs.getString("saldoRimanente"), "Importo totale da pagare", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(parent, "Non fai parte di un gruppo attivo oppure il saldo è gia stato pagato interamente", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        
    }
}
