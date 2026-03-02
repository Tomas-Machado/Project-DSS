package business.encomendas;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class PedidoDetalhe {

    private final int id;
    private final EstadoPedido estado;
    private final LocalDateTime criadoEm;
    private final List<String> itensFormatados;

    public PedidoDetalhe(int id, EstadoPedido estado, LocalDateTime criadoEm, List<String> itensFormatados) {
        this.id = id;
        this.estado = Objects.requireNonNull(estado);
        this.criadoEm = Objects.requireNonNull(criadoEm);

        List<String> tmp = new ArrayList<>();
        if (itensFormatados != null) tmp.addAll(itensFormatados);
        this.itensFormatados = tmp;
    }

    public int getId() {
        return id;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public List<String> getItensFormatados() {
        return Collections.unmodifiableList(itensFormatados);
    }
}
