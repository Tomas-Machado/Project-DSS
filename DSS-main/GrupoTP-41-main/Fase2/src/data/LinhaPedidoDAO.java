package data;

import business.encomendas.LinhaPedido;
import business.encomendas.TipoItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LinhaPedidoDAO {

    private static LinhaPedidoDAO singleton = null;

    private LinhaPedidoDAO() {
    }

    public static LinhaPedidoDAO getInstance() {
        if (singleton == null) singleton = new LinhaPedidoDAO();
        return singleton;
    }

    public int adicionarLinha(int idPedido, LinhaPedido linha) {
        try (Connection conn = DB.getConnection()) {

            String sql = "INSERT INTO LinhasPedido (IdPedido, TipoItem, ItemId, NomeItem, Quantidade, PrecoUnitario, Mensagem) VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idPedido);
                ps.setString(2, linha.getTipoItem().name());
                ps.setInt(3, linha.getItemId());
                ps.setString(4, linha.getNomeItem());
                ps.setInt(5, linha.getQuantidade());
                ps.setBigDecimal(6, linha.getPrecoUnitario());

                String msg = linha.getMensagem();
                if (msg == null) ps.setNull(7, java.sql.Types.VARCHAR);
                else ps.setString(7, msg);

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Sem id gerado para a linha");
                    return keys.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }


    public List<LinhaPedido> linhasDoPedido(int idPedido) {
        List<LinhaPedido> res = new ArrayList<>();

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM LinhasPedido WHERE IdPedido=? ORDER BY Id")) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("Id");
                    TipoItem tipo = TipoItem.valueOf(rs.getString("TipoItem"));
                    int itemId = rs.getInt("ItemId");
                    String nome = rs.getString("NomeItem");
                    int qtd = rs.getInt("Quantidade");
                    var pu = rs.getBigDecimal("PrecoUnitario");
                    String msg = rs.getString("Mensagem");

                    res.add(new LinhaPedido(id, tipo, itemId, nome, qtd, pu, msg));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }

        return res;
    }
}
