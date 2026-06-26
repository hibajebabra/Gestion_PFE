package gestion.pfe.service;

import gestion.pfe.modele.Etudiant;
import gestion.pfe.modele.Professeur;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import gestion.pfe.observer.IObservable;
import gestion.pfe.observer.IObserver;

public class AffectationService implements IObservable {
    private List<IObserver> observers = new ArrayList<>();
    private IStrategieAffectation strategie;
    private boolean affectationValidee = false;

    public boolean isAffectationValidee() {
        return affectationValidee;
    }

    public void setAffectationValidee(boolean validee) {
        this.affectationValidee = validee;
    }

    public void setStrategie(IStrategieAffectation strategie) {
        this.strategie = strategie;
    }

    public void executerAffectation(List<Etudiant> etudiants, List<Professeur> professeurs) {
        if (strategie == null) return;

        affectationValidee = false;

        Map<Etudiant, Professeur> resultats = strategie.affecter(etudiants, professeurs);

        for (Professeur p : professeurs) p.getEtudiantsEncadres().clear();
        for (Etudiant e : etudiants) e.setEncadrant(null);

        for (Etudiant e : etudiants) {
            Professeur p = resultats.get(e);
            if (p != null) {
                e.setEncadrant(p);
                p.getEtudiantsEncadres().add(e);
            }
        }

        notifyObservers("Affectation automatique exécutée.");
    }

    @Override
    public void addObserver(IObserver observer) {
        if (!observers.contains(observer)) observers.add(observer);
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        for (IObserver obs : observers) obs.update(message);
    }
}
