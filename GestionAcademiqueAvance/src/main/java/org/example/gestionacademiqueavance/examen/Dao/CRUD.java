package org.example.gestionacademiqueavance.examen.Dao;

import java.sql.SQLException;
import java.util.List;

public interface CRUD<T,PK>{
    void Create(T obj) throws SQLException;
    void update(T obj)throws SQLException;
    void delete(PK id)throws SQLException;
    T findById(PK id)throws SQLException;
    List<T> getAll()throws SQLException;
}
