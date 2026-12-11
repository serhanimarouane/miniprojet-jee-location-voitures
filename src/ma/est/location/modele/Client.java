package ma.est.location.modele;

public class Client {
    private int id;
    private String nom, prenom, cin;
    private boolean permisValide;

    public Client() {}
    public Client(int id, String nom, String prenom, String cin, boolean permisValide) {
        this.id = id; this.nom = nom; this.prenom = prenom; this.cin = cin; this.permisValide = permisValide;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public boolean isPermisValide() { return permisValide; }
    public void setPermisValide(boolean permisValide) { this.permisValide = permisValide; }
}