package data;

import business.staff.StockItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockDAO {

    private static StockDAO singleton = null;

    private StockDAO() {
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement()) {

            stm.executeUpdate("""
                CREATE TABLE IF NOT EXISTS StockRestaurante (
                    RestauranteId INT NOT NULL,
                    IngredienteId INT NOT NULL,
                    Quantidade INT NOT NULL,
                    PRIMARY KEY (RestauranteId, IngredienteId),
                    FOREIGN KEY (RestauranteId) REFERENCES Restaurantes(Id) ON DELETE CASCADE,
                    FOREIGN KEY (IngredienteId) REFERENCES Ingredientes(Id) ON DELETE CASCADE,
                    CHECK (Quantidade >= 0)
                );
            """);

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public static StockDAO getInstance() {
        if (singleton == null) singleton = new StockDAO();
        return singleton;
    }

    public List<StockItem> listarStockDoRestaurante(int idRestaurante) {
        List<StockItem> res = new ArrayList<>();

        String sql = """
            SELECT i.Id as IngredienteId, i.Nome as IngredienteNome, s.Quantidade as Quantidade
            FROM StockRestaurante s
            JOIN Ingredientes i ON i.Id = s.IngredienteId
            WHERE s.RestauranteId=?
            ORDER BY i.Nome
        """;

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idRestaurante);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(new StockItem(
                            rs.getInt("IngredienteId"),
                            rs.getString("IngredienteNome"),
                            rs.getInt("Quantidade")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }

        return res;
    }


    public void consumirIngredientes(int restauranteId, java.util.Map<Integer, Integer> consumoPorIngrediente) {
        if (restauranteId <= 0) throw new IllegalArgumentException("Restaurante invalido");
        if (consumoPorIngrediente == null || consumoPorIngrediente.isEmpty()) return;

        try (Connection conn = DB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                consumirIngredientes(conn, restauranteId, consumoPorIngrediente);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    private void consumirIngredientes(Connection conn, int restauranteId, java.util.Map<Integer, Integer> consumoPorIngrediente) throws SQLException {
        String sql = """
        UPDATE StockRestaurante
        SET Quantidade = Quantidade - ?
        WHERE RestauranteId = ?
          AND IngredienteId = ?
          AND Quantidade >= ?
    """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (var entry : consumoPorIngrediente.entrySet()) {
                int ingredienteId = entry.getKey();
                int qtd = entry.getValue();

                if (ingredienteId <= 0) continue;
                if (qtd <= 0) continue;

                ps.setInt(1, qtd);
                ps.setInt(2, restauranteId);
                ps.setInt(3, ingredienteId);
                ps.setInt(4, qtd);

                int updated = ps.executeUpdate();
                if (updated == 0) {
                    throw new IllegalArgumentException("Stock insuficiente para ingrediente " + ingredienteId);
                }
            }
        }
    }

}
