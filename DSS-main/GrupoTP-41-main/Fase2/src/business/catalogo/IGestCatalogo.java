package business.catalogo;

public interface IGestCatalogo {
    void listarRestaurantes();
    void selecionarRestaurante(int idRestaurante);
    void mostrarCatalogo(int idRestaurante);
    int getIdRestauranteAtual();
}
