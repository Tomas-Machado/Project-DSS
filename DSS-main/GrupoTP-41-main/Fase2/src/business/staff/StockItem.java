package business.staff;

import java.util.Objects;

public class StockItem {

    private final int ingredienteId;
    private final String ingredienteNome;
    private final int quantidade;

    public StockItem(int ingredienteId, String ingredienteNome, int quantidade) {
        this.ingredienteId = ingredienteId;
        this.ingredienteNome = Objects.requireNonNull(ingredienteNome);
        this.quantidade = quantidade;
    }

    public int getIngredienteId() {
        return ingredienteId;
    }

    public String getIngredienteNome() {
        return ingredienteNome;
    }

    public int getQuantidade() {
        return quantidade;
    }

    @Override
    public String toString() {
        return ingredienteNome + " | " + quantidade;
    }
}
