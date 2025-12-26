package org.example.gestionacademiqueavance.examen.model;

public class Filiere_cours {
    private int filiere_id;
    private int cours_id;

    public Filiere_cours(int filiere_id, int cours_id) {
        this.filiere_id = filiere_id;
        this.cours_id = cours_id;
    }

    public int getFiliere_id() {
        return filiere_id;
    }

    public void setFiliere_id(int filiere_id) {
        this.filiere_id = filiere_id;
    }

    public int getCours_id() {
        return cours_id;
    }

    public void setCours_id(int cours_id) {
        this.cours_id = cours_id;
    }
}
