package org.example.gestionacademiqueavance.examen.Dao;

import org.example.gestionacademiqueavance.examen.model.DossierAdministratif;
import org.example.gestionacademiqueavance.examen.model.Filiere;
import org.example.gestionacademiqueavance.examen.util.DataBaseConnection;


import java.sql.*;

public class DossierAdministratifDAO {

    private Connection conn;

    public DossierAdministratifDAO() {
        this.conn = DataBaseConnection.getInstance().getConnection();
    }

    public void Create(DossierAdministratif DossierEleve) throws SQLException {
        String sql="insert into DossierAdministratif(numero_inscription,date_creation,eleve_id) values(?,?,?)";
        try(PreparedStatement ps=conn.prepareStatement(sql)){
            ps.setString(1,DossierEleve.getNumero_inscription());
            ps.setDate(2, Date.valueOf(DossierEleve.getDateCreation()));
            ps.setInt(3,DossierEleve.getEleveId());
            int ligne=ps.executeUpdate();
            if(ligne>0){
                System.out.println("Dossier add success");
            }else{
                System.out.println("Dossier  No add ");
            }
        }
    }
        public void update(DossierAdministratif DossierEleve) throws SQLException {
            String sql="update DossierAdministratif set numero_inscription=?,dateCreation=?,eleve_id=? where id=?";
            try(PreparedStatement ps= conn.prepareStatement(sql)) {
                ps.setString(1, DossierEleve.getNumero_inscription());
                ps.setDate(2, Date.valueOf(DossierEleve.getDateCreation()));
                ps.setInt(3, DossierEleve.getEleveId());
                ps.setInt(4, DossierEleve.getId());
                int ligne = ps.executeUpdate();
                if (ligne > 0) {
                    System.out.println("Dossier updated successfully");
                }else{
                    System.out.println("Dossier not updated ");
                }
            }
        }


        public int findByMatr(String mat)throws SQLException {
            String sql="select * from eleve where matricule=?";
            PreparedStatement ps= conn.prepareStatement(sql);
            ps.setString(1,mat);

            try(ResultSet rs=ps.executeQuery();){
                if(rs.next()){
                    return rs.getInt("id");
                }
            }
            return -1;
        }




}
