package ma.gestionformation.gestionformation.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    //instance unique
    private static DBConnection instance;
    private Connection connection;
    private final  String url = "jdbc:mysql://localhost:3306/db_formation";
    private final String user = "root";
    private final String password = "";

    // Constructeur privé pour empecher l'instanciation
    private DBConnection() throws SQLException {
        try{
            this.connection = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to database.");
        } catch (SQLException e) {
            System.out.println("Connection Failed! Check output console");
            throw e;
        }
    }

    // Methode pour recuperer l'instance unique
    public static DBConnection getInstance() throws SQLException{
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    // Getter pour la connection
    public Connection getConnection() throws SQLException {
        return connection;
    }
}
