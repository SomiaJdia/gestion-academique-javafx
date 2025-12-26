package org.example.gestionacademiqueavance.examen.model;

public class Eleve_cours {
    private int eleve_id;
    private int cours_id;

    public Eleve_cours(int eleve_id, int cours_id) {
        this.eleve_id = eleve_id;
        this.cours_id = cours_id;
    }

    public int getEleve_id() {
        return eleve_id;
    }

    public void setEleve_id(int eleve_id) {
        this.eleve_id = eleve_id;
    }

    public int getCours_id() {
        return cours_id;
    }

    public void setCours_id(int cours_id) {
        this.cours_id = cours_id;
    }
}
