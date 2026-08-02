# Rubrica

Rubrica telefonica desktop in **Java + Swing**, con persistenza configurabile su file o su **MySQL** (JDBC).

Progetto per la selezione Turing (traccia *Progetto Rubrica*, requisiti base + tutte le 5 evoluzioni EXTRA).

---

## Avvio rapido (nessuna installazione)

Serve solo una **JVM 8 o superiore**. Doppio click su `Rubrica.jar`, oppure da terminale:

```bash
java -jar Rubrica.jar
```

Credenziali iniziali: **admin / admin** (l'utente viene creato in automatico al primo avvio).

> Il pacchetto è consegnato con `storage=mysql` (vedi sotto). Per provarlo **subito, senza installare MySQL**,
> apri `credenziali_database.properties`, metti `storage=file`, salva e riapri: la rubrica salva su
> `informazioni.txt` senza alcun setup.

---

## Funzionalità

- Elenco contatti in una `JTable` (nome, cognome, telefono)
- **Nuovo / Modifica / Elimina** con finestra editor e conferme (`JOptionPane`)
- Login utente con finestra dedicata (password mai in chiaro: hash SHA-256)
- Toolbar con icone
- Persistenza automatica a ogni operazione
- Persistenza intercambiabile: **file**, **cartella**, **MySQL** — senza toccare logica né GUI

Evoluzioni EXTRA della traccia, tutte implementate: (1) salvataggio a cartella · (2) utenti + login ·
(3) toolbar con icone · (4) versionamento Git · (5) salvataggio su MySQL via JDBC.

---

## Persistenza configurabile

Il file `credenziali_database.properties` decide dove finiscono i dati:

| `storage`   | Dove salva                                            | Installazione |
|-------------|-------------------------------------------------------|:-------------:|
| `file`      | `informazioni.txt`, 1 riga per persona                | nessuna       |
| `directory` | cartella `informazioni/`, 1 file per persona          | nessuna       |
| `mysql`     | database MySQL (vedi `schema_database.sql`)            | MySQL         |

Se il file manca o `storage` ha un valore sconosciuto, si usa `file`: il jar resta sempre eseguibile.

> I dati **non migrano** cambiando modalità: ogni sorgente ha i suoi dati. Passando da una all'altra la
> rubrica appare vuota perché sta leggendo da un posto diverso — è atteso, non un bug.

---

## Uso con MySQL (come da traccia)

Sequenza per chi prova l'applicazione:

1. **Decomprimere** l'archivio.
2. **Avviare un MySQL** e crearne il database con lo script fornito:

   ```bash
   mysql -u root -p < schema_database.sql
   ```

   Lo script crea il database `rubrica` (charset `utf8mb4`), le tabelle `persone` e `utenti`, e
   l'utente iniziale **admin / admin**. È idempotente: rilanciarlo non causa errori.

   > Non hai un MySQL a portata di mano? Con Docker:
   > ```bash
   > docker run --name mysql-rubrica -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 -d mysql:8.4
   > docker cp schema_database.sql mysql-rubrica:/tmp/schema.sql
   > docker exec mysql-rubrica sh -c "mysql -uroot -proot < /tmp/schema.sql"
   > ```

3. **Configurare le credenziali** in `credenziali_database.properties`
   (`db.host`, `db.port`, `db.name`, `db.user`, `db.password`) con quelle del proprio MySQL.
4. **Eseguire** `Rubrica.jar`.

Il driver JDBC (MySQL Connector/J) è **già incluso dentro `Rubrica.jar`**: non serve installare altro.

Se il database non è raggiungibile (spento, credenziali errate…), all'avvio compare un messaggio
d'errore leggibile con la configurazione usata (password esclusa), non uno stack trace.

---

## Architettura

    gui  ->  service  ->  persistence  ->  model

- **model** — `Person`, `User` (solo dati)
- **persistence** — interfacce `PersonDAO`/`UserDAO` e le implementazioni (file, cartella, MySQL);
  una `DAOFactory` sceglie l'implementazione leggendo la configurazione
- **service** — `AddressBookService`, `AuthenticationService` (logica + salvataggio automatico)
- **gui** — finestre Swing (non sanno nulla di dove si salvano i dati)

Cambiare il modo di salvare i dati tocca **solo** la persistenza: logica e interfaccia restano identiche.

---

## Compilazione dai sorgenti (facoltativa)

Non serve per provare l'app: `Rubrica.jar` è già pronto. Per ricompilare (Windows PowerShell):

```powershell
.\build.ps1
```

Compila con `--release 8` (retrocompatibilità) e codifica UTF-8, poi **impacchetta il driver MySQL
dentro** `Rubrica.jar` (fat jar). Il driver va messo in `lib/` come `mysql-connector-j-*.jar`
(scaricabile da Maven Central); se `lib/` è vuota il jar si crea comunque, ma senza supporto MySQL.

---

## Requisiti

- **Java 8+** (JVM) per eseguire
- **MySQL 5.7+** solo se si usa `storage=mysql`
