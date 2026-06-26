package gestion.pfe.service;

import gestion.pfe.modele.Etudiant;
import gestion.pfe.modele.Professeur;
import java.util.List;
import java.util.Map;

public interface IStrategieAffectation {
    Map<Etudiant, Professeur> affecter(List<Etudiant> etudiants, List<Professeur> professeurs);
}
