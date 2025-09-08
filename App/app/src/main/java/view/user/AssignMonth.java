package view.user;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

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
import queries.holder.HolderQueries;

public class AssignMonth {

    private JDialog dialog;
    private Connection conn;

    public AssignMonth (final Connection conn, JDialog parent) {
        this.conn = conn;
        dialog = new JDialog(parent, "Assegna mese a titolare", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton visualizzaTitolari = new JButton("Visualizza titolari");
        panel.add(visualizzaTitolari);

        JTextField idTitolare = new JTextField();
        panel.add(new JLabel("id titolare:"));
        panel.add(idTitolare);

        JTextField anno = new JTextField();
        panel.add(new JLabel("anno:"));
        panel.add(anno);

        JTextField mese = new JTextField();
        panel.add(new JLabel("mese:"));
        panel.add(mese);

        JButton assegna = new JButton("Assegna");
        panel.add(assegna);

        visualizzaTitolari.addActionListener(e -> {
            ListOfHolder listOfHolder = new ListOfHolder(conn, dialog);
            listOfHolder.show(dialog);
            dialog.setVisible(true);
        });

        assegna.addActionListener(e -> {
            String idTitolareString = idTitolare.getText();
            String annoString = anno.getText();
            String meseString = mese.getText();
            if(idTitolareIsValid(idTitolareString) && dateIsValid(annoString, meseString)) {
                try(var stmt = DAOUtils.prepare(conn, HolderQueries.SQL_ASSEGNA_MESE_A_TITOLARE, annoString, meseString, idTitolareString)) {
                    var rs = stmt.executeUpdate();
                    if(rs == 1) {
                        JOptionPane.showMessageDialog(dialog, "Assegnazione del mese avvenuta con successo", "Informazione", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Errore nell'assegnazione del mese", "Errore", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    throw new DAOException(ex);
                }
            }
        });

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 315);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

    private boolean idTitolareIsValid(String str) {
        try(var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_TITOLARE, str)) {
            var rs = stmt.executeQuery();
            if(rs.next()) {
                return true;
            } else {
                JOptionPane.showMessageDialog(dialog, "l'id titolare non corrisponde ad un titolare", str, 0);
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return false;
    }

    private boolean dateIsValid(String anno, String mese) {
        try {
            int year = Integer.parseInt(anno);
            int month = Integer.parseInt(mese);

            if (month < 1 || month > 12) {
                JOptionPane.showMessageDialog(dialog, "Inserisci un mese valido (1-12)", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            LocalDate now = LocalDate.now();
            LocalDate inputDate = LocalDate.of(year, month, 1);

            if (!inputDate.isAfter(now.withDayOfMonth(1))) {
                JOptionPane.showMessageDialog(dialog, "La data deve essere nel futuro", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            try (var stmt = DAOUtils.prepare(conn, HolderQueries.SQL_VERIFICA_MESE, anno, mese)) {
                var rs = stmt.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(dialog, "Il mese è gia assegnanto", "Errore", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            } catch (SQLException ex) {
                throw new DAOException(ex);
            }

            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialog, "Anno e mese devono essere numeri validi", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

}
