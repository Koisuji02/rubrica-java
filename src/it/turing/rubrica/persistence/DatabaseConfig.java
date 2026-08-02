package it.turing.rubrica.persistence;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.io.Reader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * EXTRA 5: parametri di config letti da credenziali_database.properties
 */

//! NOTE: se il file non esiste NON è un errore, si usano i default (storage=file): così Rubrica.jar funziona sia consegnato da solo, sia con MySQL configurato

public class DatabaseConfig {

    public static final String DEFAULT_FILE_NAME = "credenziali_database.properties";

    // valori ammessi per la chiave "storage"
    public static final String STORAGE_FILE = "file";
    public static final String STORAGE_DIRECTORY = "directory";
    public static final String STORAGE_MYSQL = "mysql";

    private static final String CHARSET = "UTF-8";

    //! NOTE: BOM (Byte Order Mark) = carattere invisibile che Blocco Note (e PowerShell) mettono in testa ai file salvati in UTF-8. Senza saltarlo, la PRIMA chiave del file viene letta come "BOM+storage" e risulta sempre assente: il programma ignorerebbe in silenzio la configurazione dell'utente (scoperto testando)

    private static final int BOM = 0xFEFF;

    private final String storage;
    private final String host;
    private final String port;
    private final String database;
    private final String username;
    private final String password;

    // costruttore privato: si passa sempre da load()
    //! Properties = mappa chiave-valore di stringhe, con metodi per leggere da file e scrivere su file (qui la uso per leggere credenziali_database.properties)
    private DatabaseConfig(Properties properties) {
        // getProperty(key, default) -> se key manca, si usa default
        this.storage = properties.getProperty("storage", STORAGE_FILE).trim().toLowerCase();
        this.host = properties.getProperty("db.host", "localhost").trim();
        this.port = properties.getProperty("db.port", "3306").trim();
        this.database = properties.getProperty("db.name", "rubrica").trim();
        this.username = properties.getProperty("db.user", "root").trim();
        this.password = properties.getProperty("db.password", ""); // niente trim (gli spazi possono farne parte)
    }

    public static DatabaseConfig load(File file) {
        Properties properties = new Properties();

        if (file.exists()) {
            try (Reader reader = openReader(file)) {
                properties.load(reader);
            } catch (IOException e) {
                throw new PersistenceException(
                    "Impossibile leggere il file di configurazione " + file.getAbsolutePath(), e);
            }
        }

        return new DatabaseConfig(properties);
    }

    //? Apre il file saltando l'eventuale BOM iniziale
    private static Reader openReader(File file) throws IOException {

        // PushbackReader permette di fare push back di un carattere già letto: leggo il primo e, se non è un BOM, lo restituisco al flusso come se non l'avessi mai toccato
        PushbackReader reader = new PushbackReader(
            new InputStreamReader(new FileInputStream(file), CHARSET), 1
        );

        try {
            int first = reader.read();
            if (first != -1 && first != BOM) {
                reader.unread(first);
            }
        } catch (IOException e) {
            reader.close();
            throw e;
        }
        return reader;
    }

    public String getStorage() {
        return this.storage;
    }

    //! Connection = interfaccia che rappresenta una sessione di connessione al db, con metodi per eseguire query e aggiornamenti
    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(buildUrl(), username, password);
    }

    // anatomia dell'URL JDBC: jdbc:mysql://host:porta/nomeDatabase?parametri
    //? useSSL=false -> disabilita SSL (altrimenti MySQL chiede un certificato)
    //? allowPublicKeyRetrieval=true -> permette di recuperare la chiave pubblica (serve con l'autenticazione caching_sha2_password di MySQL 8)
    //? serverTimezone=UTC -> evita warning di fuso orario (in alcuni casi viene rifiutata la connessione altrimenti)
    private String buildUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=UTC&characterEncoding=UTF-8";
    }

    @Override
    //! NOTE: la password non compare -> toString finisce nei messaggi d'errore mostrati all'utente
    public String toString() {
        return "storage=" + storage + ", url=" + buildUrl() + ", user=" + username;
    }
}
