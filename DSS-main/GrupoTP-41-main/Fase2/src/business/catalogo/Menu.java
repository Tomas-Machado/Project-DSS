package business.catalogo;

import business.catalogo.Produto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Menu {

    private final int id;
    private final String nome;
    private final List<Produto> produtos;

    private static final BigDecimal FATOR_DESCONTO = new BigDecimal("0.85");

    public Menu(int id, String nome, List<Produto> produtos) {
        this.id = id;
        this.nome = Objects.requireNonNull(nome);

        this.produtos = new ArrayList<>();
        if (produtos != null) this.produtos.addAll(produtos);
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public List<Produto> getProdutos() {
        return Collections.unmodifiableList(produtos);
    }

    public BigDecimal getPreco() {
        BigDecimal total = BigDecimal.ZERO;
        for (Produto p : produtos) {
            total = total.add(p.getPreco());
        }
        return total.multiply(FATOR_DESCONTO).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        String nomesProdutos = produtos.isEmpty()
                ? "vazio"
                : produtos.stream().map(Produto::getNome).toList().toString();

        List<String> alergenos = getAlergenos();
        String al = alergenos.isEmpty()
                ? "sem alergénios"
                : alergenos.toString();

        return id + " | " + nome + " | " + getPreco() + " | " + nomesProdutos + " | " + al;
    }


    public List<String> getAlergenos() {
        return produtos.stream()
                .flatMap(p -> p.getAlergenos().stream())
                .distinct()
                .toList();
    }

}
