-- Criar o banco de dados
CREATE DATABASE IF NOT EXISTS biblioteca_virtual;
USE biblioteca_virtual;

-- Tabela de Livros
CREATE TABLE livro (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(255) NOT NULL,
    isbn VARCHAR(20),
    editora VARCHAR(100),
    ano_publicacao INT,
    categoria VARCHAR(100),
    status ENUM('DISPONIVEL', 'EMPRESTADO', 'RESERVADO', 'MANUTENCAO') DEFAULT 'DISPONIVEL',
    data_cadastro DATE DEFAULT (CURRENT_DATE),
    INDEX idx_titulo (titulo),
    INDEX idx_autor (autor),
    INDEX idx_status (status),
    INDEX idx_categoria (categoria)
);

-- Tabela de Usuários
CREATE TABLE usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    telefone VARCHAR(20),
    endereco TEXT,
    tipo ENUM('COMUM', 'PROFESSOR', 'FUNCIONARIO', 'ALUNO') DEFAULT 'COMUM',
    ativo BOOLEAN DEFAULT TRUE,
    data_cadastro DATE DEFAULT (CURRENT_DATE),
    INDEX idx_nome (nome),
    INDEX idx_email (email),
    INDEX idx_ativo (ativo),
    INDEX idx_tipo (tipo)
);

-- Tabela de Empréstimos
CREATE TABLE emprestimo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    livro_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    data_emprestimo DATE NOT NULL,
    data_devolucao_prevista DATE NOT NULL,
    data_devolucao_real DATE,
    status ENUM('ATIVO', 'DEVOLVIDO', 'ATRASADO') DEFAULT 'ATIVO',
    multa DECIMAL(10,2) DEFAULT 0.00,
    FOREIGN KEY (livro_id) REFERENCES livro(id) ON DELETE RESTRICT,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE RESTRICT,
    INDEX idx_livro_id (livro_id),
    INDEX idx_usuario_id (usuario_id),
    INDEX idx_status (status),
    INDEX idx_data_devolucao (data_devolucao_prevista),
    INDEX idx_data_emprestimo (data_emprestimo)
);

-- Tabela de Reservas
CREATE TABLE reserva (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    livro_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    data_reserva DATE NOT NULL,
    data_expiracao DATE NOT NULL,
    status ENUM('ATIVA', 'EXPIRADA', 'CANCELADA', 'CONCLUIDA') DEFAULT 'ATIVA',
    data_criacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (livro_id) REFERENCES livro(id) ON DELETE RESTRICT,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE RESTRICT,
    INDEX idx_livro_id (livro_id),
    INDEX idx_usuario_id (usuario_id),
    INDEX idx_status (status),
    INDEX idx_data_expiracao (data_expiracao),
    INDEX idx_data_criacao (data_criacao)
);

-- Tabela de Multas
CREATE TABLE multa (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    emprestimo_id BIGINT NOT NULL,
    valor DECIMAL(10,2) NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE,
    data_pagamento DATE,
    status ENUM('ATIVA', 'PAGA', 'CANCELADA') DEFAULT 'ATIVA',
    motivo VARCHAR(255),
    data_criacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE RESTRICT,
    FOREIGN KEY (emprestimo_id) REFERENCES emprestimo(id) ON DELETE RESTRICT,
    INDEX idx_usuario_id (usuario_id),
    INDEX idx_emprestimo_id (emprestimo_id),
    INDEX idx_status (status),
    INDEX idx_data_inicio (data_inicio)
);

-- Tabela para histórico de atividades (Opcional)
CREATE TABLE historico_atividade (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(50) NOT NULL,
    descricao TEXT NOT NULL,
    usuario_id BIGINT,
    data_criacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE SET NULL,
    INDEX idx_tipo (tipo),
    INDEX idx_data_criacao (data_criacao)
);

-- Inserir Livros na Biblioteca Virtual
USE biblioteca_virtual;

