package ma.gestionformation.gestionformation.dao;

import ma.gestionformation.gestionformation.modele.Formation;
import ma.gestionformation.gestionformation.util.DBConnection;

import java.sql.*;

public class FormationImp implements CRUD<Formation, String>{
    @Override
    public Formation create(Formation formation) throws SQLException {
        Connection MyCpnnection = DBConnection.getInstance().getConnection();
        String Req = "INSERT INTO formation(id, ) VALUES (?, ?, ?)";

        try (PreparedStatement ps = MyCpnnection.prepareStatement(Req)) {
            ps.setString(1, formation.getId());
            ps.setString(2, formation.getName());
            ps.executeUpdate();
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return formation;
    }

    @Override
    public Formation update(Formation f) throws SQLException {
        String sql = "UPDATE formation SET name = ? WHERE id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getName());
            ps.setString(2, f.getId());
            ps.executeUpdate();
            ps.executeUpdate();
        }
        return f;
    }

    @Override
    public void delete(String id) throws SQLException {
        Connection MyConnection = DBConnection.getInstance().getConnection();
        String Req = "DELETE FROM formation WHERE id = ?";
        PreparedStatement pst = null;
        try {
            pst = MyConnection.prepareStatement(Req);
            pst.setString(1,id);
            pst.executeUpdate();
            System.out.println("Formation deleted");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public Formation get(String id) throws SQLException {
        Connection MyConnection = DBConnection.getInstance().getConnection();
        String Req = "select * from formation where code=?";
        PreparedStatement pst = MyConnection.prepareStatement(Req);
        pst.setString(1,id);
        ResultSet rs = pst.executeQuery();
        Formation formation = null;
        if (rs.next()) {
            formation = new Formation(
                    rs.getString("id"),
                    rs.getString("name")
            );
        }
        return formation;
    }

    @Override
    public ResultSet getAll() throws SQLException {
        Connection MyCpnnection = DBConnection.getInstance().getConnection();
        String Req = "select * from formation";
        Statement stmt = MyCpnnection.createStatement();
        return stmt.executeQuery(Req);
    }
}
