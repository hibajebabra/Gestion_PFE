package gestion.pfe.modele;

import java.util.ArrayList;
import java.util.List;

public class Professeur {
    private String id;
    private String nom;
    private String prenom;
    private String specialite;
    private int chargeMax;
    private List<Etudiant> etudiantsEncadres = new ArrayList<>();
    private List<Soutenance> soutenancesJury = new ArrayList<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public int getChargeMax() {
        return chargeMax;
    }

    public void setChargeMax(int chargeMax) {
        this.chargeMax = chargeMax;
    }

    public List<Etudiant> getEtudiantsEncadres() {
        return etudiantsEncadres;
    }

    public List<Soutenance> getSoutenancesJury() {
        return soutenancesJury;
    }

    /** Retourne "Nom Prénom" pour l'affichage */
    public String getNomComplet() {
        if (prenom == null || prenom.isEmpty())
            return nom;
        return nom + " " + prenom;
    }
}
