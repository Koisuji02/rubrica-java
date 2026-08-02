package it.turing.rubrica.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import it.turing.rubrica.model.Person;
import it.turing.rubrica.persistence.PersistenceException;
import it.turing.rubrica.service.AddressBookService;

/**
 * Finestra principale: JTable con nome, cognome e telefono di ogni persona + i 3 bottoni nuovo / modifica / elimina
 * Fa da "controller": raccoglie i click, chiede al service di modificare i dati e dice al table model di ridisegnarsi (nessuna logica di dati vive qui -> MVC)
 */

//! JFrame è il contenitore principale di una finestra Swing. Contiene la barra del titolo, i bordi, il pulsante di chiusura e il content pane dove si mettono i componenti Swing (JTable, JButton...)

public class MainWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    private final AddressBookService service;
    private final PersonTableModel tableModel;
    private final JTable personTable;

    private JButton newButton;
    private JButton editButton;
    private JButton deleteButton;

    //! NOTE (EXTRA 2 - login): quando ci sarà l'utente loggato, il costruttore prendera' anche lo User per mostrarlo nel titolo (es. "Rubrica - utente: Pippo")
    public MainWindow(AddressBookService service) {
        this.service = service;
        this.tableModel = new PersonTableModel(service);
        this.personTable = new JTable(this.tableModel);

        setTitle("Rubrica");
        // evito HIDE_ON_CLOSE perchè voglio che, se clicco X, la finestra principale chiuda l'applicazione (EXIT_ON_CLOSE) e non solo la finestra (HIDE_ON_CLOSE)
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(640, 420);
        setLocationRelativeTo(null); // finestra centrata sullo schermo

        initLayout();
    }

    private void initLayout() {
        // la traccia parla sempre di 1 persona selezionata per volta
        personTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        personTable.setFillsViewportHeight(true);
        personTable.setRowHeight(24);

        //? BorderLayout: 5 aree (NORTH, SOUTH, EAST, WEST, CENTER). Qui la tabella al centro e i bottoni in basso. Se aggiungessi un menu in alto sarebbe NORTH, se aggiungessi una barra laterale sarebbe EAST o WEST
        setLayout(new BorderLayout());
        add(new JScrollPane(personTable), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    //! NOTE (EXTRA 3 - JToolbar): tengo la creazione dei bottoni isolata in createButtonPanel() + createButton(). In questo modo, per passare alla toolbar bastera' sostituire il JPanel con un JToolBar e aggiungere le icone dentro createButton(), senza toccare una sola riga della logica dei bottoni (onNew/onEdit/onDelete)
    //? Senza l'EXTRA 3 avrei potuto scrivere i 3 new JButton direttamente dentro initLayout()
    private JPanel createButtonPanel() {

        // creo i bottoni e assegno il listener ai metodi per ogni bottone
        newButton = createButton("Nuovo", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onNew();
            }
        });

        editButton = createButton("Modifica", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onEdit();
            }
        });

        deleteButton = createButton("Elimina", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onDelete();
            }
        });

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.add(newButton);
        panel.add(editButton);
        panel.add(deleteButton);
        return panel;
    }

    // creazione di bottone semplice con testo e listener (creo utility per evitare di ripetere 3 volte lo stesso codice sopra)
    private JButton createButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        return button;
    }

    // GESTIONE DEI 3 BOTTONI (i 3 metodi)

    private void onNew() {
        // nessuna persona esistente: l'editor si aprira' con i campi vuoti
        openEditor(null, -1);
    }

    private void onEdit() {
        int modelRow = getSelectedModelRow();
        if (modelRow < 0) {
            showSelectionWarning("modificare");
            return;
        }
        openEditor(service.get(modelRow), modelRow);
    }

    private void onDelete() {
        int modelRow = getSelectedModelRow();
        if (modelRow < 0) {
            showSelectionWarning("eliminare");
            return;
        }

        Person person = service.get(modelRow);
        //? showConfirmDialog: dialog con 2 bottoni (SI/NO) per confermare un'azione. Restituisce l'opzione scelta dall'utente (YES_OPTION = 0, NO_OPTION = 1, CANCEL_OPTION = 2, CLOSED_OPTION = -1)
        int choice = JOptionPane.showConfirmDialog(this,
                "Eliminare la persona " + person.getFullName() + "?",
                "Conferma eliminazione",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        // chi chiude la finestra col tasto X restituisce CLOSED_OPTION e deve valere come un NO
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.remove(modelRow);
            tableModel.refresh();
        } catch (PersistenceException e) {
            showPersistenceError(e);
        }
    }

    // UTILITIES

    //! NOTE: converto l'indice di VISTA in indice di MODELLO -> oggi coincidono perchè la tabella non ha ordinamento (ma se domani aggiungessi ordinamento cliccando su intestazione, non coinciderebbero più)
    private int getSelectedModelRow() {
        int viewRow = personTable.getSelectedRow();
        if (viewRow < 0) {
            return -1; // -1 = nessuna riga selezionata (convenzione di JTable)
        }
        return personTable.convertRowIndexToModel(viewRow);
    }

    private void showSelectionWarning(String action) {
        JOptionPane.showMessageDialog(this,
                "Per " + action + " una persona è necessario selezionarla prima nella tabella.",
                "Nessuna persona selezionata",
                JOptionPane.WARNING_MESSAGE);
    }

    private void showPersistenceError(PersistenceException e) {
        JOptionPane.showMessageDialog(this,
                "Salvataggio non riuscito:\n" + e.getMessage(),
                "Errore di salvataggio",
                JOptionPane.ERROR_MESSAGE);
    }

    //! NOTE: è MainWindow (il controller) a decidere se aggiungere o aggiornare, in base a modelRow: -1 arriva da onNew(), un indice >= 0 arriva da onEdit(). Il dialog non lo sa e non deve saperlo
    private void openEditor(Person person, int modelRow) {
        PersonEditorDialog dialog = new PersonEditorDialog(this, person);

        //? il dialog è modale: setVisible(true) BLOCCA qui finché l'utente non chiude la finestra. La riga successiva viene eseguita solo dopo il salva/annulla, quindi il risultato è già pronto
        dialog.setVisible(true);

        Person edited = dialog.getResult();
        if (edited == null) {
            return; // annulla o X -> non deve accadere nulla
        }

        try {
            if (modelRow < 0) {
                service.add(edited);
            } else {
                service.update(modelRow, edited);
            }
            tableModel.refresh();
        } catch (PersistenceException e) {
            showPersistenceError(e);
        }
    }
}
