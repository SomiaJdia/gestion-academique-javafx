package org.example.gestionacademiqueavance.examen.Dao;

import org.example.gestionacademiqueavance.examen.model.Cour;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Filiere_coursDAO {

    private Connection conn;


    public void AddCourToFiliere(int idCour,int idFiliere)throws SQLException {
        String sql="insert into filiere_cours values(?,?)";
        try(PreparedStatement ps=conn.prepareStatement(sql)){
            ps.setInt(1,idFiliere);
            ps.setInt(2,idCour);
           int ligne= ps.executeUpdate();
           if(ligne>0){
               System.out.println("Ligne de cour inserted");
           }else{
               System.out.println("Ligne de cours not inserted");
           }
        }

    }

    public List<Cour> getCoursByFiliere(int idFiliere) throws SQLException {
        List<Cour> cours = new ArrayList<Cour>();
        String sql="select code,intitule from filiere_cours fc join cours c on fc.cours_id=c.id where fc.filiere_id=?";
        try(PreparedStatement ps=conn.prepareStatement(sql)){
            ps.setInt(1,idFiliere);
            ResultSet rs=ps.executeQuery();
            while(rs.next()){
                cours.add(new Cour(rs.getString("code"),rs.getString("intitule")));
            }
            return cours;
        }


    }
}
