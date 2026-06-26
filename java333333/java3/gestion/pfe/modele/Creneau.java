package gestion.pfe.modele;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class Creneau {
    private LocalDate date;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private String type;

    public Creneau() {}

    public Creneau(LocalDate date, LocalTime heureDebut, LocalTime heureFin, String type) {
        this.date = date;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
        this.type = type;
    }

    public String getCleSlot(String salleId) {
        return salleId + "_" + date + "_" + heureDebut;
    }

    public boolean chevauche(Creneau autre) {
        if (!this.date.equals(autre.date)) return false;
        return this.heureDebut.isBefore(autre.heureFin) && autre.heureDebut.isBefore(this.heureFin);
    }

    public long pauseMinutes(Creneau precedent) {
        if (!this.date.equals(precedent.date)) return 1000;
        return Duration.between(precedent.heureFin, this.heureDebut).toMinutes();
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getHeureDebut() { return heureDebut; }
    public void setHeureDebut(LocalTime heureDebut) { this.heureDebut = heureDebut; }
    public LocalTime getHeureFin() { return heureFin; }
    public void setHeureFin(LocalTime heureFin) { this.heureFin = heureFin; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
