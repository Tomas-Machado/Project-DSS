import business.catalogo.CatalogoFacade;
import business.catalogo.IGestCatalogo;
import business.encomendas.EncomendasFacade;
import business.encomendas.IGestEncomendas;
import business.encomendas.SessaoCliente;
import business.staff.IStaffGest;
import business.staff.StaffFacade;
import ui.RestauranteUI;

public class Main {
    public static void main(String[] args) {

        SessaoCliente sessao = new SessaoCliente();

        IGestCatalogo catalogo = new CatalogoFacade(sessao);
        IGestEncomendas encomendas = new EncomendasFacade(sessao);

        IStaffGest staff = new StaffFacade();

        new RestauranteUI(catalogo, encomendas, staff).run();
    }
}
