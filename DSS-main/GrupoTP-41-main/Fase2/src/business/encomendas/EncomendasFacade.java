package business.encomendas;

import business.catalogo.Ingrediente;
import business.catalogo.Menu;
import business.catalogo.Produto;
import data.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class EncomendasFacade implements IGestEncomendas {

    private static final int MINUTOS_POR_POSICAO = 3;

    private final PedidoDAO pedidosDAO = PedidoDAO.getInstance();
    private final LinhaPedidoDAO linhasPedidoDAO = LinhaPedidoDAO.getInstance();
    private final IngredienteDAO ingredientesDAO = IngredienteDAO.getInstance();
    private final ReciboDAO reciboDAO = ReciboDAO.getInstance();

    private final ProdutoDAO produtosDAO = ProdutoDAO.getInstance();
    private final MenuDAO menusDAO = MenuDAO.getInstance();
    private final LinhaPedidoIngredientesDAO linhaIngDAO = LinhaPedidoIngredientesDAO.getInstance();


    private final SessaoCliente sessao;

    public EncomendasFacade(SessaoCliente sessao) {
        this.sessao = sessao;
    }

    @Override
    public int iniciarPedido(TipoConsumo tipoConsumo) {
        if (tipoConsumo == null) throw new IllegalArgumentException("Tipo de consumo invalido");
        if (sessao.getIdRestauranteAtual() == 0) throw new IllegalStateException("Seleciona um restaurante primeiro");

        int id = pedidosDAO.criarPedido(sessao.getIdRestauranteAtual(), tipoConsumo, EstadoPedido.EM_PREPARACAO);

        sessao.setIdPedidoAtual(id);
        sessao.setTipoConsumoAtual(tipoConsumo);
        sessao.limparLinhasDoCarrinho();

        return id;
    }

    @Override
    public void adicionarProdutoAoPedido(int idProduto, int quantidade) {
        adicionarProdutoAoPedido(idProduto, quantidade, null);
    }

    @Override
    public void adicionarMenuAoPedido(int idMenu, int quantidade) {
        adicionarMenuAoPedido(idMenu, quantidade, null);
    }

    @Override
    public void adicionarProdutoAoPedido(int idProduto, int quantidade, String mensagem) {
        exigirPedidoEmCurso();
        exigirQuantidadePositiva(quantidade);

        Produto p = obterProdutoDoRestauranteOuFalhar(idProduto);

        LinhaPedido temp = new LinhaPedido(
                1,
                TipoItem.PRODUTO,
                p.getId(),
                p.getNome(),
                quantidade,
                p.getPreco(),
                mensagem
        );

        int idLinhaDb = linhasPedidoDAO.adicionarLinha(sessao.getIdPedidoAtual(), temp);

        LinhaPedido lp = new LinhaPedido(
                idLinhaDb,
                TipoItem.PRODUTO,
                p.getId(),
                p.getNome(),
                quantidade,
                p.getPreco(),
                mensagem
        );

        sessao.adicionarLinha(lp);
    }


    @Override
    public void adicionarMenuAoPedido(int idMenu, int quantidade, String mensagem) {
        exigirPedidoEmCurso();
        exigirQuantidadePositiva(quantidade);

        Menu m = obterMenuDoRestauranteOuFalhar(idMenu);

        LinhaPedido temp = new LinhaPedido(
                1,
                TipoItem.MENU,
                m.getId(),
                m.getNome(),
                quantidade,
                m.getPreco(),
                mensagem
        );

        int idLinhaDb = linhasPedidoDAO.adicionarLinha(sessao.getIdPedidoAtual(), temp);

        LinhaPedido lp = new LinhaPedido(
                idLinhaDb,
                TipoItem.MENU,
                m.getId(),
                m.getNome(),
                quantidade,
                m.getPreco(),
                mensagem
        );

        sessao.adicionarLinha(lp);
    }

    @Override
    public List<LinhaPedido> verLinhasPedidoAtual() {
        exigirPedidoEmCurso();
        return sessao.getLinhasDoCarrinho();
    }

    @Override
    public BigDecimal verTotalPedidoAtual() {
        exigirPedidoEmCurso();
        BigDecimal total = BigDecimal.ZERO;
        for (LinhaPedido lp : sessao.getLinhasDoCarrinho()) {
            total = total.add(lp.getTotalLinha());
        }
        return total;
    }

    @Override
    public void adicionarIngredienteLinha(int idLinha, String ingrediente, int quantidade) {
        alterarIngredienteLinha(idLinha, ingrediente, quantidade, AcaoIngrediente.ADICIONAR);
    }

    @Override
    public void removerIngredienteLinha(int idLinha, String ingrediente, int quantidade) {
        alterarIngredienteLinha(idLinha, ingrediente, quantidade, AcaoIngrediente.REMOVER);
    }

    @Override
    public List<AlteracaoIngrediente> verAlteracoesLinha(int idLinha) {
        LinhaPedido lp = obterLinhaOuFalhar(idLinha);
        return lp.getAlteracoes();
    }

    private void alterarIngredienteLinha(int idLinha, String ingrediente, int quantidade, AcaoIngrediente acao) {
        exigirPedidoEmCurso();
        if (acao == null) throw new IllegalArgumentException("Acao invalida");
        if (ingrediente == null || ingrediente.isBlank()) throw new IllegalArgumentException("Ingrediente invalido");
        exigirQuantidadePositiva(quantidade);

        int idx = sessao.indiceLinha(idLinha);
        if (idx < 0) throw new IllegalArgumentException("Linha nao existe no carrinho");

        LinhaPedido lp = sessao.getLinhaPorIndice(idx);

        if (lp.getTipoItem() != TipoItem.PRODUTO) {
            throw new IllegalArgumentException("So podes personalizar produtos");
        }

        String nome = ingrediente.trim();
        Integer ingredienteId = ingredientesDAO.getIdByNome(nome);
        if (ingredienteId == null) {
            throw new IllegalArgumentException("Ingrediente nao existe");
        }

        AlteracaoIngrediente alt = new AlteracaoIngrediente(acao, nome, quantidade);
        LinhaPedido nova = lp.comAlteracao(alt);

        sessao.substituirLinhaPorIndice(idx, nova);

        linhaIngDAO.registarAlteracao(lp.getId(), ingredienteId, acao, quantidade);
    }

    private LinhaPedido obterLinhaOuFalhar(int idLinha) {
        int idx = sessao.indiceLinha(idLinha);
        if (idx < 0) throw new IllegalArgumentException("Linha nao existe no carrinho");
        return sessao.getLinhaPorIndice(idx);
    }

    @Override
    public List<Ingrediente> listarIngredientes() {
        return new ArrayList<>(ingredientesDAO.values());
    }

    @Override
    public List<Ingrediente> verIngredientesBaseDaLinha(int idLinha) {
        LinhaPedido lp = obterLinhaOuFalhar(idLinha);

        if (lp.getTipoItem() != TipoItem.PRODUTO) {
            throw new IllegalArgumentException("So podes personalizar produtos");
        }

        Produto p = produtosDAO.get(lp.getItemId());
        if (p == null) throw new IllegalArgumentException("Produto nao existe");

        return new ArrayList<>(p.getIngredientes());
    }

    @Override
    public void adicionarIngredienteLinhaPorId(int idLinha, int idIngrediente, int quantidade) {
        Ingrediente ing = ingredientesDAO.get(idIngrediente);
        if (ing == null) throw new IllegalArgumentException("Ingrediente nao existe");
        adicionarIngredienteLinha(idLinha, ing.getNome(), quantidade);
    }

    @Override
    public void removerIngredienteLinhaPorId(int idLinha, int idIngrediente, int quantidade) {
        Ingrediente ing = ingredientesDAO.get(idIngrediente);
        if (ing == null) throw new IllegalArgumentException("Ingrediente nao existe");
        removerIngredienteLinha(idLinha, ing.getNome(), quantidade);
    }

    @Override
    public int finalizarPedido(MetodoPagamento metodoPagamento) {
        Recibo r = finalizarPedidoComNif(metodoPagamento, null);
        return r.getPedidoId();
    }

    @Override
    public Recibo finalizarPedidoComNif(MetodoPagamento metodoPagamento, String nif) {
        exigirPedidoEmCurso();
        if (metodoPagamento == null) throw new IllegalArgumentException("Metodo de pagamento invalido");

        String nifLimpo = normalizarNifOuNull(nif);

        BigDecimal total = verTotalPedidoAtual();
        pedidosDAO.atualizarPagamentoETotal(sessao.getIdPedidoAtual(), metodoPagamento, total);

        Recibo recibo = reciboDAO.criarRecibo(sessao.getIdPedidoAtual(), nifLimpo, total);

        sessao.limparPedidoAtual();
        return recibo;
    }

    @Override
    public List<PedidoResumo> verPedidosComEstimativa() {
        int idRest = sessao.getIdRestauranteAtual();
        if (idRest == 0) throw new IllegalStateException("Seleciona um restaurante primeiro");

        List<PedidoResumo> res = new ArrayList<>();

        List<PedidoDAO.PedidoFilaRow> fila = pedidosDAO.listarFilaComAtraso(idRest, EstadoPedido.EM_PREPARACAO);

        for (int i = 0; i < fila.size(); i++) {
            PedidoDAO.PedidoFilaRow r = fila.get(i);
            int pos = i + 1;
            int estimativa = pos * MINUTOS_POR_POSICAO + r.atrasoMinutos();
            res.add(new PedidoResumo(
                    r.id(),
                    r.idRestaurante(),
                    r.estado(),
                    r.tipoConsumo(),
                    r.total(),
                    r.criadoEm(),
                    estimativa
            ));
        }

        List<PedidoResumo> prontosParaEntrega = pedidosDAO.listarPedidosPorRestauranteEEstado(idRest, EstadoPedido.PRONTO_PARA_ENTREGA);
        for (PedidoResumo p : prontosParaEntrega) {
            res.add(new PedidoResumo(
                    p.getId(),
                    p.getIdRestaurante(),
                    p.getEstado(),
                    p.getTipoConsumo(),
                    p.getTotal(),
                    p.getCriadoEm(),
                    0
            ));
        }

        return res;
    }

    private String normalizarNifOuNull(String nif) {
        if (nif == null) return null;
        String n = nif.trim();
        if (n.isEmpty()) return null;

        if (n.length() != 9) throw new IllegalArgumentException("Nif deve ter 9 digitos");
        for (int i = 0; i < 9; i++) {
            char c = n.charAt(i);
            if (c < '0' || c > '9') throw new IllegalArgumentException("Nif invalido");
        }
        return n;
    }

    private void exigirPedidoEmCurso() {
        if (sessao.getIdPedidoAtual() == null) throw new IllegalStateException("Nao existe pedido em curso");
    }

    private void exigirQuantidadePositiva(int quantidade) {
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade invalida");
    }

    private Produto obterProdutoDoRestauranteOuFalhar(int idProduto) {
        var produtos = produtosDAO.produtosDoRestaurante(sessao.getIdRestauranteAtual());
        for (var prod : produtos) {
            if (prod.getId() == idProduto) return prod;
        }
        throw new IllegalArgumentException("Produto nao pertence a este restaurante");
    }

    private Menu obterMenuDoRestauranteOuFalhar(int idMenu) {
        var menus = menusDAO.menusDoRestaurante(sessao.getIdRestauranteAtual());
        for (var m : menus) {
            if (m.getId() == idMenu) return m;
        }
        throw new IllegalArgumentException("Menu nao pertence a este restaurante");
    }



    @Override
    public void cancelarPedidoAtual() {
        exigirPedidoEmCurso();
        int idPedido = sessao.getIdPedidoAtual();

        pedidosDAO.apagarPedido(idPedido);

        sessao.limparPedidoAtual();
    }


    @Override
    public int verIdPedidoAtual() {
        exigirPedidoEmCurso();
        return sessao.getIdPedidoAtual();
    }

}

