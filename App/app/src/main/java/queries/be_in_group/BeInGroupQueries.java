package queries.be_in_group;

public class BeInGroupQueries {

    public static final String SQL_INSERISCI_IN_APPARTENERE_A_GRUPPO = 
        """
        INSERT INTO APPARTENERE_A_GRUPPO (clienteID, gruppoID)
        VALUES (?, ?)
        """;

    public static final String SQL_VISUALIZZA_APPARTENERE = 
        """
        SELECT A.clienteID, A.gruppoID
        FROM APPARTENERE_A_PACCHETTO A
        WHERE A.clienteID = ? AND A.gruppoID = ?
        """;
}
