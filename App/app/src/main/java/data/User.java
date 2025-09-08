package data;

import java.sql.Connection;
import java.sql.Date;
import java.util.Optional;

import queries.common.CommonQueries;

public class User {

    private final int utenteID;
    private final String telefono;
    private final String nome;
    private final String cognome;
    private final String e_mail;
    private final String codiceFiscale;
    private final String password;
    private final Date dataIscrizione;
    private int tipo;

    public User(final int utenteID, 
                final String telefono, 
                final String nome, 
                final String cognome, 
                final String e_mail, 
                final String codiceFiscale, 
                final String password, 
                final Date dataIscrizione) {
        this.utenteID = utenteID;
        this.telefono = telefono;
        this.nome = nome;
        this.cognome = cognome;
        this.e_mail = e_mail;
        this.codiceFiscale = codiceFiscale;
        this.password = password;
        this.dataIscrizione = dataIscrizione;
    }

    public void setTipo(final int tipo) {
        this.tipo = tipo;
    }

    public int getUtenteID() {
        return utenteID;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public String getE_mail() {
        return e_mail;
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public String getPassword() {
        return password;
    }

    public Date getDataIscrizione() {
        return dataIscrizione;
    }

    public int getTipo() {
        return tipo;
    }

    public static final class DAO {

        public static Optional<User> forUser(Connection connection, String e_mail) {
            User user = null;

            try (var stmt = DAOUtils.prepare(connection, CommonQueries.SQL_UTENTE, e_mail);
                 var rs = stmt.executeQuery()) {

                if (rs.next()) {
                    user = new User(rs.getInt("utenteID"), 
                                    rs.getString("telefono"),
                                    rs.getString("nome"),
                                    rs.getString("cognome"),
                                    rs.getString("e_mail"),
                                    rs.getString("codiceFiscale"),
                                    rs.getString("password"),
                                    rs.getDate("dataIscrizione"));
                }
            } catch (Exception e) {
                throw new DAOException("Errore nel prendere l'utente con e_mail " + e_mail, e);
            }
            return Optional.ofNullable(user);
        }
    }
}
