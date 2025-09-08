package queries.holder;

public class HolderQueries {

    public static final String SQL_VISUALIZZA_TITOLARE_IN_CARICA = 
        """
        SELECT 
            U.nome,
            U.cognome,
            U.e_mail,
            U.telefono
        FROM UTENTE U
        JOIN TITOLARE T ON T.utenteID = U.utenteID
        JOIN PERIODO_MENSILE P ON P.titolareID = T.utenteID
        WHERE P.annoDiRiferimento = ? AND P.meseDiRiferimento = ?
        """;

    public static final String SQL_VERIFICA_TITOLARE_IN_CARICA =  
        """
        SELECT 
            T.utenteID
        FROM PERIODO_MENSILE P
        JOIN TITOLARE T ON T.utenteID = P.titolareID
        WHERE P.meseDiRIferimento = ? AND P.annoDiRiferimento = ?
        """;

    public static final String SQL_AGGIUNGI_TITOLARE_A_UTENTE =  
        """
        INSERT INTO TITOLARE (utenteID)
        VALUES (?)
        """;

    public static final String SQL_VISUALIZZA_TITOLARI =  
        """
        SELECT 
            U.utenteID,
            U.telefono,
            U.nome,
            U.cognome,
            U.e_mail,
            U.codiceFiscale,
            U.password,
            U.dataIscrizione
        FROM TITOLARE T
        JOIN UTENTE U ON U.utenteID = T.utenteID
        """;

    public static final String SQL_ASSEGNA_MESE_A_TITOLARE =  
        """
        INSERT INTO PERIODO_MENSILE (annoDiRiferimento, meseDiRiferimento, titolareID)
        VALUES (?, ?, ?)
        """;

    public static final String SQL_VERIFICA_MESE =  
        """
        SELECT *
        FROM PERIODO_MENSILE P
        WHERE P.annoDiRiferimento = ? AND P.meseDiRiferimento = ?
        """;
}
