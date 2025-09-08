package view.holder;

import java.sql.Connection;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

import data.User;
import view.training.MonthlyTrainingFrequency;
import view.training.MonthlyTrainingInstructorFrequencyGUI;
import view.training.TrainingPerDayGUI;

public class HolderVisualization {

    private JDialog dialog;

    public HolderVisualization (final Connection conn, JDialog parent, User user) {
        dialog = new JDialog(parent, "Visualizzare | Titolare: " + user.getNome() + " " + user.getCognome(), true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton allenamentiInUnGiorno = new JButton("Visualizza allenamenti in un giorno");
        panel.add(allenamentiInUnGiorno);

        JButton frequenzaMensileAllenamenti = new JButton("Visualizza frequenza mensile di allenamenti");
        panel.add(frequenzaMensileAllenamenti);

        JButton frequenzaMensileAllenamentiIstruttore = new JButton("Visualizza frequenza mensile di allenamenti di un istruttore");
        panel.add(frequenzaMensileAllenamentiIstruttore);

        JButton listaGruppiCheDevonoAllenarsi = new JButton("Visualizza gruppi che devono ancora fare allenamenti");
        panel.add(listaGruppiCheDevonoAllenarsi);

        JButton listaGruppiDiCliente = new JButton("Visualizza i gruppi di un cliente");
        panel.add(listaGruppiDiCliente);

        JButton listaAllenamentiDiCliente = new JButton("Visualizza lista allenamenti di un cliente");
        panel.add(listaAllenamentiDiCliente);

        JButton listaAllenamentiDiGruppo = new JButton("Visualizza lista allenamenti di un gruppo da effettuare");
        panel.add(listaAllenamentiDiGruppo);

        JButton listaPagamentiDiCliente = new JButton("Visualizza lista dei pagamenti di un cliente");
        panel.add(listaPagamentiDiCliente);

        allenamentiInUnGiorno.addActionListener(e -> {
            TrainingPerDayGUI trainingPerDayGUI = new TrainingPerDayGUI(conn, dialog);
            trainingPerDayGUI.show(dialog);
            dialog.setVisible(true);
        });

        frequenzaMensileAllenamenti.addActionListener(e -> {
            MonthlyTrainingFrequency monthlyTrainingFrequency = new MonthlyTrainingFrequency(conn, dialog);
            monthlyTrainingFrequency.show(dialog);
            dialog.setVisible(true);
        });

        frequenzaMensileAllenamentiIstruttore.addActionListener(e -> {
            MonthlyTrainingInstructorFrequencyGUI monthlyTrainingInstructorFrequencyGUI = new MonthlyTrainingInstructorFrequencyGUI(conn, dialog);
            monthlyTrainingInstructorFrequencyGUI.show(dialog);
            dialog.setVisible(true);
        });

        listaGruppiCheDevonoAllenarsi.addActionListener(e -> {
            ListOfGroupForHolderGUI listOfGroupForHolderGUI = new ListOfGroupForHolderGUI(conn, dialog);
            listOfGroupForHolderGUI.show(dialog);
            dialog.setVisible(true);
        });

        listaGruppiDiCliente.addActionListener(e -> {
            ListOfGroupForClientsForHolderGUI listOfGroupForClientsForHolderGUI = new ListOfGroupForClientsForHolderGUI(conn, dialog);
            listOfGroupForClientsForHolderGUI.show(dialog);
            dialog.setVisible(true);
        });

        listaAllenamentiDiCliente.addActionListener(e -> {
            ListOfTrainingForClientsForHolderGUI listOfClientsForHolder = new ListOfTrainingForClientsForHolderGUI(conn, dialog);
            listOfClientsForHolder.show(dialog);
            dialog.setVisible(true);
        });

        listaAllenamentiDiGruppo.addActionListener(e -> {
            ListOfTrainingForGroupsForHolderGUI listOfTrainingForGroupsForHolderGUI = new ListOfTrainingForGroupsForHolderGUI(conn, dialog);
            listOfTrainingForGroupsForHolderGUI.show(dialog);
            dialog.setVisible(true);
        });

        listaPagamentiDiCliente.addActionListener(e -> {
            ListOfPaymentOfClientForHolderGUI listOfPaymentOfClientForHolderGUI = new ListOfPaymentOfClientForHolderGUI(conn, dialog);
            listOfPaymentOfClientForHolderGUI.show(dialog);
            dialog.setVisible(true);
        });

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(500, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
