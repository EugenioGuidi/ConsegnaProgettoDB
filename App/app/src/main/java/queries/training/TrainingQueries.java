package queries.training;

public class TrainingQueries {

    public static final String SQL_LISTA_ALLENAMENTI_DI_ISTRUTTORE_VIA_ID_ISTRUTTORE =
        """
        SELECT
            A.allenamentoID AS `id allenamento`,
            F.dataDisponibilita AS `data allenamento`,
            F.oraInizio AS `ora inizio`,
            S.numero `numero stanza`,
            A.numeroProgressivo AS `numero progressivo`,
            A.gruppoID AS `id gruppo`
        FROM ALLENAMENTO A
        JOIN DISPONIBILITA_ORARIA D ON D.disponibilitaOrariaID = A.disponibilitaOrariaID
        JOIN FASCIA_ORARIA F ON F.fasciaOrariaID = D.fasciaOrariaID
        JOIN STANZA S ON S.numero = A.stanzaID
        WHERE D.istruttoreID = ?
        ORDER BY F.dataDisponibilita DESC, F.oraInizio DESC
        """;

    public static final String SQL_INSERISCI_ALLENAMENTO = 
        """
        INSERT INTO ALLENAMENTO (
            numeroProgressivo,
            noteAllenamento,
            dataAllenamento,
            disponibilitaOrariaID,
            gruppoID,
            stanzaID)
        VALUES(?, ?, ?, ?, ?, ?)    
        """;

    public static final String SQL_VISUALIZZA_ALLENAMENTOID = 
        """
        SELECT *
        FROM ALLENAMENTO A
        WHERE A.allenamentoID = ?
        """;

    public static final String SQL_VISUALIZZA_ALLENAMENTO_IN_UN_GIORNO = 
        """
        SELECT *
        FROM ALLENAMENTO A
        WHERE A.dataAllenamento = ?
        """;

    public static final String SQL_VISUALIZZA_NUMERO_MESI_DIVERSI_DI_ALLENAMENTI_E_NUMERO_ALLENAMENTI =
        """
        SELECT 
            COUNT(DISTINCT DATE_FORMAT(dataAllenamento, '%Y-%m')) AS mesiDifferenti,
            COUNT(*) AS totaleAllenamenti
        FROM ALLENAMENTO;
        """;

    public static final String SQL_VISUALIZZA_NUMERO_MESI_DIVERSI_DI_ALLENAMENTI_E_NUMERO_ALLENAMENTI_PER_ISTRUTTORE = 
        """
        SELECT 
            COUNT(DISTINCT DATE_FORMAT(A.dataAllenamento, '%Y-%m')) AS mesiDifferenti,
            COUNT(*) AS totaleAllenamenti
        FROM ALLENAMENTO A
        JOIN DISPONIBILITA_ORARIA D ON D.disponibilitaOrariaID = A.disponibilitaOrariaID
        JOIN ISTRUTTORE I ON I.utenteID = D.istruttoreID
        WHERE I.utenteID = ?;
        """;
        
}
