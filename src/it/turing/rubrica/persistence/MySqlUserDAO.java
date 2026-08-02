package it.turing.rubrica.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Vector;

import it.turing.rubrica.model.User;

/**
 * EXTRA 5: utenti su MySQL (stessa struttura di MySqlPersonDAO)
 */
public class MySqlUserDAO implements UserDAO {

    private static final String SELECT_ALL = "SELECT username, password_hash FROM utenti ORDER BY id";

    private static final String DELETE_ALL = "DELETE FROM utenti";

    private static final String INSERT = "INSERT INTO utenti (username, password_hash) VALUES (?, ?)";

    private final DatabaseConfig config;

    public MySqlUserDAO(DatabaseConfig config) {
        this.config = config;
    }

    @Override
    public List<User> findAll() {
        List<User> users = new Vector<User>();

        try (
            Connection connection = config.openConnection();
            PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
            ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {
                users.add(new User(
                    resultSet.getString("username"),
                    resultSet.getString("password_hash")));
            }

        } catch (SQLException e) {
            throw new PersistenceException("Lettura degli utenti dal database non riuscita", e);
        }

        return users;
    }

    @Override
    public void saveAll(List<User> users) {

        Connection connection = null;

        try {
            connection = config.openConnection();
            connection.setAutoCommit(false);

            try (Statement delete = connection.createStatement()) {
                delete.executeUpdate(DELETE_ALL);
            }

            try (PreparedStatement insert = connection.prepareStatement(INSERT)) {
                for (User user : users) {
                    insert.setString(1, user.getUsername());
                    insert.setString(2, user.getPasswordHash());
                    insert.addBatch();
                }
                insert.executeBatch();
            }

            connection.commit();

        } catch (SQLException e) {
            rollbackQuietly(connection);
            throw new PersistenceException("Salvataggio degli utenti sul database non riuscito", e);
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
        } catch (SQLException e) {}
    }

    private void closeQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException e) {}
    }
}
