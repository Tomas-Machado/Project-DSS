package business.encomendas;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Pedido {

    private final int id;
    private final int idRestaurante;
    private EstadoPedido estado;
    private final TipoConsumo tipoConsumo;
    private MetodoPagamento metodoPagamento;
    private final LocalDateTime criadoEm;
    private final List<LinhaPedido> linhas;

    public Pedido(int id,
                  int idRestaurante,
                  EstadoPedido estado,
                  TipoConsumo tipoConsumo,
                  MetodoPagamento metodoPagamento,
                  LocalDateTime criadoEm,
                  List<LinhaPedido> linhas) {

        this.id = id;
        this.idRestaurante = idRestaurante;
        this.estado = Objects.requireNonNull(estado);
        this.tipoConsumo = Objects.requireNonNull(tipoConsumo);
        this.metodoPagamento = metodoPagamento;
        this.criadoEm = Objects.requireNonNull(criadoEm);

        this.linhas = new ArrayList<>();
        if (linhas != null) this.linhas.addAll(linhas);
    }

    public int getId() {
        return id;
    }

    public int getIdRestaurante() {
        return idRestaurante;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = Objects.requireNonNull(estado);
    }

    public TipoConsumo getTipoConsumo() {
        return tipoConsumo;
    }

    public MetodoPagamento getMetodoPagamento() {
        return metodoPagamento;
    }

    public void setMetodoPagamento(MetodoPagamento metodoPagamento) {
        this.metodoPagamento = metodoPagamento;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public List<LinhaPedido> getLinhas() {
        return Collections.unmodifiableList(linhas);
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LinhaPedido lp : linhas) {
            total = total.add(lp.getTotalLinha());
        }
        return total;
    }

    @Override
    public String toString() {
        return "Pedido " + id + " | restaurante " + idRestaurante + " | " + estado + " | " + tipoConsumo +
                " | total " + getTotal() + " | criado " + criadoEm;
    }
}
