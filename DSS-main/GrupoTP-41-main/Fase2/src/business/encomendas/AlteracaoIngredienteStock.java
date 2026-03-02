package business.encomendas;

import java.util.Objects;

public class AlteracaoIngredienteStock {

    private final int ingredienteId;
    private final AcaoIngrediente acao;
    private final int quantidade;

    public AlteracaoIngredienteStock(int ingredienteId, AcaoIngrediente acao, int quantidade) {
        if (ingredienteId <= 0) throw new IllegalArgumentException("Ingrediente invalido");
        this.ingredienteId = ingredienteId;
        this.acao = Objects.requireNonNull(acao);
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade invalida");
        this.quantidade = quantidade;
    }

    public int getIngredienteId() {
        return ingredienteId;
    }

    public AcaoIngrediente getAcao() {
        return acao;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
