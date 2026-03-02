package business.staff;

import java.util.Objects;

public class Funcionario {

    private final int id;
    private final String nome;
    private final String email;
    private final String pass;
    private final TipoFuncionario tipo;
    private final Integer idRestaurante;
    private final PostoTrabalho posto;

    public Funcionario(int id,
                       String nome,
                       String email,
                       String pass,
                       TipoFuncionario tipo,
                       Integer idRestaurante,
                       PostoTrabalho posto) {

        this.id = id;
        this.nome = Objects.requireNonNull(nome);
        this.email = Objects.requireNonNull(email);
        this.pass = Objects.requireNonNull(pass);
        this.tipo = Objects.requireNonNull(tipo);
        this.idRestaurante = idRestaurante;
        this.posto = posto;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getPass() {
        return pass;
    }

    public TipoFuncionario getTipo() {
        return tipo;
    }

    public Integer getIdRestaurante() {
        return idRestaurante;
    }

    public PostoTrabalho getPosto() {
        return posto;
    }

    @Override
    public String toString() {
        String rest = idRestaurante == null ? "sem restaurante" : "restaurante " + idRestaurante;
        String pst = posto == null ? "sem posto" : "posto " + posto;
        return "Funcionario " + id + " | " + nome + " | " + email + " | " + tipo + " | " + rest + " | " + pst;
    }
}
