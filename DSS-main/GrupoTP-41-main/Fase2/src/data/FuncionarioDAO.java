package data;

import business.staff.Funcionario;
import business.staff.PostoTrabalho;
import business.staff.TipoFuncionario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO {

    private static FuncionarioDAO singleton = null;

    private FuncionarioDAO() {
        try (Connection conn = DB.getConnection();
             Statement stm = conn.createStatement()) {

            stm.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Funcionarios (
                    Id INT NOT NULL AUTO_INCREMENT,
                    Nome VARCHAR(255) NOT NULL DEFAULT '',
                    Email VARCHAR(255) NOT NULL,
                    Pass VARCHAR(255) NOT NULL,
                    Tipo VARCHAR(32) NOT NULL,
                    IdRestaurante INT,
                    Posto VARCHAR(32),
                    PRIMARY KEY (Id),
                    UNIQUE (Email),
                    FOREIGN KEY (IdRestaurante) REFERENCES Restaurantes(Id) ON DELETE SET NULL
                );
            """);

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public static FuncionarioDAO getInstance() {
        if (singleton == null) singleton = new FuncionarioDAO();
        return singleton;
    }

    public Funcionario getByEmail(String email) {
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Funcionarios WHERE Email=?")) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return map(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    public List<Funcionario> listarPorRestaurante(int idRestaurante) {
        List<Funcionario> res = new ArrayList<>();
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM Funcionarios WHERE IdRestaurante=? ORDER BY Tipo, Posto, Nome")) {

            ps.setInt(1, idRestaurante);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) res.add(map(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    public List<Funcionario> listarTodos() {
        List<Funcionario> res = new ArrayList<>();
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM Funcionarios ORDER BY IdRestaurante, Tipo, Posto, Nome")) {

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) res.add(map(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    private Funcionario map(ResultSet rs) throws SQLException {
        int id = rs.getInt("Id");
        String nome = rs.getString("Nome");
        String em = rs.getString("Email");
        String pw = rs.getString("Pass");
        TipoFuncionario tipo = TipoFuncionario.valueOf(rs.getString("Tipo"));

        int restInt = rs.getInt("IdRestaurante");
        Integer idRestaurante = rs.wasNull() ? null : restInt;

        String postoStr = rs.getString("Posto");
        PostoTrabalho posto = postoStr == null ? null : PostoTrabalho.valueOf(postoStr);

        return new Funcionario(id, nome == null ? "" : nome, em, pw, tipo, idRestaurante, posto);
    }
}
