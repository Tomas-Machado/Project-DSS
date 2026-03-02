package business.encomendas;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Recibo {

    private final int id;
    private final int pedidoId;
    private final String nif;
    private final BigDecimal total;
    private final LocalDateTime criadoEm;

    public Recibo(int id, int pedidoId, String nif, BigDecimal total, LocalDateTime criadoEm) {
        this.id = id;
        this.pedidoId = pedidoId;
        this.nif = nif;
        this.total = Objects.requireNonNull(total);
        this.criadoEm = Objects.requireNonNull(criadoEm);
    }

    public int getId() {
        return id;
    }

    public int getPedidoId() {
        return pedidoId;
    }

    public String getNif() {
        return nif;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    @Override
    public String toString() {
        String nifTxt = (nif == null || nif.isBlank()) ? "sem nif" : "nif " + nif;
        return "Recibo " + id + " | " + nifTxt + " | pedido " + pedidoId + " | total " + total + " | " + criadoEm;
    }
}
