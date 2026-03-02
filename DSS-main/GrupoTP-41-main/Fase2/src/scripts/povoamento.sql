/* Povoamento */

START TRANSACTION;

INSERT INTO Restaurantes (Nome) VALUES
                                    ('Restaurante Centro'),
                                    ('Restaurante Praia');

INSERT INTO Ingredientes (Nome) VALUES
                                    ('Pao'),
                                    ('Queijo'),
                                    ('Carne'),
                                    ('Batata'),
                                    ('Refrigerante'),
                                    ('Peixe'),
                                    ('Alface'),
                                    ('Molho'),
                                    ('Ketchup'),
                                    ('Pickles'),
                                    ('Maionese'),
                                    ('Mostarda');

INSERT INTO Produtos (Nome, Preco) VALUES
                                       ('Hamburger', 4.50),
                                       ('Batatas fritas', 2.00),
                                       ('Coca cola', 1.80),
                                       ('Hamburger de peixe', 5.20);

INSERT INTO ProdutoIngredientes (ProdutoId, IngredienteId)
SELECT p.Id, i.Id
FROM Produtos p, Ingredientes i
WHERE p.Nome = 'Hamburger'
  AND i.Nome IN ('Pao','Queijo','Carne');

INSERT INTO ProdutoIngredientes (ProdutoId, IngredienteId)
SELECT p.Id, i.Id
FROM Produtos p, Ingredientes i
WHERE p.Nome = 'Batatas fritas'
  AND i.Nome IN ('Batata');

INSERT INTO ProdutoIngredientes (ProdutoId, IngredienteId)
SELECT p.Id, i.Id
FROM Produtos p, Ingredientes i
WHERE p.Nome = 'Coca cola'
  AND i.Nome IN ('Refrigerante');

INSERT INTO ProdutoIngredientes (ProdutoId, IngredienteId)
SELECT p.Id, i.Id
FROM Produtos p, Ingredientes i
WHERE p.Nome = 'Hamburger de peixe'
  AND i.Nome IN ('Pao','Peixe','Alface','Molho');

INSERT INTO ProdutoAlergenos (ProdutoId, Alergeno)
SELECT p.Id, 'gluten' FROM Produtos p WHERE p.Nome = 'Hamburger';

INSERT INTO ProdutoAlergenos (ProdutoId, Alergeno)
SELECT p.Id, 'lactose' FROM Produtos p WHERE p.Nome = 'Hamburger';

INSERT INTO ProdutoAlergenos (ProdutoId, Alergeno)
SELECT p.Id, 'gluten' FROM Produtos p WHERE p.Nome = 'Hamburger de peixe';

INSERT INTO ProdutoAlergenos (ProdutoId, Alergeno)
SELECT p.Id, 'peixe' FROM Produtos p WHERE p.Nome = 'Hamburger de peixe';

INSERT INTO Menus (Nome) VALUES
                             ('Menu Hamburger'),
                             ('Menu Peixe');

INSERT INTO MenuProdutos (MenuId, ProdutoId)
SELECT m.Id, p.Id
FROM Menus m, Produtos p
WHERE m.Nome = 'Menu Hamburger'
  AND p.Nome IN ('Hamburger','Batatas fritas','Coca cola');

INSERT INTO MenuProdutos (MenuId, ProdutoId)
SELECT m.Id, p.Id
FROM Menus m, Produtos p
WHERE m.Nome = 'Menu Peixe'
  AND p.Nome IN ('Hamburger de peixe','Coca cola');

INSERT INTO RestauranteProdutos (RestauranteId, ProdutoId)
SELECT r.Id, p.Id
FROM Restaurantes r, Produtos p
WHERE r.Nome = 'Restaurante Centro'
  AND p.Nome IN ('Hamburger','Batatas fritas','Coca cola');

INSERT INTO RestauranteProdutos (RestauranteId, ProdutoId)
SELECT r.Id, p.Id
FROM Restaurantes r, Produtos p
WHERE r.Nome = 'Restaurante Praia'
  AND p.Nome IN ('Hamburger de peixe','Coca cola','Batatas fritas');

