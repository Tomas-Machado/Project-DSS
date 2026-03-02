package ui;

import business.catalogo.IGestCatalogo;
import business.encomendas.IGestEncomendas;
import business.staff.IStaffGest;

import java.util.Scanner;

public class RestauranteUI {

    private final ClienteUI clienteUI;
    private final StaffUI staffUI;
    private final Scanner scanner;

    public RestauranteUI(IGestCatalogo catalogo, IGestEncomendas encomendas, IStaffGest staff) {
        this.clienteUI = new ClienteUI(catalogo, encomendas);
        this.staffUI = new StaffUI(staff);
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("Menu principal");
            System.out.println("1 Cliente");
            System.out.println("2 Staff");
            System.out.println("0 Sair");
            System.out.print("Opcao: ");

            int op = lerInteiro();

            if (op == 0) {
                System.out.println("Programa terminado");
                return;
            }

            if (op == 1) {
                clienteUI.run();
                continue;
            }

            if (op == 2) {
                staffUI.run();
                continue;
            }

            System.out.println("Opcao invalida");
        }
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
}
