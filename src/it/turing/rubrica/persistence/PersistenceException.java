package it.turing.rubrica.persistence;

/**
 * Errore non recuperabile dello strato di persistenza (file non scrivibile, disco pieno, permessi mancanti...)
 * Incapsula le eccezioni java.io in un tipo "di dominio", così strati superiori non devono conoscere java.io
 */

//! RuntimeException = scelgo eccezione unchecked perché la GUI (il chiamante del metodo) non può recuperare eccezione irrecuperabile, ma può solo mostrare un messaggio di errore all'utente (JOptionPane.showMessageDialog)
public class PersistenceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }

    //! NOTE (EXTRA 1): serve per errori che non hanno eccezione "sotto"
    //? esempio: File.mkdir() che restituisce false senza lanciare niente: ho un messaggio ma nessuna causa da incapsulare
    public PersistenceException(String message) {
        super(message);
    }

}

