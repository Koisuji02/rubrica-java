# Rubrica

Rubrica telefonica desktop in Java + Swing

## Requisiti

- Java 8 o superiore (il jar è compilato con `--release 8` per retrocompatibilità)
- Facoltativo: MySQL 5.7+ se si vuole la persistenza su database

## Avvio

Doppio click su `Rubrica.jar`, oppure:

    java -jar Rubrica.jar

Credenziali di accesso iniziali: **admin / admin** (l'utente viene creato al primo avvio)

## Funzionalità

- Elenco dei contatti in una `JTable` (nome, cognome, telefono)
- Creazione, modifica ed eliminazione con conferma
- Persistenza automatica a ogni operazione
- Login utente
- Barra degli strumenti con icone

## Persistenza configurabile

Il file `credenziali_database.properties` decide dove finiscono i dati:

| `storage` | Dove salva |
|-----------|------------|
| `file` (default) | `informazioni.txt`, 1 riga per persona |
| `directory` | cartella `informazioni/`, 1 file per persona |
| `mysql` | database MySQL (vedi `schema_database.sql`) |

Se il file non esiste, si usa `file`: il programma resta eseguibile senza alcuna configurazione.

## Architettura MVC

    gui -> service -> persistence -> model

- `model` = `Person`, `User`
- `persistence` = interfacce `PersonDAO`/`UserDAO` e le loro implementazioni (file, cartella, MySQL)
- `service` = `AddressBookService`, `AuthenticationService` (logica applicativa e salvataggio automatico)
- `gui` = finestre Swing (non conoscono la persistenza)

Infatti, cambiare il modo di salvare i dati non tocca né la logica né l'interfaccia.

## Compilazione (Windows PowerShell)

    .\build.ps1

Produce `Rubrica.jar` compilando con `--release 8` e codifica UTF-8.
