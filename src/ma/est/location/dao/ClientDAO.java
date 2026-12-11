package ma.est.location.dao;

import java.sql.*;
import java.util.*;
import ma.est.location.modele.Client;
import ma.est.location.util.ConnexionDB;

public class ClientDAO implements Dao<Client> {
    public void ajouter(Client cl) throws Exception {
        String sql = "INSERT INTO client(nom, prenom, cin, permis_valide) VALUES(?,?,?,?)";
        try (Connection c = ConnexionDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cl.getNom()); ps.setString(2, cl.getPrenom());
            ps.setString(3, cl.getCin()); ps.setBoolean(4, cl.isPermisValide()); ps.executeUpdate();
        }
    }
    public void modifier(Client cl) throws Exception {
        String sql = "UPDATE client SET nom=?, prenom=?, cin=?, permis_valide=? WHERE id=?";
        try (Connection c = ConnexionDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cl.getNom()); ps.setString(2, cl.getPrenom());
            ps.setString(3, cl.getCin()); ps.setBoolean(4, cl.isPermisValide()); ps.setInt(5, cl.getId()); ps.executeUpdate();
        }
    }
    public void supprimer(int id) throws Exception {
        try (Connection c = ConnexionDB.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM client WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
    public Client trouverParId(int id) throws Exception {
        try (Connection c = ConnexionDB.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM client WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? new Client(rs.getInt("id"), rs.getString("nom"), rs.getString("prenom"), rs.getString("cin"), rs.getBoolean("permis_valide")) : null;
        }
    }
    public List<Client> listerTout() throws Exception {
        List<Client> list = new ArrayList<>();
        try (Connection c = ConnexionDB.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM client")) {
            while (rs.next()) {
                list.add(new Client(rs.getInt("id"), rs.getString("nom"), rs.getString("prenom"), rs.getString("cin"), rs.getBoolean("permis_valide")));
            }
        }
        return list;
    }
}
