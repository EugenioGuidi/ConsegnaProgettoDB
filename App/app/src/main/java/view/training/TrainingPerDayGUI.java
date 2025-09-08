package view.training;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class TrainingPerDayGUI {

    private JDialog dialog;

    public TrainingPerDayGUI (final Connection conn, JDialog parent) {
        dialog = new JDialog(parent, "Visualizza allenamenti in un giorno", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField data = new JTextField(5);
        panel.add(new JLabel("Inserire data:"));
        panel.add(data);

        JButton button = new JButton("Visualizza");
        panel.add(button);

        button.addActionListener(e -> {
            if (dataIsValid(data.getText())) {
                ListOfTrainingPerDayGUI listOfTrainingPerDayGUI = new ListOfTrainingPerDayGUI(conn, dialog, data.getText());
                listOfTrainingPerDayGUI.show(dialog);
                dialog.setVisible(true);
            }
        });

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 160);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

    private boolean dataIsValid(String data) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
        try {
            LocalDate.parse(data, formatter);
            return true;
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(dialog, "Inserire una data valida in formato yyyy-mm-dd", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
