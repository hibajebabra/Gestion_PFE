package gestion.pfe.modele;

import java.util.List;

public class PVEvaluation {
    private String nomEtudiant;
    private String prenomEtudiant;
    private String filiere;
    private String nomEncadrant;
    private List<String> nomsJury;
    private String dateSoutenance;
    private String heureSoutenance;
    private String nomSalle;

    public String getNomEtudiant() { return nomEtudiant; }
    public void setNomEtudiant(String nomEtudiant) { this.nomEtudiant = nomEtudiant; }
    public String getPrenomEtudiant() { return prenomEtudiant; }
    public void setPrenomEtudiant(String prenomEtudiant) { this.prenomEtudiant = prenomEtudiant; }
    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public String getNomEncadrant() { return nomEncadrant; }
    public void setNomEncadrant(String nomEncadrant) { this.nomEncadrant = nomEncadrant; }
    public List<String> getNomsJury() { return nomsJury; }
    public void setNomsJury(List<String> nomsJury) { this.nomsJury = nomsJury; }
    public String getDateSoutenance() { return dateSoutenance; }
    public void setDateSoutenance(String dateSoutenance) { this.dateSoutenance = dateSoutenance; }
    public String getHeureSoutenance() { return heureSoutenance; }
    public void setHeureSoutenance(String heureSoutenance) { this.heureSoutenance = heureSoutenance; }
    public String getNomSalle() { return nomSalle; }
    public void setNomSalle(String nomSalle) { this.nomSalle = nomSalle; }
}
