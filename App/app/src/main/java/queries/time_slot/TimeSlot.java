package queries.time_slot;

public class TimeSlot {

    public static final String SQL_VERIFICA_ESISTENZA_FASCIA_ORARIA = 
        """
        SELECT F.*
        FROM FASCIA_ORARIA F
        WHERE F.dataDisponibilita = ? AND F.oraInizio = ?    
        """;
    
    public static final String SQL_INSERISCI_FASCIA_ORARIA = 
        """
        INSERT INTO FASCIA_ORARIA (dataDisponibilita, oraInizio)
        VALUES (?, ?)
        """;

}
