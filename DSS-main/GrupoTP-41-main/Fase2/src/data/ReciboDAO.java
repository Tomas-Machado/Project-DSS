package data;

import business.encomendas.Recibo;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;

public class ReciboDAO {

    private static ReciboDAO singleton = null;

    private ReciboDAO() {
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement()) {

            stm.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Recibos (
                    Id INT NOT NULL AUTO_INCREMENT,
                    PedidoId INT NOT NULL,
                    Nif VARCHAR(9),
                    Total DECIMAL(10,2) NOT NULL,
                    CriadoEm TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    PRIMARY KEY (Id),
                    UNIQUE (PedidoId),
                    FOREIGN KEY (PedidoId) REFERENCES Pedidos(Id) ON DELETE CASCADE
                );
            """);

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public static ReciboDAO getInstance() {
        if (singleton == null) singleton = new ReciboDAO();
        return singleton;
    }

    public Recibo criarRecibo(int pedidoId, String nif, BigDecimal total) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO Recibos (PedidoId, Nif, Total) VALUES (?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, pedidoId);

            if (nif == null || nif.isBlank()) ps.setNull(2, Types.VARCHAR);
            else ps.setString(2, nif);

            ps.setBigDecimal(3, total);
            ps.executeUpdate();

            int id;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Sem id gerado");
                id = keys.getInt(1);
            }

            try (PreparedStatement ps2 = conn.prepareStatement("SELECT CriadoEm FROM Recibos WHERE Id=?")) {
                ps2.setInt(1, id);
                try (ResultSet rs = ps2.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Recibo nao encontrado");
                    Timestamp ts = rs.getTimestamp(1);
                    LocalDateTime criado = ts.toLocalDateTime();
                    return new Recibo(id, pedidoId, (nif == null || nif.isBlank()) ? null : nif, total, criado);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }
}
