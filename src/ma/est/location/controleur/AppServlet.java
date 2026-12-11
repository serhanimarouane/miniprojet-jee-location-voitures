package ma.est.location.controleur;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/app")
public class AppServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final List<String[]> VEHICULES = new ArrayList<>();
    private static final List<String[]> CLIENTS = new ArrayList<>();
    private static final List<String[]> LOCATIONS = new ArrayList<>();

    private void forwardIndex(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("vehicules", VEHICULES);
        req.setAttribute("clients", CLIENTS);
        req.setAttribute("locations", LOCATIONS);
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        forwardIndex(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("addVehicule".equals(action)) {
            VEHICULES.add(new String[]{
                req.getParameter("marque").trim(),
                req.getParameter("modele").trim(),
                req.getParameter("matricule").trim(),
                req.getParameter("prix").trim()
            });
            req.setAttribute("message", "Vehicule ajoute.");
        } else if ("addClient".equals(action)) {
            CLIENTS.add(new String[]{
                req.getParameter("nom").trim(),
                req.getParameter("telephone").trim(),
                req.getParameter("cin").trim()
            });
            req.setAttribute("message", "Client ajoute.");
        } else if ("addLocation".equals(action)) {
            LOCATIONS.add(new String[]{
                req.getParameter("clientNom").trim(),
                req.getParameter("voitureInfo").trim(),
                req.getParameter("jours").trim()
            });
            req.setAttribute("message", "Location enregistree.");
        }

        forwardIndex(req, resp);
    }
}
