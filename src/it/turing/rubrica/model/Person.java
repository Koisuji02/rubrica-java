package it.turing.rubrica.model;

//! NOTE:
//! - non metto qui il metodo che trasforma Person in formato da file, per "Single Responsibility Principle" (la classe Person non deve sapere nulla di come viene salvata su file, deve solo rappresentare una persona; in questo modo cambiando layer di persistenza non devo cambiare Person)
//! - non uso un campo id perchè il formato della traccia richiede 5 campi ed inoltre nel MySQL sarà presente come AUTO_INCREMENT (quindi non legato al modello ma al layer di persistenza)

/**
 * Person = contatto in rubrica
 */
public class Person {

    private String firstName;
    private String lastName;
    private String address;
    private String phoneNumber;
    private int age;

    /** Costruttore vuoto (usato quando l'utente crea da zero) */
    public Person() {
    }

    /** Costruttore completo (per caricare i dati dal file) */
    public Person(String firstName, String lastName, String address, String phoneNumber, int age) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.age = age;
    }

    /**
     * Getter e setter per tutti i campi della persona
     */

    public String getFirstName() {
        return this.firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return this.lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhoneNumber() {
        return this.phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public int getAge() {
        return this.age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    /**
     * Nome e cognome insieme (per il messaggio di conferma "Eliminare la persona NOME COGNOME?")
     */
    public String getFullName() {
        return this.firstName + " " + this.lastName;
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
