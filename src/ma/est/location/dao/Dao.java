package ma.est.location.dao;

import java.util.List;

public interface Dao<T> {
    void ajouter(T obj) throws Exception;
    void modifier(T obj) throws Exception;
    void supprimer(int id) throws Exception;
    T trouverParId(int id) throws Exception;
    List<T> listerTout() throws Exception;
}