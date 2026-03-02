package data;

import business.catalogo.Ingrediente;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class IngredienteDAO implements Map<Integer, Ingrediente> {

    private static IngredienteDAO singleton = null;

    private IngredienteDAO() {
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement()) {

            String sql = """
                CREATE TABLE IF NOT EXISTS Ingredientes (
                    Id INT NOT NULL AUTO_INCREMENT,
                    Nome VARCHAR(255) NOT NULL,
                    PRIMARY KEY (Id),
                    UNIQUE (Nome)
                );
            """;
            stm.executeUpdate(sql);

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public static IngredienteDAO getInstance() {
        if (singleton == null) singleton = new IngredienteDAO();
        return singleton;
    }

    public Integer getIdByNome(String nome) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT Id FROM Ingredientes WHERE Nome=?")) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return null;
    }

    public int ensureIngrediente(String nome) {
        Integer existing = getIdByNome(nome);
        if (existing != null) return existing;

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO Ingredientes (Nome) VALUES (?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nome);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        throw new NullPointerException("Nao foi possivel criar ingrediente");
    }

    @Override
    public Ingrediente get(Object key) {
        Ingrediente r = null;
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT * FROM Ingredientes WHERE Id='" + key + "'")) {
            if (rs.next()) r = new Ingrediente(rs.getInt("Id"), rs.getString("Nome"));
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return r;
    }

    @Override
    public Ingrediente put(Integer key, Ingrediente value) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO Ingredientes (Nome) VALUES (?)")) {
            ps.setString(1, value.getNome());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return value;
    }

    @Override public int size() { throw new UnsupportedOperationException(); }
    @Override public boolean isEmpty() { throw new UnsupportedOperationException(); }
    @Override public boolean containsKey(Object key) { throw new UnsupportedOperationException(); }
    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends Ingrediente> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() {
        Set<Integer> res = new HashSet<>();
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT Id FROM Ingredientes")) {
            while (rs.next()) res.add(rs.getInt("Id"));
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }
    @Override public Collection<Ingrediente> values() { return keySet().stream().map(this::get).collect(Collectors.toList()); }
    @Override public Set<Entry<Integer, Ingrediente>> entrySet() { return keySet().stream().map(k -> Map.entry(k, get(k))).collect(Collectors.toSet()); }
    @Override public Ingrediente remove(Object key) { throw new UnsupportedOperationException(); }
    @Override public void clear() { throw new UnsupportedOperationException(); }
}
