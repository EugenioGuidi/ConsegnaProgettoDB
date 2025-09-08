package view.user;

import java.sql.Connection;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

import data.User;
import view.PasswordChange;
import view.instructor.AddTrainingGUI;
import view.instructor.AddWorkingHoursGUI;
import view.instructor.CreateGroupGUI;
import view.instructor.InstructorVisualization;

public class InstructorGUI {

    private JDialog dialog;

    public InstructorGUI (final Connection conn, JDialog parent, User user) {
        dialog = new JDialog(parent, "Istruttore: " + user.getNome() + " " + user.getCognome(), true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton titolareCorrente = new JButton("Visualizza titolare corrente");
        panel.add(titolareCorrente);

        JButton visualizza = new JButton("Visualizzare");
        panel.add(visualizza);

        JButton aggiungiDisponibilitaOrarie = new JButton("Aggiungi disponibilita orarie");
        panel.add(aggiungiDisponibilitaOrarie);

        JButton creaGruppo = new JButton("Crea gruppo");
        panel.add(creaGruppo);

        JButton aggiungiAllenamento = new JButton("Aggiungi allenamento");
        panel.add(aggiungiAllenamento);

        JButton cambiaPassword = new JButton("Cambia password");
        panel.add(cambiaPassword);

        titolareCorrente.addActionListener(e -> {
            VisualizeCurrentHolder visualizeCurrentHolder = new VisualizeCurrentHolder(conn, parent);
            visualizeCurrentHolder.show(dialog);
            dialog.setVisible(true);
        });

        cambiaPassword.addActionListener(e -> {
            PasswordChange passwordChange = new PasswordChange(conn, dialog, user);
            passwordChange.show(dialog);
            dialog.setVisible(true);
        });

        aggiungiDisponibilitaOrarie.addActionListener(e -> {
            AddWorkingHoursGUI addWorkingHoursGUI = new AddWorkingHoursGUI(conn, dialog, user);
            addWorkingHoursGUI.show(dialog);
            dialog.setVisible(true);
        });

        visualizza.addActionListener(e -> {
            InstructorVisualization instructorVisualization = new InstructorVisualization(conn, dialog, user);
            instructorVisualization.show(dialog);
            dialog.setVisible(true);
        });

        creaGruppo.addActionListener(e -> {
            CreateGroupGUI createGroupGUI = new CreateGroupGUI(conn, dialog, user);
            createGroupGUI.show(dialog);
            dialog.setVisible(true);
        });

        aggiungiAllenamento.addActionListener(e -> {
            AddTrainingGUI addTrainingGUI = new AddTrainingGUI(conn, dialog, user);
            addTrainingGUI.show(dialog);
            dialog.setVisible(true);
        });

        titolareCorrente.setAlignmentX(JButton.CENTER_ALIGNMENT);
        cambiaPassword.setAlignmentX(JButton.CENTER_ALIGNMENT);
        visualizza.setAlignmentX(JButton.CENTER_ALIGNMENT);
        aggiungiDisponibilitaOrarie.setAlignmentX(JButton.CENTER_ALIGNMENT);
        creaGruppo.setAlignmentX(JButton.CENTER_ALIGNMENT);
        aggiungiAllenamento.setAlignmentX(JButton.CENTER_ALIGNMENT);

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 200);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

}
