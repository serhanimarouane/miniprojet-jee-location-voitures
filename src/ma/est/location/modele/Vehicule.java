package ma.est.location.modele;

public class Vehicule {
    private int id;
    private String immatriculation, marque, modele;
    private double tarifJour;
    private StatutVehicule statut;

    public Vehicule() {}
    public Vehicule(int id, String immatriculation, String marque, String modele, double tarifJour, StatutVehicule statut) {
        this.id = id; this.immatriculation = immatriculation; this.marque = marque;
        this.modele = modele; this.tarifJour = tarifJour; this.statut = statut;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public double getTarifJour() { return tarifJour; }
    public void setTarifJour(double tarifJour) { this.tarifJour = tarifJour; }
    public StatutVehicule getStatut() { return statut; }
    public void setStatut(StatutVehicule statut) { this.statut = statut; }
}