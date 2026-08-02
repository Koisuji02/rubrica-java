package it.turing.rubrica.gui;

import javax.swing.table.AbstractTableModel;

import it.turing.rubrica.model.Person;
import it.turing.rubrica.service.AddressBookService;

/**
 * Adapter fra la lista di Person e la JTable
 * La JTable non sa cos'è una Person: chiede a questo modello quante righe ci sono e cosa mettere in ogni cella (quindi qui non si modificano dati, si legge soltanto: la sorgente resta AddressBookService)
 */

//! Swing è Model View Controller (MVC): la JTable è la View, il PersonTableModel è il Model e il controller è la finestra principale (MainFrame) che gestisce gli eventi della JTable e della finestra editor-persona [flusso: JTable -[chiede]-> PersonTableModel -[chiede]-> AddressBookService -> List<Person> ]

//! AbstractTableModel è una classe astratta in swing che implementa TableModel e fornisce implementazioni di default per i metodi (così non devo implementare tutti i metodi di TableModel)

public class PersonTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    // la traccia chiede solo queste 3 colonne nella JTable
    private static final String[] COLUMN_NAMES = { "Nome", "Cognome", "Telefono" };

    private static final int COLUMN_FIRST_NAME = 0;
    private static final int COLUMN_LAST_NAME = 1;
    private static final int COLUMN_PHONE_NUMBER = 2;

    private final AddressBookService service;

    // anche qui passo il service dall'esterno perchè non voglio che la JTable sappia vengono salvati i dati (deve solo leggere i dati da AddressBookService)
    public PersonTableModel(AddressBookService service) {
        this.service = service;
    }

    @Override
    public int getRowCount() {
        return service.count();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_NAMES.length;
    }

    @Override
    public String getColumnName(int columnIndex) {
        return COLUMN_NAMES[columnIndex];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Person person = service.get(rowIndex);
        switch (columnIndex) {
            case COLUMN_FIRST_NAME:
                return person.getFirstName();
            case COLUMN_LAST_NAME:
                return person.getLastName();
            case COLUMN_PHONE_NUMBER:
                return person.getPhoneNumber();
            default:
                return null;
        }
    }
    
    
    // uso wildcard per poter restituire qualsiasi tipo di classe (String, Integer, Double, ecc.) e non solo String
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return String.class;
    }

    // Le celle non sono editabili direttamente, ma si modifica solo dalla finestra editor-persona, quindi return false
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    // Da chiamare dopo ogni inserimento/modifica/eliminazione per ridisegnare la tabella (sempre discorso MVC)
    public void refresh() {
        fireTableDataChanged();
    }
}
