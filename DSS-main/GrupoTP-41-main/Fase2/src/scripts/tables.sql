USE simulacao;

CREATE TABLE IF NOT EXISTS Restaurantes (
                                            Id INT NOT NULL AUTO_INCREMENT,
                                            Nome VARCHAR(255) NOT NULL,
    PRIMARY KEY (Id)
    );

CREATE TABLE IF NOT EXISTS Ingredientes (
                                            Id INT NOT NULL AUTO_INCREMENT,
                                            Nome VARCHAR(255) NOT NULL,
    PRIMARY KEY (Id),
    UNIQUE (Nome)
    );

CREATE TABLE IF NOT EXISTS Produtos (
                                        Id INT NOT NULL AUTO_INCREMENT,
                                        Nome VARCHAR(255) NOT NULL,
    Preco DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (Id)
    );

CREATE TABLE IF NOT EXISTS ProdutoIngredientes (
                                                   ProdutoId INT NOT NULL,
                                                   IngredienteId INT NOT NULL,
                                                   PRIMARY KEY (ProdutoId, IngredienteId),
    FOREIGN KEY (ProdutoId) REFERENCES Produtos(Id) ON DELETE CASCADE,
    FOREIGN KEY (IngredienteId) REFERENCES Ingredientes(Id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS ProdutoAlergenos (
                                                ProdutoId INT NOT NULL,
                                                Alergeno VARCHAR(255) NOT NULL,
    PRIMARY KEY (ProdutoId, Alergeno),
    FOREIGN KEY (ProdutoId) REFERENCES Produtos(Id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS Menus (
                                     Id INT NOT NULL AUTO_INCREMENT,
                                     Nome VARCHAR(255) NOT NULL,
    PRIMARY KEY (Id)
    );

CREATE TABLE IF NOT EXISTS MenuProdutos (
                                            MenuId INT NOT NULL,
                                            ProdutoId INT NOT NULL,
                                            PRIMARY KEY (MenuId, ProdutoId),
    FOREIGN KEY (MenuId) REFERENCES Menus(Id) ON DELETE CASCADE,
    FOREIGN KEY (ProdutoId) REFERENCES Produtos(Id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS RestauranteProdutos (
                                                   RestauranteId INT NOT NULL,
                                                   ProdutoId INT NOT NULL,
                                                   PRIMARY KEY (RestauranteId, ProdutoId),
    FOREIGN KEY (RestauranteId) REFERENCES Restaurantes(Id) ON DELETE CASCADE,
    FOREIGN KEY (ProdutoId) REFERENCES Produtos(Id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS RestauranteMenus (
                                                RestauranteId INT NOT NULL,
                                                MenuId INT NOT NULL,
                                                PRIMARY KEY (RestauranteId, MenuId),
    FOREIGN KEY (RestauranteId) REFERENCES Restaurantes(Id) ON DELETE CASCADE,
    FOREIGN KEY (MenuId) REFERENCES Menus(Id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS Pedidos (
                                       Id INT NOT NULL AUTO_INCREMENT,
                                       IdRestaurante INT NOT NULL,
                                       Estado VARCHAR(64) NOT NULL,
    TipoConsumo VARCHAR(64) NOT NULL,
    MetodoPagamento VARCHAR(64),
    Total DECIMAL(10,2) NOT NULL,
    CriadoEm TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    OrdemFila BIGINT NOT NULL DEFAULT 0,
    AtrasoMin INT NOT NULL DEFAULT 0,
    CozinhadoEm TIMESTAMP NULL,
    ProntoEm TIMESTAMP NULL,
    PRIMARY KEY (Id),
    FOREIGN KEY (IdRestaurante) REFERENCES Restaurantes(Id) ON DELETE CASCADE,
    CHECK (AtrasoMin >= 0)
    );

CREATE TABLE IF NOT EXISTS LinhasPedido (
                                            Id INT NOT NULL AUTO_INCREMENT,
                                            IdPedido INT NOT NULL,
                                            TipoItem VARCHAR(32) NOT NULL,
    ItemId INT NOT NULL,
    NomeItem VARCHAR(255) NOT NULL,
    Quantidade INT NOT NULL,
    PrecoUnitario DECIMAL(10,2) NOT NULL,
    Mensagem VARCHAR(255),
    PRIMARY KEY (Id),
    FOREIGN KEY (IdPedido) REFERENCES Pedidos(Id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS LinhaPedidoIngredientes (
                                                       LinhaId INT NOT NULL,
                                                       IngredienteId INT NOT NULL,
                                                       Acao VARCHAR(16) NOT NULL,
    Quantidade INT NOT NULL,
    PRIMARY KEY (LinhaId, IngredienteId, Acao),
    FOREIGN KEY (LinhaId) REFERENCES LinhasPedido(Id) ON DELETE CASCADE,
    FOREIGN KEY (IngredienteId) REFERENCES Ingredientes(Id) ON DELETE CASCADE,
    CHECK (Quantidade > 0)
    );

CREATE TABLE IF NOT EXISTS Recibos (
                                       Id INT NOT NULL AUTO_INCREMENT,
                                       PedidoId INT NOT NULL,
                                       Nif VARCHAR(9),
    Total DECIMAL(10,2) NOT NULL,
    CriadoEm TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (Id),
    UNIQUE (PedidoId),
    FOREIGN KEY (PedidoId) REFERENCES Pedidos(Id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS Funcionarios (
                                            Id INT NOT NULL AUTO_INCREMENT,
                                            Nome VARCHAR(255) NOT NULL,
    Email VARCHAR(255) NOT NULL,
    Pass VARCHAR(255) NOT NULL,
    Tipo VARCHAR(32) NOT NULL,
    IdRestaurante INT,
    Posto VARCHAR(32),
    PRIMARY KEY (Id),
    UNIQUE (Email),
    FOREIGN KEY (IdRestaurante) REFERENCES Restaurantes(Id) ON DELETE SET NULL
    );

CREATE TABLE IF NOT EXISTS StockRestaurante (
                                                RestauranteId INT NOT NULL,
                                                IngredienteId INT NOT NULL,
                                                Quantidade INT NOT NULL,
                                                PRIMARY KEY (RestauranteId, IngredienteId),
    FOREIGN KEY (RestauranteId) REFERENCES Restaurantes(Id) ON DELETE CASCADE,
    FOREIGN KEY (IngredienteId) REFERENCES Ingredientes(Id) ON DELETE CASCADE,
    CHECK (Quantidade >= 0)
    );

CREATE INDEX idx_pedidos_fila
    ON Pedidos (IdRestaurante, Estado, AtrasoMin, OrdemFila, CriadoEm);
