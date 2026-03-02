package business.encomendas;

import business.catalogo.Ingrediente;
import java.math.BigDecimal;
import java.util.List;

public interface IGestEncomendas {

    int iniciarPedido(TipoConsumo tipoConsumo);

    void adicionarProdutoAoPedido(int idProduto, int quantidade);

    void adicionarMenuAoPedido(int idMenu, int quantidade);

    void adicionarProdutoAoPedido(int idProduto, int quantidade, String mensagem);

    void adicionarMenuAoPedido(int idMenu, int quantidade, String mensagem);

    List<LinhaPedido> verLinhasPedidoAtual();

    BigDecimal verTotalPedidoAtual();

    void adicionarIngredienteLinha(int idLinha, String ingrediente, int quantidade);

    void removerIngredienteLinha(int idLinha, String ingrediente, int quantidade);

    List<AlteracaoIngrediente> verAlteracoesLinha(int idLinha);

    List<Ingrediente> listarIngredientes();

    List<Ingrediente> verIngredientesBaseDaLinha(int idLinha);

    void adicionarIngredienteLinhaPorId(int idLinha, int idIngrediente, int quantidade);

    void removerIngredienteLinhaPorId(int idLinha, int idIngrediente, int quantidade);

    int finalizarPedido(MetodoPagamento metodoPagamento);

    Recibo finalizarPedidoComNif(MetodoPagamento metodoPagamento, String nif);

    List<PedidoResumo> verPedidosComEstimativa();


    void cancelarPedidoAtual();

    int verIdPedidoAtual();

}
