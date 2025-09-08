package data;

import java.sql.Connection;
import java.sql.Date;
import java.util.Optional;

import queries.group.GroupQueries;

public class Group {

    private int gruppoID;
    private Date dataCreazioneGruppo;
    private Double importoTotaleAspettato;
    private Double importoPagatoTotale;
    private int allenamentiDaFissare;
    private int pacchettoID;

    public Group(
                    final int gruppoID,
                    final Date dataCreazioneGruppo,
                    final Double importoTotaleAspettato,
                    final Double importoPagatoTotale,
                    final int allenamentiDaFissare,
                    final int pacchettoID) {
        this.gruppoID = gruppoID;
        this.dataCreazioneGruppo = dataCreazioneGruppo;
        this.importoTotaleAspettato = importoTotaleAspettato;
        this.importoPagatoTotale = importoPagatoTotale;
        this.allenamentiDaFissare = allenamentiDaFissare;
        this.pacchettoID = pacchettoID;
    }

    public int getGruppoID() {
        return gruppoID;
    }

    public Date getDataCreazioneGruppo() {
        return dataCreazioneGruppo;
    }

    public Double getImportoTotaleAspettato() {
        return importoTotaleAspettato;
    }

    public Double getImportoPagatoTotale() {
        return importoPagatoTotale;
    }

    public int getAllenamentiDaFissare() {
        return allenamentiDaFissare;
    }

    public int getPacchettoID() {
        return pacchettoID;
    }

    public static final class DAO {

        public static Optional<Group> forGroup(Connection connection, int gruppoID) {
            Group group = null;

            try (var stmt = DAOUtils.prepare(connection, GroupQueries.SQL_SELEZIONA_GRUPPO_VIA_ID, gruppoID);
                 var rs = stmt.executeQuery()) {

                if (rs.next()) {
                    group = new Group(
                                        rs.getInt("gruppoID"),
                                        rs.getDate("dataCreazioneGruppo"),
                                        rs.getDouble("importoTotaleAspettato"),
                                        rs.getDouble("importoPagatoTotale"),
                                        rs.getInt("allenamentiDaFissare"),
                                        rs.getInt("pacchettoID")
                                );
                }
            } catch (Exception e) {
                throw new DAOException("Errore nel recuperare il gruppo " + gruppoID, e);
            }
            return Optional.ofNullable(group);
        }
    }
}
