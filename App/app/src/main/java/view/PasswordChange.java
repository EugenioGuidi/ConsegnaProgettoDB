package view;

import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import data.DAOException;
import data.DAOUtils;
import data.User;
import queries.common.CommonQueries;

public class PasswordChange {

    private JDialog dialog;
    private final Connection conn;

    public PasswordChange(final Connection conn, final JDialog parent, final User user) {
        this.conn = conn;
        dialog = new JDialog(parent, "Cambio password", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField oldPassword = new JTextField();
        panel.add(new JLabel("Vecchia password:"));
        panel.add(oldPassword);

        JTextField newPassword = new JTextField();
        panel.add(new JLabel("Nuova password:"));
        panel.add(newPassword);
        
        JTextField newPasswordConfirm = new JTextField();
        panel.add(new JLabel("Conferma nuova password:"));
        panel.add(newPasswordConfirm);

        JButton button = new JButton("Cambia");
        panel.add(button);

        button.addActionListener(e -> {
            String oldPasswordString = oldPassword.getText();
            String newPasswordString = newPassword.getText();
            String newPasswordConfirmString = newPasswordConfirm.getText();

            if (oldPasswordValid(user, oldPasswordString) &&
                newPasswordValid(newPasswordString, newPasswordConfirmString)
                ) {
                try (var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_AGGIORNA_PASSWORD, newPasswordString, user.getE_mail())) {
                    int rs = stmt.executeUpdate();
                    if(rs == 1) {
                        JOptionPane.showMessageDialog(dialog, "Password cambiata con successo", "Informazione", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Errore nel cambiare password, riprovare più tardi", "Errore", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    throw new DAOException(ex);
                }
            }
        });

        dialog.add(panel);
    }

    public void show(JDialog parentDialog) {
        this.dialog.setSize(300, 200);
        this.dialog.setLocationRelativeTo(parentDialog);
        parentDialog.setVisible(false);
        this.dialog.setVisible(true);
    }

    private boolean oldPasswordValid (User user, String str) {
        try (var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_PASSWORD, user.getE_mail(), str)) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return true;
            } else {
                JOptionPane.showMessageDialog(dialog, "La vecchia password non corrisponde", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            throw new DAOException(e);
        }
        return false;
    }

    private boolean newPasswordValid (String str1, String str2) {
        if (str1.trim().isEmpty() || str2.trim().isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Inserire una nuova password valida", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (str1.length() > 20 || str1.length() < 8) {
            JOptionPane.showMessageDialog(dialog, "La nuova password deve essere lunga da 8 a 20 caratteri", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (str1.contains(" ")) {
            JOptionPane.showMessageDialog(dialog, "La nuova password non può contenere spazi", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!str1.equals(str2)) {
            JOptionPane.showMessageDialog(dialog, "Le password non coincidono", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

}
