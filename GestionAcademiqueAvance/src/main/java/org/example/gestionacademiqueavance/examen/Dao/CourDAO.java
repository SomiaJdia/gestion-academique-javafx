package org.example.gestionacademiqueavance.examen.Dao;

import org.example.gestionacademiqueavance.examen.model.Cour;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.example.gestionacademiqueavance.examen.model.Filiere;
import org.example.gestionacademiqueavance.examen.util.DataBaseConnection;

public class CourDAO implements CRUD<Cour,Integer>{
    private Connection conn;

    public CourDAO() {
        this.conn = DataBaseConnection.getInstance().getConnection();
    }

    @Override
    public void Create(Cour obj) throws SQLException {
        String sql="insert into cours(code,intitule) values(?,?)";
        try(PreparedStatement ps= conn.prepareStatement(sql)) {
            ps.setString(1, obj.getCode());
            ps.setString(2, obj.getIntitule());

            int ligne = ps.executeUpdate();
            if (ligne > 0) {
                System.out.println("Cour added successfully");
            } else {
                System.out.println("Cour not added successfully");
            }
        }
    }

    @Override
    public void update(Cour obj) throws SQLException {
        String sql="update cours set code=?,intitule=? where id=?";
        try(PreparedStatement ps= conn.prepareStatement(sql)) {
            ps.setString(1, obj.getCode());
            ps.setString(2, obj.getIntitule());
            ps.setInt(3, obj.getId());
            int ligne = ps.executeUpdate();
            if (ligne > 0) {
                System.out.println("Cour updated successfully");
            }else{
                System.out.println("Cour not updated ");
            }
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql="delete from cours where id=?";
        try(PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int ligne = ps.executeUpdate();
            if (ligne > 0) {
                System.out.println("Cour deleted successfully");
            } else {
                System.out.println("Cour not deleted ");
            }
        }
    }

    @Override
    public Cour findById(Integer id) throws SQLException {
        String sql="select * from cours where id=?";
        PreparedStatement ps= conn.prepareStatement(sql);
        ps.setInt(1,id);

        try(ResultSet rs=ps.executeQuery();){
            if(rs.next()){
                System.out.println("Le Cour "+id+" existe ");
                return new Cour(rs.getInt("id"),rs.getString("code"),rs.getString("intitule"));
            }
        }
        return null;
    }
    public List<Cour> findByKeyword(String keyword) throws SQLException {
        List<Cour> cours = new ArrayList<>();
        String sql = "SELECT * FROM cours WHERE code LIKE ? OR intitule LIKE ? ";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cours.add(new Cour(
                            rs.getInt("id"),
                            rs.getString("code"),
                            rs.getString("intitule")

                    ));
                }
            }
        }
        return cours;
    }

    @Override
    public List<Cour> getAll() throws SQLException {
        List<Cour> cours = new ArrayList<Cour>();
        String sql = "select * from cours";

        try (  PreparedStatement ps = conn.prepareStatement(sql);
               ResultSet rs = ps.executeQuery()) {
            while(rs.next()) {

                cours.add(new Cour(rs.getInt("id"),rs.getString("code"),rs.getString("intitule")));
            }
        }

        return cours;
    }

}
