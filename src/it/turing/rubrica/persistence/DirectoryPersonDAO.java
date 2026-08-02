package it.turing.rubrica.persistence;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FilenameFilter;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.Vector;

import it.turing.rubrica.model.Person;

/**
 * EXTRA 1: persistenza su cartella, 1 file di testo per ogni persona
 */

//! NOTE: i file si chiamano "001-Nome-Cognome.txt". La traccia proponeva "Persona1.txt" OPPURE "NOME-COGNOME.txt": uso entrambi insieme perché il progressivo risolve i due problemi del solo nome-cognome (inoltre distinzione ordinamento incrementale "puro" [come Person1, Person2] è weak [anche se volessi aggiungere ordinamento per nome in futuro])

public class DirectoryPersonDAO implements PersonDAO {

    public static final String DEFAULT_DIRECTORY_NAME = "informazioni";

    private static final String CHARSET = "UTF-8";
    private static final String EXTENSION = ".txt";

    // caratteri non ammessi nei nomi file su Windows/Linux (e gli spazi)
    private static final String ILLEGAL_CHARACTERS = "[\\\\/:*?\"<>|\\s]+";
    private static final String REPLACEMENT = "_";

    private final File directory;

    public DirectoryPersonDAO() {
        this(new File(DEFAULT_DIRECTORY_NAME));
    }

    public DirectoryPersonDAO(File directory) {
        this.directory = directory;
    }

    @Override
    public List<Person> findAll() {
        List<Person> people = new Vector<Person>();

        // cartella inesistente = rubrica vuota, esattamente come nel caso del file mancante (non errore)
        if (!directory.isDirectory()) {
            return people;
        }

        File[] files = directory.listFiles(new FilenameFilter() {
            @Override
            public boolean accept(File dir, String name) {
                // filtro solo per leggere txt (evitando eventuali file nascosti o .ini etc...)
                return name.toLowerCase().endsWith(EXTENSION);
            }
        });

        // listFiles ritorna null se il path non è una cartella leggibile
        if (files == null) {
            return people;
        }

        // ordine alfabetico = ordine di inserimento, perché il nome inizia col progressivo
        Arrays.sort(files);

        for (File file : files) {
            Person person = readPerson(file);
            if (person != null) {
                people.add(person);
            }
        }

        return people;
    }

    @Override
    public void saveAll(List<Person> people) {
        //! mkdirs crea non solo la cartella se non esiste, ma anche eventuali sottocartelle intermedie
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new PersistenceException(
                "Impossibile creare la cartella " + directory.getAbsolutePath()
            );
        }

        // prima cancello, poi riscrivo tutto: stessa filosofia del file singolo
        deleteExistingFiles();

        int progressive = 1;
        for (Person person : people) {
            File file = new File(directory, buildFileName(progressive, person));
            writePerson(person, file);
            progressive++;
        }
    }

    private Person readPerson(File file) {
        try (Scanner scanner = new Scanner(file, CHARSET)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    return PersonLineCodec.parse(line); // interessa solo la prima riga utile
                }
            }
            return null;
        } catch (FileNotFoundException e) {
            return null;
        }
    }

    private void writePerson(Person person, File file) {
        try (PrintStream out = new PrintStream(file, CHARSET)) {
            out.println(PersonLineCodec.format(person));
        } catch (FileNotFoundException e) {
            throw new PersistenceException(
                "Impossibile scrivere sul file " + file.getAbsolutePath(), e
            );
        } catch (UnsupportedEncodingException e) {
            throw new PersistenceException("Charset non supportato: " + CHARSET, e);
        }
    }

    //! NOTE: se una cancellazione fallisce lancio l'eccezione invece di ignorarla: un file rimasto indietro ricomparirebbe come persona fantasma al riavvio (bug fantasma problematico)
    private void deleteExistingFiles() {
        File[] files = directory.listFiles(new FilenameFilter() {
            @Override
            public boolean accept(File dir, String name) {
                return name.toLowerCase().endsWith(EXTENSION);
            }
        });

        if (files == null) {
            return;
        }

        for (File file : files) {
            if (!file.delete()) {
                throw new PersistenceException(
                    "Impossibile cancellare il file " + file.getAbsolutePath()
                );
            }
        }
    }

    private String buildFileName(int progressive, Person person) {
        String firstName = sanitize(person.getFirstName());
        String lastName = sanitize(person.getLastName());
        return String.format("%03d-%s-%s%s", Integer.valueOf(progressive), firstName, lastName, EXTENSION);
    }

    // toglie dal nome i caratteri che il filesystem non accetta
    private String sanitize(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "senzaNome";
        }
        return value.trim().replaceAll(ILLEGAL_CHARACTERS, REPLACEMENT);
    }
}
