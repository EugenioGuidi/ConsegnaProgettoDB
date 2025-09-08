package view.user;

import java.sql.Connection;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

import data.User;
import view.PasswordChange;
import view.holder.HolderVisualization;
import view.trainingPackage.TrainingPackageGUI;

public class HolderGUI {

    private JDialog dialog;

    public HolderGUI (final Connection conn, JDialog parent, User user) {
        dialog = new JDialog(parent, "Titolare: " + user.getNome() + " " + user.getCognome(), true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton gestisciPacchetti = new JButton("Gestisci pacchetti");
        panel.add(gestisciPacchetti);

        JButton assegnaUtente = new JButton("Assegna utente");
        panel.add(assegnaUtente);

        JButton assegnaMeseATitolare = new JButton("Assegna mese a titolare");
        panel.add(assegnaMeseATitolare);

        JButton visualizza = new JButton("Visualizzare");
        panel.add(visualizza);

        JButton cambiaPassword = new JButton("Cambia password");
        panel.add(cambiaPassword);

        gestisciPacchetti.addActionListener(e -> {
            TrainingPackageGUI trainingPackage = new TrainingPackageGUI(conn, dialog);
            trainingPackage.show(dialog);
            dialog.setVisible(true);
        });

        cambiaPassword.addActionListener(e -> {
            PasswordChange passwordChange = new PasswordChange(conn, dialog, user);
            passwordChange.show(dialog);
            dialog.setVisible(true);
        });

        assegnaUtente.addActionListener(e -> {
            AssignUser assignUser = new AssignUser(conn, dialog);
            assignUser.show(dialog);
            dialog.setVisible(true);
        });

        assegnaMeseATitolare.addActionListener(e -> {
            AssignMonth assignRemoveMonth = new AssignMonth(conn, dialog);
            assignRemoveMonth.show(dialog);
            dialog.setVisible(true);
        });

        visualizza.addActionListener(e -> {
            HolderVisualization holderVisualization = new HolderVisualization(conn, dialog, user);
            holderVisualization.show(dialog);
            dialog.setVisible(true);
        });

        gestisciPacchetti.setAlignmentX(JButton.CENTER_ALIGNMENT);
        cambiaPassword.setAlignmentX(JButton.CENTER_ALIGNMENT);
        assegnaUtente.setAlignmentX(JButton.CENTER_ALIGNMENT);
        assegnaMeseATitolare.setAlignmentX(JButton.CENTER_ALIGNMENT);
        visualizza.setAlignmentX(JButton.CENTER_ALIGNMENT);

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 180);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

}
