package it.turing.rubrica.persistence;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Scanner;
import java.util.Vector;

import it.turing.rubrica.model.User;

/**
 * EXTRA 2: utenti su file di testo, codifica "username;hashPassword"
 */

//? Non riuso PersonLineCodec: i campi sono 2 e diversi. Fondere le due codifiche in una classe "generica" costerebbe più complessità di quanta ne risparmi, pertanto faccio 2 classi separate (ma con la stessa struttura)
public class FileUserDAO implements UserDAO {

    public static final String DEFAULT_FILE_NAME = "utenti.txt";

    private static final String SEPARATOR = ";";
    private static final String CHARSET = "UTF-8";
    private static final int FIELD_COUNT = 2;

    private final File file;

    public FileUserDAO() {
        this(new File(DEFAULT_FILE_NAME));
    }

    public FileUserDAO(File file) {
        this.file = file;
    }

    @Override
    public List<User> findAll() {
        List<User> users = new Vector<User>();

        if (!file.exists()) {
            return users;
        }

        try (Scanner scanner = new Scanner(file, CHARSET)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] fields = line.split(SEPARATOR, -1);
                if (fields.length != FIELD_COUNT) {
                    continue;
                }
                users.add(new User(fields[0], fields[1]));
            }
        } catch (FileNotFoundException e) {
            return new Vector<User>();
        }

        return users;
    }

    @Override
    public void saveAll(List<User> users) {
        try (PrintStream out = new PrintStream(file, CHARSET)) {
            for (User user : users) {
                out.println(user.getUsername() + SEPARATOR + user.getPasswordHash());
            }
        } catch (FileNotFoundException e) {
            throw new PersistenceException(
                "Impossibile scrivere sul file " + file.getAbsolutePath(), e
            );
        } catch (UnsupportedEncodingException e) {
            throw new PersistenceException("Charset non supportato: " + CHARSET, e);
        }
    }
}
