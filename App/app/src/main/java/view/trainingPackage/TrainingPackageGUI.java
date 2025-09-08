package view.trainingPackage;

import java.sql.Connection;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

public class TrainingPackageGUI {

    private JDialog dialog;

    public TrainingPackageGUI(final Connection conn, final JDialog parent) {
        dialog = new JDialog(parent, "Gestione pacchetti", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton addTrainingPackageButton = new JButton("Aggiungi pacchetto");
        panel.add(addTrainingPackageButton);

        JButton listOfTrainingPackage = new JButton("Lista pacchetti");
        panel.add(listOfTrainingPackage);

        JButton listOfTrainingPackageActive = new JButton("Lista pacchetti attivi");
        panel.add(listOfTrainingPackageActive);

        JButton activeDeactiveTrainingPackage = new JButton("Attiva/disattiva un pacchetto");
        panel.add(activeDeactiveTrainingPackage);

        addTrainingPackageButton.addActionListener(e -> {
            AddPackageGUI addPackageGUI = new AddPackageGUI(conn, parent);
            addPackageGUI.show(dialog);
            dialog.setVisible(true);
        });

        listOfTrainingPackage.addActionListener(e -> {
            ListOfPackage listOfAllPackage = new ListOfPackage(conn, parent, 0);
            listOfAllPackage.show(dialog);
            dialog.setVisible(true);
        });

        listOfTrainingPackageActive.addActionListener(e -> {
            ListOfPackage listOfAllPackageActive = new ListOfPackage(conn, parent, 1);
            listOfAllPackageActive.show(dialog);
            dialog.setVisible(true);
        });

        activeDeactiveTrainingPackage.addActionListener(e -> {
            ActiveDeactivePackage activeDeactivePackage = new ActiveDeactivePackage(conn, parent);
            activeDeactivePackage.show(dialog);
            dialog.setVisible(true);
        });

        addTrainingPackageButton.setAlignmentX(JButton.CENTER_ALIGNMENT);
        listOfTrainingPackage.setAlignmentX(JButton.CENTER_ALIGNMENT);
        listOfTrainingPackageActive.setAlignmentX(JButton.CENTER_ALIGNMENT);
        activeDeactiveTrainingPackage.setAlignmentX(JButton.CENTER_ALIGNMENT);

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 150);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
