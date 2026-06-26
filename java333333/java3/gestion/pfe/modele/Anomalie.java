package gestion.pfe.modele;

public class Anomalie {
    public enum Severite { ERREUR, AVERTISSEMENT }
    
    private Severite severite;
    private String description;
    private String suggestion;
    private String type;

    public Anomalie(Severite severite, String description, String suggestion) {
        this(severite, description, suggestion, null);
    }

    public Anomalie(Severite severite, String description, String suggestion, String type) {
        this.severite = severite;
        this.description = description;
        this.suggestion = suggestion;
        this.type = type;
    }

    public Severite getSeverite() { return severite; }
    public String getDescription() { return description; }
    public String getSuggestion() { return suggestion; }
    public String getType() { return type; }

    @Override
    public String toString() {
        return "[" + severite + "] " + description + " — " + suggestion;
    }
}