-- Inserir Livros de Literatura Brasileira
INSERT INTO livro (titulo, autor, isbn, editora, ano_publicacao, categoria) VALUES
('Dom Casmurro', 'Machado de Assis', '978-85-7232-144-9', 'Editora Garnier', 1899, 'Literatura Brasileira'),
('O Cortiço', 'Aluísio Azevedo', '978-85-7232-145-6', 'Editora Garnier', 1890, 'Literatura Brasileira'),
('A Moreninha', 'Joaquim Manuel de Macedo', '978-85-7232-146-3', 'Editora Garnier', 1844, 'Literatura Brasileira'),
('Iracema', 'José de Alencar', '978-85-7232-147-0', 'Editora Garnier', 1865, 'Literatura Brasileira'),
('O Guarani', 'José de Alencar', '978-85-7232-148-7', 'Editora Garnier', 1857, 'Literatura Brasileira'),
('Memórias Póstumas de Brás Cubas', 'Machado de Assis', '978-85-7232-149-4', 'Editora Garnier', 1881, 'Literatura Brasileira'),
('O Triste Fim de Policarpo Quaresma', 'Lima Barreto', '978-85-359-1111-1', 'Companhia das Letras', 1915, 'Literatura Brasileira'),
('Vidas Secas', 'Graciliano Ramos', '978-85-359-1112-8', 'Record', 1938, 'Literatura Brasileira'),
('Capitães da Areia', 'Jorge Amado', '978-85-359-1113-5', 'Record', 1937, 'Literatura Brasileira'),
('O Quinze', 'Rachel de Queiroz', '978-85-359-1114-2', 'José Olympio', 1930, 'Literatura Brasileira');

-- Inserir Livros de Literatura Internacional
INSERT INTO livro (titulo, autor, isbn, editora, ano_publicacao, categoria) VALUES
('1984', 'George Orwell', '978-85-359-0277-9', 'Companhia das Letras', 1949, 'Ficção Científica'),
('O Senhor dos Anéis', 'J.R.R. Tolkien', '978-85-359-0278-6', 'Martins Fontes', 1954, 'Fantasia'),
('Harry Potter e a Pedra Filosofal', 'J.K. Rowling', '978-85-325-1111-1', 'Rocco', 1997, 'Fantasia'),
('O Pequeno Príncipe', 'Antoine de Saint-Exupéry', '978-85-325-2222-2', 'Agir', 1943, 'Infantil'),
('Orgulho e Preconceito', 'Jane Austen', '978-85-359-0279-3', 'Companhia das Letras', 1813, 'Romance'),
('Crime e Castigo', 'Fiódor Dostoiévski', '978-85-359-0280-9', 'Companhia das Letras', 1866, 'Romance'),
('Cem Anos de Solidão', 'Gabriel García Márquez', '978-85-359-1115-9', 'Record', 1967, 'Realismo Mágico'),
('O Apanhador no Campo de Centeio', 'J.D. Salinger', '978-85-359-1116-6', 'Editora do Autor', 1951, 'Romance'),
('A Metamorfose', 'Franz Kafka', '978-85-359-1117-3', 'Companhia das Letras', 1915, 'Ficção'),
('O Grande Gatsby', 'F. Scott Fitzgerald', '978-85-359-1118-0', 'Companhia das Letras', 1925, 'Romance');

-- Inserir Livros de Ficção Científica e Fantasia
INSERT INTO livro (titulo, autor, isbn, editora, ano_publicacao, categoria) VALUES
('Duna', 'Frank Herbert', '978-85-359-1119-7', 'Aleph', 1965, 'Ficção Científica'),
('Fundação', 'Isaac Asimov', '978-85-359-1120-3', 'Aleph', 1951, 'Ficção Científica'),
('Neuromancer', 'William Gibson', '978-85-359-1121-0', 'Aleph', 1984, 'Cyberpunk'),
('O Guia do Mochileiro das Galáxias', 'Douglas Adams', '978-85-359-1122-7', 'Arqueiro', 1979, 'Ficção Científica'),
('As Crônicas de Nárnia', 'C.S. Lewis', '978-85-359-1123-4', 'Martins Fontes', 1950, 'Fantasia'),
('O Hobbit', 'J.R.R. Tolkien', '978-85-359-1124-1', 'Martins Fontes', 1937, 'Fantasia'),
('Jogos Vorazes', 'Suzanne Collins', '978-85-359-1125-8', 'Rocco', 2008, 'Ficção Distópica'),
('Percy Jackson e o Ladrão de Raios', 'Rick Riordan', '978-85-359-1126-5', 'Intrínseca', 2005, 'Fantasia'),
('A Roda do Tempo', 'Robert Jordan', '978-85-359-1127-2', 'Intrínseca', 1990, 'Fantasia'),
('O Nome do Vento', 'Patrick Rothfuss', '978-85-359-1128-9', 'Arqueiro', 2007, 'Fantasia');

