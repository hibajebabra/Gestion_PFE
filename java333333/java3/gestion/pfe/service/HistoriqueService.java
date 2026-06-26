package gestion.pfe.service;

import java.util.ArrayList;
import java.util.List;

public class HistoriqueService {
    private List<HistoriqueAffectation> affectations = new ArrayList<>();
    private List<HistoriquePlanning> plannings = new ArrayList<>();

    public void ajouterAffectation(HistoriqueAffectation ha) {
        affectations.add(ha);
    }

    public List<HistoriqueAffectation> getHistoriqueAffectations() {
        return affectations;
    }

    public void ajouterPlanning(HistoriquePlanning hp) {
        plannings.add(hp);
    }

    public List<HistoriquePlanning> getHistoriquePlannings() {
        return plannings;
    }
}
