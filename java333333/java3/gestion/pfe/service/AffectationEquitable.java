package gestion.pfe.service;

import gestion.pfe.modele.Etudiant;
import gestion.pfe.modele.Professeur;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class AffectationEquitable implements IStrategieAffectation {
    @Override
    public Map<Etudiant, Professeur> affecter(List<Etudiant> etudiants, List<Professeur> professeurs) {
        Map<Etudiant, Professeur> affectations = new HashMap<>();

        // Mélanger les listes pour obtenir un résultat différent à chaque exécution
        List<Etudiant> etudiantsMelanges = new ArrayList<>(etudiants);
        List<Professeur> professeursMelanges = new ArrayList<>(professeurs);
        Collections.shuffle(etudiantsMelanges);
        Collections.shuffle(professeursMelanges);

        Queue<Etudiant> attente = new LinkedList<>(etudiantsMelanges);

        int profIdx = 0;
        int nProfs = professeursMelanges.size();

        if (nProfs == 0) return affectations;

        int[] chargeActuelle = new int[nProfs];

        while (!attente.isEmpty()) {
            boolean affecteCeTour = false;
            for (int i = 0; i < nProfs; i++) {
                if (attente.isEmpty()) break;
                Professeur p = professeursMelanges.get(profIdx);
                if (chargeActuelle[profIdx] < p.getChargeMax()) {
                    Etudiant e = attente.poll();
                    affectations.put(e, p);
                    chargeActuelle[profIdx]++;
                    affecteCeTour = true;
                }
                profIdx = (profIdx + 1) % nProfs;
            }
            if (!affecteCeTour) break;
        }

        return affectations;
    }
}
