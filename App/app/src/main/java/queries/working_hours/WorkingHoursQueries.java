package queries.working_hours;

public class WorkingHoursQueries {

    public static final String SQL_VERIFICA_ESISTENZA_DISPONIBILITA_ORARIA = 
        """
        SELECT D.*
        FROM DISPONIBILITA_ORARIA D
        JOIN FASCIA_ORARIA F ON F.fasciaOrariaID = D.fasciaOrariaID
        JOIN ISTRUTTORE I ON I.utenteID = D.istruttoreID
        WHERE I.utenteID = ? AND F.dataDisponibilita = ? AND F.oraInizio = ?
        """;

    public static final String SQL_INSERISCI_DISPONIBILITA_ORARIA = 
        """
        INSERT INTO DISPONIBILITA_ORARIA (fasciaOrariaID, istruttoreID)
        VALUES ((SELECT F.fasciaOrariaID
                FROM FASCIA_ORARIA F
                WHERE F.dataDisponibilita = ? AND F.oraInizio = ?), ?)        
        """;
}
