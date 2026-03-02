package business.encomendas;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class LinhaPedido {

    private final int id;
    private final TipoItem tipoItem;
    private final int itemId;
    private final String nomeItem;
    private final int quantidade;
    private final BigDecimal precoUnitario;

    private final String mensagem;
    private final List<AlteracaoIngrediente> alteracoes;

    public LinhaPedido(int id,
                       TipoItem tipoItem,
                       int itemId,
                       String nomeItem,
                       int quantidade,
                       BigDecimal precoUnitario) {
        this(id, tipoItem, itemId, nomeItem, quantidade, precoUnitario, null, null);
    }

    public LinhaPedido(int id,
                       TipoItem tipoItem,
                       int itemId,
                       String nomeItem,
                       int quantidade,
                       BigDecimal precoUnitario,
                       String mensagem) {
        this(id, tipoItem, itemId, nomeItem, quantidade, precoUnitario, mensagem, null);
    }

    public LinhaPedido(int id,
                       TipoItem tipoItem,
                       int itemId,
                       String nomeItem,
                       int quantidade,
                       BigDecimal precoUnitario,
                       String mensagem,
                       List<AlteracaoIngrediente> alteracoes) {

        if (id <= 0) throw new IllegalArgumentException("Id invalido");
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade invalida");

        this.id = id;
        this.tipoItem = Objects.requireNonNull(tipoItem);
        this.itemId = itemId;
        this.nomeItem = Objects.requireNonNull(nomeItem);
        this.quantidade = quantidade;
        this.precoUnitario = Objects.requireNonNull(precoUnitario);

        this.mensagem = normalizarMensagem(mensagem);

        this.alteracoes = new ArrayList<>();
        if (alteracoes != null) this.alteracoes.addAll(alteracoes);
    }

    private String normalizarMensagem(String m) {
        if (m == null) return null;
        String x = m.trim();
        if (x.isEmpty()) return null;
        return x;
    }

    public int getId() {
        return id;
    }

    public TipoItem getTipoItem() {
        return tipoItem;
    }

    public int getItemId() {
        return itemId;
    }

    public String getNomeItem() {
        return nomeItem;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public String getMensagem() {
        return mensagem;
    }

    public List<AlteracaoIngrediente> getAlteracoes() {
        return Collections.unmodifiableList(alteracoes);
    }

    public BigDecimal getTotalLinha() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public LinhaPedido comAlteracao(AlteracaoIngrediente alteracao) {
        List<AlteracaoIngrediente> nova = new ArrayList<>(this.alteracoes);
        nova.add(Objects.requireNonNull(alteracao));
        return new LinhaPedido(
                this.id,
                this.tipoItem,
                this.itemId,
                this.nomeItem,
                this.quantidade,
                this.precoUnitario,
                this.mensagem,
                nova
        );
    }

    @Override
    public String toString() {
        String base = id + " | " + quantidade + " x " + nomeItem + " | " + precoUnitario + " | total " + getTotalLinha();

        StringBuilder sb = new StringBuilder(base);

        if (mensagem != null) {
            sb.append(System.lineSeparator()).append("  mensagem ").append(mensagem);
        }

        for (AlteracaoIngrediente a : alteracoes) {
            sb.append(System.lineSeparator()).append("  ").append(a);
        }

        return sb.toString();
    }
}
