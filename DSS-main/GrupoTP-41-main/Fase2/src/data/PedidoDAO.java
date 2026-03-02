package data;

import business.encomendas.EstadoPedido;
import business.encomendas.MetodoPagamento;
import business.encomendas.Pedido;
import business.encomendas.PedidoResumo;
import business.encomendas.TipoConsumo;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public record PedidoFilaRow(
            int id,
            int idRestaurante,
            EstadoPedido estado,
            TipoConsumo tipoConsumo,
            BigDecimal total,
            LocalDateTime criadoEm,
            int atrasoMinutos
    ) {}

    private static PedidoDAO singleton = null;

    private PedidoDAO() {
    }

    public static PedidoDAO getInstance() {
        if (singleton == null) singleton = new PedidoDAO();
        return singleton;
    }

    public int criarPedido(int idRestaurante, TipoConsumo tipoConsumo, EstadoPedido estadoInicial) {
        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO Pedidos (IdRestaurante, Estado, TipoConsumo, MetodoPagamento, Total, OrdemFila, AtrasoMin) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idRestaurante);
                ps.setString(2, estadoInicial.name());
                ps.setString(3, tipoConsumo.name());
                ps.setNull(4, Types.VARCHAR);
                ps.setBigDecimal(5, new BigDecimal("0.00"));
                ps.setLong(6, System.currentTimeMillis());
                ps.setInt(7, 0);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Sem id gerado");
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public void atualizarPagamentoETotal(int idPedido, MetodoPagamento metodo, BigDecimal total) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE Pedidos SET MetodoPagamento=?, Total=? WHERE Id=?")) {
            ps.setString(1, metodo.name());
            ps.setBigDecimal(2, total);
            ps.setInt(3, idPedido);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public void atualizarEstado(int idPedido, EstadoPedido novoEstado) {
        String sql;

        if (novoEstado == EstadoPedido.PRONTO_PARA_ENTREGA) {
            sql = "UPDATE Pedidos SET Estado=?, OrdemFila=?, CozinhadoEm=CURRENT_TIMESTAMP WHERE Id=?";
        } else if (novoEstado == EstadoPedido.PRONTO) {
            sql = "UPDATE Pedidos SET Estado=?, OrdemFila=?, ProntoEm=CURRENT_TIMESTAMP WHERE Id=?";
        } else {
            sql = "UPDATE Pedidos SET Estado=?, OrdemFila=? WHERE Id=?";
        }

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, novoEstado.name());
            ps.setLong(2, System.currentTimeMillis());
            ps.setInt(3, idPedido);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public Pedido getPedidoSimples(int idPedido) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Pedidos WHERE Id=?")) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                int id = rs.getInt("Id");
                int idRest = rs.getInt("IdRestaurante");
                EstadoPedido estado = EstadoPedido.valueOf(rs.getString("Estado"));
                TipoConsumo tipo = TipoConsumo.valueOf(rs.getString("TipoConsumo"));

                String mp = rs.getString("MetodoPagamento");
                MetodoPagamento metodo = mp == null ? null : MetodoPagamento.valueOf(mp);

                Timestamp ts = rs.getTimestamp("CriadoEm");
                LocalDateTime criado = ts.toLocalDateTime();

                return new Pedido(id, idRest, estado, tipo, metodo, criado, List.of());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public PedidoResumo getPedidoResumo(int idPedido) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Pedidos WHERE Id=?")) {

            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                int id = rs.getInt("Id");
                int idRest = rs.getInt("IdRestaurante");
                EstadoPedido estado = EstadoPedido.valueOf(rs.getString("Estado"));
                TipoConsumo tipo = TipoConsumo.valueOf(rs.getString("TipoConsumo"));
                BigDecimal total = rs.getBigDecimal("Total");

                Timestamp ts = rs.getTimestamp("CriadoEm");
                LocalDateTime criado = ts.toLocalDateTime();

                return new PedidoResumo(id, idRest, estado, tipo, total, criado);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public List<PedidoResumo> listarPedidosPorRestauranteEEstado(int idRestaurante, EstadoPedido estado) {
        List<PedidoResumo> res = new ArrayList<>();

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM Pedidos WHERE IdRestaurante=? AND Estado=? ORDER BY OrdemFila ASC, CriadoEm ASC")) {

            ps.setInt(1, idRestaurante);
            ps.setString(2, estado.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) res.add(mapResumo(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }

        return res;
    }

    public List<PedidoFilaRow> listarFilaComAtraso(int idRestaurante, EstadoPedido estado) {
        List<PedidoFilaRow> res = new ArrayList<>();

        String sql = "SELECT * FROM Pedidos WHERE IdRestaurante=? AND Estado=? ORDER BY OrdemFila ASC, CriadoEm ASC";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idRestaurante);
            ps.setString(2, estado.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("Id");
                    int idRest = rs.getInt("IdRestaurante");
                    EstadoPedido est = EstadoPedido.valueOf(rs.getString("Estado"));
                    TipoConsumo tipo = TipoConsumo.valueOf(rs.getString("TipoConsumo"));
                    BigDecimal total = rs.getBigDecimal("Total");
                    Timestamp ts = rs.getTimestamp("CriadoEm");
                    LocalDateTime criado = ts.toLocalDateTime();
                    int atraso = rs.getInt("AtrasoMin");
                    if (rs.wasNull()) atraso = 0;

                    res.add(new PedidoFilaRow(id, idRest, est, tipo, total, criado, atraso));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }

        return res;
    }

    public PedidoResumo proximoPedido(int idRestaurante, EstadoPedido estado) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM Pedidos WHERE IdRestaurante=? AND Estado=? ORDER BY OrdemFila ASC, CriadoEm ASC LIMIT 1")) {

            ps.setInt(1, idRestaurante);
            ps.setString(2, estado.name());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return mapResumo(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public void adiarPedidoParaOFimEAtraso(int idPedido, int minutosExtra) {
        try (Connection conn = DB.getConnection()) {

            int idRest;
            EstadoPedido estado;

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT IdRestaurante, Estado FROM Pedidos WHERE Id=?")) {
                ps.setInt(1, idPedido);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new IllegalArgumentException("Pedido nao existe");
                    idRest = rs.getInt(1);
                    estado = EstadoPedido.valueOf(rs.getString(2));
                }
            }

            long maxOrdem;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(MAX(OrdemFila), 0) FROM Pedidos WHERE IdRestaurante=? AND Estado=?")) {
                ps.setInt(1, idRest);
                ps.setString(2, estado.name());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    maxOrdem = rs.getLong(1);
                }
            }

            long novaOrdem = Math.max(maxOrdem + 1, System.currentTimeMillis());

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Pedidos SET OrdemFila=?, AtrasoMin=COALESCE(AtrasoMin,0)+? WHERE Id=?")) {
                ps.setLong(1, novaOrdem);
                ps.setInt(2, minutosExtra);
                ps.setInt(3, idPedido);
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public void adiarPedidoParaOFim(int idPedido) {
        adiarPedidoParaOFimEAtraso(idPedido, 0);
    }

    public Integer tempoMedioEntregaMinutos(Integer idRestaurante) {
        String sql;
        if (idRestaurante == null) {
            sql = """
                SELECT AVG(TIMESTAMPDIFF(MINUTE, CriadoEm, ProntoEm))
                FROM Pedidos
                WHERE Estado='PRONTO' AND ProntoEm IS NOT NULL
            """;
        } else {
            sql = """
                SELECT AVG(TIMESTAMPDIFF(MINUTE, CriadoEm, ProntoEm))
                FROM Pedidos
                WHERE IdRestaurante=? AND Estado='PRONTO' AND ProntoEm IS NOT NULL
            """;
        }

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (idRestaurante != null) ps.setInt(1, idRestaurante);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                double v = rs.getDouble(1);
                if (rs.wasNull()) return null;
                return (int) Math.round(v);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public BigDecimal faturacaoPedidosProntos(Integer idRestaurante) {
        String sql;
        if (idRestaurante == null) {
            sql = "SELECT COALESCE(SUM(Total), 0) FROM Pedidos WHERE Estado='PRONTO'";
        } else {
            sql = "SELECT COALESCE(SUM(Total), 0) FROM Pedidos WHERE IdRestaurante=? AND Estado='PRONTO'";
        }

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (idRestaurante != null) ps.setInt(1, idRestaurante);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    private PedidoResumo mapResumo(ResultSet rs) throws SQLException {
        int id = rs.getInt("Id");
        int idRest = rs.getInt("IdRestaurante");
        EstadoPedido est = EstadoPedido.valueOf(rs.getString("Estado"));
        TipoConsumo tipo = TipoConsumo.valueOf(rs.getString("TipoConsumo"));
        BigDecimal total = rs.getBigDecimal("Total");

        Timestamp ts = rs.getTimestamp("CriadoEm");
        LocalDateTime criado = ts.toLocalDateTime();

        return new PedidoResumo(id, idRest, est, tipo, total, criado);
    }


    public void apagarPedido(int idPedido) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Pedidos WHERE Id=?")) {
            ps.setInt(1, idPedido);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

}
