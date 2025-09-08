package view.client;

import java.sql.Connection;
import java.sql.Date;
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
import queries.client.ClientQueries;
import queries.group.GroupQueries;
import queries.training_package_payment.TrainingPackagePaymentQueries;

public class AddTrainingPackagePaymentGUI {

    private JDialog dialog;
    private Connection conn;

    public AddTrainingPackagePaymentGUI (final Connection conn, JDialog parent, User user) {
        this.conn = conn;
        dialog = new JDialog(parent, "Aggiungere pagamento pacchetto", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton buttonMostraSaldoRimanente = new JButton("Mostra saldo rimanente");
        panel.add(buttonMostraSaldoRimanente);

        JTextField textNumeroCarta = new JTextField();
        panel.add(new JLabel("numero carta:"));
        panel.add(textNumeroCarta);

        JTextField textImporto = new JTextField();
        panel.add(new JLabel("importo:"));
        panel.add(textImporto);

        JButton buttonInserisciPagamento = new JButton("Inserisci pagamento");
        panel.add(buttonInserisciPagamento);

        buttonMostraSaldoRimanente.addActionListener(e -> {
            new ShowRemainingBalance(conn, dialog, user);
            dialog.setVisible(true);
        });

        buttonInserisciPagamento.addActionListener(e -> {
            String textNumeroCartaString = textNumeroCarta.getText();
            String textImportoString = textImporto.getText();
            Date date = new java.sql.Date(System.currentTimeMillis());
            if (numeroCartaIsValid(textNumeroCartaString)
                && importoIsValid(textImportoString, user.getUtenteID())) {
                    int idGruppo = getIdGruppoDaPagare(user.getUtenteID());
                    try (var stmt1 = DAOUtils.prepare(conn, TrainingPackagePaymentQueries.SQL_INSERISCI_PAGAMENTO_PACCHETTO, 
                                    user.getUtenteID(),
                                    user.getUtenteID(),
                                    textNumeroCartaString,
                                    date,
                                    Double.parseDouble(textImportoString))) {
                        var rs1 = stmt1.executeUpdate();
                        if (rs1 != 1) {
                            JOptionPane.showMessageDialog(dialog, "Errore nel codice per aggiungere pagamento", "Errore", JOptionPane.ERROR_MESSAGE);
                        } else {
                            try (var stmt2 = DAOUtils.prepare(conn, GroupQueries.SQL_AGGIORNA_IMPORTO_PAGATO_TOTALE, 
                                        Double.parseDouble(textImportoString),
                                        idGruppo)) {
                                var rs2 = stmt2.executeUpdate();
                                if(rs2 != 1) {
                                    JOptionPane.showMessageDialog(dialog, "Errore nel codice per aggiornare importo pagato gruppo", "Errore", JOptionPane.ERROR_MESSAGE);
                                }
                            } catch (SQLException ex) {
                                throw new DAOException(ex);
                            }
                        }

                    } catch (SQLException ex) {
                        throw new DAOException(ex);
                    }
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

    private int getIdGruppoDaPagare(int utenteID) {
        try (var stmt = DAOUtils.prepare(conn, ClientQueries.SQL_PERENDI_GRUPPO_DA_PAGARE_VIA_CLEINTE_ID, utenteID)) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("gruppoID");
            } else {
                return -1;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }

    private boolean importoIsValid(String textImportoString, int idCLiente) {
        if (textImportoString == null || textImportoString.isBlank()) {
            JOptionPane.showMessageDialog(null, "Il campo importo non può essere vuoto", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            double importo = Double.parseDouble(textImportoString);
            if (importo <= 0) {
                JOptionPane.showMessageDialog(null, "L'importo deve essere un numero positivo", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (textImportoString.contains(".")) {
                String[] parts = textImportoString.split("\\.");
                if (parts.length > 1 && parts[1].length() > 2) {
                    JOptionPane.showMessageDialog(null, "L'importo può avere al massimo 2 decimali", "Errore", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "L'importo deve essere un numero valido", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        double importo = Double.parseDouble(textImportoString);
        try (var stmt1 = DAOUtils.prepare(conn, ClientQueries.SQL_SELEZIONA_GRUPPO_DEL_CLIENTE_PER_CUI_ANCORA_PAGARE, idCLiente)) {
            var rs1 = stmt1.executeQuery();
            if (rs1.next()) {
                int idGruppo = rs1.getInt("gruppoID");
                int numeroClientiInGruppo;
                int numeroPagamentiInGruppo;
                try (var stmt2 = DAOUtils.prepare(conn, ClientQueries.SQL_PRENDI_NUMERO_CLIENTI_E_NUMERO_PAGAMENTI, idGruppo, idGruppo)) {
                    var rs2 = stmt2.executeQuery();
                    if (rs2.next()) {
                        numeroClientiInGruppo = rs2.getInt("numeroCLienti");
                        numeroPagamentiInGruppo = rs2.getInt("numeroPagamenti");
                        if (numeroClientiInGruppo - numeroPagamentiInGruppo == 1) {
                            try (var stmt3 = DAOUtils.prepare(conn, ClientQueries.SQL_SELEZIONA_DIFFERENZA_PAGATO_DA_PAGARE, idGruppo)) {
                                var rs3 = stmt3.executeQuery();
                                if (rs3.next()) {
                                    if (rs3.getDouble("saldoRimanente") == importo) {
                                        return true;
                                    } else {
                                        JOptionPane.showMessageDialog(null, "Errore inserire importo pari a quello rimanente", "Errore", JOptionPane.ERROR_MESSAGE);
                                        return false;
                                    }
                                } else {
                                    JOptionPane.showMessageDialog(null, "Errore nel codice nel reperire numero clienti e numero pagamenti", "Errore", JOptionPane.ERROR_MESSAGE);
                                    return false;
                                }
                            } catch (SQLException ex) {
                                throw new DAOException(ex);
                            }
                        } else if (numeroClientiInGruppo - numeroPagamentiInGruppo > 1) {
                            try (var stmt3 = DAOUtils.prepare(conn, ClientQueries.SQL_SELEZIONA_DIFFERENZA_PAGATO_DA_PAGARE, idGruppo)) {
                                var rs3 = stmt3.executeQuery();
                                if (rs3.next()) {
                                    if (rs3.getDouble("saldoRimanente") >= importo) {
                                        return true;
                                    } else {
                                        JOptionPane.showMessageDialog(null, "Errore inserire importo minore o uguale a quello rimanente", "Errore", JOptionPane.ERROR_MESSAGE);
                                        return false;
                                    }
                                }else {
                                    JOptionPane.showMessageDialog(null, "Errore nel codice nel reperire numero clienti e numero pagamenti", "Errore", JOptionPane.ERROR_MESSAGE);
                                    return false;
                                }
                            } catch (SQLException ex) {
                                throw new DAOException(ex);
                            }
                        } else {
                            JOptionPane.showMessageDialog(null, "Errore nel codice risulta che deve pagare ma non ci sono piu pagamenti disponibili da fare", "Errore", JOptionPane.ERROR_MESSAGE);
                            return false;
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "Errore nel codice nel reperire numero clienti e numero pagamenti", "Errore", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                } catch (SQLException ex) {
                    throw new DAOException(ex);
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Non hai da saldare nulla", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }

    private boolean numeroCartaIsValid(String textNumeroCartaString) {
        if (textNumeroCartaString == null || textNumeroCartaString.isBlank()) {
            JOptionPane.showMessageDialog(null, "Il campo numero carta non può essere vuoto", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!textNumeroCartaString.matches("\\d+")) {
            JOptionPane.showMessageDialog(null, "Il numero carta deve contenere solo cifre", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        int length = textNumeroCartaString.length();

        if (length < 13 || length > 19) {
            JOptionPane.showMessageDialog(null, "Il numero carta deve avere tra 13 e 19 cifre", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }
}
