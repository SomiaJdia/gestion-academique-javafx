package org.example.gestionacademiqueavance.examen.Dao;

import org.example.gestionacademiqueavance.examen.model.Filiere;
import org.example.gestionacademiqueavance.examen.util.DataBaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FiliereDAO implements CRUD<Filiere,Integer> {
   private Connection conn;

    public FiliereDAO() {
        this.conn = DataBaseConnection.getInstance().getConnection();
    }

    @Override
    public void Create(Filiere obj) throws SQLException {

        String sql="insert into filiere(code,nom,description) values(?,?,?)";
       try(PreparedStatement ps= conn.prepareStatement(sql)) {
           ps.setString(1, obj.getCode());
           ps.setString(2, obj.getNom());
           ps.setString(3, obj.getDescription());

           int ligne = ps.executeUpdate();
           if (ligne > 0) {
               System.out.println("Filiere added successfully");
           } else {
               System.out.println("Filiere not added successfully");
           }
       }
    }





    @Override
    public void update(Filiere obj) throws SQLException {
        String sql="update filiere set code=?,nom=?,description=? where id=?";
        try(PreparedStatement ps= conn.prepareStatement(sql)) {
            ps.setString(1, obj.getCode());
            ps.setString(2, obj.getNom());
            ps.setString(3, obj.getDescription());
            ps.setInt(4, obj.getId());
            int ligne = ps.executeUpdate();
            if (ligne > 0) {
                System.out.println("Filiere updated successfully");
            }else{
                System.out.println("Filiere not updated ");
            }
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql="delete from filiere where id=?";
        try(PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int ligne = ps.executeUpdate();
            if (ligne > 0) {
                System.out.println("Filiere deleted successfully");
            } else {
                System.out.println("Filiere not deleted ");
            }
        }
    }

    @Override
    public Filiere findById(Integer id) throws SQLException {
        String sql="select * from filiere where id=?";
        PreparedStatement ps= conn.prepareStatement(sql);
        ps.setInt(1,id);

     try(  ResultSet rs=ps.executeQuery();){
         if(rs.next()){
             System.out.println("La filiere "+id+" existe ");
             return new Filiere(rs.getInt("id"),rs.getString("code"),rs.getString("nom"),rs.getString("description"));
         }
     }
     return null;
    }
    public int findByCode(String code) throws SQLException {
        String sql="select * from filiere where code=?";
        PreparedStatement ps= conn.prepareStatement(sql);
        ps.setString(1,code);

        try(  ResultSet rs=ps.executeQuery();){
            if(rs.next()){
                return rs.getInt("id");
            }
        }
        return -1;
    }
    @Override
    public List<Filiere> getAll() throws SQLException {
        List<Filiere> filires = new ArrayList<Filiere>();
        String sql = "select * from filiere";
        PreparedStatement ps = conn.prepareStatement(sql);
        try (ResultSet rs = ps.executeQuery()) {
             while(rs.next()) {

           filires.add(new Filiere(rs.getInt("id"),rs.getString("code"),rs.getString("nom"),rs.getString("description")));
            }
        }

        return filires;
    }
    public List<Filiere> findByKeyword(String keyword) throws SQLException {
        List<Filiere> filieres = new ArrayList<>();
        String sql = "SELECT * FROM filiere WHERE code LIKE ? OR nom LIKE ? OR description LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filieres.add(new Filiere(
                            rs.getInt("id"),
                            rs.getString("code"),
                            rs.getString("nom"),
                            rs.getString("description")
                    ));
                }
            }
        }
        return filieres;
    }

}