-- Inserir Livros de Não-Ficção e Acadêmicos
INSERT INTO livro (titulo, autor, isbn, editora, ano_publicacao, categoria) VALUES
('Sapiens: Uma Breve História da Humanidade', 'Yuval Noah Harari', '978-85-359-1129-6', 'L&PM', 2011, 'História'),
('Uma Breve História do Tempo', 'Stephen Hawking', '978-85-359-1130-2', 'Intrínseca', 1988, 'Ciência'),
('O Poder do Hábito', 'Charles Duhigg', '978-85-359-1131-9', 'Objetiva', 2012, 'Autoajuda'),
('Thinking, Fast and Slow', 'Daniel Kahneman', '978-85-359-1132-6', 'Objetiva', 2011, 'Psicologia'),
('Os Segredos da Mente Milionária', 'T. Harv Eker', '978-85-359-1133-3', 'Sextante', 2005, 'Finanças'),
('O Milagre da Manhã', 'Hal Elrod', '978-85-359-1134-0', 'Best Seller', 2012, 'Autoajuda'),
('Como Fazer Amigos e Influenciar Pessoas', 'Dale Carnegie', '978-85-359-1135-7', 'Companhia Editora', 1936, 'Desenvolvimento Pessoal'),
('A Arte da Guerra', 'Sun Tzu', '978-85-359-1136-4', 'Jardim dos Livros', -500, 'Estratégia'),
('O Príncipe', 'Maquiavel', '978-85-359-1137-1', 'Penguin', 1532, 'Filosofia'),
('Vigiar e Punir', 'Michel Foucault', '978-85-359-1138-8', 'Vozes', 1975, 'Filosofia');

-- Inserir Livros de Tecnologia e Programação
INSERT INTO livro (titulo, autor, isbn, editora, ano_publicacao, categoria) VALUES
('Código Limpo', 'Robert C. Martin', '978-85-359-1139-5', 'Alta Books', 2008, 'Tecnologia'),
('O Programador Pragmático', 'Andrew Hunt', '978-85-359-1140-1', 'Bookman', 1999, 'Tecnologia'),
('Java: Como Programar', 'Paul Deitel', '978-85-359-1141-8', 'Pearson', 2010, 'Programação'),
('Spring Boot in Action', 'Craig Walls', '978-85-359-1142-5', 'Manning', 2015, 'Programação'),
('Domain-Driven Design', 'Eric Evans', '978-85-359-1143-2', 'Alta Books', 2003, 'Arquitetura de Software'),
('Padrões de Projeto', 'Erich Gamma', '978-85-359-1144-9', 'Bookman', 1994, 'Programação'),
('JavaScript: O Guia Definitivo', 'David Flanagan', '978-85-359-1145-6', 'Bookman', 2020, 'Programação'),
('Introdução à Computação', 'Carlos A. J. Oliviero', '978-85-359-1146-3', 'Novatec', 2018, 'Computação'),
('Banco de Dados: Projeto e Implementação', 'Carlos A. Heuser', '978-85-359-1147-0', 'Bookman', 2019, 'Banco de Dados'),
('Redes de Computadores', 'Andrew S. Tanenbaum', '978-85-359-1148-7', 'Pearson', 2011, 'Redes');

