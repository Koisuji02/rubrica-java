package it.turing.rubrica;

import java.io.File;
import java.util.List;
import java.util.Vector;

import it.turing.rubrica.model.Person;
import it.turing.rubrica.model.User;
import it.turing.rubrica.persistence.DatabaseConfig;
import it.turing.rubrica.persistence.MySqlPersonDAO;
import it.turing.rubrica.persistence.MySqlUserDAO;
import it.turing.rubrica.persistence.PersistenceException;
import it.turing.rubrica.service.AuthenticationService;
import it.turing.rubrica.service.PasswordHasher;

/**
 * Smoke test HEADLESS del percorso MySQL: esercita gli stessi DAO/JDBC che usa la GUI,
 * ma senza aprire finestre, cosi' e' automatizzabile.
 *
 * Uso:  java -cp "build/classes;lib/mysql-connector-j-8.4.0.jar" \
 *            it.turing.rubrica.MySqlSmokeTest <good.properties> <bad.properties>
 *
 * Escluso dal jar di consegna (build.ps1 salta *SmokeTest.java).
 */
public class MySqlSmokeTest {

    private static int failures = 0;

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Uso: MySqlSmokeTest <good.properties> [bad.properties]");
            System.exit(2);
        }

        DatabaseConfig good = DatabaseConfig.load(new File(args[0]));
        System.out.println("Config: " + good);
        System.out.println("----------------------------------------------------");

        MySqlUserDAO userDAO = new MySqlUserDAO(good);
        MySqlPersonDAO personDAO = new MySqlPersonDAO(good);

        // 1) l'utente admin arriva dallo schema SQL
        List<User> users = userDAO.findAll();
        check("utenti letti dal DB", users.size() >= 1);
        boolean adminFound = false;
        String expectedHash = PasswordHasher.hash("admin");
        for (User u : users) {
            if ("admin".equals(u.getUsername())) {
                adminFound = true;
                check("hash di admin == SHA-256(\"admin\")", expectedHash.equals(u.getPasswordHash()));
            }
        }
        check("utente 'admin' presente", adminFound);

        // 2) autenticazione tramite lo stesso service della GUI
        AuthenticationService auth = new AuthenticationService(userDAO);
        check("login admin/admin OK",  auth.authenticate("admin", "admin") != null);
        check("login admin/sbagliata KO", auth.authenticate("admin", "sbagliata") == null);

        // 3) scrittura/rilettura persone, inclusi accenti (verifica utf8mb4 + characterEncoding)
        List<Person> people = new Vector<Person>();
        people.add(new Person("Steve", "Jobs", "via Cupertino 13", "0612344", 56));
        people.add(new Person("Niccolò", "Percaccionì", "città di Nuòro", "3331122", 30));
        people.add(new Person("Babbo", "Natale", "via del Polo Nord", "00000111", 99));
        personDAO.saveAll(people);

        List<Person> reloaded = personDAO.findAll();
        check("3 persone rilette dal DB", reloaded.size() == 3);
        System.out.println("   -> " + describe(reloaded));

        boolean accentiOk = false;
        for (Person p : reloaded) {
            if (p.getAddress() != null && p.getAddress().contains("Nuòro")) {
                accentiOk = true;
            }
        }
        check("accenti integri dopo il round-trip (utf8mb4)", accentiOk);

        // 4) DELETE+INSERT: risalvo con una sola persona, il DB deve riflettere esattamente quello
        List<Person> one = new Vector<Person>();
        one.add(new Person("Solo", "Rimasto", "via Unica 1", "000", 1));
        personDAO.saveAll(one);
        check("saveAll sostituisce l'intero contenuto (ora 1 persona)", personDAO.findAll().size() == 1);

        // 5) credenziali sbagliate -> PersistenceException (non uno stack trace grezzo)
        if (args.length >= 2) {
            DatabaseConfig bad = DatabaseConfig.load(new File(args[1]));
            boolean wrapped = false;
            try {
                new MySqlUserDAO(bad).findAll();
            } catch (PersistenceException e) {
                wrapped = true; // atteso: SQLException tradotta in PersistenceException
            } catch (RuntimeException e) {
                System.out.println("   ! eccezione inattesa: " + e);
            }
            check("password errata -> PersistenceException", wrapped);
        }

        System.out.println("----------------------------------------------------");
        if (failures == 0) {
            System.out.println("TUTTI I TEST MYSQL SUPERATI");
            System.exit(0);
        } else {
            System.out.println(failures + " TEST FALLITI");
            System.exit(1);
        }
    }

    private static void check(String label, boolean ok) {
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + label);
        if (!ok) {
            failures++;
        }
    }

    private static String describe(List<Person> people) {
        StringBuilder sb = new StringBuilder();
        for (Person p : people) {
            sb.append(p.getFullName()).append(" (").append(p.getAge()).append("), ");
        }
        return sb.toString();
    }
}
