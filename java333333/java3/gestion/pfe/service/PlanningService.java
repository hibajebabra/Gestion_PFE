package gestion.pfe.service;

import gestion.pfe.modele.*;

import gestion.pfe.observer.IObservable;
import gestion.pfe.observer.IObserver;

import java.util.*;

public class PlanningService implements IObservable {

    private List<IObserver> observers = new ArrayList<>();

    private Map<String, Soutenance> slotsOccupes = new HashMap<>();
    private int pauseRequiseMinutes = 60;
    private Map<String, List<Creneau>> agendaProf = new HashMap<>();
    private List<Soutenance> soutenancesPlanifiees = new ArrayList<>();
    private List<Etudiant> nonPlanifies = new ArrayList<>();
    private List<Anomalie> anomalies = new ArrayList<>();
    private Map<String, Map<String, Integer>> coJuryCount = new HashMap<>();

    public void genererPlanning(List<Etudiant> etudiants, List<Professeur> professeurs, List<Salle> salles, List<Creneau> tousCreneaux) {
        pauseRequiseMinutes = chargerPauseDepuisConfig();
        slotsOccupes.clear();
        agendaProf.clear();
        soutenancesPlanifiees.clear();
        nonPlanifies.clear();
        anomalies.clear();
        coJuryCount.clear();

        for (Professeur p : professeurs) {
            agendaProf.put(p.getId(), new ArrayList<>());
            p.getSoutenancesJury().clear();
        }

        if (tousCreneaux == null || tousCreneaux.isEmpty() || salles == null || salles.isEmpty()) {
            anomalies.add(new Anomalie(Anomalie.Severite.ERREUR, "Aucun créneau ou salle disponible.", "Ajouter des créneaux et des salles dans la configuration.", "Aucun créneau disponible"));
            notifyObservers("La génération a échoué car aucune salle ou créneau n'est disponible.");
            return;
        }

        Map<String, List<Etudiant>> parFiliere = new HashMap<>();
        for (Etudiant e : etudiants) {
            String f = e.getFiliere() == null ? "Inconnue" : e.getFiliere();
            parFiliere.computeIfAbsent(f, k -> new ArrayList<>()).add(e);
        }
        
        List<Etudiant> etudiantsTries = new ArrayList<>();
        boolean continueRoundRobin = true;
        int idx = 0;
        while (continueRoundRobin) {
            continueRoundRobin = false;
            for (String filiere : parFiliere.keySet()) {
                List<Etudiant> liste = parFiliere.get(filiere);
                if (idx < liste.size()) {
                    etudiantsTries.add(liste.get(idx));
                    continueRoundRobin = true;
                }
            }
            idx++;
        }

        for (Etudiant etu : etudiantsTries) {
            Professeur encadrant = etu.getEncadrant();
            if (encadrant == null) {
                anomalies.add(new Anomalie(Anomalie.Severite.ERREUR, "Etudiant sans encadrant: " + etu.getNom(), "Affecter un encadrant.", "Étudiant sans encadrant"));
                nonPlanifies.add(etu);
                continue;
            }

            boolean planifie = false;
            boolean aAuMoinsUnCreneauLibre = false;
            boolean aAuMoinsUnCreneauLibreAvecEncadrantDispo = false;
            boolean aAuMoinsUnCreneauLibreAvecEncadrantDispoEtJuryForme = false;
            
            List<Creneau> creneauxTries = new ArrayList<>(tousCreneaux);
            creneauxTries.sort(Comparator.comparing(Creneau::getDate).thenComparing(Creneau::getHeureDebut));

            for (Creneau c : creneauxTries) {
                if (planifie) break;
                
                for (Salle s : salles) {
                    if (planifie) break;

                    String slotKey = c.getCleSlot(s.getId());
                    if (slotsOccupes.containsKey(slotKey)) {
                        continue;
                    }
                    aAuMoinsUnCreneauLibre = true;

                    if (!estProfDisponible(encadrant, c)) {
                        continue;
                    }
                    aAuMoinsUnCreneauLibreAvecEncadrantDispo = true;

                    List<Professeur> jury = choisirJury(encadrant, professeurs, c);
                    if (jury != null && jury.size() == 2) {
                        aAuMoinsUnCreneauLibreAvecEncadrantDispoEtJuryForme = true;
                        
                        Soutenance soutenance = new Soutenance();
                        soutenance.setId(UUID.randomUUID().toString());
                        soutenance.setEtudiant(etu);
                        soutenance.setSalle(s);
                        soutenance.setCreneau(c);
                        soutenance.setEncadrant(encadrant);
                        soutenance.setJury(jury);

                        slotsOccupes.put(slotKey, soutenance);
                        agendaProf.get(encadrant.getId()).add(c);
                        for (Professeur membre : jury) {
                            agendaProf.get(membre.getId()).add(c);
                            membre.getSoutenancesJury().add(soutenance);
                        }
                        incrementCoJuryCount(jury.get(0), jury.get(1));
                        soutenancesPlanifiees.add(soutenance);
                        planifie = true;
                    }
                }
            }

            if (!planifie) {
                nonPlanifies.add(etu);
                if (!aAuMoinsUnCreneauLibre) {
                    anomalies.add(new Anomalie(Anomalie.Severite.AVERTISSEMENT, "Aucun créneau disponible pour l'étudiant " + etu.getNom(), "Vérifier la configuration des créneaux.", "Aucun créneau disponible"));
                } else if (!aAuMoinsUnCreneauLibreAvecEncadrantDispo) {
                    anomalies.add(new Anomalie(Anomalie.Severite.AVERTISSEMENT, "Etudiant non planifie: " + etu.getNom(), "Vérifier l'agenda de l'encadrant.", "Étudiant non planifié"));
                } else if (!aAuMoinsUnCreneauLibreAvecEncadrantDispoEtJuryForme) {
                    anomalies.add(new Anomalie(Anomalie.Severite.AVERTISSEMENT, "Jury impossible à constituer pour l'étudiant " + etu.getNom(), "Vérifier la disponibilité des autres professeurs.", "Jury impossible à constituer"));
                } else {
                    anomalies.add(new Anomalie(Anomalie.Severite.AVERTISSEMENT, "Etudiant non planifie: " + etu.getNom(), "Verifier les creneaux ou la disponibilite des profs.", "Étudiant non planifié"));
                }
            }
        }

        if (!anomalies.isEmpty()) {
            slotsOccupes.clear();
            agendaProf.clear();
            soutenancesPlanifiees.clear();
            nonPlanifies.clear();
            for (Professeur p : professeurs) {
                p.getSoutenancesJury().clear();
            }
            notifyObservers("La génération a échoué car des anomalies ont été détectées.");
        } else {
            notifyObservers("Planning généré avec " + soutenancesPlanifiees.size() + " soutenances planifiées.");
        }
    }

