package queries.client;

public final class ClientQueries {

    public static final String SQL_PERENDI_GRUPPO_DA_PAGARE_VIA_CLEINTE_ID = 
        """
        SELECT G.gruppoID
        FROM GRUPPO G
        JOIN APPARTENERE_A_GRUPPO AG ON AG.gruppoID = G.gruppoID
        WHERE AG.clienteID = ? AND G.importoTotaleAspettato <> G.importoPagatoTotale
        """;

    public static final String SQL_PRENDI_NUMERO_CLIENTI_E_NUMERO_PAGAMENTI = 
        """
        SELECT 
            (SELECT COUNT(*) 
             FROM APPARTENERE_A_GRUPPO 
             WHERE gruppoID = ?) AS numeroClienti,
     
            (SELECT COUNT(*) 
             FROM PAGAMENTO_PACCHETTO 
             WHERE gruppoID = ?) AS numeroPagamenti
        """;

    public static final String SQL_SELEZIONA_DIFFERENZA_PAGATO_DA_PAGARE = 
        """
        SELECT 
            (importoTotaleAspettato - importoPagatoTotale) AS saldoRimanente
        FROM GRUPPO
        WHERE gruppoID = ?
        """;

    public static final String SQL_VERIFICA_CHE_PAGAMENTO_NON_SIA_TROPPO_ELEVATO = 
        """
        SELECT 
            (G.importoPagatoTotale + ?) <= G.importoTotaleAspettato AS pagamentoValido
        FROM GRUPPO G
        JOIN APPARTENERE_A_GRUPPO AG ON AG.gruppoID = G.gruppoID
        WHERE AG.clienteID = ?
        AND G.importoTotaleAspettato <> G.importoPagatoTotale
        """;

    public static final String SQL_SELEZIONA_GRUPPO_DEL_CLIENTE_PER_CUI_ANCORA_PAGARE = 
        """
        SELECT 
            G.gruppoID
        FROM APPARTENERE_A_GRUPPO AG
        JOIN GRUPPO G ON G.gruppoID = AG.gruppoID
        LEFT JOIN PAGAMENTO_PACCHETTO P ON P.gruppoID = G.gruppoID AND P.clienteID = AG.clienteID
        WHERE AG.clienteID = ?
            AND P.pagamentoPacchettoID IS NULL
            AND G.importoTotaleAspettato <> G.importoPagatoTotale
        """;

    public static final String SQL_SELEZIONA_SALDO_DA_PAGARE_VIA_CLIENTE_ID = 
        """
        SELECT 
            (G.importoTotaleAspettato - G.importoPagatoTotale) AS saldoRimanente
        FROM APPARTENERE_A_GRUPPO AG
        JOIN GRUPPO G ON G.gruppoID = AG.gruppoID
        WHERE AG.clienteID = ? 
            AND G.importoTotaleAspettato <> G.importoPagatoTotale
        """;

    public static final String SQL_AGGIUNGI_CLIENTE_A_UTENTE =  
        """
        INSERT INTO CLIENTE (utenteID)
        VALUES (?)
        """;

    public static final String SQL_VISUALIZZA_LISTA_CLIENTI =  
        """
        SELECT *
        FROM UTENTE U
        JOIN CLIENTE C ON C.utenteID = U.utenteID
        ORDER BY U.dataIscrizione DESC
        """;

    public static final String SQL_VERIFICA_CLIENTE_VIA_ID =  
        """
        SELECT *
        FROM CLIENTE C
        WHERE C.utenteID = ?
        """;

    public static final String SQL_VISUALIZZA_TUTTI_ALLENAMENTI_DI_CLIENTE =  
        """
        SELECT 
            G.gruppoID,
            A.allenamentoID,
            A.dataAllenamento,
            F.oraInizio,
            S.numero AS numeroStanza,
            U.nome AS nomeIstruttore,
            U.cognome AS cognomeIstruttore
        FROM APPARTENERE_A_GRUPPO AG
        JOIN GRUPPO G ON G.gruppoID = AG.gruppoID
        JOIN ALLENAMENTO A ON A.gruppoID = G.gruppoID
        JOIN STANZA S ON S.numero = A.stanzaID
        JOIN DISPONIBILITA_ORARIA D ON D.disponibilitaOrariaID = A.disponibilitaOrariaID
        JOIN FASCIA_ORARIA F ON F.fasciaOrariaID = D.fasciaOrariaID
        JOIN ISTRUTTORE I ON I.utenteID = D.istruttoreID
        JOIN UTENTE U ON U.utenteID = I.utenteID
        WHERE AG.clienteID = ?
        """;

