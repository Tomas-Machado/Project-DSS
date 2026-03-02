package business.encomendas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SessaoCliente {

    private int idRestauranteAtual = 0;

    private Integer idPedidoAtual = null;
    private TipoConsumo tipoConsumoAtual = null;

    private final List<LinhaPedido> linhasEmConstrucao = new ArrayList<>();
    private int proximoIdLinhaLocal = 1;

    public int getIdRestauranteAtual() {
        return idRestauranteAtual;
    }

    public void setIdRestauranteAtual(int idRestauranteAtual) {
        this.idRestauranteAtual = idRestauranteAtual;
    }

    public Integer getIdPedidoAtual() {
        return idPedidoAtual;
    }

    public void setIdPedidoAtual(Integer idPedidoAtual) {
        this.idPedidoAtual = idPedidoAtual;
    }

    public TipoConsumo getTipoConsumoAtual() {
        return tipoConsumoAtual;
    }

    public void setTipoConsumoAtual(TipoConsumo tipoConsumoAtual) {
        this.tipoConsumoAtual = tipoConsumoAtual;
    }

    public List<LinhaPedido> getLinhasDoCarrinho() {
        return Collections.unmodifiableList(new ArrayList<>(linhasEmConstrucao));
    }

    public void adicionarLinha(LinhaPedido linha) {
        if (linha == null) throw new IllegalArgumentException("Linha invalida");
        linhasEmConstrucao.add(linha);
    }

    public int indiceLinha(int idLinha) {
        for (int i = 0; i < linhasEmConstrucao.size(); i++) {
            if (linhasEmConstrucao.get(i).getId() == idLinha) return i;
        }
        return -1;
    }

    public LinhaPedido getLinhaPorIndice(int indice) {
        return linhasEmConstrucao.get(indice);
    }

    public void substituirLinhaPorIndice(int indice, LinhaPedido nova) {
        if (nova == null) throw new IllegalArgumentException("Linha invalida");
        linhasEmConstrucao.set(indice, nova);
    }

    public void limparLinhasDoCarrinho() {
        linhasEmConstrucao.clear();
        proximoIdLinhaLocal = 1;
    }

    public int gerarIdLinhaLocal() {
        int v = proximoIdLinhaLocal;
        proximoIdLinhaLocal += 1;
        return v;
    }

    public void limparPedidoAtual() {
        idPedidoAtual = null;
        tipoConsumoAtual = null;
        limparLinhasDoCarrinho();
    }
}
