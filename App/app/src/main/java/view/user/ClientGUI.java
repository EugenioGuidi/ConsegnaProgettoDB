package view.user;

import java.sql.Connection;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

import data.User;
import view.PasswordChange;
import view.client.AddTrainingPackagePaymentGUI;
import view.client.ClientVisualization;

public class ClientGUI {

    private JDialog dialog;

    public ClientGUI (final Connection conn, JDialog parent, User user) {
        dialog = new JDialog(parent, "Cliente: " + user.getNome() + " " + user.getCognome(), true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton titolareCorrente = new JButton("Visualizza titolare corrente");
        panel.add(titolareCorrente);

        JButton aggiungiPagamento = new JButton("Aggiungi pagamento");
        panel.add(aggiungiPagamento);

        JButton visualizza = new JButton("Visualizzare");
        panel.add(visualizza);

        JButton cambiaPassword = new JButton("Cambia password");
        panel.add(cambiaPassword);

        titolareCorrente.addActionListener(e -> {
            VisualizeCurrentHolder visualizeCurrentHolder = new VisualizeCurrentHolder(conn, parent);
            visualizeCurrentHolder.show(dialog);
            dialog.setVisible(true);
        });

        aggiungiPagamento.addActionListener(e -> {
            AddTrainingPackagePaymentGUI addPaymentGUI = new AddTrainingPackagePaymentGUI(conn, parent, user);
            addPaymentGUI.show(dialog);
            dialog.setVisible(true);
        });

        visualizza.addActionListener(e -> {
            ClientVisualization clientVisualization = new ClientVisualization(conn, dialog, user);
            clientVisualization.show(dialog);
            dialog.setVisible(true);
        });

        cambiaPassword.addActionListener(e -> {
            PasswordChange passwordChange = new PasswordChange(conn, dialog, user);
            passwordChange.show(dialog);
            dialog.setVisible(true);
        });

        cambiaPassword.setAlignmentX(JButton.CENTER_ALIGNMENT);
        titolareCorrente.setAlignmentX(JButton.CENTER_ALIGNMENT);
        aggiungiPagamento.setAlignmentX(JButton.CENTER_ALIGNMENT);
        visualizza.setAlignmentX(JButton.CENTER_ALIGNMENT);

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 150);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
