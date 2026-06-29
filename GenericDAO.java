package dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Generic DAO interface menggunakan Generics (OOP principle).
 * @param <T> Tipe entitas
 * @param <ID> Tipe primary key
 */
public interface GenericDAO<T, ID> {
    void insert(T entity) throws SQLException;
    void update(T entity) throws SQLException;
    void delete(ID id) throws SQLException;
    T findById(ID id) throws SQLException;
    List<T> findAll() throws SQLException;
}