-- Inserir alguns usuários de exemplo
INSERT INTO usuario (nome, email, telefone, endereco, tipo) VALUES
('João Silva', 'joao.silva@email.com', '(11) 99999-9999', 'Rua das Flores, 123 - São Paulo, SP', 'ALUNO'),
('Maria Santos', 'maria.santos@email.com', '(11) 88888-8888', 'Av. Paulista, 1000 - São Paulo, SP', 'PROFESSOR'),
('Pedro Oliveira', 'pedro.oliveira@email.com', '(11) 77777-7777', 'Rua Augusta, 500 - São Paulo, SP', 'FUNCIONARIO'),
('Ana Costa', 'ana.costa@email.com', '(11) 66666-6666', 'Alameda Santos, 200 - São Paulo, SP', 'ALUNO'),
('Carlos Souza', 'carlos.souza@email.com', '(11) 55555-5555', 'Rua da Consolação, 300 - São Paulo, SP', 'COMUM'),
('Juliana Pereira', 'juliana.pereira@email.com', '(11) 44444-4444', 'Rua Haddock Lobo, 400 - São Paulo, SP', 'PROFESSOR'),
('Roberto Alves', 'roberto.alves@email.com', '(11) 33333-3333', 'Av. Brigadeiro Faria Lima, 1500 - São Paulo, SP', 'FUNCIONARIO'),
('Fernanda Lima', 'fernanda.lima@email.com', '(11) 22222-2222', 'Rua Oscar Freire, 800 - São Paulo, SP', 'ALUNO'),
('Ricardo Martins', 'ricardo.martins@email.com', '(11) 11111-1111', 'Alameda Jaú, 600 - São Paulo, SP', 'COMUM'),
('Amanda Rocha', 'amanda.rocha@email.com', '(11) 00000-0000', 'Rua Bela Cintra, 700 - São Paulo, SP', 'PROFESSOR');

-- Inserir alguns empréstimos de exemplo
INSERT INTO emprestimo (livro_id, usuario_id, data_emprestimo, data_devolucao_prevista, status) VALUES
(1, 1, DATE_SUB(CURRENT_DATE, INTERVAL 5 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 10 DAY), 'ATIVO'),
(3, 2, DATE_SUB(CURRENT_DATE, INTERVAL 10 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 1 DAY), 'ATRASADO'),
(5, 3, DATE_SUB(CURRENT_DATE, INTERVAL 2 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 13 DAY), 'ATIVO'),
(7, 4, DATE_SUB(CURRENT_DATE, INTERVAL 1 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY), 'ATIVO');

-- Inserir algumas reservas de exemplo
INSERT INTO reserva (livro_id, usuario_id, data_reserva, data_expiracao) VALUES
(2, 5, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 3 DAY)),
(4, 6, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 3 DAY)),
(6, 7, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 3 DAY));

-- Atualizar status dos livros emprestados
UPDATE livro SET status = 'EMPRESTADO' WHERE id IN (1, 3, 5, 7);
UPDATE livro SET status = 'RESERVADO' WHERE id IN (2, 4, 6);

-- Inserir multa de exemplo (para o empréstimo atrasado)
INSERT INTO multa (usuario_id, emprestimo_id, valor, data_inicio, motivo) VALUES
(2, 2, 4.00, CURRENT_DATE, 'Atraso na devolução: 2 dias');

-- Inserir atividades no histórico
INSERT INTO historico_atividade (tipo, descricao, usuario_id) VALUES
('EMPRESTIMO', 'Empréstimo realizado: Dom Casmurro para João Silva', 1),
('EMPRESTIMO', 'Empréstimo realizado: A Moreninha para Maria Santos', 2),
('RESERVA', 'Reserva realizada: O Cortiço por Carlos Souza', 5),
('MULTA', 'Multa aplicada: Maria Santos por atraso na devolução', 2);

-- Mostrar estatísticas
SELECT 
    'Total de Livros' as descricao,
    COUNT(*) as quantidade
FROM livro
UNION ALL
SELECT 
    'Livros Disponíveis',
    COUNT(*)
FROM livro 
WHERE status = 'DISPONIVEL'
UNION ALL
SELECT 
    'Livros Emprestados',
    COUNT(*)
FROM livro 
WHERE status = 'EMPRESTADO'
UNION ALL
SELECT 
    'Total de Usuários',
    COUNT(*)
FROM usuario
WHERE ativo = TRUE
UNION ALL
SELECT 
    'Empréstimos Ativos',
    COUNT(*)
FROM emprestimo
WHERE status = 'ATIVO'
UNION ALL
SELECT 
    'Empréstimos Atrasados',
    COUNT(*)
FROM emprestimo
WHERE status = 'ATRASADO';

-- Mostrar alguns livros cadastrados
SELECT 
    titulo as 'Título',
    autor as 'Autor', 
    categoria as 'Categoria',
    status as 'Status'
FROM livro 
ORDER BY categoria, titulo
LIMIT 20;