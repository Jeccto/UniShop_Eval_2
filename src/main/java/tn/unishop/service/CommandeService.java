package tn.unishop.service;

import tn.unishop.dao.CommandeDAO;
import tn.unishop.exception.MetierException;
import java.sql.SQLException;

public class CommandeService {
    private final CommandeDAO dao = new CommandeDAO();

    public int enregistrer(String nom, String email, int produitId, int quantite) throws SQLException {
        if (nom == null || nom.isBlank() || email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new MetierException(400, "Nom ou adresse e-mail invalide.");
        if (quantite < 1) throw new MetierException(400, "La quantité doit être supérieure à zéro.");
        return dao.enregistrer(nom, email, produitId, quantite);
    }
}
