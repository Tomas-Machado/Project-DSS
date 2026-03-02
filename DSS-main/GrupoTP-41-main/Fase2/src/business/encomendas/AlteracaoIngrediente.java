package business.encomendas;

import java.util.Objects;

public class AlteracaoIngrediente {

    private final AcaoIngrediente acao;
    private final String ingrediente;
    private final int quantidade;

    public AlteracaoIngrediente(AcaoIngrediente acao, String ingrediente, int quantidade) {
        this.acao = Objects.requireNonNull(acao);
        this.ingrediente = Objects.requireNonNull(ingrediente);
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade invalida");
        this.quantidade = quantidade;
    }

    public AcaoIngrediente getAcao() {
        return acao;
    }

    public String getIngrediente() {
        return ingrediente;
    }

    public int getQuantidade() {
        return quantidade;
    }

    @Override
    public String toString() {
        return acao + " " + quantidade + " " + ingrediente;
    }
}
