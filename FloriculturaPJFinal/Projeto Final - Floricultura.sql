CREATE DATABASE IF NOT EXISTS Floricultura;
USE Floricultura;

-- TABELAS

-- PESSOA
CREATE TABLE Pessoa (
    idPessoa INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    telefone VARCHAR(20),
    senha VARCHAR(100) NOT NULL
);

-- CLIENTE
CREATE TABLE Cliente (
    idCliente INT PRIMARY KEY,
    FOREIGN KEY (idCliente) REFERENCES Pessoa(idPessoa)
);

-- FUNCIONARIO
CREATE TABLE Funcionario (
    idFuncionario INT PRIMARY KEY,
    funcao VARCHAR(50) NOT NULL,
    salario DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (idFuncionario) REFERENCES Pessoa(idPessoa)
);

-- PRODUTO
CREATE TABLE Produto (
    idProduto INT AUTO_INCREMENT PRIMARY KEY,
    estoque INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    preco DECIMAL(10,2) NOT NULL
);

-- FLOR
CREATE TABLE Flor (
    idFlor INT PRIMARY KEY,
    especie VARCHAR(80),
    significado VARCHAR(150),
    cuidado VARCHAR(200),
    FOREIGN KEY (idFlor) REFERENCES Produto(idProduto)
);

-- BUQUE
CREATE TABLE Buque (
    idBuque INT PRIMARY KEY,
    nome VARCHAR(50),
    embalagem VARCHAR(50),
    FOREIGN KEY (idBuque) REFERENCES Produto(idProduto)
);

-- FLORES QUE COMPÕEM CADA BUQUÊ
CREATE TABLE ItemBuque (
    idBuque INT NOT NULL,
    idFlor INT NOT NULL,
    quantidade INT NOT NULL,
    PRIMARY KEY (idBuque, idFlor),
    FOREIGN KEY (idBuque) REFERENCES Buque(idBuque),
    FOREIGN KEY (idFlor) REFERENCES Flor(idFlor)
);

-- PEDIDO
CREATE TABLE Pedido (
    idPedido INT AUTO_INCREMENT PRIMARY KEY,
    idCliente INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    valorTotal DECIMAL(10,2) NOT NULL,
    dataRetirada DATE NOT NULL,
    formaPagamento VARCHAR(30),
    valorPago DECIMAL(10,2) DEFAULT 0,
    FOREIGN KEY (idCliente) REFERENCES Cliente(idCliente)
);

-- ITENS DO PEDIDO (FLORES E PRODUTOS)
CREATE TABLE ItemPedido (
    idPedido INT NOT NULL,
    idProduto INT NOT NULL,
    quantidade INT NOT NULL,
    precoUnitario DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (idPedido, idProduto),
    FOREIGN KEY (idPedido) REFERENCES Pedido(idPedido),
    FOREIGN KEY (idProduto) REFERENCES Produto(idProduto)
);

-- BUQUÊS QUE FAZEM PARTE DE CADA PEDIDO
CREATE TABLE BuquePedido (
    idBuquePedido INT AUTO_INCREMENT PRIMARY KEY,
    idPedido INT NOT NULL,
    embalagem VARCHAR(50) NOT NULL,
    quantidade INT NOT NULL,
    precoTotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (idPedido) REFERENCES Pedido(idPedido)
);

-- FLORES QUE COMPÕEM OS BUQUÊS DE CADA PEDIDO
CREATE TABLE ItemBuquePedido (
    idBuquePedido INT NOT NULL,
    idFlor INT NOT NULL,
    quantidade INT NOT NULL,
    precoUnitario DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (idBuquePedido, idFlor),
    FOREIGN KEY (idBuquePedido)
        REFERENCES BuquePedido(idBuquePedido),
    FOREIGN KEY (idFlor)
        REFERENCES Flor(idFlor)
);

-- CARRINHO
CREATE TABLE Carrinho (
    idCarrinho INT AUTO_INCREMENT PRIMARY KEY,
    idCliente INT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Aberto',
    FOREIGN KEY (idCliente) REFERENCES Cliente(idCliente)
);

