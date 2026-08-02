package it.turing.rubrica.persistence;

import java.util.List;
import it.turing.rubrica.model.Person;

//! NOTE: uso interface per il DAO perché così posso avere più implementazioni (file e per EXTRA il db MySQL) senza cambiare il codice che usa il DAO (un "contratto puro") [metodi infatti sono tutti abstract, senza implementazione]
/**
 * DAO = Data Access Object (oggetto usato per accedere ai dati, nascondendo a tutti gli altri "dove" stanno)
 */
public interface PersonDAO {

    /**
     * Legge tutte le persone dalla sorgente dati.
     * Se la sorgente non esiste ancora, restituisce una lista vuota (nessun errore -> richiesto dalla traccia)
     */
    List<Person> findAll();

    /** Riscrive l'intera sorgente dati con la lista passata */
    void saveAll(List<Person> people);
}
