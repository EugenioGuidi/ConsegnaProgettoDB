package data;

import java.sql.Connection;
import java.util.Optional;

import queries.training_package.TrainingPackageQueries;

public class TrainingPackage {

    private final String pacchettoID;
    private final String tipo;
    private final String attivo;
    private final double numeroLezioni;
    private final double costoSingolaLezione; 

    public TrainingPackage( final String pacchettoID, 
                            final boolean singolo,
                            final boolean coppia,
                            final boolean terzetto,
                            final boolean attivo,
                            final double numeroLezioni,
                            final double costoSingolaLezione) {
        this.pacchettoID = pacchettoID;
        if (singolo) {
            this.tipo = "singolo";
        } else if (coppia) {
            this.tipo = "coppia";
        } else if (terzetto) {
            this.tipo = "terzetto";
        } else {
            this.tipo = "";
        }
        if (attivo) {
            this.attivo = "attivo";
        } else {
            this.attivo = "non attivo";
        }
        this.numeroLezioni = numeroLezioni;
        this.costoSingolaLezione = costoSingolaLezione;
    }

    public String getPacchettoID() {
        return pacchettoID;
    }

    public String isAttivo() {
        return attivo;
    }

    public double getNumeroLezioni() {
        return numeroLezioni;
    }

    public double getCostoSingolaLezione() {
        return costoSingolaLezione;
    }

    public String getTipo() {
        return tipo;
    }

    public String getAttivo() {
        return attivo;
    }

    public static final class DAO {

        public static Optional<TrainingPackage> forTrainingPackage(Connection connection, int pacchettoID) {
            TrainingPackage trainingPackage = null;

            try (var stmt = DAOUtils.prepare(connection, TrainingPackageQueries.SQL_SELEZIONA_PACCHETTO_VIA_ID, pacchettoID);
                 var rs = stmt.executeQuery()) {

                if (rs.next()) {
                    trainingPackage = new TrainingPackage(
                                                    rs.getString("pacchettoID"),
                                                    rs.getBoolean("singolo"),
                                                    rs.getBoolean("coppia"),
                                                    rs.getBoolean("terzetto"),
                                                    rs.getBoolean("attivo"),
                                                    Double.parseDouble(Integer.toString(rs.getInt("numeroLezioni"))),
                                                    rs.getDouble("costoSingolalezione")
                                );
                }
            } catch (Exception e) {
                throw new DAOException("Errore nel recuperare il pagamento pacchetto " + pacchettoID, e);
            }
            return Optional.ofNullable(trainingPackage);
        }
    }

}
