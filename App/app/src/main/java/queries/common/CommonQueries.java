package queries.common;

public final class CommonQueries {

    public static final String SQL_VERIFICA_TITOLARE_ID =  
        """
        SELECT *
        FROM UTENTE U
        WHERE U.utenteID = ?;
        """;

    public static final String SQL_VERIFICA_TITOLARE =  
        """
        SELECT *
        FROM UTENTE U
        JOIN TITOLARE T ON T.utenteID = U.utenteID
        WHERE U.utenteID = ?;
        """;
        
    public static final String SQL_VERIFICA_ISTRUTTORE = 
        """
        SELECT *
        FROM UTENTE U
        JOIN ISTRUTTORE I ON I.utenteID = U.utenteID
        WHERE U.utenteID = ?;
        """;

    public static final String SQL_VERIFICA_CLIENTE =
        """
        SELECT *
        FROM UTENTE U
        JOIN CLIENTE C ON C.utenteID = U.utenteID
        WHERE U.utenteID = ?;
        """;

    public static final String SQL_INSERISCI_UTENTE =  
        """
        INSERT INTO UTENTE (telefono, nome, cognome, e_mail, codiceFiscale, `password`, dataIscrizione)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

    public static final String SQL_VERIFICA_E_MAIL =   
        """
        SELECT
            U.e_mail
        FROM UTENTE U
        WHERE U.e_mail = ?
        """;

    public static final String SQL_VERIFICA_CODICE_FISCALE =   
        """
        SELECT
            U.codiceFiscale
        FROM UTENTE U
        WHERE U.codiceFiscale = ?
        """;

    public static final String SQL_VERIFICA_PASSWORD =   
        """
        SELECT
            U.e_mail,
            U.password
        FROM UTENTE U
        WHERE U.e_mail = ? AND U.password = ?
        """;

    public static final String SQL_AGGIORNA_PASSWORD =   
        """
        UPDATE UTENTE U
        SET U.password = ?
        WHERE U.e_mail = ?;
        """;

    public static final String SQL_UTENTE =   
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
        FROM UTENTE U
        WHERE U.e_mail = ?
        """;

    public static final String SQL_VISUALIZZA_UTENTI_NON_ASSEGNATI = 
        """
        SELECT *
        FROM UTENTE U
        LEFT JOIN CLIENTE C ON U.utenteID = C.utenteID
        LEFT JOIN TITOLARE T ON U.utenteID = T.utenteID
        LEFT JOIN ISTRUTTORE I ON U.utenteID = I.utenteID
        WHERE C.utenteID IS NULL
            AND T.utenteID IS NULL
            AND I.utenteID IS NULL;
        """;

}
