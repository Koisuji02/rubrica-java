package it.turing.rubrica;

import java.io.File;

import it.turing.rubrica.gui.PersonTableModel;
import it.turing.rubrica.model.Person;
import it.turing.rubrica.persistence.FilePersonDAO;
import it.turing.rubrica.service.AddressBookService;

public class ServiceSmokeTest {

    public static void main(String[] args) {
        // uso un file dedicato al test, per non sporcare informazioni.txt
        File file = new File("test-rubrica.txt");
        file.delete(); // si parte sempre da rubrica inesistente

        AddressBookService service = new AddressBookService(new FilePersonDAO(file));
        service.load();
        System.out.println("Avvio senza file -> persone: " + service.count());

        service.add(new Person("Steve", "Jobs", "via Cupertino 13", "0612344", 56));
        service.add(new Person("Bill", "Gates", "via Redmond 10", "06688989", 60));
        service.add(new Person("Babbo", "Natale", "via del Polo Nord", "00000111", 99));
        System.out.println("Dopo 3 add -> persone: " + service.count());

        // caso di test 3 della traccia: elimino quella di mezzo
        service.remove(1);

        // ...e modifico l'ultima della lista
        int lastIndex = service.count() - 1;
        Person last = service.get(lastIndex);
        Person edited = new Person(last.getFirstName(), "Natale-Modificato",
                last.getAddress(), "999999", 100);
        service.update(lastIndex, edited);

        printTable(service);

        // caso di test 4: simulo chiusura e riapertura del programma
        AddressBookService afterRestart = new AddressBookService(new FilePersonDAO(file));
        afterRestart.load();
        System.out.println("Dopo riavvio -> persone: " + afterRestart.count());
        printTable(afterRestart);
    }

    /** Stampa a console esattamente cio' che finira' nella JTable */
    private static void printTable(AddressBookService service) {
        PersonTableModel model = new PersonTableModel(service);

        StringBuilder header = new StringBuilder();
        for (int column = 0; column < model.getColumnCount(); column++) {
            header.append(model.getColumnName(column)).append(" | ");
        }
        System.out.println(header);

        for (int row = 0; row < model.getRowCount(); row++) {
            StringBuilder line = new StringBuilder();
            for (int column = 0; column < model.getColumnCount(); column++) {
                line.append(model.getValueAt(row, column)).append(" | ");
            }
            System.out.println(line);
        }
    }
}
