package view.instructor;

import java.sql.Connection;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

import data.User;

public class InstructorVisualization {

    private JDialog dialog;

    public InstructorVisualization (final Connection conn, JDialog parent, User user) {
        dialog = new JDialog(parent, "Visualizzare | Istruttore: " + user.getNome() + " " + user.getCognome(), true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton allenamentiPropri = new JButton("Visualizza allenamenti propri");
        panel.add(allenamentiPropri);

        JButton noteAllenamento = new JButton("Visualizza note allenamento");
        panel.add(noteAllenamento);

        allenamentiPropri.addActionListener(e -> {
            ListOFTrainingForInstructor listOFAllenamentiPropri = new ListOFTrainingForInstructor(conn, dialog, user);
            listOFAllenamentiPropri.show(dialog);
            dialog.setVisible(true);
        });

        noteAllenamento.addActionListener(e -> {
            TrainingNoteGUI trainingNote = new TrainingNoteGUI(conn, dialog);
            trainingNote.show(dialog);
            dialog.setVisible(true);
        });

        allenamentiPropri.setAlignmentX(JButton.CENTER_ALIGNMENT);
        noteAllenamento.setAlignmentX(JButton.CENTER_ALIGNMENT);

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 160);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
