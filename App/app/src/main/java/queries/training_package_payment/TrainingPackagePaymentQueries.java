package queries.training_package_payment;

public class TrainingPackagePaymentQueries {

    public static final String SQL_VISUALIZZA_TUTTI_PAGAMENTI_DI_CLIENTE_EFFETTUATI = 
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
        ORDER BY P.dataPagamento DESC
        """;

    public static final String SQL_SELEZIONA_PAGAMENTO_PACCHETTO_VIA_ID =  
        """
        SELECT *
        FROM PAGAMENTO_PACCHETTO P
        WHERE P.pagamentoPacchettoID = ?
        """;

    public static final String SQL_INSERISCI_PAGAMENTO_PACCHETTO = 
        """
        INSERT INTO PAGAMENTO_PACCHETTO(gruppoID, clienteID, numeroCarta, dataPagamento, importo)
        VALUES
            ((SELECT G.gruppoID
             FROM APPARTENERE_A_GRUPPO AG
             JOIN GRUPPO G ON G.gruppoID = AG.gruppoID
             WHERE AG.clienteID = ? 
                AND G.importoTotaleAspettato <> G.importoPagatoTotale
             LIMIT 1),
             ?,
             ?,
             ?,
             ?)        
        """;
}
