package gestion.pfe.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class HistoriqueAffectation {
    public static class Detail {
        private String nom;
        private String prenom;
        private String filiere;
        private String previousSupervisor;
        private String newSupervisor;

        public Detail(String nom, String prenom, String filiere, String previousSupervisor, String newSupervisor) {
            this.nom = nom;
            this.prenom = prenom;
            this.filiere = filiere;
            this.previousSupervisor = previousSupervisor;
            this.newSupervisor = newSupervisor;
        }

        public String getNom() { return nom; }
        public String getPrenom() { return prenom; }
        public String getStudent() { return nom + " " + prenom; }
        public String getFiliere() { return filiere; }
        public String getPreviousSupervisor() { return previousSupervisor; }
        public String getNewSupervisor() { return newSupervisor; }
    }

    private LocalDate date;
    private LocalTime time;
    private List<Detail> details;

    public HistoriqueAffectation(LocalDate date, LocalTime time, List<Detail> details) {
        this.date = date;
        this.time = time;
        this.details = new ArrayList<>(details);
    }

    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public List<Detail> getDetails() { return details; }
}
