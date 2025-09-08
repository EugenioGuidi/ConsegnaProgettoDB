package view.client;

import java.sql.Connection;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

import data.User;
import view.instructor.ListOfInstructor;
import view.trainingPackage.ListOfPackage;

public class ClientVisualization {

    private JDialog dialog;

    public ClientVisualization (final Connection conn, JDialog parent, User user) {
        dialog = new JDialog(parent, "Visualizzare | Cliente: " + user.getNome() + " " + user.getCognome(), true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton visualizzaListaPacchettiAttivi = new JButton("Visualizza pacchetti attivi");
        panel.add(visualizzaListaPacchettiAttivi);

        JButton visualizzaListaIstruttori = new JButton("Visualizza istruttori");
        panel.add(visualizzaListaIstruttori);

        JButton visualizzaListaAllenamentiDaFare = new JButton("Visualizza allenamenti da effettuare");
        panel.add(visualizzaListaAllenamentiDaFare);

        JButton visualizzaListaAllenamentiFatti = new JButton("Visualizza allenamenti effettuati");
        panel.add(visualizzaListaAllenamentiFatti);

        JButton visualizzaListaPropriPagamenti = new JButton("Visualizza pagamenti effettuati");
        panel.add(visualizzaListaPropriPagamenti);

        visualizzaListaPacchettiAttivi.addActionListener(e -> {
            ListOfPackage listOfPackage = new ListOfPackage(conn, dialog, 1);
            listOfPackage.show(dialog);
            dialog.setVisible(true);
        });

        visualizzaListaIstruttori.addActionListener(e -> {
            ListOfInstructor listOfInstructor = new ListOfInstructor(conn, dialog);
            listOfInstructor.show(dialog);
            dialog.setVisible(true);
        });

        visualizzaListaPropriPagamenti.addActionListener(e -> {
            ListOfTrainingPackagePayment listOfTrainingPackagePayment = new ListOfTrainingPackagePayment(conn, dialog, user);
            listOfTrainingPackagePayment.show(dialog);
            dialog.setVisible(true);
        });

        visualizzaListaAllenamentiFatti.addActionListener(e -> {
            ListOfTrainingForClientGUI listOfTrainingForClientGUI = new ListOfTrainingForClientGUI(conn, dialog, user, 0);
            listOfTrainingForClientGUI.show(dialog);
            dialog.setVisible(true);
        });
        
        visualizzaListaAllenamentiDaFare.addActionListener(e -> {
            ListOfTrainingForClientGUI listOfTrainingForClientGUI = new ListOfTrainingForClientGUI(conn, dialog, user, 1);
            listOfTrainingForClientGUI.show(dialog);
            dialog.setVisible(true);
        });

        visualizzaListaAllenamentiDaFare.setAlignmentX(JButton.CENTER_ALIGNMENT);
        visualizzaListaAllenamentiFatti.setAlignmentX(JButton.CENTER_ALIGNMENT);
        visualizzaListaPropriPagamenti.setAlignmentX(JButton.CENTER_ALIGNMENT);
        visualizzaListaIstruttori.setAlignmentX(JButton.CENTER_ALIGNMENT);
        visualizzaListaPacchettiAttivi.setAlignmentX(JButton.CENTER_ALIGNMENT);

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 170);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
