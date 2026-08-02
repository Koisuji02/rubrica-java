package it.turing.rubrica.gui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;

import it.turing.rubrica.model.Person;

/**
 * Finestra editor-persona (per inserire i dati della persona da aggiungere/modificare)
 * 1 riga per campo, nomeCampo - valoreCampo (JLabel + JTextField) + i due bottoni salva/annulla (EXTRA 3: in una JToolBar)
 */

//? JDialog vs JFrame: entrambe sono finestre, ma un dialog è subordinato a un'altra finestra (il suo owner): gli sta sempre sopra, si minimizza insieme a lui e non compare come voce separata nella barra delle applicazioni. È esattamente ciò che chiede la traccia: "sopra la finestra principale deve apparire la finestra editor-persona"

//! NOTE: questo dialog è un modulo "puro": riceve una Person (o null) e restituisce una Person (o null se annullato) tramite getResult(). Chi lo apre (MainWindow) decide cosa farne; non conosce altro (nemmeno persistenza)
//? Vantaggio concreto in vista degli EXTRA: la stessa identica struttura verrà riusata per LoginDialog dell'EXTRA 2. Se invece qui chiamassi service.add(...), il dialog sarebbe incollato alla rubrica e non riusabile

public class PersonEditorDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final int TEXT_FIELD_COLUMNS = 20;
    private static final int MAX_AGE = 130;

    //! NOTE: il ';' è vietato nei campi perché è il separatore del file dati: se l'utente lo scrivesse dentro un indirizzo, al riavvio quella riga verrebbe letta come 6 campi e i dati risulterebbero sfasati
    //? Con l'EXTRA 5 (MySQL) questo vincolo non servirebbe più, ma il DAO su file resta disponibile, quindi il controllo resta (semplicemente rifiuta il ";")
    private static final String FORBIDDEN_CHARACTER = ";";

    //! NOTE: telefono = cifre, spazi e trattini, con al massimo un "+" iniziale per il prefisso internazionale
    //? regex: \\+? = un "+" facoltativo, [0-9] = prima cifra obbligatoria, [0-9 \\-]* = poi zero o più fra cifre, spazi e trattini
    private static final String PHONE_NUMBER_PATTERN = "\\+?[0-9][0-9 \\-]*";

    private final JTextField firstNameField = new JTextField(TEXT_FIELD_COLUMNS);
    private final JTextField lastNameField = new JTextField(TEXT_FIELD_COLUMNS);
    private final JTextField addressField = new JTextField(TEXT_FIELD_COLUMNS);
    private final JTextField phoneNumberField = new JTextField(TEXT_FIELD_COLUMNS);
    private final JTextField ageField = new JTextField(TEXT_FIELD_COLUMNS);

    private JButton saveButton;
    private JButton cancelButton;

    // risultato del dialog: null = l'utente ha annullato (o chiuso con la X)
    private Person result;

    /**
     * @param owner  la finestra sopra cui appare il dialog (serve per la modalità e per il centraggio)
     * @param person la persona da modificare o null per crearne una nuova
     */
    public PersonEditorDialog(Window owner, Person person) {
        //! solito operatore ternario condizione ? valoreSeVero : valoreSeFalso -> stesso dialog, titolo diverso nei due usi
        super(owner,
                person == null ? "Nuova persona" : "Modifica persona",
                ModalityType.APPLICATION_MODAL);

        // qui DISPOSE e non EXIT: la X deve chiudere solo questo dialog, non l'applicazione intera (quindi solo editor, non app)
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initLayout();

        // campi vuoti se person è null (bottone "nuovo"), valorizzati altrimenti (bottone "modifica")
        if (person != null) {
            fillFields(person);
        }

        pack();
        setResizable(false);
        setLocationRelativeTo(owner); // centrato su finestra principale
    }

    // Persona compilata dall'utente (o null se ha annullato)
    public Person getResult() {
        return result;
    }

    private void initLayout() {
        //? GridBagLayout: griglia a celle di dimensione libera, ogni componente porta i propri vincoli
        JPanel formPanel = new JPanel(new GridBagLayout());
        // EXTRA 3: margine inferiore uguale agli altri, perché sotto il form non c'è più il pannello bottoni
        formPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        addFormRow(formPanel, 0, "Nome", firstNameField);
        addFormRow(formPanel, 1, "Cognome", lastNameField);
        addFormRow(formPanel, 2, "Indirizzo", addressField);
        addFormRow(formPanel, 3, "Telefono", phoneNumberField);
        addFormRow(formPanel, 4, "Età", ageField);

        setLayout(new BorderLayout());
        //! EXTRA 3: la toolbar va in NORTH e il pannello bottoni in SOUTH sparisce
        add(createToolBar(), BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
    }

    /** Aggiunge una riga "etichetta : campo" alla griglia */
    private void addFormRow(JPanel panel, int row, String labelText, JTextField field) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0; // colonna "0"
        labelConstraints.gridy = row;  // riga "row"
        labelConstraints.anchor = GridBagConstraints.LINE_END;     // etichetta allineata a destra
        labelConstraints.insets = new Insets(4, 4, 4, 8);          // margini esterni: alto, sx, basso, dx
        panel.add(new JLabel(labelText + ":"), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1.0;  // lo spazio in più va ai campi
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;  // il campo si allarga fino a riempirlo
        fieldConstraints.insets = new Insets(4, 0, 4, 4);
        panel.add(field, fieldConstraints);
    }

    // come in MainWindow: creazione dei bottoni isolata, così la logica (onSave/onCancel) non è stata toccata
    private JToolBar createToolBar() {
        saveButton = createButton("Salva", AppIcons.create(AppIcons.Kind.SAVE),
                "Salva i dati della persona", new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        onSave();
                    }
                });

        cancelButton = createButton("Annulla", AppIcons.create(AppIcons.Kind.CANCEL),
                "Chiudi senza salvare", new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        onCancel();
                    }
                });

        // premendo INVIO in un qualunque campo si attiva "Salva"
        getRootPane().setDefaultButton(saveButton);

        //? ESC = Annulla. Il default button copre INVIO "gratis", per ESC serve invece registrare la scorciatoia a mano
        // WHEN_IN_FOCUSED_WINDOW = la scorciatoia vale ovunque nel dialog, non solo se il root pane ha il focus (altrimenti col cursore dentro un JTextField non funzionerebbe)
        getRootPane().registerKeyboardAction(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onCancel();
            }
        },
        KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), // 0 = nessun modificatore (no Ctrl/Alt/Shift)
        JComponent.WHEN_IN_FOCUSED_WINDOW);

        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false); // niente barra staccabile col trascinamento
        toolBar.setRollover(true);   // il bordo del bottone appare solo al passaggio del mouse
        toolBar.add(saveButton);
        toolBar.addSeparator();      // separa il salvataggio dall'annullamento
        toolBar.add(cancelButton);
        return toolBar;
    }

    // stessa utility di MainWindow: testo + icona + tooltip + listener
    private JButton createButton(String text, Icon icon, String tooltip, ActionListener listener) {
        JButton button = new JButton(text, icon);
        button.setToolTipText(tooltip);
        button.setFocusable(false); // i bottoni di una toolbar non entrano nel giro del TAB
        button.addActionListener(listener);
        return button;
    }

    // caso edit
    private void fillFields(Person person) {
        firstNameField.setText(person.getFirstName());
        lastNameField.setText(person.getLastName());
        addressField.setText(person.getAddress());
        phoneNumberField.setText(person.getPhoneNumber());
        ageField.setText(String.valueOf(person.getAge())); // int -> String
    }

    private void onSave() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String address = addressField.getText().trim();
        String phoneNumber = phoneNumberField.getText().trim();
        String ageText = ageField.getText().trim();

        //! NOTE: qui la validazione è SEVERA (blocco il salvataggio), mentre in FilePersonDAO.parseLine è TOLLERANTE (ovvero riga corrotta = la salto). Non è un'incoerenza: sull'input dell'utente posso chiedere di correggere, su un file già scritto no e in quel caso l'unica alternativa sarebbe non far partire il programma
        if (firstName.isEmpty()) {
            showValidationError("Il nome è obbligatorio.", firstNameField);
            return;
        }
        if (lastName.isEmpty()) {
            showValidationError("Il cognome è obbligatorio.", lastNameField);
            return;
        }
        // il telefono è obbligatorio: una rubrica con una riga senza numero non serve a niente
        if (phoneNumber.isEmpty()) {
            showValidationError("Il telefono è obbligatorio.", phoneNumberField);
            return;
        }
        if (!phoneNumber.matches(PHONE_NUMBER_PATTERN)) {
            showValidationError("Il telefono può contenere solo cifre, con un eventuale '+' iniziale, spazi e '-'.",
                    phoneNumberField);
            return;
        }
        if (containsForbiddenCharacter(firstName, lastName, address, phoneNumber)) {
            showValidationError("Il carattere '" + FORBIDDEN_CHARACTER
                    + "' non è ammesso: separa i campi nel file dati.", firstNameField);
            return;
        }

        // età facoltativa: campo vuoto = 0
        int age = 0;
        if (!ageText.isEmpty()) {
            try {
                age = Integer.parseInt(ageText);
            } catch (NumberFormatException e) {
                showValidationError("L'età deve essere un numero intero.", ageField);
                return;
            }
            if (age < 0 || age > MAX_AGE) {
                showValidationError("L'età deve essere compresa fra 0 e " + MAX_AGE + ".", ageField);
                return;
            }
        }

        //! NOTE: costruisco una Person NUOVA invece di modificare quella ricevuta. Così, se l'utente annulla a metà, l'oggetto in rubrica non è stato toccato, e il rollback di AddressBookService.persist() ha davvero qualcosa a cui tornare
        result = new Person(firstName, lastName, address, phoneNumber, age);
        dispose(); // dispose chiude il dialog e libera le risorse
    }

    private void onCancel() {
        result = null;
        dispose();
    }

    //? varargs (String...): il metodo accetta n variabile di stringhe (in questo caso i campi da controllare)
    private boolean containsForbiddenCharacter(String... values) {
        for (String value : values) {
            if (value.contains(FORBIDDEN_CHARACTER)) {
                return true;
            }
        }
        return false;
    }

    private void showValidationError(String message, JTextField fieldToFocus) {
        JOptionPane.showMessageDialog(this, message, "Dati non validi", JOptionPane.WARNING_MESSAGE);
        fieldToFocus.requestFocusInWindow(); // il cursore torna sul campo sbagliato
    }
}
