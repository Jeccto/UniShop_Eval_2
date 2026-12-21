package tn.unishop.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import tn.unishop.exception.MetierException;
import tn.unishop.service.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/*")
public class ApiServlet extends HttpServlet {
    public record DemandeCommande(String nom, String email, int produitId, int quantite) { }

    private final ProduitService produits = new ProduitService();
    private final CommandeService commandes = new CommandeService();
    private final ObjectMapper json = new ObjectMapper();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        try {
            if (path.equals("/produits")) {
                String q = req.getParameter("q");
                send(res, 200, q == null ? produits.lister() : produits.rechercher(q));
            } else if (path.matches("/produits/\\d{1,9}")) {
                int id = Integer.parseInt(path.substring("/produits/".length()));
                var p = produits.trouverParId(id);
                if (p.isPresent()) send(res, 200, p.get()); else erreur(res, 404, "Produit introuvable.");
            } else erreur(res, 404, "Ressource inconnue.");
        } catch (SQLException e) { log("Erreur SQL", e); erreur(res, 500, "Erreur interne."); }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!"/commandes".equals(req.getPathInfo())) { erreur(res, 404, "Ressource inconnue."); return; }
        if (req.getContentType() == null || !req.getContentType().startsWith("application/json")) {
            erreur(res, 415, "Content-Type application/json attendu."); return;
        }
        req.setCharacterEncoding("UTF-8");
        try {
            DemandeCommande d = json.readValue(req.getReader(), DemandeCommande.class);
            if (d == null) throw new MetierException(400, "Corps vide.");
            int id = commandes.enregistrer(d.nom(), d.email(), d.produitId(), d.quantite());
            send(res, 201, Map.of("commandeId", id));
        } catch (JsonProcessingException e) { erreur(res, 400, "JSON invalide."); }
          catch (MetierException e) { erreur(res, e.getStatus(), e.getMessage()); }
          catch (SQLException e) { log("Erreur SQL", e); erreur(res, 500, "Erreur interne."); }
    }

    private void send(HttpServletResponse res, int status, Object body) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        json.writeValue(res.getWriter(), body);
    }
    private void erreur(HttpServletResponse res, int status, String message) throws IOException {
        send(res, status, Map.of("erreur", message));
    }
}
