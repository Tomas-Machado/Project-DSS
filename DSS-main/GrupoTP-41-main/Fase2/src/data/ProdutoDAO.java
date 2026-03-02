package data;

import business.catalogo.Ingrediente;
import business.catalogo.Produto;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class ProdutoDAO implements Map<Integer, Produto> {

    private static ProdutoDAO singleton = null;

    private static final IngredienteDAO INGREDIENTE_DAO = IngredienteDAO.getInstance();

    private ProdutoDAO() {
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement()) {

            stm.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Produtos (
                    Id INT NOT NULL AUTO_INCREMENT,
                    Nome VARCHAR(255) NOT NULL,
                    Preco DECIMAL(10,2) NOT NULL,
                    PRIMARY KEY (Id)
                );
            """);

            stm.executeUpdate("""
                CREATE TABLE IF NOT EXISTS ProdutoIngredientes (
                    ProdutoId INT NOT NULL,
                    IngredienteId INT NOT NULL,
                    PRIMARY KEY (ProdutoId, IngredienteId),
                    FOREIGN KEY (ProdutoId) REFERENCES Produtos(Id) ON DELETE CASCADE,
                    FOREIGN KEY (IngredienteId) REFERENCES Ingredientes(Id) ON DELETE CASCADE
                );
            """);

            stm.executeUpdate("""
                CREATE TABLE IF NOT EXISTS ProdutoAlergenos (
                    ProdutoId INT NOT NULL,
                    Alergeno VARCHAR(255) NOT NULL,
                    PRIMARY KEY (ProdutoId, Alergeno),
                    FOREIGN KEY (ProdutoId) REFERENCES Produtos(Id) ON DELETE CASCADE
                );
            """);

            stm.executeUpdate("""
                CREATE TABLE IF NOT EXISTS RestauranteProdutos (
                    RestauranteId INT NOT NULL,
                    ProdutoId INT NOT NULL,
                    PRIMARY KEY (RestauranteId, ProdutoId),
                    FOREIGN KEY (RestauranteId) REFERENCES Restaurantes(Id) ON DELETE CASCADE,
                    FOREIGN KEY (ProdutoId) REFERENCES Produtos(Id) ON DELETE CASCADE
                );
            """);

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public static ProdutoDAO getInstance() {
        if (singleton == null) singleton = new ProdutoDAO();
        return singleton;
    }

    public void associarProdutoARestaurante(int restauranteId, int produtoId) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT IGNORE INTO RestauranteProdutos (RestauranteId, ProdutoId) VALUES (?, ?)")) {
            ps.setInt(1, restauranteId);
            ps.setInt(2, produtoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public List<Produto> produtosDoRestaurante(int restauranteId) {
        List<Produto> res = new ArrayList<>();
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT ProdutoId FROM RestauranteProdutos WHERE RestauranteId=?")) {
            ps.setInt(1, restauranteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int pid = rs.getInt(1);
                    Produto p = get(pid);
                    if (p != null) res.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    private List<Ingrediente> getIngredientesDoProduto(int produtoId) {
        List<Ingrediente> res = new ArrayList<>();
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT IngredienteId FROM ProdutoIngredientes WHERE ProdutoId=?")) {
            ps.setInt(1, produtoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(INGREDIENTE_DAO.get(rs.getInt(1)));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    private List<String> getAlergenosDoProduto(int produtoId) {
        List<String> res = new ArrayList<>();
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT Alergeno FROM ProdutoAlergenos WHERE ProdutoId=?")) {
            ps.setInt(1, produtoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) res.add(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    @Override
    public Produto get(Object key) {
        Produto r = null;
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT * FROM Produtos WHERE Id='" + key + "'")) {
            if (rs.next()) {
                int id = rs.getInt("Id");
                String nome = rs.getString("Nome");
                BigDecimal preco = rs.getBigDecimal("Preco");

                List<Ingrediente> ings = getIngredientesDoProduto(id);
                List<String> al = getAlergenosDoProduto(id);

                r = new Produto(id, nome, preco, ings, al);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return r;
    }

    @Override
    public Produto put(Integer key, Produto value) {
        try (Connection conn = DB.getConnection()) {
            int produtoId;

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Produtos (Nome, Preco) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, value.getNome());
                ps.setBigDecimal(2, value.getPreco());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Sem generated key");
                    produtoId = keys.getInt(1);
                }
            }

            for (Ingrediente ing : value.getIngredientes()) {
                int ingId = INGREDIENTE_DAO.ensureIngrediente(ing.getNome());
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT IGNORE INTO ProdutoIngredientes (ProdutoId, IngredienteId) VALUES (?, ?)")) {
                    ps.setInt(1, produtoId);
                    ps.setInt(2, ingId);
                    ps.executeUpdate();
                }
            }

            for (String alergeno : value.getAlergenos()) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT IGNORE INTO ProdutoAlergenos (ProdutoId, Alergeno) VALUES (?, ?)")) {
                    ps.setInt(1, produtoId);
                    ps.setString(2, alergeno);
                    ps.executeUpdate();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }

        return value;
    }

    @Override
    public Set<Integer> keySet() {
        Set<Integer> res = new HashSet<>();
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT Id FROM Produtos")) {
            while (rs.next()) res.add(rs.getInt("Id"));
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    @Override
    public Collection<Produto> values() {
        return keySet().stream().map(this::get).collect(Collectors.toList());
    }

    @Override
    public Set<Entry<Integer, Produto>> entrySet() {
        return keySet().stream().map(k -> Map.entry(k, get(k))).collect(Collectors.toSet());
    }

    @Override public int size() { throw new UnsupportedOperationException(); }
    @Override public boolean isEmpty() { throw new UnsupportedOperationException(); }
    @Override public boolean containsKey(Object key) { throw new UnsupportedOperationException(); }
    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public Produto remove(Object key) { throw new UnsupportedOperationException(); }
    @Override public void clear() { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends Produto> m) { m.forEach(this::put); }
}
