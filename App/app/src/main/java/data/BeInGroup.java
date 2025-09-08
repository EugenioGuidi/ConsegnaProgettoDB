package data;

import java.sql.Connection;
import java.util.Optional;

import queries.be_in_group.BeInGroupQueries;

public class BeInGroup {

    private final int clienteID;
    private final int gruppoID;

    public BeInGroup(final int clienteID, final int gruppoID) {
        this.clienteID = clienteID;
        this.gruppoID = gruppoID;
    }

    public int getClienteID() {
        return clienteID;
    }

    public int getGruppoID() {
        return gruppoID;
    }

    public static final class DAO {

        public static Optional<BeInGroup> forBeInGroup(Connection connection, int clienteID, int gruppoID) {
            BeInGroup beInGroup = null;

            try (var stmt = DAOUtils.prepare(connection, BeInGroupQueries.SQL_VISUALIZZA_APPARTENERE, clienteID, gruppoID);
                 var rs = stmt.executeQuery()) {

                if (rs.next()) {
                    beInGroup = new BeInGroup(
                                            rs.getInt("clienteID"), 
                                            rs.getInt("gruppoID")
                    );
                } 
            
            } catch (Exception e) {
                throw new DAOException("Errore nel creare l'appartenere a gruppo con id: " + clienteID + " " + gruppoID, e);
            }
                return Optional.ofNullable(beInGroup);
        }
    }
}
