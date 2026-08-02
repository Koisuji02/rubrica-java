package it.turing.rubrica.persistence;

import java.util.List;

import it.turing.rubrica.model.User;

//! NOTE: stessa interfaccia di PersonDAO (findAll/saveAll) così implementazione MySQL (EXTRA 5) potrà essere scritta con la stessa identica struttura
public interface UserDAO {

    List<User> findAll();

    void saveAll(List<User> users);
}
