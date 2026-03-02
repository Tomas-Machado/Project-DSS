package business.staff;

import business.catalogo.Restaurante;
import business.encomendas.EstadoPedido;
import business.encomendas.PedidoDetalhe;
import business.encomendas.PedidoResumo;

import java.math.BigDecimal;
import java.util.List;

public interface IStaffGest {

    Funcionario login(String email, String pass);

    Funcionario getFuncionarioAtual();

    void logout();

    List<PedidoResumo> listarPedidosDoMeuRestaurantePorEstado(EstadoPedido estado);

    PedidoResumo verProximoPedido(EstadoPedido estado);

    void marcarProximoComoCozinhado();

    void marcarProximoComoPronto();

    void adiarPedido(int idPedido);

    void adiarPedido(int idPedido, int minutosExtra);

    PedidoDetalhe verProximoPedidoDetalheCozinha();

    PedidoResumo verProximoPedidoResumoBalcao();

    List<Funcionario> verTrabalhadoresDoMeuRestaurante();

    List<Funcionario> verTrabalhadores(Integer idRestaurante);

    Integer verTempoMedioEntregaMinutos(Integer idRestaurante);

    List<StockItem> verStock(Integer idRestaurante);

    BigDecimal verFaturacao(Integer idRestaurante);

    List<Restaurante> listarRestaurantes();
}
