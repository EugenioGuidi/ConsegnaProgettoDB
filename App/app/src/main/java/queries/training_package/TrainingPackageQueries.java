package queries.training_package;

public final class TrainingPackageQueries {

    public static final String SQL_SELEZIONA_PACCHETTO_VIA_ID = 
        """
        SELECT P.*
        FROM PACCHETTO P
        WHERE P.pacchettoID = ?    
        """;

    public static final String SQL_AGGIORNA_STATO_PACCHETTO =  
        """
        UPDATE PACCHETTO P
        SET P.attivo = ?
        WHERE pacchettoID = ?;
        """;

    public static final String SQL_VERIFICA_PACCHETTO_GIA_ESISTENTE =  
        """
        SELECT *
        FROM PACCHETTO P
        WHERE P.singolo = ? 
        AND P.coppia = ?   
        AND P.terzetto = ?
        AND P.numeroLezioni = ?
        AND P.costoSingolaLezione = ?
        """;

    public static final String SQL_INSERIRE_PACCHETTO =    
        """
        INSERT INTO PACCHETTO (singolo, coppia, terzetto, attivo, numeroLezioni, costoSingolaLezione) 
        VALUES (?, ?, ?, ?, ?, ?)
        """;

    public static final String SQL_SELEZIONARE_PACCHETTI_ATTIVI =    
        """
        SELECT
            P.pacchettoID,
            P.singolo,
            P.coppia,
            P.terzetto,
            P.attivo,
            P.numeroLezioni,
            P.costoSingolaLezione
        FROM PACCHETTO P
        WHERE P.attivo = true
        ORDER BY
            P.singolo DESC,
            P.coppia DESC,
            P.terzetto DESC;
        """;

    public static final String SQL_SELEZIONARE_TUTTI_I_PACCHETTI =    
        """
        SELECT
            P.pacchettoID,
            P.singolo,
            P.coppia,
            P.terzetto,
            P.attivo,
            P.numeroLezioni,
            P.costoSingolaLezione
        FROM PACCHETTO P
        ORDER BY
            P.singolo DESC,
            P.coppia DESC,
            P.terzetto DESC;
        """;
}
