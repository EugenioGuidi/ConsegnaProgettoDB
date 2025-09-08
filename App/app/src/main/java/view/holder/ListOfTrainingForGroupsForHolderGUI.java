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
import queries.group.GroupQueries;
import view.group.ListOfGroups;

public class ListOfTrainingForGroupsForHolderGUI {

    private JDialog dialog;
    private Connection conn;

    public  ListOfTrainingForGroupsForHolderGUI(final Connection conn, JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Lista allenamenti di un gruppo da effettuare", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton buttonListaGruppi = new JButton("Visualizza gruppi");
        panel.add(buttonListaGruppi);

        JTextField textIdGruppo = new JTextField();
        panel.add(new JLabel("Id gruppo:"));
        panel.add(textIdGruppo);

        JButton buttonTrainingVisualization = new JButton("Visualizza allenamenti");
        panel.add(buttonTrainingVisualization);

        buttonListaGruppi.addActionListener(e -> {
            ListOfGroups listOfGroups = new ListOfGroups(conn, dialog);
            listOfGroups.show(dialog);
            dialog.setVisible(true);
        });

        buttonTrainingVisualization.addActionListener(e -> {
            String textIdGroupString = textIdGruppo.getText();
            if (idIsValid(textIdGroupString)) {
                ListOfTrainingForGroupsForHolder listOfTrainingForGroupsForHolder = new ListOfTrainingForGroupsForHolder(conn, dialog, textIdGroupString);
                listOfTrainingForGroupsForHolder.show(dialog);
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

        try (var stmt = DAOUtils.prepare(conn, GroupQueries.SQL_SELEZIONA_GRUPPO_VIA_ID , Integer.parseInt(str))) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return true;
            } else {
                JOptionPane.showMessageDialog(dialog, "L'id non corrisponde ad un gruppo", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return false;
    }
}
