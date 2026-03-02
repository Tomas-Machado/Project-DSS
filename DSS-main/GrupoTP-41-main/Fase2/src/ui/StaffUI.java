package ui;

import business.catalogo.Restaurante;
import business.encomendas.EstadoPedido;
import business.encomendas.PedidoDetalhe;
import business.encomendas.PedidoResumo;
import business.staff.Funcionario;
import business.staff.IStaffGest;
import business.staff.PostoTrabalho;
import business.staff.StockItem;
import business.staff.TipoFuncionario;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class StaffUI {

    private final IStaffGest gest;
    private final Scanner scanner;

    private volatile boolean atualizarTempo = false;
    private volatile boolean aLerInput = false;
    private Thread threadTempo;

    private Integer filtroRestauranteCoo = null;

    public StaffUI(IStaffGest gest) {
        this.gest = gest;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("Menu Staff");
            System.out.println("1 Login");
            System.out.println("0 Voltar ao Menu principal");
            System.out.print("Opcao: ");

            int op = lerInteiro();
            if (op == 0) return;

            if (op == 1) fazerLogin();
            else System.out.println("Opcao invalida");
        }
    }

    private void fazerLogin() {
        System.out.println();
        System.out.print("Email: ");
        String email = lerLinhaTrim();
        System.out.print("Pass: ");
        String pass = lerLinhaSemTrim();

        try {
            Funcionario f = gest.login(email, pass);
            System.out.println();
            System.out.println("Login efetuado");

            if (f.getTipo() == TipoFuncionario.EMPREGADO) menuEmpregado(f);
            else if (f.getTipo() == TipoFuncionario.GERENTE) menuGerente(f);
            else menuCoo(f);

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void menuEmpregado(Funcionario f) {
        iniciarAtualizadorTempo(f);

        try {
            while (true) {
                limparEcraSimples();
                mostrarCabecalhoEmpregado(f);
                mostrarProximoDoEmpregado(f);

                System.out.println();
                System.out.println("1 Ver fila");
                System.out.println("2 Atender proximo");
                System.out.println("3 Adiar um pedido");
                System.out.println("0 Logout");
                System.out.print("Opcao: ");

                int op = lerInteiro();
                if (op == 0) {
                    gest.logout();
                    return;
                }

                if (op == 1) {
                    EstadoPedido estado = (f.getPosto() == PostoTrabalho.COZINHA)
                            ? EstadoPedido.EM_PREPARACAO
                            : EstadoPedido.PRONTO_PARA_ENTREGA;

                    mostrarFila(estado);
                    pausarEnter();
                    continue;
                }

                if (op == 2) {
                    atenderProximoEmpregado(f);
                    pausarEnter();
                    continue;
                }

                if (op == 3) {
                    adiarPedidoEmpregado();
                    pausarEnter();
                    continue;
                }

                System.out.println("Opcao invalida");
                pausarEnter();
            }
        } finally {
            pararAtualizadorTempo();
        }
    }

    private void mostrarCabecalhoEmpregado(Funcionario f) {
        System.out.println();
        System.out.println("Menu Empregado");
        System.out.println("Posto: " + f.getPosto());
    }

    private void mostrarProximoDoEmpregado(Funcionario f) {
        if (f.getPosto() == PostoTrabalho.COZINHA) mostrarProximoParaCozinha();
        else mostrarProximoParaBalcao();
    }

    private void atenderProximoEmpregado(Funcionario f) {
        try {
            if (f.getPosto() == PostoTrabalho.COZINHA) {
                gest.marcarProximoComoCozinhado();
                System.out.println("Pedido atendido e marcado como PRONTO_PARA_ENTREGA");
            } else {
                gest.marcarProximoComoPronto();
                System.out.println("Pedido atendido e marcado como ENTREGUE");
            }
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void adiarPedidoEmpregado() {
        System.out.print("Id do pedido a adiar: ");
        int idPedido = lerInteiro();

        System.out.print("Minutos extra a acrescentar: ");
        int extra = lerInteiro();

        try {
            gest.adiarPedido(idPedido, extra);
            System.out.println("Pedido adiado com +" + extra + " min na estimativa");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }


    private void menuGerente(Funcionario f) {
        while (true) {
            System.out.println();
            System.out.println("Menu Gerente");
            System.out.println("Restaurante: " + f.getIdRestaurante());
            System.out.println("1 Ver trabalhadores");
            System.out.println("2 Ver tempo medio de entrega");
            System.out.println("3 Ver stock");
            System.out.println("4 Ver faturacao");
            System.out.println("0 Logout");
            System.out.print("Opcao: ");

            int op = lerInteiro();
            if (op == 0) {
                gest.logout();
                return;
            }

            if (op == 1) {
                verTrabalhadoresGerente();
                pausarEnter();
                continue;
            }

            if (op == 2) {
                verTempoMedioGerente();
                pausarEnter();
                continue;
            }

            if (op == 3) {
                verStockGerente();
                pausarEnter();
                continue;
            }

            if (op == 4) {
                verFaturacaoGerente();
                pausarEnter();
                continue;
            }

            System.out.println("Opcao invalida");
            pausarEnter();
        }
    }

    private void menuCoo(Funcionario f) {
        while (true) {
            System.out.println();
            System.out.println("Menu COO");
            System.out.println("Restaurante atual: " + (filtroRestauranteCoo == null ? "todos" : "Restaurante " + filtroRestauranteCoo));
            System.out.println("1 Escolher Restaurante");
            System.out.println("2 Ver trabalhadores");
            System.out.println("3 Ver tempo medio de entrega");
            System.out.println("4 Ver stock");
            System.out.println("5 Ver faturacao");
            System.out.println("6 Enviar mensagem aos colaboradores");
            System.out.println("0 Logout");
            System.out.print("Opcao: ");

            int op = lerInteiro();
            if (op == 0) {
                gest.logout();
                filtroRestauranteCoo = null;
                return;
            }

            if (op == 1) {
                escolherAmbitoCoo();
                continue;
            }

            if (op == 2) {
                verTrabalhadoresCoo();
                pausarEnter();
                continue;
            }

            if (op == 3) {
                verTempoMedioCoo();
                pausarEnter();
                continue;
            }

            if (op == 4) {
                verStockCoo();
                pausarEnter();
                continue;
            }

            if (op == 5) {
                verFaturacaoCoo();
                pausarEnter();
                continue;
            }

            if (op == 6) {
                enviarMensagemCoo();
                pausarEnter();
                continue;
            }

            System.out.println("Opcao invalida");
            pausarEnter();
        }
    }

    private void verTrabalhadoresGerente() {
        try {
            List<Funcionario> lista = gest.verTrabalhadoresDoMeuRestaurante();
            System.out.println();
            if (lista.isEmpty()) {
                System.out.println("Sem trabalhadores");
                return;
            }
            for (var t : lista) {
                String posto = t.getPosto() == null ? "sem posto" : t.getPosto().name();
                System.out.println(t.getNome() + " | " + t.getEmail() + " | " + t.getTipo() + " | " + posto);
            }
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void verTempoMedioGerente() {
        try {
            Integer v = gest.verTempoMedioEntregaMinutos(null);
            System.out.println();
            if (v == null) System.out.println("Sem dados");
            else System.out.println("Tempo medio: " + v + " min");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void verStockGerente() {
        try {
            List<StockItem> itens = gest.verStock(null);
            System.out.println();
            if (itens.isEmpty()) {
                System.out.println("Sem stock");
                return;
            }
            for (var i : itens) System.out.println(i);
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void verFaturacaoGerente() {
        try {
            BigDecimal v = gest.verFaturacao(null);
            System.out.println();
            System.out.println("Faturacao: " + v);
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void escolherAmbitoCoo() {
        System.out.println();
        System.out.println("Restaurantes");
        try {
            List<Restaurante> r = gest.listarRestaurantes();
            if (r.isEmpty()) {
                System.out.println("Sem restaurantes");
            } else {
                for (var x : r) System.out.println(x);
            }
        } catch (Exception e) {
            System.out.println("Erro ao listar restaurantes");
        }

        System.out.println();
        System.out.print("Id do restaurante ou 0 para todos: ");
        int id = lerInteiro();
        if (id <= 0) filtroRestauranteCoo = null;
        else filtroRestauranteCoo = id;
    }

    private void verTrabalhadoresCoo() {
        try {
            List<Funcionario> lista = gest.verTrabalhadores(filtroRestauranteCoo);
            System.out.println();
            if (lista.isEmpty()) {
                System.out.println("Sem trabalhadores");
                return;
            }
            for (var t : lista) {
                String rest = t.getIdRestaurante() == null ? "sem restaurante" : "restaurante " + t.getIdRestaurante();
                String posto = t.getPosto() == null ? "sem posto" : t.getPosto().name();
                System.out.println(t.getNome() + " | " + t.getEmail() + " | " + t.getTipo() + " | " + rest + " | " + posto);
            }
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void verTempoMedioCoo() {
        try {
            Integer v = gest.verTempoMedioEntregaMinutos(filtroRestauranteCoo);
            System.out.println();
            if (v == null) System.out.println("Sem dados");
            else System.out.println("Tempo medio: " + v + " min");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void verStockCoo() {
        try {
            List<StockItem> itens = gest.verStock(filtroRestauranteCoo);
            System.out.println();
            if (itens.isEmpty()) {
                System.out.println("Sem stock");
                return;
            }
            for (var i : itens) System.out.println(i);
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void verFaturacaoCoo() {
        try {
            BigDecimal v = gest.verFaturacao(filtroRestauranteCoo);
            System.out.println();
            System.out.println("Faturacao: " + v);
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void mostrarProximoParaCozinha() {
        System.out.println();
        System.out.println("Proximo pedido");

        try {
            PedidoDetalhe d = gest.verProximoPedidoDetalheCozinha();
            if (d == null) {
                System.out.println("Sem pedidos");
                return;
            }

            long min = minutosNaFila(d.getCriadoEm());

            System.out.println("Pedido " + d.getId() + " | " + min + " min");
            System.out.println();

            if (d.getItensFormatados().isEmpty()) {
                System.out.println("Sem itens");
                return;
            }

            for (String it : d.getItensFormatados()) {
                System.out.println("  " + it);
            }

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void mostrarProximoParaBalcao() {
        System.out.println();
        System.out.println("Proximo pedido");

        try {
            PedidoResumo p = gest.verProximoPedidoResumoBalcao();
            if (p == null) {
                System.out.println("Sem pedidos");
                return;
            }

            long min = minutosNaFila(p.getCriadoEm());
            System.out.println("Pedido " + p.getId() + " | " + p.getEstado() + " | " + p.getTipoConsumo() + " | " + p.getTotal() + " | " + min + " min");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void mostrarFila(EstadoPedido estado) {
        try {
            List<PedidoResumo> pedidos = gest.listarPedidosDoMeuRestaurantePorEstado(estado);
            System.out.println();

            if (pedidos.isEmpty()) {
                System.out.println("Sem pedidos");
                return;
            }

            for (var p : pedidos) {
                long min = minutosNaFila(p.getCriadoEm());
                System.out.println("Pedido " + p.getId() + " | " + p.getEstado() + " | " + p.getTipoConsumo() + " | " + p.getTotal() + " | " + min + " min");
            }
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void iniciarAtualizadorTempo(Funcionario f) {
        atualizarTempo = true;

        threadTempo = new Thread(() -> {
            while (atualizarTempo) {
                try {
                    Thread.sleep(60_000L);
                } catch (InterruptedException ignored) {
                }

                if (!atualizarTempo) break;
                if (aLerInput) continue;

                limparEcraSimples();
                mostrarCabecalhoEmpregado(f);
                mostrarProximoDoEmpregado(f);

                System.out.println();
                System.out.println("1 Ver fila");
                System.out.println("2 Atender proximo");
                System.out.println("3 Adiar um pedido");
                System.out.println("0 Logout");
                System.out.print("Opcao: ");
            }
        });

        threadTempo.setDaemon(true);
        threadTempo.start();
    }

    private void pararAtualizadorTempo() {
        atualizarTempo = false;
        if (threadTempo != null) threadTempo.interrupt();
    }

    private long minutosNaFila(LocalDateTime criadoEm) {
        return Math.max(0, Duration.between(criadoEm, LocalDateTime.now()).toMinutes());
    }

    private void pausarEnter() {
        System.out.println();
        System.out.print("Prime Enter para continuar ");
        lerLinhaSemTrim();
    }

    private void limparEcraSimples() {
        for (int i = 0; i < 25; i++) System.out.println();
    }

    private int lerInteiro() {
        while (true) {
            String s;
            aLerInput = true;
            try {
                s = scanner.nextLine().trim();
            } finally {
                aLerInput = false;
            }

            try {
                return Integer.parseInt(s);
            } catch (Exception e) {
                System.out.print("Numero invalido: ");
            }
        }
    }

    private String lerLinhaTrim() {
        aLerInput = true;
        try {
            return scanner.nextLine().trim();
        } finally {
            aLerInput = false;
        }
    }

    private String lerLinhaSemTrim() {
        aLerInput = true;
        try {
            return scanner.nextLine();
        } finally {
            aLerInput = false;
        }
    }

    private void enviarMensagemCoo() {
        System.out.println();
        System.out.println("Enviar mensagem aos colaboradores");
        System.out.print("Mensagem: ");

        String msg = lerLinhaSemTrim();

        if (msg.isBlank()) {
            System.out.println("Mensagem vazia. Nada foi enviado.");
            return;
        }

        System.out.println("Mensagem enviada");
    }
}
