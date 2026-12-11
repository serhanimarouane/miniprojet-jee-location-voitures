package ma.est.location.controleur;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/location")
public class LocationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final List<String[]> VEHICULES = new ArrayList<>();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("vehicules", VEHICULES);
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String imm = req.getParameter("immatriculation");
        String marque = req.getParameter("marque");
        String modele = req.getParameter("modele");
        String tarif = req.getParameter("tarif");

        if (imm != null && !imm.isBlank()) {
            VEHICULES.add(new String[]{imm.trim(), marque.trim(), modele.trim(), tarif.trim()});
            req.setAttribute("message", "Vehicule ajoute avec succes.");
        }
        req.setAttribute("vehicules", VEHICULES);
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }
}