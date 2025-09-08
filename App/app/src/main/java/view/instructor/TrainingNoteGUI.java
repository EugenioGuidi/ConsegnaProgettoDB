package view.instructor;

import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import data.DAOException;
import data.DAOUtils;
import queries.training.TrainingQueries;

public class TrainingNoteGUI {

    private JDialog dialog;
    private Connection conn;

    public TrainingNoteGUI (final Connection conn, JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Visualizza note allenamento", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField idAllenamento = new JTextField();
        panel.add(new JLabel("id allenamento:"));
        panel.add(idAllenamento);

        JButton visualizzaNoteAllenamento = new JButton("Visualizza note allenamento");
        panel.add(visualizzaNoteAllenamento);

        JTextArea noteArea = new JTextArea(10, 30);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        noteArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(noteArea);
        panel.add(scrollPane);

        visualizzaNoteAllenamento.addActionListener(e -> {
            String idAllenamentoString = idAllenamento.getText();
            if(idAllenamentoIsValid(idAllenamentoString)) {
                int idAllenamentoValido = Integer.parseInt(idAllenamentoString);
                try (var stmt = DAOUtils.prepare(conn, TrainingQueries.SQL_VISUALIZZA_ALLENAMENTOID, idAllenamentoValido)) {
                    var rs = stmt.executeQuery();
                    if (rs.next()) {
                        String note = rs.getString("noteAllenamento");
                        noteArea.setText(note);
                    }
                } catch (SQLException ex) {
                    throw new DAOException(ex);
                }
            }
        });

        dialog.add(panel);
    }

    private boolean idAllenamentoIsValid(String idAllenamento) {
        if (idAllenamento == null || idAllenamento.isBlank()) {
            JOptionPane.showMessageDialog(dialog, "Non lasciare vuoto l'id allenamento", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!idAllenamento.matches("\\d+")) {
            JOptionPane.showMessageDialog(dialog, "L'id allenamento deve essere un numero intero positivo", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try (var stmt = DAOUtils.prepare(conn, TrainingQueries.SQL_VISUALIZZA_ALLENAMENTOID, Integer.parseInt(idAllenamento))) {
            var rs = stmt.executeQuery();
            if (!rs.next()) {
                JOptionPane.showMessageDialog(dialog, "L'id allenamento non corrisponde ad un allenamento esistente", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        
        return true;
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(400, 200);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }
}
