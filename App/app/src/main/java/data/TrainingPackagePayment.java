package data;

import java.sql.Connection;
import java.sql.Date;
import java.util.Optional;

import queries.training_package_payment.TrainingPackagePaymentQueries;

public class TrainingPackagePayment {

    private int pagamentoPacchettoID;
    private int gruppoID;
    private int clienteID;
    private String numeroCarta;
    private Date dataPagamento;
    private Double importo;

    public TrainingPackagePayment(  
                                    final int pagamentoPacchettoID,
                                    final int gruppoID,
                                    final int clienteID,
                                    final String numeroCarta,
                                    final Date dataPagamento,
                                    final Double importo) {
        this.pagamentoPacchettoID = pagamentoPacchettoID;
        this.gruppoID = gruppoID;
        this.clienteID = clienteID;
        this.numeroCarta = numeroCarta;
        this.dataPagamento = dataPagamento;
        this.importo = importo;
    }

    public int getPagamentoPacchettoID() {
        return pagamentoPacchettoID;
    }

    public int getGruppoID() {
        return gruppoID;
    }

    public int getClienteID() {
        return clienteID;
    }

    public String getNumeroCarta() {
        return numeroCarta;
    }

    public Date getDataPagamento() {
        return dataPagamento;
    }

    public Double getImporto() {
        return importo;
    }

    public static final class DAO {

        public static Optional<TrainingPackagePayment> forTrainingPackagePayment(Connection connection, int pagamentoPacchettoID) {
            TrainingPackagePayment trainingPackagePayment = null;

            try (var stmt = DAOUtils.prepare(connection, TrainingPackagePaymentQueries.SQL_SELEZIONA_PAGAMENTO_PACCHETTO_VIA_ID, pagamentoPacchettoID);
                 var rs = stmt.executeQuery()) {

                if (rs.next()) {
                    trainingPackagePayment = new TrainingPackagePayment(
                                                    rs.getInt("pagamentoPacchettoID"),
                                                    rs.getInt("gruppoID"),
                                                    rs.getInt("clienteID"),
                                                    rs.getString("numeroCarta"),
                                                    rs.getDate("dataPagamento"),
                                                    rs.getDouble("importo")
                                );
                }
            } catch (Exception e) {
                throw new DAOException("Errore nel recuperare il pagamento pacchetto " + pagamentoPacchettoID, e);
            }
            return Optional.ofNullable(trainingPackagePayment);
        }
    }
}
