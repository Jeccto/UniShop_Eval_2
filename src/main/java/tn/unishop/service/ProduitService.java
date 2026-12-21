package tn.unishop.service;

import tn.unishop.dao.ProduitDAO;
import tn.unishop.model.Produit;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProduitService {
    private final ProduitDAO dao = new ProduitDAO();
    public List<Produit> lister() throws SQLException { return dao.lister(); }
    public List<Produit> rechercher(String terme) throws SQLException { return dao.rechercher(terme == null ? "" : terme); }
    public Optional<Produit> trouverParId(int id) throws SQLException { return dao.trouverParId(id); }
}
