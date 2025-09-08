package view.holder;

import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import data.DAOException;
import data.DAOUtils;
import queries.client.ClientQueries;
import view.client.ListOfClients;

public class ListOfPaymentOfClientForHolderGUI {

    private JDialog dialog;
    private Connection conn;

    public ListOfPaymentOfClientForHolderGUI (final Connection conn, JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista pagamenti di un cliente", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton buttonListaClienti = new JButton("Visualizza clienti");
        panel.add(buttonListaClienti);

        JTextField textIdCliente = new JTextField();
        panel.add(new JLabel("Id cliente:"));
        panel.add(textIdCliente);

        JButton buttonPaymentVisualization = new JButton("Visualizza pagamenti");
        panel.add(buttonPaymentVisualization);

        buttonListaClienti.addActionListener(e -> {
            ListOfClients listOfClients = new ListOfClients(conn, dialog);
            listOfClients.show(dialog);
            dialog.setVisible(true);
        });

        buttonPaymentVisualization.addActionListener(e -> {
            String textIdClienteString = textIdCliente.getText();
            if (idIsValid(textIdClienteString)) {
                ListOfPaymentOfClientForHolder listOfPaymentOfClientForHolder = new ListOfPaymentOfClientForHolder(conn, dialog, textIdClienteString);
                listOfPaymentOfClientForHolder.show(dialog);
                dialog.setVisible(true);
            }
        });

        dialog.add(panel);
    }


    public void show(JDialog parentDialog) {
        this.dialog.setSize(500, 160);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

    private boolean idIsValid(String str) {
        if(str.trim().isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Hai lasciato il campo id vuoto", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_VERIFICA_CLIENTE_VIA_ID , Integer.parseInt(str))) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return true;
            } else {
                JOptionPane.showMessageDialog(dialog, "L'id non corrisponde ad un cliente", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return false;
    }
}
