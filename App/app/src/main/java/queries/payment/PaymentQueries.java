package queries.payment;

public class PaymentQueries {

    public static final String SQL_SELEZIONA_PAGAMENTO_PACCHETTO_VIA_ID = 
        """
        SELECT P.*
        FROM PAGAMENTO_PACCHETTO P
        WHERE P.pagamentoPacchettoID = ?
        """;

    public static final String SQL_VISUALIZZA_LISTA_PAGAMENTI_EFFETTUATI_DA_UN_CLIENTE = 
        """
        SELECT 
            P.pagamentoPacchettoID,
            P.gruppoID,
            P.clienteID,
            P.numeroCarta,
            P.dataPagamento,
            P.importo
        FROM PAGAMENTO_PACCHETTO P
        WHERE P.clienteID = ?
        """;
}
