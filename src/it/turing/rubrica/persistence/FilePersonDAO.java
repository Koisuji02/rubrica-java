package it.turing.rubrica.persistence;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Scanner;
import java.util.Vector;

import it.turing.rubrica.model.Person;

/**
 * Implementazione della persistenza su file di testo, con la codifica richiesta dalla traccia ("nome;cognome;indirizzo;telefono;eta")
 * Lettura con Scanner, scrittura con PrintStream, file individuato da File
 */
public class FilePersonDAO implements PersonDAO {

    // Nome di default del file dati (da traccia)
    public static final String DEFAULT_FILE_NAME = "informazioni.txt";

    // costanti per la gestione del file di testo
    private static final String SEPARATOR = ";";
    private static final String CHARSET = "UTF-8";
    private static final int FIELD_COUNT = 5;

    private final File file;

    /** Usa il file "informazioni.txt" */
    public FilePersonDAO() {
        this(new File(DEFAULT_FILE_NAME));
    }

    /** costruttore usato dai test per lavorare su file tmp */
    public FilePersonDAO(File file) {
        this.file = file;
    }

    //! implementazione dei metodi dell'interfaccia PersonDAO (versione file)

    @Override
    public List<Person> findAll() {

        // implementazione con Vector come richiesto dalla traccia (ma si poteva usare anche ArrayList)
        List<Person> people = new Vector<Person>();

        // se il file non esiste (primo avvio) non da errore: rubrica vuota
        if (!file.exists()) {
            return people;
        }

        try (Scanner scanner = new Scanner(file, CHARSET)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue; // salta righe vuote in coda al file
                }
                Person person = parseLine(line);
                if (person != null) {
                    people.add(person);
                }
            }
        } catch (FileNotFoundException e) {
            // file sparito tra controllo e apertura oppure non leggibile -> tratto come "nessun dato", senza bloccare l'avvio dell'applicazione (come da traccia)
            return new Vector<Person>();
        }

        return people;
    }

    @Override
    public void saveAll(List<Person> people) {
        // PrintStream in modalità "sovrascrivi": riscriviamo sempre l'intero file a partire dalla lista in memoria (single source of truth)
        try (PrintStream out = new PrintStream(file, CHARSET)) {
            for (Person person : people) {
                out.println(formatLine(person));
            }
        } catch (FileNotFoundException e) {
            throw new PersistenceException(
                    "Impossibile scrivere sul file " + file.getAbsolutePath(), e);
        } catch (UnsupportedEncodingException e) {
            throw new PersistenceException("Charset non supportato: " + CHARSET, e);
        }
    }

    // person -> riga
    private String formatLine(Person p) {
        return p.getFirstName() + SEPARATOR
                + p.getLastName() + SEPARATOR
                + p.getAddress() + SEPARATOR
                + p.getPhoneNumber() + SEPARATOR
                + p.getAge();
    }

    // riga -> person (return null se riga malformata)
    private Person parseLine(String line) {
        // splitto su ";" con limite -1 per non perdere eventuali campi vuoti finali
        String[] fields = line.split(SEPARATOR, -1);

        //! uso != e non <: una riga con PIÙ di 5 campi è ambigua quanto una con meno (non so quale campo conteneva il ";" in più), quindi la scarto invece di caricare dati potenzialmente sfasati
        if (fields.length != FIELD_COUNT) {
            return null; // riga corrotta (la ignoro, come da traccia -> evito crash totale)
        }

        int age = 0;
        try {
            age = Integer.parseInt(fields[4].trim());
        } catch (NumberFormatException e) {
            age = 0; // età non numerica su file (ignoro e metto 0, come da traccia)
        }

        return new Person(fields[0], fields[1], fields[2], fields[3], age);
    }
}
