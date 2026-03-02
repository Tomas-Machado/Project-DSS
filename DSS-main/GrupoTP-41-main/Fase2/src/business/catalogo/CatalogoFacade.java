package business.catalogo;

import business.encomendas.SessaoCliente;
import data.MenuDAO;
import data.ProdutoDAO;
import data.RestauranteDAO;

public class CatalogoFacade implements IGestCatalogo {

    private final RestauranteDAO restaurantesDAO = RestauranteDAO.getInstance();
    private final ProdutoDAO produtosDAO = ProdutoDAO.getInstance();
    private final MenuDAO menusDAO = MenuDAO.getInstance();

    private final SessaoCliente sessao;

    public CatalogoFacade(SessaoCliente sessao) {
        this.sessao = sessao;
    }

    @Override
    public void listarRestaurantes() {
        System.out.println("Restaurantes disponíveis:");
        for (Restaurante r : restaurantesDAO.values()) System.out.println(r);
    }

    @Override
    public void selecionarRestaurante(int idRestaurante) {
        if (!restaurantesDAO.containsKey(idRestaurante)) throw new IllegalArgumentException("Restaurante nao existe");
        sessao.setIdRestauranteAtual(idRestaurante);
    }

    @Override
    public void mostrarCatalogo(int idRestaurante) {
        Restaurante r = restaurantesDAO.get(idRestaurante);
        if (r == null) {
            System.out.println("Restaurante nao existe");
            return;
        }

        System.out.println("Catalogo do restaurante: " + r.getNome());
        System.out.println();
        System.out.println("Produtos:");
        var produtos = produtosDAO.produtosDoRestaurante(idRestaurante);
        if (produtos.isEmpty()) System.out.println("Sem produtos");
        else produtos.forEach(System.out::println);

        System.out.println();
        System.out.println("Menus:");
        var menus = menusDAO.menusDoRestaurante(idRestaurante);
        if (menus.isEmpty()) System.out.println("Sem menus");
        else menus.forEach(System.out::println);
    }

    @Override
    public int getIdRestauranteAtual() {
        return sessao.getIdRestauranteAtual();
    }
}
