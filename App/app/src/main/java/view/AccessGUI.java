package view;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import data.DAOException;
import data.DAOUtils;
import data.User;
import queries.common.CommonQueries;
import queries.holder.HolderQueries;
import queries.instructor.InstructorQueries;
import view.user.ClientGUI;
import view.user.HolderGUI;
import view.user.InstructorGUI;

public class AccessGUI {

    private JDialog dialog;

    public AccessGUI (final Connection conn, JFrame parent) {
        dialog = new JDialog(parent, "Accesso utente", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField e_mail = new JTextField();
        panel.add(new JLabel("e-mail:"));
        panel.add(e_mail);

        JTextField password = new JTextField();
        panel.add(new JLabel("password:"));
        panel.add(password);

        JButton button = new JButton("Accedi");
        panel.add(button);

        e_mail.setAlignmentX(JButton.CENTER_ALIGNMENT);
        password.setAlignmentX(JButton.CENTER_ALIGNMENT);
        button.setAlignmentX(JButton.CENTER_ALIGNMENT);

        button.addActionListener(e -> {
            String e_mailString = e_mail.getText();
            String passwordString = password.getText();
            boolean flag = true;

            try (var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_E_MAIL, e_mailString);) {
                var rs = stmt.executeQuery();
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(dialog, "L'e-mail che stai inserendo non è presente o è errata", "Errore", JOptionPane.ERROR_MESSAGE);
                    flag = false;
                }
            } catch (SQLException ex) {
                throw new DAOException(ex);
            }

            if (flag) {
                try (var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_PASSWORD, e_mailString, passwordString);) {
                var rs = stmt.executeQuery();
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(dialog, "La password inserita non è corretta", "Errore", JOptionPane.ERROR_MESSAGE);
                    flag = false;
                }
                } catch (SQLException ex) {
                    throw new DAOException(ex);
                }
            }

            if (flag) {
                User user = User.DAO.forUser(conn, e_mail.getText()).get();
                int type = isAccessible(conn, user);
                switch (type) {
                    case 0:
                        user.setTipo(0);
                        JOptionPane.showMessageDialog(dialog, "Accesso negato", "Errore", JOptionPane.ERROR_MESSAGE);
                        break;

                    case 1:
                        user.setTipo(1);
                        if (isActualHolder(conn, user)) {
                            HolderGUI titolare = new HolderGUI(conn, dialog, user);
                            titolare.show(dialog);
                            dialog.dispose();
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Accesso negato, non sei il titolare corrente", "Errore", JOptionPane.ERROR_MESSAGE);
                        }
                        break;

                    case 2:
                        user.setTipo(2);
                        if (isActiveInstructor(conn, user)) {
                            InstructorGUI istruttore = new InstructorGUI(conn, dialog, user);
                            istruttore.show(dialog);
                            dialog.dispose();
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Accesso negato, non sei un istruttore attivo", "Errore", JOptionPane.ERROR_MESSAGE);
                        }
                        break;

                    case 3:
                        user.setTipo(3);
                        ClientGUI cliente = new ClientGUI(conn, dialog, user);
                        cliente.show(dialog);
                        dialog.dispose();
                        break;

                    default:
                        JOptionPane.showMessageDialog(dialog, "Errore nel codice, l'utente esiste ma non è ne titolare, ne istruttore, ne cliente ne utente normale", "Errore", JOptionPane.ERROR_MESSAGE);
                        break;
                }
            }
        });

        dialog.add(panel);
    }

    private boolean isActiveInstructor(Connection conn, User user) {
        try (var stmt = DAOUtils.prepare(conn, InstructorQueries.SQL_VERIFICA_SE_ISTRUTTORE_ATTIVO, user.getUtenteID());) {
            var rs = stmt.executeQuery();
            if(rs.next()) {
                return true;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return false;
    }

    private boolean isActualHolder (Connection conn, User user) {
        LocalDate oggi = LocalDate.now();
        int mese = oggi.getMonthValue();
        int anno = oggi.getYear();

        try (var stmt = DAOUtils.prepare(conn, HolderQueries.SQL_VERIFICA_TITOLARE_IN_CARICA, mese, anno);) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                int utenteID = rs.getInt(1);
                return utenteID == user.getUtenteID();
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return false;
    }

    private int isAccessible(Connection conn, User user) {
        if (isholder(conn, user)) {
            return 1;
        } else if (isinstructor(conn, user)) {
            return 2;
        } else if (isClient(conn, user)) {
            return 3;
        }
        return 0;
    }

    private boolean isholder(Connection conn, User user) {
        try (var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_TITOLARE, user.getUtenteID());) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return true;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return false;
    }

    private boolean isinstructor(Connection conn, User user) {
        try (var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_ISTRUTTORE, user.getUtenteID());) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return true;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return false;
    }

    private boolean isClient(Connection conn, User user) {
        try (var stmt = DAOUtils.prepare(conn, CommonQueries.SQL_VERIFICA_CLIENTE, user.getUtenteID());) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return true;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
        return false;
    }

    public void show(JFrame frame) {
        dialog.setSize(300, 150);
        dialog.setLocationRelativeTo(frame);
        frame.setVisible(false);
        dialog.setVisible(true);
        
    }

    public JDialog getDialog() {
        return dialog;
    }
}
