package ma.est.location.controleur;

import ma.est.location.service.LocationService;

public class MainControleur {
    private final LocationService service = new LocationService();

    public double estimerTotal(double tarifJour, int jours) {
        return service.calculerPrix(tarifJour, jours);
    }
}

