package queries.instructor;

public final class InstructorQueries {

    public static final String SQL_AGGIUNGI_ISTRUTTORE_A_UTENTE =  
        """
        INSERT INTO ISTRUTTORE (utenteID, compensoOrario, attivo)
        VALUES (?, ?, ?)
        """;

    public static final String SQL_VISUALIZZA_LISTA_ISTRUTTORI =  
        """
        SELECT *
        FROM UTENTE U
        JOIN ISTRUTTORE I ON I.utenteID = U.utenteID
        """;
    
    public static final String SQL_VERIFICA_SE_ISTRUTTORE_ATTIVO =  
        """
        SELECT *
        FROM UTENTE U
        JOIN ISTRUTTORE I ON I.utenteID = U.utenteID
        WHERE I.utenteID = ? AND I.attivo = true
        """;

    public static final String SQL_VERIFICA_STANZA_LIBERA_IN_QUELLA_ORA_E_DATA = 
        """
        SELECT *
        FROM STANZA S
        JOIN ALLENAMENTO A ON A.stanzaID = S.numero
        JOIN DISPONIBILITA_ORARIA D ON D.disponibilitaOrariaID = A.disponibilitaOrariaID
        JOIN FASCIA_ORARIA F ON F.fasciaOrariaID = D.fasciaOrariaID
        WHERE S.numero = ? AND F.dataDisponibilita = ? AND F.oraInizio = ?
        """;

    public static final String SQL_VERIFICA_ISTRUTTORE_LIBERO_IN_QUELLA_ORA_E_DATA = 
        """
        SELECT *
        FROM ISTRUTTORE I
        JOIN DISPONIBILITA_ORARIA D ON D.istruttoreID = I.utenteID
        JOIN FASCIA_ORARIA F ON F.fasciaOrariaID = D.fasciaOrariaID
        JOIN ALLENAMENTO A ON A.disponibilitaOrariaID = D.disponibilitaOrariaID
        WHERE I.utenteID = ? AND F.dataDisponibilita = ? AND F.oraInizio = ?
        """;
    
}
