package queries.group;

public class GroupQueries {

    public static final String SQL_AGGIORNA_IMPORTO_PAGATO_TOTALE = 
        """
        UPDATE GRUPPO
        SET importoPagatoTotale = importoPagatoTotale + ?
        WHERE gruppoID = ?
        """;

    public static final String SQL_VERIFICA_ALLENAMENTI_DI_GRUPPO_PRESENTI_PRECENDENTI_A_DATA_SCELTA = 
        """
        SELECT COUNT(*) 
        FROM ALLENAMENTO 
        WHERE gruppoID = ? AND dataAllenamento >= ?
        """;

    public static final String SQL_AGGIORNA_ALLENAMENTI_DA_FISSARE = 
        """
        UPDATE GRUPPO
        SET allenamentiDaFissare = allenamentiDaFissare - 1
        WHERE gruppoID = ?
        """;

    public static final String SQL_CALCOLA_NUMERO_PROGRESSIVO_PROSSIMO_ALLENAMENTO = 
        """
        SELECT COUNT(A.allenamentoID)
        FROM ALLENAMENTO A
        WHERE A.gruppoID = ?
        """;

    public static final String SQL_VERIFICA_GRUPPO_ALLENAMENTI_DA_FISSARE_VIA_GRUPPO_ID = 
        """
        SELECT G.*
        FROM GRUPPO G
        WHERE G.gruppoID = ? 
            AND G.allenamentiDaFissare <> 0
            AND G.importoTotaleAspettato = G.importoPagatoTotale
        """;

    public static final String SQL_SELEZIONA_GRUPPI_CHE_DEVONO_ANCORA_FISSARE_ALLENAMENTI = 
        """
        SELECT G.*
        FROM GRUPPO G
        WHERE G.allenamentiDaFissare <> 0
        """;

    public static final String SQL_SELEZIONA_GRUPPO_VIA_ID = 
        """
        SELECT *
        FROM GRUPPO G
        WHERE G.gruppoID = ?        
        """;

    public static final String SQL_SELEZIONA_GRUPPI_CHE_DEVONO_ANCORA_ALLENARSI = 
        """
        SELECT DISTINCT G.*
        FROM GRUPPO G
        LEFT JOIN ALLENAMENTO A ON A.gruppoID = G.gruppoID
        WHERE G.allenamentiDaFissare != 0 
            OR (A.dataAllenamento >= CURDATE())
        """;

    public static final String SQL_VISUALIZZA_LISTA_GRUPPI = 
        """
        SELECT G.*
        FROM GRUPPO G
        ORDER BY G.dataCreazioneGruppo DESC
        """;

    public static final String SQL_VISUALIZZA_LISTA_ALLENAMENTI_DA_FARE_DEL_GRUPPO = 
        """
        SELECT A.*
        FROM ALLENAMENTO A
        WHERE A.gruppoID = ?
            AND A.dataAllenamento >= CURRENT_DATE
        ORDER BY A.dataAllenamento ASC
        """;

    public static final String SQL_INSERISCI_NUOVO_GRUPPO = 
        """
        INSERT INTO GRUPPO (dataCreazioneGruppo, importoTotaleAspettato, importoPagatoTotale, allenamentiDaFissare, pacchettoID)
        VALUES (?, ?, ?, ?, ?)      
        """;
}