    private int chargerPauseDepuisConfig() {
        try (java.io.FileInputStream in = new java.io.FileInputStream("config.properties")) {
            Properties prop = new Properties();
            prop.load(in);
            return Integer.parseInt(prop.getProperty("pause.inter.soutenances.minutes", "60"));
        } catch (Exception ignored) {
            return 60;
        }
    }

    private boolean estProfDisponible(Professeur p, Creneau c) {
        int pauseRequise = pauseRequiseMinutes;
        List<Creneau> agenda = agendaProf.getOrDefault(p.getId(), new ArrayList<>());
        for (Creneau creneauOccupe : agenda) {
            if (creneauOccupe.chevauche(c)) return false;
            if (c.getDate().equals(creneauOccupe.getDate())) {
                long pause = c.getHeureDebut().isAfter(creneauOccupe.getHeureDebut()) 
                    ? c.pauseMinutes(creneauOccupe) 
                    : creneauOccupe.pauseMinutes(c);
                if (pause < pauseRequise) {
                    return false;
                }
            }
        }
        return true;
    }

    private static class JuryCandidatePair {
        Professeur p1;
        Professeur p2;
        double score;

        JuryCandidatePair(Professeur p1, Professeur p2, double score) {
            this.p1 = p1;
            this.p2 = p2;
            this.score = score;
        }
    }

    private int getCoJuryCount(Professeur p1, Professeur p2) {
        String id1 = p1.getId();
        String id2 = p2.getId();
        if (id1.compareTo(id2) > 0) {
            String tmp = id1;
            id1 = id2;
            id2 = tmp;
        }
        return coJuryCount.computeIfAbsent(id1, k -> new HashMap<>()).getOrDefault(id2, 0);
    }

    private void incrementCoJuryCount(Professeur p1, Professeur p2) {
        String id1 = p1.getId();
        String id2 = p2.getId();
        if (id1.compareTo(id2) > 0) {
            String tmp = id1;
            id1 = id2;
            id2 = tmp;
        }
        Map<String, Integer> subMap = coJuryCount.computeIfAbsent(id1, k -> new HashMap<>());
        subMap.put(id2, subMap.getOrDefault(id2, 0) + 1);
    }

    private List<Professeur> choisirJury(Professeur encadrant, List<Professeur> tousProfesseurs, Creneau creneau) {
        List<Professeur> candidats = new ArrayList<>();

        for (Professeur p : tousProfesseurs) {
            if (p.getId().equals(encadrant.getId())) continue;
            if (estProfDisponible(p, creneau)) {
                candidats.add(p);
            }
        }

        if (candidats.size() < 2) return null;

        List<JuryCandidatePair> pairs = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < candidats.size(); i++) {
            for (int j = i + 1; j < candidats.size(); j++) {
                Professeur p1 = candidats.get(i);
                Professeur p2 = candidats.get(j);

                int workload = p1.getSoutenancesJury().size() + p2.getSoutenancesJury().size();
                int coAssignments = getCoJuryCount(p1, p2);

                // Formule de score combinant charge de travail, pénalité de binôme et bruit aléatoire
                double score = workload + 10.0 * coAssignments + random.nextDouble() * 0.99;

                pairs.add(new JuryCandidatePair(p1, p2, score));
            }
        }

        pairs.sort(Comparator.comparingDouble(pair -> pair.score));

        JuryCandidatePair best = pairs.get(0);
        List<Professeur> jury = new ArrayList<>();
        jury.add(best.p1);
        jury.add(best.p2);
        return jury;
    }

    public List<Soutenance> getSoutenancesPlanifiees() {
        soutenancesPlanifiees.sort(Comparator.comparing((Soutenance s) -> s.getCreneau().getDate())
                .thenComparing(s -> s.getCreneau().getHeureDebut())
                .thenComparing(s -> s.getSalle().getNom()));
        return soutenancesPlanifiees;
    }
    public List<Anomalie> getAnomalies() { return anomalies; }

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
