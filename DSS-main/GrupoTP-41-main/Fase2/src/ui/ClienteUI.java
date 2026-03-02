package ui;

import business.catalogo.IGestCatalogo;
import business.catalogo.Ingrediente;
import business.encomendas.IGestEncomendas;
import business.encomendas.MetodoPagamento;
import business.encomendas.TipoConsumo;

import java.util.List;
import java.util.Scanner;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.BarcodeFormat;



public class ClienteUI {

    private final IGestCatalogo catalogo;
    private final IGestEncomendas encomendas;
    private final Scanner scanner;

    public ClienteUI(IGestCatalogo catalogo, IGestEncomendas encomendas) {
        this.catalogo = catalogo;
        this.encomendas = encomendas;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        while (true) {
            int idRest = escolherRestaurante();
            if (idRest == 0) {
                System.out.println("A voltar ao menu principal");
                return;
            }

            try {
                catalogo.selecionarRestaurante(idRest);
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
                continuar();
                continue;
            }

            menuClienteNoRestaurante(idRest);
        }
    }

    private int escolherRestaurante() {
        System.out.println();
        System.out.println("Restaurantes disponiveis");
        System.out.println();

        try {
            catalogo.listarRestaurantes();
        } catch (Exception e) {
            System.out.println("Erro ao listar restaurantes");
            return 0;
        }

        System.out.println();
        System.out.print("Escolhe o id do restaurante ou 0 para voltar: ");
        return lerInteiro();
    }

    private void menuClienteNoRestaurante(int idRestaurante) {
        while (true) {
            System.out.println();
            System.out.println("Restaurante selecionado: " + idRestaurante);
            System.out.println("1 Criar pedido");
            System.out.println("2 Mostrar catalogo");
            System.out.println("3 Ver pedidos");
            System.out.println("4 Voltar");
            System.out.println("0 Sair");
            System.out.print("Opcao: ");

            int op = lerInteiro();

            if (op == 0) {
                System.out.println("Programa terminado");
                System.exit(0);
            }

            if (op == 4) return;

            if (op == 2) {
                catalogo.mostrarCatalogo(idRestaurante);
                continuar();
                continue;
            }

            if (op == 1) {
                fluxoCriarPedido(idRestaurante);
                continue;
            }

            if (op == 3) {
                verPedidosComEstimativa();
                continuar();
                continue;
            }

            System.out.println("Opcao invalida");
        }
    }


    private void fluxoCriarPedido(int idRestaurante) {
        TipoConsumo tipo = escolherTipoConsumo();
        if (tipo == null) return;

        int idPedido;
        try {
            idPedido = encomendas.iniciarPedido(tipo);
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
            continuar();
            return;
        }

        System.out.println();
        System.out.println("Pedido criado com id " + idPedido);

        while (true) {
            System.out.println();
            System.out.println("Menu do pedido");
            System.out.println("1 Adicionar produto");
            System.out.println("2 Adicionar menu");
            System.out.println("3 Ver carrinho");
            System.out.println("4 Personalizar produto do carrinho");
            System.out.println("5 Ver catalogo");
            System.out.println("6 Pagar");
            System.out.println("0 Cancelar e voltar");
            System.out.print("Opcao: ");

            int op = lerInteiro();

            if (op == 0) {
                try {
                    encomendas.cancelarPedidoAtual();
                    System.out.println("Pedido cancelado");
                } catch (Exception e) {
                    System.out.println("Erro ao cancelar: " + e.getMessage());
                }
                return;
            }


            if (op == 1) {
                catalogo.mostrarCatalogo(idRestaurante);
                adicionarProduto();
                continue;
            }

            if (op == 2) {
                catalogo.mostrarCatalogo(idRestaurante);
                adicionarMenu();
                continue;
            }

            if (op == 3) {
                mostrarCarrinho();
                continuar();
                continue;
            }

            if (op == 4) {
                personalizarProduto();
                continue;
            }

            if (op == 5) {
                catalogo.mostrarCatalogo(idRestaurante);
                continuar();
                continue;
            }

            if (op == 6) {
                if (pagar()) return;
                continue;
            }

            System.out.println("Opcao invalida");
        }
    }

