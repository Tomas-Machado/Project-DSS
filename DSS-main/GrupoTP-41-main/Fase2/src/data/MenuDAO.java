package data;

import business.catalogo.Menu;
import business.catalogo.Produto;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class MenuDAO implements Map<Integer, Menu> {

    private static MenuDAO singleton = null;

    private static final ProdutoDAO produtosDAO = ProdutoDAO.getInstance();

    private MenuDAO() {
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement()) {

            stm.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Menus (
                    Id INT NOT NULL AUTO_INCREMENT,
                    Nome VARCHAR(255) NOT NULL,
                    PRIMARY KEY (Id)
                );
            """);

            stm.executeUpdate("""
                CREATE TABLE IF NOT EXISTS MenuProdutos (
                    MenuId INT NOT NULL,
                    ProdutoId INT NOT NULL,
                    PRIMARY KEY (MenuId, ProdutoId),
                    FOREIGN KEY (MenuId) REFERENCES Menus(Id) ON DELETE CASCADE,
                    FOREIGN KEY (ProdutoId) REFERENCES Produtos(Id) ON DELETE CASCADE
                );
            """);

            stm.executeUpdate("""
                CREATE TABLE IF NOT EXISTS RestauranteMenus (
                    RestauranteId INT NOT NULL,
                    MenuId INT NOT NULL,
                    PRIMARY KEY (RestauranteId, MenuId),
                    FOREIGN KEY (RestauranteId) REFERENCES Restaurantes(Id) ON DELETE CASCADE,
                    FOREIGN KEY (MenuId) REFERENCES Menus(Id) ON DELETE CASCADE
                );
            """);

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public static MenuDAO getInstance() {
        if (singleton == null) singleton = new MenuDAO();
        return singleton;
    }

    public void associarMenuARestaurante(int restauranteId, int menuId) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT IGNORE INTO RestauranteMenus (RestauranteId, MenuId) VALUES (?, ?)")) {
            ps.setInt(1, restauranteId);
            ps.setInt(2, menuId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public List<Menu> menusDoRestaurante(int restauranteId) {
        List<Menu> res = new ArrayList<>();
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT MenuId FROM RestauranteMenus WHERE RestauranteId=?")) {
            ps.setInt(1, restauranteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Menu m = get(rs.getInt(1));
                    if (m != null) res.add(m);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    private List<Produto> getProdutosDoMenu(int menuId) {
        List<Produto> res = new ArrayList<>();
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT ProdutoId FROM MenuProdutos WHERE MenuId=?")) {
            ps.setInt(1, menuId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produto p = produtosDAO.get(rs.getInt(1));
                    if (p != null) res.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    @Override
    public Menu get(Object key) {
        Menu r = null;
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT * FROM Menus WHERE Id='" + key + "'")) {
            if (rs.next()) {
                int id = rs.getInt("Id");
                String nome = rs.getString("Nome");
                r = new Menu(id, nome, getProdutosDoMenu(id));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return r;
    }

    @Override
    public Menu put(Integer key, Menu value) {
        try (Connection conn = DB.getConnection()) {
            int menuId;

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Menus (Nome) VALUES (?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, value.getNome());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Sem generated key");
                    menuId = keys.getInt(1);
                }
            }

            for (Produto p : value.getProdutos()) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT IGNORE INTO MenuProdutos (MenuId, ProdutoId) VALUES (?, ?)")) {
                    ps.setInt(1, menuId);
                    ps.setInt(2, p.getId());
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
             ResultSet rs = stm.executeQuery("SELECT Id FROM Menus")) {
            while (rs.next()) res.add(rs.getInt("Id"));
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    @Override
    public Collection<Menu> values() {
        return keySet().stream().map(this::get).collect(Collectors.toList());
    }

    @Override
    public Set<Entry<Integer, Menu>> entrySet() {
        return keySet().stream().map(k -> Map.entry(k, get(k))).collect(Collectors.toSet());
    }

    @Override public int size() { throw new UnsupportedOperationException(); }
    @Override public boolean isEmpty() { throw new UnsupportedOperationException(); }
    @Override public boolean containsKey(Object key) { throw new UnsupportedOperationException(); }
    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public Menu remove(Object key) { throw new UnsupportedOperationException(); }
    @Override public void clear() { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends Menu> m) { m.forEach(this::put); }
}
