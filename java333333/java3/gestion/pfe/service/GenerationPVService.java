package gestion.pfe.service;

import gestion.pfe.modele.PVEvaluation;
import gestion.pfe.modele.Professeur;
import gestion.pfe.modele.Soutenance;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GenerationPVService {
    public static PVEvaluation genererPV(Soutenance soutenance) {
        PVEvaluation pv = new PVEvaluation();
        pv.setNomEtudiant(soutenance.getEtudiant().getNom());
        pv.setPrenomEtudiant(soutenance.getEtudiant().getPrenom());
        pv.setFiliere(soutenance.getEtudiant().getFiliere());
        pv.setNomEncadrant("Pr. " + soutenance.getEncadrant().getNomComplet());
        
        List<String> nomsJury = new ArrayList<>();
        for (Professeur p : soutenance.getJury()) {
            nomsJury.add("Pr. " + p.getNomComplet());
        }
        pv.setNomsJury(nomsJury);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        pv.setDateSoutenance(soutenance.getCreneau().getDate().format(formatter));
        
        String heure = soutenance.getCreneau().getHeureDebut().toString() + " - " + soutenance.getCreneau().getHeureFin().toString();
        pv.setHeureSoutenance(heure);
        pv.setNomSalle(soutenance.getSalle().getNom());
        
        return pv;
    }
}
