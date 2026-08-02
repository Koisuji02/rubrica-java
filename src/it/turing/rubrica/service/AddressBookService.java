package it.turing.rubrica.service;

import java.util.Collections;
import java.util.List;
import java.util.Vector;

import it.turing.rubrica.model.Person;
import it.turing.rubrica.persistence.PersistenceException;
import it.turing.rubrica.persistence.PersonDAO;

/**
 * Strato logico -> tiene in memoria la lista delle persone e garantisce che ogni modifica finisca subito sulla sorgente dati
 * Non conosce Swing e non conosce i file: parla solo con l'interfaccia PersonDAO
 */

public class AddressBookService {

    private final PersonDAO personDAO;

    // lista in memoria = SSOT (single source of truth) per la GUI (Vector come suggerito dalla traccia, dichiarata come List)
    private final List<Person> people = new Vector<Person>();

    //! non costruisco qui il DAO ma lo passo dall'esterno perchè con il MySQL basta cambiare una riga in Main e non qui (tengo separato astrazione)
    public AddressBookService(PersonDAO personDAO) {
        this.personDAO = personDAO;
    }

    // Carica la rubrica dalla sorgente dati (da chiamare all'avvio)
    public void load() {
        people.clear();
        people.addAll(personDAO.findAll());
    }

    public int count() {
        return people.size();
    }

    public Person get(int index) {
        return people.get(index);
    }

    // get della lista di persone (non modificabile) per la GUI
    //! è una vista non una copia, quindi se lista interna cambia, cambia anche la vista (ma non si può modificare la vista, quindi solo la scrittura è bloccata)
    public List<Person> getAll() {
        return Collections.unmodifiableList(people);
    }

    public void add(Person person) {
        List<Person> snapshot = new Vector<Person>(people);
        people.add(person);
        persist(snapshot);
    }

    public void update(int index, Person person) {
        List<Person> snapshot = new Vector<Person>(people);
        people.set(index, person);
        persist(snapshot);
    }

    public void remove(int index) {
        List<Person> snapshot = new Vector<Person>(people);
        people.remove(index);
        persist(snapshot);
    }

    /**
     * salva lista su sorgente dati
     * - se il salvataggio fallisce (es. per disco pieno o permessi insufficienti), riporta la memoria allo stato precedente: così tabella e file non divergono mai (consistency) e l'eccezione risale alla GUI che avviserà l'utente
     */
    private void persist(List<Person> snapshot) {
        try {
            personDAO.saveAll(people);
        } catch (PersistenceException e) {
            people.clear();
            people.addAll(snapshot);
            //! non è il service a decidere cosa fare con l'eccezione, ma la GUI che sa come avvisare l'utente (è MainWindow che sa come fare un JOptionPane.showMessageDialog)
            throw e;
        }
    }
}
