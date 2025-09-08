package view.instructor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.JDialog;
import javax.swing.JOptionPane;

import data.DAOException;
import data.DAOUtils;
import queries.be_in_group.BeInGroupQueries;
import queries.group.GroupQueries;
import queries.training_package.TrainingPackageQueries;

public class CreateGroup {

    public CreateGroup(
                        Connection conn,
                        JDialog parent,
                        String idPacchettoString, 
                        String idPrimoClienteString, 
                        String idSecondoClienteString, 
                        String idTerzoClienteString) {
        try (var stmt1 = DAOUtils.prepare(conn, TrainingPackageQueries.SQL_SELEZIONA_PACCHETTO_VIA_ID, idPacchettoString)) {
            var rs1 = stmt1.executeQuery();

            if (!rs1.next()) {
                JOptionPane.showMessageDialog(parent, "Pacchetto non trovato", "Errore", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Date oggiSQL = Date.valueOf(LocalDate.now());
            int numeroLezioni = rs1.getInt("numeroLezioni");
            double costoSingolaLezione = rs1.getDouble("costoSingolaLezione");

            int[] clienti;
            double importoTotaleAspettato;

            if (idSecondoClienteString == null) {
                clienti = new int[]{Integer.parseInt(idPrimoClienteString)};
                importoTotaleAspettato = numeroLezioni * costoSingolaLezione;
            } else if (idTerzoClienteString == null) {
                clienti = new int[]{Integer.parseInt(idPrimoClienteString), Integer.parseInt(idSecondoClienteString)};
                importoTotaleAspettato = numeroLezioni * costoSingolaLezione * 2;
            } else {
                clienti = new int[]{Integer.parseInt(idPrimoClienteString), Integer.parseInt(idSecondoClienteString), Integer.parseInt(idTerzoClienteString)};
                importoTotaleAspettato = numeroLezioni * costoSingolaLezione * 3;
            }

            try (PreparedStatement stmt2 = conn.prepareStatement(GroupQueries.SQL_INSERISCI_NUOVO_GRUPPO, PreparedStatement.RETURN_GENERATED_KEYS)) {
                stmt2.setDate(1, oggiSQL);
                stmt2.setDouble(2, importoTotaleAspettato);
                stmt2.setDouble(3, 0);
                stmt2.setInt(4, numeroLezioni);
                stmt2.setInt(5, Integer.parseInt(idPacchettoString));

                int rows = stmt2.executeUpdate();
                if (rows != 1) {
                    JOptionPane.showMessageDialog(parent, "Errore nell'inserimento del gruppo", "Errore", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try (var rs = stmt2.getGeneratedKeys()) {
                    if (rs.next()) {
                        int gruppoID = rs.getInt(1);

                        for (int clienteID : clienti) {
                            try (var stmt3 = DAOUtils.prepare(conn, BeInGroupQueries.SQL_INSERISCI_IN_APPARTENERE_A_GRUPPO, clienteID, gruppoID)) {
                                int rs3 = stmt3.executeUpdate();
                                if (rs3 != 1) {
                                    JOptionPane.showMessageDialog(parent, "Errore nell'aggiungere cliente " + clienteID + " al gruppo " + gruppoID, "Errore", JOptionPane.ERROR_MESSAGE);
                                }
                            }
                        }

                        JOptionPane.showMessageDialog(parent, "Gruppo creato correttamente con ID = " + gruppoID, "Informazione", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } catch (SQLException ex) {
                throw new DAOException(ex);
            }

        } catch (SQLException ex) {
            throw new DAOException(ex);
        }
    }
}
