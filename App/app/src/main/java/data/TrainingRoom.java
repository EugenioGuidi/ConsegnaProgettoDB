package data;

import java.sql.Connection;
import java.util.Optional;

import queries.training_room.TrainingRoomQueries;

public class TrainingRoom {

    private final int numero;
    private final boolean attiva;

    public TrainingRoom(final int numero,
                    final boolean attiva) {
        this.numero = numero;
        this.attiva = attiva;
    }
    
    public int getNumero() {
        return numero;
    }

    public boolean isAttiva() {
        return attiva;
    }

    public static final class DAO {

        public static Optional<TrainingRoom> forTrainingRoom(Connection connection, int numero) {
            TrainingRoom trainingRoom = null;

            try (var stmt = DAOUtils.prepare(connection, TrainingRoomQueries.SQL_SELEZIONA_STANZA_VIA_NUMERO, numero);
                 var rs = stmt.executeQuery()) {

                if (rs.next()) {
                    trainingRoom = new TrainingRoom(
                                            rs.getInt("numero"), 
                                            rs.getBoolean("attiva"));
                }
            } catch (Exception e) {
                throw new DAOException("Errore nel creare la stanza con numero: " + numero, e);
            }
            return Optional.ofNullable(trainingRoom);
        }
    }
}
