package view.training;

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
import queries.common.CommonQueries;
import view.instructor.ListOfInstructor;

public class MonthlyTrainingInstructorFrequencyGUI {

    private JDialog dialog;
    private Connection conn;

    public MonthlyTrainingInstructorFrequencyGUI (final Connection conn, JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Frequenza mensile degli allenamenti di un istruttore", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton buttonListaIstruttori = new JButton("Visualizza lista istruttori");
        panel.add(buttonListaIstruttori);

        JTextField idIstruttore = new JTextField();
        panel.add(new JLabel("Id istruttore:"));
        panel.add(idIstruttore);

        JButton buttonVisualizzaFrequenza = new JButton("Visualizza frequenza");
        panel.add(buttonVisualizzaFrequenza);

        buttonListaIstruttori.addActionListener(e -> {
            ListOfInstructor listOfInstructor = new ListOfInstructor(conn, dialog);
            listOfInstructor.show(dialog);
            dialog.setVisible(true);
        });

        buttonVisualizzaFrequenza.addActionListener(e -> {
            String idIstruttoreString = idIstruttore.getText();
            if (idIstruttoreIsValid(idIstruttoreString)) {
                MonthlyTrainingInstructorFrequency monthlyTrainingInstructorFrequency = new MonthlyTrainingInstructorFrequency(conn, dialog, idIstruttoreString);
                monthlyTrainingInstructorFrequency.show(dialog);
                dialog.setVisible(true);
            }
        });

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(500, 150);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

    private boolean idIstruttoreIsValid(String str) {
        if(str.equals("")) {
            JOptionPane.showMessageDialog(dialog, "Non lasciare vuoto il campo", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try(var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_ISTRUTTORE, str)) {
            var rs = stmt.executeQuery();
            if(rs.next()) {
                return true;
            } else {
                JOptionPane.showMessageDialog(dialog, "Inserito un id sbagliato o istruttore inesistnte", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }
}
