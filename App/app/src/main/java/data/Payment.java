package data;

import java.sql.Connection;
import java.sql.Date;
import java.util.Optional;

import queries.payment.PaymentQueries;

public class Payment {

    private int pagamentoPacchettoID;
    private int gruppoID;
    private int clienteID;
    private String numeroCarta;
    private Date dataDiPagamento;
    private Double importo;

    public Payment(
                    final int pagamentoPacchettoID,
                    final int gruppoID,
                    final int clienteID,
                    final String numeroCarta,
                    final Date dataDiPagamento,
                    final Double importo) {
        this.pagamentoPacchettoID = pagamentoPacchettoID;
        this.gruppoID = gruppoID;
        this.clienteID = clienteID;
        this.numeroCarta = numeroCarta;
        this.dataDiPagamento = dataDiPagamento;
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

    public Date getDataDiPagamento() {
        return dataDiPagamento;
    }

    public Double getImporto() {
        return importo;
    }

    public static final class DAO {

        public static Optional<Payment> forPayment(Connection connection, int pagamentoID) {
            Payment payment = null;

            try (var stmt = DAOUtils.prepare(connection, PaymentQueries.SQL_SELEZIONA_PAGAMENTO_PACCHETTO_VIA_ID, pagamentoID);
                 var rs = stmt.executeQuery()) {

                if (rs.next()) {
                    payment = new Payment(
                                        rs.getInt("pagamentoPacchettoID"),
                                        rs.getInt("gruppoID"),
                                        rs.getInt("clienteID"),
                                        rs.getString("numeroCarta"),
                                        rs.getDate("dataPagamento"),
                                        rs.getDouble("importo")
                                );
                }
            } catch (Exception e) {
                throw new DAOException("Errore nel recuperare il pagamento pacchetto " + pagamentoID, e);
            }
            return Optional.ofNullable(payment);
        }
    }
}
