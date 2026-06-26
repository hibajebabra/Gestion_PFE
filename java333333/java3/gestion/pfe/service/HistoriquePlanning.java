package gestion.pfe.service;

import gestion.pfe.modele.Soutenance;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class HistoriquePlanning {
    private LocalDate date;
    private LocalTime time;
    private List<Soutenance> soutenances;

    public HistoriquePlanning(LocalDate date, LocalTime time, List<Soutenance> soutenances) {
        this.date = date;
        this.time = time;
        this.soutenances = new ArrayList<>(soutenances);
    }

    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public List<Soutenance> getSoutenances() { return soutenances; }
}
