package data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import business.encomendas.AcaoIngrediente;
import business.encomendas.AlteracaoIngrediente;


public class LinhaPedidoIngredientesDAO {

    private static LinhaPedidoIngredientesDAO singleton = null;

    private LinhaPedidoIngredientesDAO() {
    }

    public static LinhaPedidoIngredientesDAO getInstance() {
        if (singleton == null) singleton = new LinhaPedidoIngredientesDAO();
        return singleton;
    }

    public List<String> alteracoesDaLinha(int linhaId) {
        if (linhaId <= 0) throw new IllegalArgumentException("Linha invalida");

        List<String> res = new ArrayList<>();

        String sql = """
            SELECT i.Nome, lpi.Acao, lpi.Quantidade
            FROM LinhaPedidoIngredientes lpi
            JOIN Ingredientes i ON i.Id = lpi.IngredienteId
            WHERE lpi.LinhaId = ?
            ORDER BY i.Nome
        """;

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, linhaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nome = rs.getString(1);
                    String acao = rs.getString(2);
                    int qtd = rs.getInt(3);

                    res.add(formatar(nome, acao, qtd));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }

        return Collections.unmodifiableList(res);
    }

    private String formatar(String nome, String acao, int qtd) {
        String n = (nome == null) ? "" : nome.trim();
        String a = (acao == null) ? "" : acao.trim().toUpperCase();

        String prefixo = "";
        if (a.equals("ADD") || a.equals("EXTRA")) prefixo = "+";
        else if (a.equals("REM") || a.equals("SEM")) prefixo = "menos ";

        if (prefixo.equals("+")) return "+ " + qtd + " " + n;
        if (prefixo.equals("menos ")) return "menos " + qtd + " " + n;

        if (a.isEmpty()) return qtd + " " + n;
        return a + " " + qtd + " " + n;
    }

    public List<AlteracaoIngrediente> alteracoesDaLinhaModelo(int linhaId) {
        if (linhaId <= 0) throw new IllegalArgumentException("Linha invalida");

        List<AlteracaoIngrediente> res = new ArrayList<>();

        String sql = """
        SELECT i.Nome, lpi.Acao, lpi.Quantidade
        FROM LinhaPedidoIngredientes lpi
        JOIN Ingredientes i ON i.Id = lpi.IngredienteId
        WHERE lpi.LinhaId = ?
        ORDER BY i.Nome
    """;

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, linhaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nome = rs.getString(1);
                    String acaoDb = rs.getString(2);
                    int qtd = rs.getInt(3);

                    AcaoIngrediente acao = mapAcao(acaoDb);
                    res.add(new AlteracaoIngrediente(acao, nome, qtd));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }

        return Collections.unmodifiableList(res);
    }


    private AcaoIngrediente mapAcao(String acaoDb) {
        if (acaoDb == null) throw new IllegalArgumentException("Acao null na BD");

        String a = acaoDb.trim().toUpperCase();

        if (a.equals("ADD") || a.equals("EXTRA")) return AcaoIngrediente.ADICIONAR;
        if (a.equals("REM") || a.equals("SEM")) return AcaoIngrediente.REMOVER;

        throw new IllegalArgumentException("Acao desconhecida: " + acaoDb);
    }


    public List<business.encomendas.AlteracaoIngredienteStock> alteracoesDaLinhaParaStock(int linhaId) {
        if (linhaId <= 0) throw new IllegalArgumentException("Linha invalida");

        List<business.encomendas.AlteracaoIngredienteStock> res = new ArrayList<>();

        String sql = """
        SELECT lpi.IngredienteId, lpi.Acao, lpi.Quantidade
        FROM LinhaPedidoIngredientes lpi
        WHERE lpi.LinhaId = ?
    """;

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, linhaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int ingredienteId = rs.getInt(1);
                    String acaoTxt = rs.getString(2);
                    int qtd = rs.getInt(3);

                    String a = (acaoTxt == null) ? "" : acaoTxt.trim().toUpperCase();

                    business.encomendas.AcaoIngrediente acao;
                    if (a.equals("ADD") || a.equals("EXTRA")) acao = business.encomendas.AcaoIngrediente.ADICIONAR;
                    else if (a.equals("REM") || a.equals("SEM")) acao = business.encomendas.AcaoIngrediente.REMOVER;
                    else continue;

                    res.add(new business.encomendas.AlteracaoIngredienteStock(ingredienteId, acao, qtd));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }

        return Collections.unmodifiableList(res);
    }


    public void registarAlteracao(int linhaId, int ingredienteId, AcaoIngrediente acao, int quantidade) {
        if (linhaId <= 0) throw new IllegalArgumentException("Linha invalida");
        if (ingredienteId <= 0) throw new IllegalArgumentException("Ingrediente invalido");
        if (acao == null) throw new IllegalArgumentException("Acao invalida");
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade invalida");

        String acaoDb = (acao == AcaoIngrediente.ADICIONAR) ? "ADD" : "REM";

        String sql = """
        INSERT INTO LinhaPedidoIngredientes (LinhaId, IngredienteId, Acao, Quantidade)
        VALUES (?, ?, ?, ?)
        ON DUPLICATE KEY UPDATE Quantidade = Quantidade + VALUES(Quantidade)
    """;

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, linhaId);
            ps.setInt(2, ingredienteId);
            ps.setString(3, acaoDb);
            ps.setInt(4, quantidade);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }


}
