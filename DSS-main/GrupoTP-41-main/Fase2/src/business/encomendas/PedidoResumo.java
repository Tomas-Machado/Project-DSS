package business.encomendas;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class PedidoResumo {

    private final int id;
    private final int idRestaurante;
    private final EstadoPedido estado;
    private final TipoConsumo tipoConsumo;
    private final BigDecimal total;
    private final LocalDateTime criadoEm;

    private final Integer estimativaMinutos;

    public PedidoResumo(int id,
                        int idRestaurante,
                        EstadoPedido estado,
                        TipoConsumo tipoConsumo,
                        BigDecimal total,
                        LocalDateTime criadoEm) {
        this(id, idRestaurante, estado, tipoConsumo, total, criadoEm, null);
    }

    public PedidoResumo(int id,
                        int idRestaurante,
                        EstadoPedido estado,
                        TipoConsumo tipoConsumo,
                        BigDecimal total,
                        LocalDateTime criadoEm,
                        Integer estimativaMinutos) {

        this.id = id;
        this.idRestaurante = idRestaurante;
        this.estado = Objects.requireNonNull(estado);
        this.tipoConsumo = Objects.requireNonNull(tipoConsumo);
        this.total = Objects.requireNonNull(total);
        this.criadoEm = Objects.requireNonNull(criadoEm);
        this.estimativaMinutos = estimativaMinutos;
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

    public TipoConsumo getTipoConsumo() {
        return tipoConsumo;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public Integer getEstimativaMinutos() {
        return estimativaMinutos;
    }

    @Override
    public String toString() {
        String base = "Pedido " + id + " | restaurante " + idRestaurante + " | " + estado + " | " + tipoConsumo + " | total " + total;
        if (estimativaMinutos == null) return base + " | " + criadoEm;
        return base + " | estimativa " + estimativaMinutos + " min | " + criadoEm;
    }
}