INSERT INTO RestauranteMenus (RestauranteId, MenuId)
SELECT r.Id, m.Id
FROM Restaurantes r, Menus m
WHERE r.Nome = 'Restaurante Centro'
  AND m.Nome IN ('Menu Hamburger');

INSERT INTO RestauranteMenus (RestauranteId, MenuId)
SELECT r.Id, m.Id
FROM Restaurantes r, Menus m
WHERE r.Nome = 'Restaurante Praia'
  AND m.Nome IN ('Menu Peixe');

/* Funcionarios */

INSERT INTO Funcionarios (Nome, Email, Pass, Tipo, IdRestaurante, Posto) VALUES
                                                                             ('Ana Cozinha',   'cozinha1@simulacao.pt', '1234', 'EMPREGADO', 1, 'COZINHA'),
                                                                             ('Bruno Balcao',  'balcao1@simulacao.pt',  '1234', 'EMPREGADO', 1, 'ENTREGAS'),
                                                                             ('Carla Gerente', 'gerente1@simulacao.pt', '1234', 'GERENTE',   1, NULL),
                                                                             ('Duarte COO',    'coo@simulacao.pt',      '1234', 'COO',       NULL, NULL);

/* Stock Restaurante 1 */

INSERT INTO StockRestaurante (RestauranteId, IngredienteId, Quantidade)
SELECT 1, i.Id, 200 FROM Ingredientes i WHERE i.Nome IN ('Pao','Queijo','Carne');

INSERT INTO StockRestaurante (RestauranteId, IngredienteId, Quantidade)
SELECT 1, i.Id, 300 FROM Ingredientes i WHERE i.Nome IN ('Batata','Refrigerante');

INSERT INTO StockRestaurante (RestauranteId, IngredienteId, Quantidade)
SELECT 1, i.Id, 120 FROM Ingredientes i WHERE i.Nome IN ('Ketchup','Pickles','Maionese','Mostarda','Alface','Molho','Peixe');

/* Stock Restaurante 2 */

INSERT INTO StockRestaurante (RestauranteId, IngredienteId, Quantidade)
SELECT 2, i.Id, 180 FROM Ingredientes i WHERE i.Nome IN ('Batata','Refrigerante','Pao','Peixe','Alface','Molho');

INSERT INTO StockRestaurante (RestauranteId, IngredienteId, Quantidade)
SELECT 2, i.Id, 90 FROM Ingredientes i WHERE i.Nome IN ('Ketchup','Pickles','Maionese','Mostarda','Queijo','Carne');

/* Pedidos de teste */

INSERT INTO Pedidos (IdRestaurante, Estado, TipoConsumo, MetodoPagamento, Total, CriadoEm, OrdemFila, AtrasoMin, CozinhadoEm, ProntoEm)
VALUES
    (1, 'PRONTO', 'TAKEAWAY', 'MBWAY', 8.30,
     DATE_SUB(NOW(), INTERVAL 45 MINUTE),
     1001,
     0,
     DATE_SUB(NOW(), INTERVAL 30 MINUTE),
     DATE_SUB(NOW(), INTERVAL 20 MINUTE)
    ),
    (1, 'PRONTO', 'COMER_AQUI', 'DINHEIRO', 5.95,
     DATE_SUB(NOW(), INTERVAL 70 MINUTE),
     1002,
     0,
     DATE_SUB(NOW(), INTERVAL 55 MINUTE),
     DATE_SUB(NOW(), INTERVAL 50 MINUTE)
    ),
    (1, 'PRONTO_PARA_ENTREGA', 'TAKEAWAY', 'MULTIBANCO', 6.30,
     DATE_SUB(NOW(), INTERVAL 12 MINUTE),
     2001,
     0,
     DATE_SUB(NOW(), INTERVAL 5 MINUTE),
     NULL
    ),
    (1, 'EM_PREPARACAO', 'COMER_AQUI', NULL, 0.00,
     DATE_SUB(NOW(), INTERVAL 6 MINUTE),
     3001,
     0,
     NULL,
     NULL
    ),
    (2, 'PRONTO', 'TAKEAWAY', 'MBWAY', 7.00,
     DATE_SUB(NOW(), INTERVAL 90 MINUTE),
     4001,
     0,
     DATE_SUB(NOW(), INTERVAL 70 MINUTE),
     DATE_SUB(NOW(), INTERVAL 60 MINUTE)
    ),
    (2, 'PRONTO_PARA_ENTREGA', 'TAKEAWAY', 'DINHEIRO', 5.20,
     DATE_SUB(NOW(), INTERVAL 18 MINUTE),
     4002,
     0,
     DATE_SUB(NOW(), INTERVAL 10 MINUTE),
     NULL
    ),
    (2, 'EM_PREPARACAO', 'TAKEAWAY', NULL, 0.00,
     DATE_SUB(NOW(), INTERVAL 4 MINUTE),
     4003,
     0,
     NULL,
     NULL
    );


