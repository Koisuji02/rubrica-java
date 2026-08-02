package it.turing.rubrica;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import it.turing.rubrica.gui.LoginDialog;
import it.turing.rubrica.gui.MainWindow;
import it.turing.rubrica.model.User;
import it.turing.rubrica.persistence.DAOFactory;
import it.turing.rubrica.persistence.PersistenceException;
import it.turing.rubrica.service.AddressBookService;
import it.turing.rubrica.service.AuthenticationService;

/**
 * Ingress point dell'app: unico posto dove gli strati vengono "montati" insieme: qui si decide quale implementazione di PersonDAO usare e si costruisce la MainWindow
 */

//! NOTE:
//! - mount degli strati solo qui (composition root): è l'unico file che è cambiato a OGNI extra, mentre service, GUI e model non hanno mai saputo che esistessero cartelle, login o MySQL
//! - EXTRA 5 (MySQL): la scelta della persistenza non è più scritta nel codice ma delegata alla DAOFactory, che legge credenziali_database.properties
//? Senza questa regola avrei potuto fare "new FilePersonDAO()" dentro AddressBookService, ma poi ogni cambio di persistenza mi costringerebbe a toccare lo strato logico

public class Main {

    public static void main(String[] args) {
        //! NOTE: tutto il codice Swing deve girare sull'EDT (Event Dispatch Thread) non sul thread main (perchè Swing non è thread-safe, quindi evitare di toccare con 2 thread lo stesso oggetto Swing)
        // uso lambda qui per semplicità, ma si poteva fare anche con new Runnable() { public void run() { ... } }
        SwingUtilities.invokeLater(() -> startApplication());
    }

    private static void startApplication() {
        applySystemLookAndFeel();

        //! EXTRA 5: legge credenziali_database.properties (se il file manca -> storage=file, quindi il jar resta eseguibile da solo)
        DAOFactory daoFactory = DAOFactory.fromDefaultConfig();

        AddressBookService service = new AddressBookService(daoFactory.createPersonDAO());

        //! EXTRA 2: gli utenti hanno il loro DAO e il loro service, separati da quelli della rubrica
        AuthenticationService authenticationService = new AuthenticationService(daoFactory.createUserDAO());

        try {
            // senza questo, al primo avvio non esisterebbe nessun utente e nessuno potrebbe entrare
            authenticationService.ensureDefaultUser();
            service.load();
        } catch (PersistenceException e) {
            //! NOTE (EXTRA 5): con il DAO su file questo catch non scatta mai perchè file mancante -> rubrica vuota, non è un errore. Con MySQL invece è il caso "database non raggiungibile"
            //? mostro anche la configurazione usata (senza password): chi installa capisce subito se ha sbagliato host, porta o nome del database
            JOptionPane.showMessageDialog(null,
                    "Impossibile avviare la rubrica:\n" + e.getMessage()
                            + "\n\nConfigurazione: " + daoFactory.getConfig(),
                    "Errore di avvio", JOptionPane.ERROR_MESSAGE);
            return; // senza dati non ha senso proseguire
        }

        //! NOTE (EXTRA 2: login): il login è modale, quindi setVisible(true) blocca qui. La MainWindow non viene nemmeno COSTRUITA finché l'autenticazione non riesce
        //? è il motivo per cui MainWindow non si mostra da sola nel proprio costruttore: è il Main a decidere quando/se mostrarla
        LoginDialog loginDialog = new LoginDialog(null, authenticationService);
        loginDialog.setVisible(true);

        User user = loginDialog.getResult();
        if (user == null) {
            // login chiuso senza autenticarsi: non resta nessuna finestra aperta e la JVM termina da sola
            return;
        }

        MainWindow mainWindow = new MainWindow(service, user);
        mainWindow.setVisible(true);
    }

    // Aspetto nativo del sistema operativo al posto del look and feel di default (pura estetica)
    private static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // look and feel di sistema non disponibile: si prosegue con quello di default
            //? catch (Exception) copre in un colpo le 4 eccezioni checked dichiarate da setLookAndFeel; l'alternativa sarebbe il multi-catch "catch (ClassNotFoundException | InstantiationException | ...)"
        }
    }
}
