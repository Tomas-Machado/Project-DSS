package business.staff;

import business.catalogo.Ingrediente;
import business.catalogo.Produto;
import business.catalogo.Restaurante;
import business.encomendas.EstadoPedido;
import business.encomendas.PedidoDetalhe;
import business.encomendas.PedidoResumo;
import business.encomendas.TipoItem;
import data.FuncionarioDAO;
import data.LinhaPedidoDAO;
import data.LinhaPedidoIngredientesDAO;
import data.PedidoDAO;
import data.ProdutoDAO;
import data.RestauranteDAO;
import data.StockDAO;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StaffFacade implements IStaffGest {

    private final FuncionarioDAO funcionarioDAO = FuncionarioDAO.getInstance();
    private final PedidoDAO pedidoDAO = PedidoDAO.getInstance();
    private final LinhaPedidoDAO linhaPedidoDAO = LinhaPedidoDAO.getInstance();
    private final LinhaPedidoIngredientesDAO linhaIngDAO = LinhaPedidoIngredientesDAO.getInstance();
    private final ProdutoDAO produtoDAO = ProdutoDAO.getInstance();
    private final StockDAO stockDAO = StockDAO.getInstance();
    private final RestauranteDAO restauranteDAO = RestauranteDAO.getInstance();
    private final data.MenuDAO menuDAO = data.MenuDAO.getInstance();


    private Funcionario funcionarioAtual = null;

    @Override
    public Funcionario login(String email, String pass) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email invalido");
        if (pass == null) throw new IllegalArgumentException("Pass invalida");

        Funcionario f = funcionarioDAO.getByEmail(email.trim());
        if (f == null) throw new IllegalArgumentException("Credenciais invalidas");

        if (!Objects.equals(f.getPass(), pass)) throw new IllegalArgumentException("Credenciais invalidas");

        validarFuncionario(f);
        funcionarioAtual = f;
        return f;
    }

    @Override
    public Funcionario getFuncionarioAtual() {
        return funcionarioAtual;
    }

    @Override
    public void logout() {
        funcionarioAtual = null;
    }

    @Override
    public List<PedidoResumo> listarPedidosDoMeuRestaurantePorEstado(EstadoPedido estado) {
        if (estado == null) throw new IllegalArgumentException("Estado invalido");

        Funcionario f = exigirLogin();
        exigirNaoCoo(f);

        int idRest = exigirIdRestauranteDoFuncionario(f);
        return pedidoDAO.listarPedidosPorRestauranteEEstado(idRest, estado);
    }

    @Override
    public PedidoResumo verProximoPedido(EstadoPedido estado) {
        if (estado == null) throw new IllegalArgumentException("Estado invalido");

        Funcionario f = exigirLogin();
        exigirNaoCoo(f);

        int idRest = exigirIdRestauranteDoFuncionario(f);
        return pedidoDAO.proximoPedido(idRest, estado);
    }

    @Override
    public void marcarProximoComoCozinhado() {
        Funcionario f = exigirLogin();
        exigirEmpregadoComPosto(f, PostoTrabalho.COZINHA);

        PedidoResumo p = verProximoPedido(EstadoPedido.EM_PREPARACAO);
        if (p == null) throw new IllegalArgumentException("Sem pedidos em preparacao");

        int restauranteId = p.getIdRestaurante();

        var linhas = linhaPedidoDAO.linhasDoPedido(p.getId());

        java.util.Map<Integer, Integer> consumo = calcularConsumoIngredientes(restauranteId, linhas);

        stockDAO.consumirIngredientes(restauranteId, consumo);

        pedidoDAO.atualizarEstado(p.getId(), EstadoPedido.PRONTO_PARA_ENTREGA);
    }


    @Override
    public void marcarProximoComoPronto() {
        Funcionario f = exigirLogin();
        exigirEmpregadoComPosto(f, PostoTrabalho.ENTREGAS);

        PedidoResumo p = verProximoPedido(EstadoPedido.PRONTO_PARA_ENTREGA);
        if (p == null) throw new IllegalArgumentException("Sem pedidos cozinhados");

        pedidoDAO.atualizarEstado(p.getId(), EstadoPedido.PRONTO);
    }

    @Override
    public void adiarPedido(int idPedido) {
        adiarPedido(idPedido, 3);
    }

    @Override
    public void adiarPedido(int idPedido, int minutosExtra) {
        if (idPedido <= 0) throw new IllegalArgumentException("Pedido invalido");
        if (minutosExtra <= 0) throw new IllegalArgumentException("Minutos extra invalidos");

        Funcionario f = exigirLogin();
        exigirNaoCoo(f);

        if (f.getTipo() != TipoFuncionario.EMPREGADO || f.getPosto() != PostoTrabalho.COZINHA) {
            throw new IllegalArgumentException("Apenas cozinha pode adiar com estimativa");
        }

        int idRest = exigirIdRestauranteDoFuncionario(f);

        PedidoResumo p = pedidoDAO.getPedidoResumo(idPedido);
        if (p == null) throw new IllegalArgumentException("Pedido nao existe");

        if (!Objects.equals(p.getIdRestaurante(), idRest)) {
            throw new IllegalArgumentException("Pedido nao pertence ao teu restaurante");
        }

        if (p.getEstado() != EstadoPedido.EM_PREPARACAO) {
            throw new IllegalArgumentException("So podes adiar pedidos em preparacao");
        }

        pedidoDAO.adiarPedidoParaOFimEAtraso(idPedido, minutosExtra);
    }

    @Override
    public PedidoDetalhe verProximoPedidoDetalheCozinha() {
        Funcionario f = exigirLogin();
        exigirEmpregadoComPosto(f, PostoTrabalho.COZINHA);

        PedidoResumo prox = verProximoPedido(EstadoPedido.EM_PREPARACAO);
        if (prox == null) return null;

        var linhas = linhaPedidoDAO.linhasDoPedido(prox.getId());
        List<String> itens = new ArrayList<>();

        for (var lp : linhas) {

            StringBuilder sb = new StringBuilder();

            String qtdTxt = (lp.getQuantidade() <= 1) ? "1x " : lp.getQuantidade() + "x ";
            sb.append(qtdTxt).append(lp.getNomeItem());

            String msg = lp.getMensagem();
            if (msg != null && !msg.isBlank()) {
                sb.append(System.lineSeparator())
                        .append("  Mensagem: ")
                        .append(msg.trim());
            }

            if (lp.getTipoItem() == TipoItem.MENU) {
                itens.add(sb.toString());
                continue;
            }

            Produto prod = produtoDAO.get(lp.getItemId());

            if (prod != null && !prod.getIngredientes().isEmpty()) {
                String ing = prod.getIngredientes().stream()
                        .map(Ingrediente::getNome)
                        .toList()
                        .toString();
                ing = ing.replace("[", "").replace("]", "");

                sb.append(System.lineSeparator())
                        .append("  Ingredientes base: ")
                        .append(ing);
            }

            List<String> alteracoes = linhaIngDAO.alteracoesDaLinha(lp.getId());
            if (alteracoes != null && !alteracoes.isEmpty()) {
                sb.append(System.lineSeparator())
                        .append("  Personalizacao:");
                for (String a : alteracoes) {
                    if (a == null) continue;
                    String t = a.trim();
                    if (t.isEmpty()) continue;
                    sb.append(System.lineSeparator())
                            .append("    ")
                            .append(t);
                }
            }

            itens.add(sb.toString());
        }

        return new PedidoDetalhe(prox.getId(), prox.getEstado(), prox.getCriadoEm(), itens);
    }


    @Override
    public PedidoResumo verProximoPedidoResumoBalcao() {
        Funcionario f = exigirLogin();
        exigirEmpregadoComPosto(f, PostoTrabalho.ENTREGAS);
        return verProximoPedido(EstadoPedido.PRONTO_PARA_ENTREGA);
    }

    @Override
    public List<Funcionario> verTrabalhadoresDoMeuRestaurante() {
        Funcionario f = exigirLogin();

        if (f.getTipo() != TipoFuncionario.GERENTE) {
            throw new IllegalArgumentException("Apenas gerente");
        }

        int idRest = exigirIdRestauranteDoFuncionario(f);
        return funcionarioDAO.listarPorRestaurante(idRest);
    }

    @Override
    public List<Funcionario> verTrabalhadores(Integer idRestaurante) {
        Funcionario f = exigirLogin();

        if (f.getTipo() != TipoFuncionario.COO) {
            throw new IllegalArgumentException("Apenas COO");
        }

        if (idRestaurante == null) return funcionarioDAO.listarTodos();
        return funcionarioDAO.listarPorRestaurante(idRestaurante);
    }

    @Override
    public Integer verTempoMedioEntregaMinutos(Integer idRestaurante) {
        Funcionario f = exigirLogin();

        if (f.getTipo() == TipoFuncionario.GERENTE) {
            int idRest = exigirIdRestauranteDoFuncionario(f);
            return pedidoDAO.tempoMedioEntregaMinutos(idRest);
        }

        if (f.getTipo() == TipoFuncionario.COO) {
            return pedidoDAO.tempoMedioEntregaMinutos(idRestaurante);
        }

        throw new IllegalArgumentException("Apenas gerente ou COO");
    }

    @Override
    public List<StockItem> verStock(Integer idRestaurante) {
        Funcionario f = exigirLogin();

        if (f.getTipo() == TipoFuncionario.GERENTE) {
            int idRest = exigirIdRestauranteDoFuncionario(f);
            return stockDAO.listarStockDoRestaurante(idRest);
        }

        if (f.getTipo() == TipoFuncionario.COO) {
            if (idRestaurante == null) throw new IllegalArgumentException("Escolhe um restaurante para ver stock");
            return stockDAO.listarStockDoRestaurante(idRestaurante);
        }

        throw new IllegalArgumentException("Apenas gerente ou COO");
    }

    @Override
    public BigDecimal verFaturacao(Integer idRestaurante) {
        Funcionario f = exigirLogin();

        if (f.getTipo() == TipoFuncionario.GERENTE) {
            int idRest = exigirIdRestauranteDoFuncionario(f);
            return pedidoDAO.faturacaoPedidosProntos(idRest);
        }

        if (f.getTipo() == TipoFuncionario.COO) {
            return pedidoDAO.faturacaoPedidosProntos(idRestaurante);
        }

        throw new IllegalArgumentException("Apenas gerente ou COO");
    }

    @Override
    public List<Restaurante> listarRestaurantes() {
        return new ArrayList<>(restauranteDAO.values());
    }

    private String formatQtd(int qtd) {
        if (qtd <= 1) return "";
        return qtd + " x ";
    }

    public long minutosNaFila(LocalDateTime criadoEm) {
        return Math.max(0, Duration.between(criadoEm, LocalDateTime.now()).toMinutes());
    }

    private Funcionario exigirLogin() {
        if (funcionarioAtual == null) throw new IllegalStateException("Faz login primeiro");
        return funcionarioAtual;
    }

    private void exigirNaoCoo(Funcionario f) {
        if (f.getTipo() == TipoFuncionario.COO) {
            throw new IllegalArgumentException("COO usa o menu COO");
        }
    }

    private int exigirIdRestauranteDoFuncionario(Funcionario f) {
        Integer idRest = f.getIdRestaurante();
        if (idRest == null) throw new IllegalStateException("Funcionario sem restaurante");
        return idRest;
    }

    private void validarFuncionario(Funcionario f) {
        if (f.getTipo() == TipoFuncionario.EMPREGADO) {
            if (f.getIdRestaurante() == null) throw new IllegalArgumentException("Empregado sem restaurante");
            if (f.getPosto() == null) throw new IllegalArgumentException("Empregado sem posto");
        }
        if (f.getTipo() == TipoFuncionario.GERENTE) {
            if (f.getIdRestaurante() == null) throw new IllegalArgumentException("Gerente sem restaurante");
        }
    }

    private void exigirEmpregadoComPosto(Funcionario f, PostoTrabalho posto) {
        if (f.getTipo() != TipoFuncionario.EMPREGADO) throw new IllegalArgumentException("Apenas empregado pode executar esta operacao");
        if (f.getPosto() != posto) throw new IllegalArgumentException("Posto invalido para esta operacao");
    }

    private java.util.Map<Integer, Integer> calcularConsumoIngredientes(int restauranteId, java.util.List<business.encomendas.LinhaPedido> linhas) {
        java.util.Map<Integer, Integer> consumo = new java.util.HashMap<>();

        for (var lp : linhas) {
            int vezes = lp.getQuantidade();
            if (vezes <= 0) continue;

            if (lp.getTipoItem() == business.encomendas.TipoItem.PRODUTO) {
                somarConsumoProduto(consumo, lp.getItemId(), vezes);

                var alts = linhaIngDAO.alteracoesDaLinhaParaStock(lp.getId());
                aplicarAlteracoes(consumo, alts, vezes);
                continue;
            }

            if (lp.getTipoItem() == business.encomendas.TipoItem.MENU) {
                var menu = menuDAO.get(lp.getItemId());
                if (menu == null) continue;

                for (var prod : menu.getProdutos()) {
                    somarConsumoProduto(consumo, prod.getId(), vezes);
                }

                continue;
            }
        }

        limparConsumoNaoPositivo(consumo);
        return consumo;
    }

    private void somarConsumoProduto(java.util.Map<Integer, Integer> consumo, int produtoId, int vezes) {
        var prod = produtoDAO.get(produtoId);
        if (prod == null) return;

        for (var ing : prod.getIngredientes()) {
            if (ing == null) continue;
            int ingId = ing.getId();
            if (ingId <= 0) continue;

            consumo.put(ingId, consumo.getOrDefault(ingId, 0) + vezes);
        }
    }

    private void aplicarAlteracoes(java.util.Map<Integer, Integer> consumo,
                                   java.util.List<business.encomendas.AlteracaoIngredienteStock> alts,
                                   int vezesLinha) {

        for (var a : alts) {
            int ingId = a.getIngredienteId();
            int qtd = a.getQuantidade() * vezesLinha;

            if (a.getAcao() == business.encomendas.AcaoIngrediente.ADICIONAR) {
                consumo.put(ingId, consumo.getOrDefault(ingId, 0) + qtd);
            } else {
                consumo.put(ingId, consumo.getOrDefault(ingId, 0) - qtd);
            }
        }
    }

    private void limparConsumoNaoPositivo(java.util.Map<Integer, Integer> consumo) {
        var it = consumo.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            if (e.getValue() == null || e.getValue() <= 0) it.remove();
        }
    }

}
