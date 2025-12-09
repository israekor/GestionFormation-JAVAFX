package ma.gestionformation.gestionformation.dao;
import ma.gestionformation.gestionformation.modele.Student;
import ma.gestionformation.gestionformation.util.DBConnection;

import java.sql.*;

public class StudentImp implements CRUD<Student, String>{
    @Override
    public Student create(Student student) throws SQLException {
        Connection MyCpnnection = DBConnection.getInstance().getConnection();
        String Req = "INSERT INTO student(id, ) VALUES (?, ?, ?)";

        try (PreparedStatement pst = MyCpnnection.prepareStatement(Req)) {
            pst.setString(1, student.getId());
            pst.setString(2, student.getName());
            pst.setFloat(3, student.getMoyenne());
            pst.setString(4, student.getFormationId());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return student;
    }

    @Override
    public Student update(Student student) throws SQLException {
        String sql = "UPDATE Student SET name=?, moyenne=?, formation_id=? WHERE id=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setFloat(2, student.getMoyenne());
            ps.setString(3, student.getFormationId());
            ps.setString(4, student.getId());
            ps.executeUpdate();
        }
        return student;
    }

    @Override
    public void delete(String id) throws SQLException {
        Connection MyConnection = DBConnection.getInstance().getConnection();
        String Req = "DELETE FROM Student WHERE id=?";
        PreparedStatement pst = null;
        try {
            pst = MyConnection.prepareStatement(Req);
            pst.setString(1,id);
            pst.executeUpdate();
            System.out.println("Student deleted");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public Student get(String id) throws SQLException {
        Connection MyConnection = DBConnection.getInstance().getConnection();
        String Req = "select * from student where code=?";
        PreparedStatement pst = MyConnection.prepareStatement(Req);
        pst.setString(1,id);
        ResultSet rs = pst.executeQuery();
        Student student = null;
        if (rs.next()) {
            student = new Student(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getFloat("moyenne"),
                    rs.getString("formation_id")
            );
        }
        return student;
    }

    @Override
    public ResultSet getAll() throws SQLException {
        Connection MyConnection = DBConnection.getInstance().getConnection();
        String Req = "select * from student";
        Statement stmt = MyConnection.createStatement();
        return stmt.executeQuery(Req);
    }
}
