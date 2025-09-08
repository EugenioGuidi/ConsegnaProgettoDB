package data;

import java.sql.Connection;
import java.sql.Date;
import java.util.Optional;

import queries.training.TrainingQueries;

public class Training {

    private final int allenamentoID;
    private final int numeroProgressivo;
    private final String noteAllenamento;
    private final Date dataAllenamento;
    private final int disponibilitaOrariaID;
    private final int gruppoID;
    private final int stanzaID;

    public Training(final int allenamentoID,
                    final int numeroProgressivo,
                    final String noteAllenamento,
                    final Date dataAllenamento,
                    final int disponibilitaOrariaID,
                    final int gruppoID,
                    final int stanzaID) {
        this.allenamentoID = allenamentoID;
        this.numeroProgressivo = numeroProgressivo;
        this.noteAllenamento = noteAllenamento;
        this.dataAllenamento = dataAllenamento;
        this.disponibilitaOrariaID = disponibilitaOrariaID;
        this.gruppoID = gruppoID;
        this.stanzaID = stanzaID;
    }

    public int getAllenamentoID() {
        return allenamentoID;
    }

    public int getNumeroProgressivo() {
        return numeroProgressivo;
    }

    public String getNoteAllenamento() {
        return noteAllenamento;
    }

    public Date getDataAllenamento() {
        return dataAllenamento;
    }

    public int getDisponibilitaOrariaID() {
        return disponibilitaOrariaID;
    }

    public int getGruppoID() {
        return gruppoID;
    }

    public int getStanzaID() {
        return stanzaID;
    }

    public static final class DAO {

        public static Optional<Training> forTraining(Connection connection, int allenamentoID) {
            Training training = null;

            try (var stmt = DAOUtils.prepare(connection, TrainingQueries.SQL_VISUALIZZA_ALLENAMENTOID, allenamentoID);
                 var rs = stmt.executeQuery()) {

                if (rs.next()) {
                    training = new Training(
                                            rs.getInt("allenamentoID"), 
                                            rs.getInt("numeroProgressivo"),
                                            rs.getString("noteAllenamento"),
                                            rs.getDate("dataAllenamento"),
                                            rs.getInt("disponibilitaOrariaID"),
                                            rs.getInt("gruppoID"),
                                            rs.getInt("stanzaID"));
                }
            } catch (Exception e) {
                throw new DAOException("Errore nel creare l'allenamento con id: " + allenamentoID, e);
            }
            return Optional.ofNullable(training);
        }
    }
}
