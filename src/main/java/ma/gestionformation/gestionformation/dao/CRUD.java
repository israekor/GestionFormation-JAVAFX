package ma.gestionformation.gestionformation.dao;

import ma.gestionformation.gestionformation.modele.Formation;
import ma.gestionformation.gestionformation.modele.Student;

import java.sql.ResultSet;
import java.sql.SQLException;

public interface CRUD<T, PK> {
    public T create(T obj) throws SQLException;
    public T update(T obj) throws SQLException;
    public void delete(PK id) throws SQLException;
    public T get(PK id) throws SQLException;
    public ResultSet getAll() throws SQLException;

}
