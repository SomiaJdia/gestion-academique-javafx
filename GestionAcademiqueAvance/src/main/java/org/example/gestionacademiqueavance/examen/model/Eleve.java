package org.example.gestionacademiqueavance.examen.model;

public class Eleve {
    private int id;
    private String matricule;
    private String nom;
    private String prenom;
    private String email;
    private int filiere_id;
//for uupdate and deelete
    public Eleve(int id, String matricule, String prenom, String nom, String email, int filiereId) {
        this.id = id;
        this.matricule = matricule;
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
        filiere_id = filiereId;
    }
//for create

    public Eleve(String matricule, String nom, String prenom, String email, int filiereId) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        filiere_id = filiereId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public int getFiliereId() {
        return filiere_id;
    }

    public void setFiliereId(int filiereId) {
        filiere_id = filiereId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    @Override
    public String toString() {
        return "Eleve{" +
                "id=" + id +
                ", matricule='" + matricule + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", filiereId=" + filiere_id +
                '}';
    }

}
