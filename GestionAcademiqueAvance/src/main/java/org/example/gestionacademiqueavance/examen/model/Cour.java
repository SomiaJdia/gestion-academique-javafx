package org.example.gestionacademiqueavance.examen.model;

public class Cour {
    private int id;
    private String code;
    private String intitule;
//for update and delete
    public Cour(int id, String code, String intitule) {
        this.id = id;
        this.code = code;
        this.intitule = intitule;
    }
//for create
    public Cour(String code, String intitule) {
        this.code = code;
        this.intitule = intitule;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }
    public String toString() {
       return intitule;
    }
}