/* LinhasPedido com mensagens de exemplo */

INSERT INTO LinhasPedido (IdPedido, TipoItem, ItemId, NomeItem, Quantidade, PrecoUnitario, Mensagem)
VALUES
    (1, 'PRODUTO', 1, 'Hamburger', 1, 4.50, 'Quero bem passado'),
    (1, 'PRODUTO', 2, 'Batatas fritas', 1, 2.00, NULL),
    (1, 'PRODUTO', 3, 'Coca cola', 1, 1.80, 'Sem gelo');

INSERT INTO LinhasPedido (IdPedido, TipoItem, ItemId, NomeItem, Quantidade, PrecoUnitario, Mensagem)
VALUES
    (2, 'MENU', 1, 'Menu Hamburger', 1, 5.95, 'Batatas bem estaladiças');

INSERT INTO LinhasPedido (IdPedido, TipoItem, ItemId, NomeItem, Quantidade, PrecoUnitario, Mensagem)
VALUES
    (3, 'PRODUTO', 1, 'Hamburger', 1, 4.50, NULL),
    (3, 'PRODUTO', 3, 'Coca cola', 1, 1.80, NULL);

INSERT INTO LinhasPedido (IdPedido, TipoItem, ItemId, NomeItem, Quantidade, PrecoUnitario, Mensagem)
VALUES
    (4, 'PRODUTO', 1, 'Hamburger', 1, 4.50, 'Sem sal no pao');

INSERT INTO LinhasPedido (IdPedido, TipoItem, ItemId, NomeItem, Quantidade, PrecoUnitario, Mensagem)
VALUES
    (5, 'PRODUTO', 4, 'Hamburger de peixe', 1, 5.20, 'Com pouco molho'),
    (5, 'PRODUTO', 3, 'Coca cola', 1, 1.80, NULL);

INSERT INTO LinhasPedido (IdPedido, TipoItem, ItemId, NomeItem, Quantidade, PrecoUnitario, Mensagem)
VALUES
    (6, 'PRODUTO', 4, 'Hamburger de peixe', 1, 5.20, 'Quero bem passado');

INSERT INTO LinhasPedido (IdPedido, TipoItem, ItemId, NomeItem, Quantidade, PrecoUnitario, Mensagem)
VALUES
    (7, 'PRODUTO', 2, 'Batatas fritas', 1, 2.00, NULL),
    (7, 'PRODUTO', 3, 'Coca cola', 1, 1.80, NULL);

/* Personalizacoes exemplo */

INSERT INTO LinhaPedidoIngredientes (LinhaId, IngredienteId, Acao, Quantidade)
SELECT 1, i.Id, 'ADD', 1 FROM Ingredientes i WHERE i.Nome = 'Ketchup';

INSERT INTO LinhaPedidoIngredientes (LinhaId, IngredienteId, Acao, Quantidade)
SELECT 6, i.Id, 'REM', 1 FROM Ingredientes i WHERE i.Nome = 'Queijo';

/* Recibos */

INSERT INTO Recibos (PedidoId, Nif, Total, CriadoEm)
VALUES
    (1, '123456789', 8.30, DATE_SUB(NOW(), INTERVAL 19 MINUTE)),
    (2, NULL, 5.95, DATE_SUB(NOW(), INTERVAL 49 MINUTE)),
    (5, '987654321', 7.00, DATE_SUB(NOW(), INTERVAL 59 MINUTE));

COMMIT;
