package business.catalogo;

import business.catalogo.Ingrediente;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Produto {

    private final int id;
    private final String nome;
    private final BigDecimal preco;
    private final List<Ingrediente> ingredientes;
    private final List<String> alergenos;

    public Produto(int id,
                   String nome,
                   BigDecimal preco,
                   List<Ingrediente> ingredientes,
                   List<String> alergenos) {

        this.id = id;
        this.nome = Objects.requireNonNull(nome);
        this.preco = Objects.requireNonNull(preco);

        this.ingredientes = new ArrayList<>();
        if (ingredientes != null) this.ingredientes.addAll(ingredientes);

        this.alergenos = new ArrayList<>();
        if (alergenos != null) this.alergenos.addAll(alergenos);
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public List<Ingrediente> getIngredientes() {
        return Collections.unmodifiableList(ingredientes);
    }

    public List<String> getAlergenos() {
        return Collections.unmodifiableList(alergenos);
    }

    @Override
    public String toString() {
        String ing = ingredientes.isEmpty() ? "sem ingredientes" : ingredientes.toString();
        String al = alergenos.isEmpty() ? "sem alergénios" : alergenos.toString();

        return id + " | " + nome + " | " + preco + " | " + ing + " | " + al;
    }
}
