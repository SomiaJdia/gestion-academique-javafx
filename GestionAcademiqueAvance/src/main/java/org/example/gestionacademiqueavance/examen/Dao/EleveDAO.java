package org.example.gestionacademiqueavance.examen.Dao;

import org.example.gestionacademiqueavance.examen.model.Eleve;
import org.example.gestionacademiqueavance.examen.model.Filiere;
import org.example.gestionacademiqueavance.examen.util.DataBaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EleveDAO implements CRUD<Eleve,Integer>{
    private Connection conn;

    public EleveDAO() {
        this.conn = DataBaseConnection.getInstance().getConnection();
    }

    @Override
    public void Create(Eleve obj) throws SQLException {

        String sql="insert into eleve(matricule,nom,prenom,email, filiere_id) values(?,?,?,?,?)";
        try(PreparedStatement ps= conn.prepareStatement(sql)) {
            ps.setString(1, obj.getMatricule());
            ps.setString(2, obj.getNom());
            ps.setString(3, obj.getPrenom());
            ps.setString(4, obj.getEmail());
            ps.setInt(5, obj.getFiliereId());

            int ligne = ps.executeUpdate();
            if (ligne > 0) {
                System.out.println("Eleve added successfully");
            } else {
                System.out.println("Eleve not added successfully");
            }
        }
    }

    @Override
    public void update(Eleve obj) throws SQLException {
        String sql = """
            UPDATE eleve
            SET matricule=?, nom=? ,prenom=?, email=?, filiere_id=?
            WHERE id=?
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, obj.getMatricule());
            ps.setString(2, obj.getNom());
            ps.setString(3, obj.getPrenom());
            ps.setString(4, obj.getEmail());
            ps.setInt(5, obj.getFiliereId());
            ps.setInt(6, obj.getId());

           int ligne= ps.executeUpdate();
           if (ligne>0){
               System.out.println("Eleve updated successfully");
           }else{
               System.out.println("Eleve not updated ");
           }
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql="delete from eleve where id=?";
        try(PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int ligne = ps.executeUpdate();
            if (ligne > 0) {
                System.out.println("eleve deleted successfully");
            } else {
                System.out.println("eleve not deleted successfully");
            }
        }
    }
    public int findByMatricule(String matricule) throws SQLException {
        String sql = "SELECT id FROM eleve WHERE matricule = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        return -1;
    }

    @Override
    public Eleve findById(Integer id) throws SQLException {
        String sql="select * from eleve where id=?";
        PreparedStatement ps= conn.prepareStatement(sql);
        ps.setInt(1,id);

        try(  ResultSet rs=ps.executeQuery();){
            if(rs.next()){
                System.out.println("L'eleve "+id+" existe ");
                return new Eleve(rs.getInt("id"),rs.getString("matricule"),rs.getString("nom"),rs.getString("prenom"),rs.getString("email"),rs.getInt("filiere_id"));
            }
        }
        return null;
    }

    @Override
    public List<Eleve> getAll() throws SQLException {
        List<Eleve> filires = new ArrayList<Eleve>();
        String sql = "select * from eleve";
        PreparedStatement ps = conn.prepareStatement(sql);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {

                filires.add(new Eleve(rs.getInt("id"),rs.getString("matricule"),rs.getString("nom"),rs.getString("prenom"),rs.getString("email"),rs.getInt("filiere_id")));
            }
        }
        return filires;
    }

    // Nouvelle méthode : retourne un Map<filiere_id, count>
    public Map<Integer, Integer> countByFiliere() throws SQLException {
        Map<Integer, Integer> counts = new HashMap<>();
        String sql = "SELECT filiere_id, COUNT(*) AS cnt FROM eleve GROUP BY filiere_id";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int fid = rs.getInt("filiere_id");
                int cnt = rs.getInt("cnt");
                counts.put(fid, cnt);
            }
        }
        return counts;
    }
}
