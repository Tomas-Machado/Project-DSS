package business.catalogo;

import java.util.Objects;

public class Restaurante {

    private final int id;
    private final String nome;

    public Restaurante(int id, String nome) {
        this.id = id;
        this.nome = Objects.requireNonNull(nome);
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return id + " | " + nome;
    }
}
