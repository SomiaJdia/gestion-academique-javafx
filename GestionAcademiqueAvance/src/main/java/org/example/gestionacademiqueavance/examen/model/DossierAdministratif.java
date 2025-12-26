package org.example.gestionacademiqueavance.examen.model;
import java.sql.Date;
import java.time.LocalDate;
public class DossierAdministratif {
    private int id;
    private String numero_inscription;
    private LocalDate dateCreation;
    private int eleveId;

    public DossierAdministratif(int id, String numero_inscription, LocalDate dateCreation, int eleveId) {
        this.id = id;
        this.numero_inscription = numero_inscription;
        this.dateCreation = dateCreation;
        this.eleveId = eleveId;
    }

    public DossierAdministratif(String numero_inscription, LocalDate dateCreation, int eleveId) {
        this.numero_inscription = numero_inscription;
        this.dateCreation = dateCreation;
        this.eleveId = eleveId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumero_inscription() {
        return numero_inscription;
    }

    public void setNumero_inscription(String numero_inscription) {
        this.numero_inscription = numero_inscription;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public int getEleveId() {
        return eleveId;
    }

    public void setEleveId(int eleveId) {
        this.eleveId = eleveId;
    }
}