    public static final String SQL_VISUALIZZA_TUTTI_ALLENAMENTI_DI_CLIENTE_DA_EFFETTUARE =  
        """
        SELECT 
            G.gruppoID,
            A.allenamentoID,
            A.dataAllenamento,
            F.oraInizio,
            S.numero AS numeroStanza,
            U.nome AS nomeIstruttore,
            U.cognome AS cognomeIstruttore
        FROM APPARTENERE_A_GRUPPO AG
        JOIN GRUPPO G ON G.gruppoID = AG.gruppoID
        JOIN ALLENAMENTO A ON A.gruppoID = G.gruppoID
        JOIN STANZA S ON S.numero = A.stanzaID
        JOIN DISPONIBILITA_ORARIA D ON D.disponibilitaOrariaID = A.disponibilitaOrariaID
        JOIN FASCIA_ORARIA F ON F.fasciaOrariaID = D.fasciaOrariaID
        JOIN ISTRUTTORE I ON I.utenteID = D.istruttoreID
        JOIN UTENTE U ON U.utenteID = I.utenteID
        WHERE AG.clienteID = ?
            AND A.dataAllenamento >= CURRENT_DATE + INTERVAL 1 DAY
        ORDER BY A.dataAllenamento ASC
        """;

    public static final String SQL_VISUALIZZA_TUTTI_ALLENAMENTI_DI_CLIENTE_EFFETTUATI =  
        """
        SELECT 
            G.gruppoID,
            A.allenamentoID,
            A.dataAllenamento,
            F.oraInizio,
            S.numero AS numeroStanza,
            U.nome AS nomeIstruttore,
            U.cognome AS cognomeIstruttore
        FROM APPARTENERE_A_GRUPPO AG
        JOIN GRUPPO G ON G.gruppoID = AG.gruppoID
        JOIN ALLENAMENTO A ON A.gruppoID = G.gruppoID
        JOIN STANZA S ON S.numero = A.stanzaID
        JOIN DISPONIBILITA_ORARIA D ON D.disponibilitaOrariaID = A.disponibilitaOrariaID
        JOIN FASCIA_ORARIA F ON F.fasciaOrariaID = D.fasciaOrariaID
        JOIN ISTRUTTORE I ON I.utenteID = D.istruttoreID
        JOIN UTENTE U ON U.utenteID = I.utenteID
        WHERE AG.clienteID = ?
            AND A.dataAllenamento <= CURRENT_DATE
        ORDER BY A.dataAllenamento DESC
        """;

    public static final String SQL_VISUALIZZA_TUTTI_GRUPPI_DI_CLIENTE =
        """
        SELECT
            U.nome,
            U.cognome,
            U.utenteID,
            G.gruppoID,
            G.dataCreazioneGruppo,
            G.importoTotaleAspettato,
            G.importoPagatoTotale,
            G.allenamentiDaFissare,
            G.pacchettoID
        FROM APPARTENERE_A_GRUPPO AG
        JOIN GRUPPO G ON G.gruppoID = AG.gruppoID
        JOIN UTENTE U ON U.utenteID = AG.clienteID
        WHERE AG.clienteID = ?
        """;

    public static final String SQL_VISUALIZZA_TUTTI_I_CLIENTI_LIBERI = 
        """
        SELECT 
            U.e_mail
        FROM CLIENTE C
        JOIN UTENTE U ON U.utenteID = C.utenteID
        WHERE
            NOT EXISTS (
                SELECT 1
                FROM APPARTENERE_A_GRUPPO AG
                WHERE AG.clienteID = C.utenteID
            )
            OR NOT EXISTS (
                SELECT 1
                FROM APPARTENERE_A_GRUPPO AG
                JOIN GRUPPO G ON G.gruppoID = AG.gruppoID
                WHERE AG.clienteID = C.utenteID
                AND (
                    G.allenamentiDaFissare <> 0
                    OR EXISTS (
                        SELECT 1
                        FROM ALLENAMENTO A
                        WHERE A.gruppoID = G.gruppoID
                        AND A.dataAllenamento >= CURRENT_DATE
                    )
                )
            );
        """;
}
