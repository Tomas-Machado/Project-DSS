package data;

import business.catalogo.Restaurante;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class RestauranteDAO implements Map<Integer, Restaurante> {

    private static RestauranteDAO singleton = null;

    private RestauranteDAO() {
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement()) {

            String sql = """
                CREATE TABLE IF NOT EXISTS Restaurantes (
                    Id INT NOT NULL AUTO_INCREMENT,
                    Nome VARCHAR(255) NOT NULL,
                    PRIMARY KEY (Id)
                );
            """;
            stm.executeUpdate(sql);

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public static RestauranteDAO getInstance() {
        if (RestauranteDAO.singleton == null) {
            RestauranteDAO.singleton = new RestauranteDAO();
        }
        return RestauranteDAO.singleton;
    }

    @Override
    public int size() {
        int i = 0;
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT count(*) FROM Restaurantes")) {
            if (rs.next()) i = rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return i;
    }

    @Override
    public boolean isEmpty() {
        return this.size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        boolean r;
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT Id FROM Restaurantes WHERE Id='" + key + "'")) {
            r = rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return r;
    }

    @Override
    public Restaurante get(Object key) {
        Restaurante r = null;
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT * FROM Restaurantes WHERE Id='" + key + "'")) {
            if (rs.next()) {
                r = new Restaurante(rs.getInt("Id"), rs.getString("Nome"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return r;
    }

    @Override
    public Restaurante put(Integer key, Restaurante value) {
        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO Restaurantes (Nome) VALUES (?)";
            try (PreparedStatement pstm = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstm.setString(1, value.getNome());
                pstm.executeUpdate();
                try (ResultSet keys = pstm.getGeneratedKeys()) {
                    if (keys.next()) {
                        int newId = keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return value;
    }

    @Override
    public Restaurante remove(Object key) {
        Restaurante value = this.get(key);
        try (Connection conn = DB.getConnection();
             PreparedStatement pstm = conn.prepareStatement("DELETE FROM Restaurantes WHERE Id = ?")) {
            pstm.setInt(1, (Integer) key);
            pstm.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return value;
    }

    @Override
    public void clear() {
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement()) {
            stm.executeUpdate("TRUNCATE Restaurantes");
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    @Override
    public Set<Integer> keySet() {
        Set<Integer> res = new HashSet<>();
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT Id FROM Restaurantes")) {
            while (rs.next()) res.add(rs.getInt("Id"));
        } catch (Exception e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    @Override
    public Collection<Restaurante> values() {
        return this.keySet().stream().map(this::get).collect(Collectors.toList());
    }

    @Override
    public Set<Entry<Integer, Restaurante>> entrySet() {
        return this.keySet().stream().map(k -> Map.entry(k, this.get(k))).collect(Collectors.toSet());
    }

    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends Restaurante> m) { m.forEach(this::put); }
}
