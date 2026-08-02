package it.turing.rubrica.persistence;

import it.turing.rubrica.model.Person;

/**
 * Codifica/decodifica di una Person nella riga "nome;cognome;indirizzo;telefono;eta"
 */

//! NOTE (EXTRA 1): ho estratto qui format/parse perché ora il formato serve a DUE DAO (FilePersonDAO e DirectoryPersonDAO)
//? Prima era dentro FilePersonDAO: duplicarlo avrebbe significato due punti da aggiornare a ogni modifica del formato
//? La classe è package-private (nessun "public" davanti a class): la vedono solo i DAO su file, nessun altro strato del programma (sempre maggiore astrazione)

// final class per dire che non si può estendere (utility class statica)
final class PersonLineCodec {

    static final String SEPARATOR = ";";

    private static final int FIELD_COUNT = 5;

    // costruttore privato (classe di sole utility statiche, non ha senso istanziarla)
    private PersonLineCodec() {
    }

    // Person -> riga
    static String format(Person person) {
        return person.getFirstName() + SEPARATOR
                + person.getLastName() + SEPARATOR
                + person.getAddress() + SEPARATOR
                + person.getPhoneNumber() + SEPARATOR
                + person.getAge();
    }

    // riga -> Person (null se la riga di testo è malformata)
    static Person parse(String line) {
        String[] fields = line.split(SEPARATOR, -1);

        // riga malformata (non 5 campi)
        if (fields.length != FIELD_COUNT) {
            return null;
        }

        int age = 0; // default se non numero valido (come prima, evito crash inutili per age, non informazione core per rubrica)
        try {
            age = Integer.parseInt(fields[4].trim());
        } catch (NumberFormatException e) {
            age = 0;
        }

        return new Person(fields[0], fields[1], fields[2], fields[3], age);
    }
}
