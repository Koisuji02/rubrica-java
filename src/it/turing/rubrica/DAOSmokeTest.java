package it.turing.rubrica;

import java.util.List;
import java.util.Vector;

import it.turing.rubrica.model.Person;
import it.turing.rubrica.persistence.FilePersonDAO;
import it.turing.rubrica.persistence.PersonDAO;

public class DAOSmokeTest {

    public static void main(String[] args) {
        PersonDAO dao = new FilePersonDAO();

        List<Person> people = new Vector<Person>();
        people.add(new Person("Steve", "Jobs", "via Cupertino 13", "0612344", 56));
        people.add(new Person("Babbo", "Natale", "via del Polo Nord", "00000111", 99));

        dao.saveAll(people);

        List<Person> reloaded = dao.findAll();
        System.out.println("Persone rilette dal file: " + reloaded.size());
        for (Person p : reloaded) {
            System.out.println(p + " | " + p.getAddress()
                    + " | " + p.getPhoneNumber() + " | eta " + p.getAge());
        }
    }
}
