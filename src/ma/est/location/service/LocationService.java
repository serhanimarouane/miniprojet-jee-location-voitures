package ma.est.location.service;

import ma.est.location.dao.VehiculeDAO;
import ma.est.location.modele.StatutVehicule;
import ma.est.location.modele.Vehicule;

public class LocationService {
    private final VehiculeDAO vehiculeDAO = new VehiculeDAO();

    public double calculerPrix(double tarifJour, int jours) {
        return Math.max(1, jours) * tarifJour;
    }

    public void changerStatutVehicule(int vehiculeId, StatutVehicule statut) throws Exception {
        Vehicule v = vehiculeDAO.trouverParId(vehiculeId);
        if (v != null) {
            v.setStatut(statut);
            vehiculeDAO.modifier(v);
        }
    }
}