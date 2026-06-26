package gestion.pfe.modele;

import java.util.ArrayList;
import java.util.List;

public class Soutenance {
    private String id;
    private Etudiant etudiant;
    private Salle salle;
    private Creneau creneau;
    private Professeur encadrant;
    private List<Professeur> jury = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    public Salle getSalle() { return salle; }
    public void setSalle(Salle salle) { this.salle = salle; }
    public Creneau getCreneau() { return creneau; }
    public void setCreneau(Creneau creneau) { this.creneau = creneau; }
    public Professeur getEncadrant() { return encadrant; }
    public void setEncadrant(Professeur encadrant) { this.encadrant = encadrant; }
    public List<Professeur> getJury() { return jury; }
    public void setJury(List<Professeur> jury) { this.jury = jury; }
}