    private void adicionarProduto() {
        System.out.println();
        System.out.print("Id do produto: ");
        int id = lerInteiro();
        System.out.print("Quantidade: ");
        int qtd = lerInteiro();

        System.out.print("Mensagem opcional, Enter para ignorar: ");
        String msg = scanner.nextLine().trim();
        if (msg.isEmpty()) msg = null;

        try {
            encomendas.adicionarProdutoAoPedido(id, qtd, msg);
            System.out.println("Produto adicionado");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void adicionarMenu() {
        System.out.println();
        System.out.print("Id do menu: ");
        int id = lerInteiro();
        System.out.print("Quantidade: ");
        int qtd = lerInteiro();

        System.out.print("Mensagem opcional, Enter para ignorar: ");
        String msg = scanner.nextLine().trim();
        if (msg.isEmpty()) msg = null;

        try {
            encomendas.adicionarMenuAoPedido(id, qtd, msg);
            System.out.println("Menu adicionado");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void mostrarCarrinho() {
        System.out.println();
        var linhas = encomendas.verLinhasPedidoAtual();

        if (linhas.isEmpty()) {
            System.out.println("Carrinho vazio");
            return;
        }

        for (var lp : linhas) System.out.println(lp);
        System.out.println("Total: " + encomendas.verTotalPedidoAtual());
    }

    private void personalizarProduto() {
        System.out.println();
        mostrarCarrinho();

        var linhas = encomendas.verLinhasPedidoAtual();
        if (linhas.isEmpty()) return;

        System.out.println();
        System.out.print("Escolhe o id da linha para personalizar: ");
        int idLinha = lerInteiro();

        while (true) {
            System.out.println();
            System.out.println("Personalizacao da linha " + idLinha);

            mostrarIngredientesBase(idLinha);
            mostrarIngredientesDisponiveis();
            mostrarAlteracoesAtuais(idLinha);

            System.out.println();
            System.out.println("1 Adicionar ingrediente");
            System.out.println("2 Remover ingrediente");
            System.out.println("3 Ver carrinho");
            System.out.println("0 Voltar");
            System.out.print("Opcao: ");

            int op = lerInteiro();

            if (op == 0) return;

            if (op == 3) {
                mostrarCarrinho();
                continuar();
                continue;
            }

            if (op != 1 && op != 2) {
                System.out.println("Opcao invalida");
                continue;
            }

            System.out.print("Id do ingrediente: ");
            int idIng = lerInteiro();
            System.out.print("Quantidade: ");
            int qtd = lerInteiro();

            try {
                if (op == 1) {
                    encomendas.adicionarIngredienteLinhaPorId(idLinha, idIng, qtd);
                } else {
                    encomendas.removerIngredienteLinhaPorId(idLinha, idIng, qtd);
                }
                System.out.println("Alteracao aplicada");
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private void mostrarIngredientesBase(int idLinha) {
        System.out.println();
        System.out.println("Ingredientes base");
        try {
            List<Ingrediente> base = encomendas.verIngredientesBaseDaLinha(idLinha);
            if (base.isEmpty()) {
                System.out.println("Sem ingredientes base");
                return;
            }
            for (Ingrediente i : base) {
                System.out.println(i.getId() + " | " + i.getNome());
            }
        } catch (Exception e) {
            System.out.println("Nao foi possivel obter ingredientes base");
        }
    }

    private void mostrarIngredientesDisponiveis() {
        System.out.println();
        System.out.println("Ingredientes disponiveis");
        try {
            List<Ingrediente> todos = encomendas.listarIngredientes();
            if (todos.isEmpty()) {
                System.out.println("Sem ingredientes");
                return;
            }
            for (Ingrediente i : todos) {
                System.out.println(i.getId() + " | " + i.getNome());
            }
        } catch (Exception e) {
            System.out.println("Nao foi possivel obter ingredientes");
        }
    }

    private void mostrarAlteracoesAtuais(int idLinha) {
        System.out.println();
        System.out.println("Alteracoes atuais");
        try {
            var alts = encomendas.verAlteracoesLinha(idLinha);
            if (alts.isEmpty()) {
                System.out.println("Sem alteracoes");
                return;
            }
            for (var a : alts) System.out.println(a);
        } catch (Exception e) {
            System.out.println("Sem alteracoes");
        }
    }

    private boolean pagar() {
        if (encomendas.verLinhasPedidoAtual().isEmpty()) {
            System.out.println("Carrinho vazio");
            return false;
        }

        System.out.println();
        System.out.print("Nif opcional, Enter para ignorar: ");
        String nif = scanner.nextLine().trim();
        if (nif.isEmpty()) nif = null;

        MetodoPagamento mp = escolherPagamento();
        if (mp == null) return false;

        System.out.println();
        System.out.println("Total: " + encomendas.verTotalPedidoAtual());

        if (mp == MetodoPagamento.MBWAY) {

            String payload = "MBWAY|VALOR=" + encomendas.verTotalPedidoAtual() + "|PEDIDO=" + System.currentTimeMillis();

            System.out.println();
            System.out.println("Scan do QR Code para pagar com MB Way");
            imprimirQrCode(payload);

            System.out.println("1 Pagamento concluido");
            System.out.println("2 Cancelar pagamento");
            System.out.print("Opcao: ");

            int op = lerInteiro();

            if (op == 1) {
                try {
                    var recibo = encomendas.finalizarPedidoComNif(mp, nif);
                    System.out.println("Pagamento aceite");
                    System.out.println(recibo);
                    continuar();
                    return true;
                } catch (Exception e) {
                    System.out.println("Erro: " + e.getMessage());
                    return false;
                }
            }

            System.out.println("Pagamento cancelado");

            try {
                encomendas.cancelarPedidoAtual();
                System.out.println("Pedido cancelado");
            } catch (Exception e) {
                System.out.println("Erro ao cancelar pedido: " + e.getMessage());
            }

            return true;
        }

        if (mp == MetodoPagamento.DINHEIRO) {

            int numeroTalao = encomendas.verIdPedidoAtual() + 50;

            System.out.println();
            System.out.println("O seu talao");
            System.out.println("Numero: " + numeroTalao);
            System.out.println("Valor: " + encomendas.verTotalPedidoAtual());

            System.out.println();
            System.out.println("1 Pagar");
            System.out.println("2 Nao pagar");
            System.out.print("Opcao: ");

            int op = lerInteiro();

            if (op == 1) {
                try {
                    var recibo = encomendas.finalizarPedidoComNif(mp, nif);
                    System.out.println("Pagamento aceite");
                    System.out.println(recibo);
                    continuar();
                    return true;
                } catch (Exception e) {
                    System.out.println("Erro: " + e.getMessage());
                    return false;
                }
            }

            System.out.println("Pagamento cancelado");

            try {
                encomendas.cancelarPedidoAtual();
                System.out.println("Pedido cancelado");
            } catch (Exception e) {
                System.out.println("Erro ao cancelar pedido: " + e.getMessage());
            }

            return true;
        }

        System.out.print("Confirmar pagamento 1 sim 0 nao: ");
        int c = lerInteiro();

        if (c == 1) {
            try {
                var recibo = encomendas.finalizarPedidoComNif(mp, nif);
                System.out.println("Pagamento aceite");
                System.out.println(recibo);
                continuar();
                return true;
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
                return false;
            }
        }

        System.out.println("Pagamento cancelado");

        try {
            encomendas.cancelarPedidoAtual();
            System.out.println("Pedido cancelado");
        } catch (Exception e) {
            System.out.println("Erro ao cancelar pedido: " + e.getMessage());
        }

        return true;
    }




    private TipoConsumo escolherTipoConsumo() {
        while (true) {
            System.out.println();
            System.out.println("Tipo de consumo");
            System.out.println("1 Comer aqui");
            System.out.println("2 Takeaway");
            System.out.println("0 Voltar");
            System.out.print("Opcao: ");

            int op = lerInteiro();
            if (op == 0) return null;
            if (op == 1) return TipoConsumo.COMER_AQUI;
            if (op == 2) return TipoConsumo.TAKEAWAY;

            System.out.println("Opcao invalida");
        }
    }

    private MetodoPagamento escolherPagamento() {
        while (true) {
            System.out.println();
            System.out.println("Metodo de pagamento");
            System.out.println("1 MBWay");
            System.out.println("2 Dinheiro");
            System.out.println("0 Voltar");
            System.out.print("Opcao: ");

            int op = lerInteiro();
            if (op == 0) return null;
            if (op == 1) return MetodoPagamento.MBWAY;
            if (op == 2) return MetodoPagamento.DINHEIRO;

            System.out.println("Opcao invalida");
        }
    }


    private void continuar() {
        System.out.println();
        System.out.print("Prime Enter para continuar ");
        scanner.nextLine();
    }

    private int lerInteiro() {
        while (true) {
            String s = scanner.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (Exception e) {
                System.out.print("Numero invalido: ");
            }
        }
    }


    private void verPedidosComEstimativa() {
        System.out.println();
        System.out.println("Pedidos e estimativas");

        try {
            var pedidos = encomendas.verPedidosComEstimativa();

            if (pedidos.isEmpty()) {
                System.out.println("Sem pedidos");
                return;
            }

            for (var p : pedidos) {
                Integer est = p.getEstimativaMinutos();
                String estTxt = (est == null) ? "sem estimativa" : est + " min";
                System.out.println("Pedido " + p.getId() + " | " + p.getEstado() + " | " + p.getTipoConsumo() + " | total " + p.getTotal() + " | estimativa " + estTxt);
            }
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }


    private void imprimirQrCode(String texto) {
        try {
            com.google.zxing.qrcode.QRCodeWriter writer = new com.google.zxing.qrcode.QRCodeWriter();
            var matrix = writer.encode(texto, com.google.zxing.BarcodeFormat.QR_CODE, 1, 1);

            System.out.println();
            for (int y = 0; y < matrix.getHeight(); y++) {
                for (int x = 0; x < matrix.getWidth(); x++) {
                    System.out.print(matrix.get(x, y) ? "██" : "  ");
                }
                System.out.println();
            }
            System.out.println();

        } catch (Exception e) {
            System.out.println("Erro ao gerar QR Code");
        }
    }

}
