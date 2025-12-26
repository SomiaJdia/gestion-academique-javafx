package org.example.gestionacademiqueavance.examen;

import org.example.gestionacademiqueavance.examen.Dao.CourDAO;
import org.example.gestionacademiqueavance.examen.Dao.EleveDAO;
import org.example.gestionacademiqueavance.examen.Dao.FiliereDAO;
import org.example.gestionacademiqueavance.examen.model.Cour;
import org.example.gestionacademiqueavance.examen.model.Eleve;
import org.example.gestionacademiqueavance.examen.model.Filiere;
import org.example.gestionacademiqueavance.examen.util.DataBaseConnection;

import java.util.List;

public class MainApp {
  public static void main(String[] args) {
      DataBaseConnection DB=DataBaseConnection.getInstance();
        try {
            if (DB.getConnection() != null) {
                System.out.println("Connected to database");
            } else {
                System.out.println("Not connected to database");
            }

            FiliereDAO FA = new FiliereDAO();
           // Filiere f=new Filiere("AQ23", "Ginf1", "c'est une bonne filiere ");
            //FA.Create(new Filiere("AQ109", "Ginf1", "c'est une bonne filiere "));
           // Filiere f= FA.findById(1);
        //f.setNom("hhhh");
           // System.out.println(f);
           // FA.update(f);
            //FA.delete(3);
            List<Filiere> filieres= FA.getAll();
            for(Filiere fl:filieres) {
                System.out.println(fl);
            }
            /*EleveDAO El = new EleveDAO();
            El.Create(new Eleve("Eleve1","jdia","somia","somiagmail.com",1));

            Eleve E= El.findById(3);
            E.setNom("Aya");
            System.out.println(E);
            El.update(E);
            El.delete(3);
            List<Eleve> eleves= El.getAll();
            for(Eleve e:eleves) {
                System.out.println(e);}
            CourDAO CD = new CourDAO();
            //CD.Create(new Cour("C9","initule6"));
           Cour C= CD.findById(6);
           System.out.println(C);

            C.setCode("C7");
            System.out.println(C);
            CD.update(C);
           CD.delete(3);
            List<Cour> cours= CD.getAll();
            for(Cour c:cours) {
                System.out.println(c);}*/
        }catch(Exception e) {
            System.out.println(e.getMessage());
        }





}}
