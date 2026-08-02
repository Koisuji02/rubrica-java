package it.turing.rubrica.service;

import java.util.List;
import java.util.Vector;

import it.turing.rubrica.model.User;
import it.turing.rubrica.persistence.UserDAO;

/**
 * EXTRA 2: verifica delle credenziali di accesso (authN service)
 */
public class AuthenticationService {

    public static final String DEFAULT_USERNAME = "admin";
    public static final String DEFAULT_PASSWORD = "admin";

    private final UserDAO userDAO;

    public AuthenticationService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    // startup senza users: senza questo metodo, al primo avvio non avremmo nessun utente su file, quindi nessuno può entrare e non esiste una schermata di registrazione 
    public void ensureDefaultUser() {
        List<User> users = userDAO.findAll();
        if (!users.isEmpty()) {
            return;
        }

        List<User> defaultUsers = new Vector<User>();
        defaultUsers.add(new User(DEFAULT_USERNAME, PasswordHasher.hash(DEFAULT_PASSWORD)));
        userDAO.saveAll(defaultUsers);
    }


    // return utente autenticato (o null se credenziali non sono valide)
    public User authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        // confronto hash contro hash: la password plaintext non lascia mai questo metodo (ignoriamo salting per semplicità)
        String hash = PasswordHasher.hash(password);

        for (User user : userDAO.findAll()) {
            if (user.getUsername().equals(username) && user.getPasswordHash().equals(hash)) {
                return user;
            }
        }

        return null;
    }
}
