package queries.training_room;

public class TrainingRoomQueries {

    public static final String SQL_VISUALIZZA_STANZE_ATTIVE = 
        """
        SELECT 
            S.numero,
            S.attiva
        FROM STANZA S
        WHERE S.attiva = true
        """;
    
    public static final String SQL_SELEZIONA_STANZA_VIA_NUMERO = 
        """
        SELECT 
            S.numero,
            S.attiva
        FROM STANZA S
        WHERE S.numero = ?
        """;

    public static final String SQL_VERIFICA_STANZA_ATTIVA_VIA_NUMERO = 
        """
        SELECT 
            S.numero,
            S.attiva
        FROM STANZA S
        WHERE S.numero = ? AND S.attiva = true
        """;

}
