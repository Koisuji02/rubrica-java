package it.turing.rubrica.persistence;

import java.io.File;

/**
 * EXTRA 5: sceglie l'implementazione dei DAO in base alla configurazione (pattern Factory)
 */

//! NOTE: è l'UNICO punto del programma che conosce tutte le implementazioni. Main non nomina più FilePersonDAO e il service non l'ha mai nominato: aggiungere una quarta persistenza (JSON, SQLite...) significherebbe scrivere una classe e aggiungere un if qui dentro, senza toccare nient'altro

//? Pattern FACTORY = classe che costruisce oggetti di un certo tipo (qui PersonDAO e UserDAO) senza che il chiamante sappia quale implementazione concreta sta usando. Il chiamante si limita a chiedere "dammi un PersonDAO" e la factory decide quale costruire in base alla configurazione

public class DAOFactory {

    private final DatabaseConfig config;

    public DAOFactory(DatabaseConfig config) {
        this.config = config;
    }

    // factory method: costruisce la factory leggendo il file di configurazione di default
    public static DAOFactory fromDefaultConfig() {
        return new DAOFactory(DatabaseConfig.load(new File(DatabaseConfig.DEFAULT_FILE_NAME)));
    }

    public DatabaseConfig getConfig() {
        return this.config;
    }

    public PersonDAO createPersonDAO() {
        String storage = config.getStorage();

        //! COSTANTE.equals(variabile) e non il contrario: se storage fosse null, storage.equals(...) lancerebbe NullPointerException, mentre "mysql".equals(null) restituisce tranquillamente false

        if (DatabaseConfig.STORAGE_MYSQL.equals(storage)) {
            return new MySqlPersonDAO(config);
        }
        if (DatabaseConfig.STORAGE_DIRECTORY.equals(storage)) {
            return new DirectoryPersonDAO();
        }
        return new FilePersonDAO(); // default sicuro: qualunque valore sconosciuto ricade qui
    }

    public UserDAO createUserDAO() {
        String storage = config.getStorage();

        if (DatabaseConfig.STORAGE_MYSQL.equals(storage)) {
            return new MySqlUserDAO(config);
        }
        return new FileUserDAO(); // default sicuro (come sopra)
    }
}
