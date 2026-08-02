package it.turing.rubrica.model;

/**
 * EXTRA 2: utente che accede al software
 */

//! NOTE: il campo si chiama passwordHash e non password perché non conserviamo mai la password in chiaro (vedi PasswordHasher)

public class User {

    private String username;
    private String passwordHash;

    public User() {
    }

    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return this.passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    @Override
    public String toString() {
        return this.username;
    }
}