-- ITENS DO CARRINHO
CREATE TABLE ItemCarrinho (
    idCarrinho INT NOT NULL,
    idProduto INT NOT NULL,
    quantidade INT NOT NULL,
    PRIMARY KEY (idCarrinho, idProduto),
    FOREIGN KEY (idCarrinho) REFERENCES Carrinho(idCarrinho),
    FOREIGN KEY (idProduto) REFERENCES Produto(idProduto)
);

-- RELATÓRIOS

-- Pedidos que ainda não foram retirados
SELECT *
FROM Pedido
WHERE status != 'Retirado';

-- Flores com estoque baixo (5 unidades ou menos)
SELECT
    Produto.idProduto,
    Produto.nome,
    Produto.estoque
FROM Produto
INNER JOIN Flor ON Produto.idProduto = Flor.idFlor
WHERE Produto.estoque <= 5;

-- Dias com maior número de pedidos
SELECT
    dataRetirada,
    COUNT(idPedido) AS quantidadePedidos
FROM Pedido
GROUP BY dataRetirada
ORDER BY quantidadePedidos DESC;

-- Variedade nos buquês
SELECT
    Buque.nome AS nomeBuque,
    COUNT(Flor.idFlor) AS quantidadeEspecies,
    GROUP_CONCAT(Produto.nome SEPARATOR ', ') AS especies
FROM Buque
INNER JOIN ItemBuque
    ON Buque.idBuque = ItemBuque.idBuque
INNER JOIN Flor
    ON ItemBuque.idFlor = Flor.idFlor
INNER JOIN Produto
    ON Flor.idFlor = Produto.idProduto
GROUP BY Buque.idBuque, Buque.nome
ORDER BY quantidadeEspecies DESC;

-- Flores mais caras (5 primeiras)
SELECT
    Produto.idProduto,
    Produto.nome,
    Produto.preco
FROM Produto
INNER JOIN Flor
    ON Produto.idProduto = Flor.idFlor
ORDER BY Produto.preco DESC
LIMIT 5;

-- Flores mais baratas (5 primeiras)
SELECT
    Produto.idProduto,
    Produto.nome,
    Produto.preco
FROM Produto
INNER JOIN Flor
    ON Produto.idProduto = Flor.idFlor
ORDER BY Produto.preco ASC
LIMIT 5;

-- Flores no catálogo
SELECT
    Produto.idProduto,
    Produto.estoque,
    Produto.nome,
    Produto.preco,
    Flor.especie,
    Flor.significado,
    Flor.cuidado
FROM Produto
INNER JOIN Flor ON Produto.idProduto = Flor.idFlor;

-- Funcionários registrados
SELECT
    Pessoa.idPessoa,
    Pessoa.nome,
    Pessoa.cpf,
    Pessoa.telefone,
    Pessoa.email,
    Pessoa.senha,
    Funcionario.funcao,
    Funcionario.salario
FROM Pessoa
INNER JOIN Funcionario
    ON Pessoa.idPessoa = Funcionario.idFuncionario;

-- Clientes cadastrados
SELECT
    Pessoa.idPessoa,
    Pessoa.nome,
    Pessoa.cpf,
    Pessoa.telefone,
    Pessoa.email,
    Pessoa.senha
FROM Pessoa
INNER JOIN Cliente
    ON Pessoa.idPessoa = Cliente.idCliente;
    
-- Faturamento
SELECT
    idPedido,
    idCliente,
    status,
    valorTotal,
    dataRetirada,
    formaPagamento
FROM Pedido
WHERE status = 'Retirado'
UNION ALL
SELECT
    'TOTAL',
    NULL,
    NULL,
    SUM(valorTotal),
    NULL,
    NULL
FROM Pedido
WHERE status = 'Retirado';

-- FUNCIONÁRIO DE TESTE
INSERT INTO Pessoa (nome, cpf, email, telefone, senha)
VALUES ('Anne Helloysa', '123.456.789-10', 'anne@gmail.com', '(82)9999-9999', '1234');

SET @idPessoa = LAST_INSERT_ID();

INSERT INTO Funcionario (idFuncionario, funcao, salario)
VALUES (@idPessoa, 'Gerente', 2800);