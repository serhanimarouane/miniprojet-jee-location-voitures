package ma.est.location.dao;

import java.sql.*;
import java.util.*;
import ma.est.location.modele.*;
import ma.est.location.util.ConnexionDB;

public class VehiculeDAO implements Dao<Vehicule> {
    public void ajouter(Vehicule v) throws Exception {
        String sql = "INSERT INTO vehicule(immatriculation, marque, modele, tarif_jour, statut) VALUES(?,?,?,?,?)";
        try (Connection c = ConnexionDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getImmatriculation()); ps.setString(2, v.getMarque());
            ps.setString(3, v.getModele()); ps.setDouble(4, v.getTarifJour());
            ps.setString(5, v.getStatut().name()); ps.executeUpdate();
        }
    }
    public void modifier(Vehicule v) throws Exception {
        String sql = "UPDATE vehicule SET immatriculation=?, marque=?, modele=?, tarif_jour=?, statut=? WHERE id=?";
        try (Connection c = ConnexionDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getImmatriculation()); ps.setString(2, v.getMarque());
            ps.setString(3, v.getModele()); ps.setDouble(4, v.getTarifJour());
            ps.setString(5, v.getStatut().name()); ps.setInt(6, v.getId()); ps.executeUpdate();
        }
    }
    public void supprimer(int id) throws Exception {
        try (Connection c = ConnexionDB.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM vehicule WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
    public Vehicule trouverParId(int id) throws Exception {
        try (Connection c = ConnexionDB.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM vehicule WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? new Vehicule(rs.getInt("id"), rs.getString("immatriculation"), rs.getString("marque"),
                rs.getString("modele"), rs.getDouble("tarif_jour"), StatutVehicule.valueOf(rs.getString("statut"))) : null;
        }
    }
    public List<Vehicule> listerTout() throws Exception {
        List<Vehicule> list = new ArrayList<>();
        try (Connection c = ConnexionDB.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM vehicule")) {
            while (rs.next()) {
                list.add(new Vehicule(rs.getInt("id"), rs.getString("immatriculation"), rs.getString("marque"),
                    rs.getString("modele"), rs.getDouble("tarif_jour"), StatutVehicule.valueOf(rs.getString("statut"))));
            }
        }
        return list;
    }
}