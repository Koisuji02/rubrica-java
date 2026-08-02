package it.turing.rubrica.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Vector;

import it.turing.rubrica.model.Person;

/**
 * EXTRA 5: persistenza su MySQL tramite JDBC
 */

//? JDBC = Java DataBase Connectivity, API standard di Java per connettersi a database relazionali (MySQL, PostgreSQL, Oracle...) tramite driver specifici (il driver MySQL è incluso in Rubrica.jar e viene caricato automaticamente da DriverManager)

//! NOTE: saveAll cancella e reinserisce TUTTO dentro una transazione. Scelta discutibile in produzione, ma in questo scope ha senso perchè mantiene identica l'interfaccia PersonDAO per tutte e 3 le implementazioni, senza aggiungere id a Person (che il formato file della traccia non prevede, solo 5 campi)

public class MySqlPersonDAO implements PersonDAO {

    // le query sono gestite come costanti, in modo da averle tutte qui, senza cambiarle nel codice
    private static final String SELECT_ALL = "SELECT nome, cognome, indirizzo, telefono, eta FROM persone ORDER BY id";

    private static final String DELETE_ALL = "DELETE FROM persone";

    private static final String INSERT = "INSERT INTO persone (nome, cognome, indirizzo, telefono, eta) VALUES (?, ?, ?, ?, ?)";

    private final DatabaseConfig config;

    public MySqlPersonDAO(DatabaseConfig config) {
        this.config = config;
    }

    @Override
    public List<Person> findAll() {
        List<Person> people = new Vector<Person>();

        //? try-with-resources con 3 risorse: vengono chiuse automaticamente in ordine inverso (ResultSet -> statement -> connessione)
        try (
            Connection connection = config.openConnection();
            //! PreparedStatement = query parametrizzata (con ? al posto dei valori) -> più sicura di Statement perchè previene SQL injection e permette di riusare la query con parametri diversi senza ricompilarla
            PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
            ResultSet resultSet = statement.executeQuery()
        ) {

            // il ResultSet è come un cursore: next() avanza di una riga e restituisce false quando è finita
            while (resultSet.next()) {
                people.add(new Person(
                    resultSet.getString("nome"),
                    resultSet.getString("cognome"),
                    resultSet.getString("indirizzo"),
                    resultSet.getString("telefono"),
                    resultSet.getInt("eta")));
            }

        } catch (SQLException e) {
            //! SQLException è checked -> la traduco in PersistenceException così gli strati superiori ignorano che sotto ci sia JDBC, esattamente come lo sono di java.io
            throw new PersistenceException("Lettura delle persone dal database non riuscita", e);
        }

        return people;
    }

    @Override
    public void saveAll(List<Person> people) {

        Connection connection = null;

        try {
            connection = config.openConnection();
            //! setAutoCommit(false) apre la transazione: da qui in poi niente è definitivo finché non chiamo commit(). Senza, se il DELETE riuscisse e gli INSERT fallissero, avrei CANCELLATO la rubrica (non avrei atomicità)
            connection.setAutoCommit(false);

            try (Statement delete = connection.createStatement()) {
                delete.executeUpdate(DELETE_ALL); // Statement semplice: query senza parametri
            }

            try (PreparedStatement insert = connection.prepareStatement(INSERT)) {
                for (Person person : people) {
                    //? i parameters ? della query sono numerati da 1, non da 0
                    insert.setString(1, person.getFirstName());
                    insert.setString(2, person.getLastName());
                    insert.setString(3, person.getAddress());
                    insert.setString(4, person.getPhoneNumber());
                    insert.setInt(5, person.getAge());
                    insert.addBatch(); // accumula senza eseguire
                }
                insert.executeBatch(); // un solo viaggio verso il server per tutte le righe
            }

            connection.commit();

        } catch (SQLException e) {
            rollbackQuietly(connection);
            throw new PersistenceException("Salvataggio delle persone sul database non riuscito", e);
        } finally {
            closeQuietly(connection);
        }
    }

    private void rollbackQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.rollback();
        } catch (SQLException e) {
            // il rollback è già il "piano B", qui non faccio nulla
        }
    }

    private void closeQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException e) {
            // connessione già chiusa o rete caduta (irrilevante a questo punto)
        }
    }
}
