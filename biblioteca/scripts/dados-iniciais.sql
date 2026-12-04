-- =====================================================================
-- Dados iniciais da Biblioteca (MySQL)
-- Como usar no DBeaver: abra este arquivo (ou cole num SQL Editor da
-- conexao "biblioteca") e execute como SCRIPT com Alt+X.
--
-- As tabelas sao criadas pelo Hibernate (ddl-auto=update): rode a
-- aplicacao pelo menos uma vez antes de executar este script.
--
-- Heranca JOINED: cada livro/revista tem uma linha em tb_item_biblioteca
-- e outra em tb_livro/tb_revista com o MESMO id_item.
-- =====================================================================

USE biblioteca;

-- Para rodar de novo do zero, descomente o bloco abaixo (APAGA TUDO):
-- DELETE FROM tb_emprestimo;
-- DELETE FROM tb_livro;
-- DELETE FROM tb_revista;
-- DELETE FROM tb_item_biblioteca;
-- DELETE FROM tb_usuario;

START TRANSACTION;

-- ---------------------------------------------------------------------
-- Usuarios (perfil: ALUNO, FUNCIONARIO, PROFESSOR)
-- ---------------------------------------------------------------------
INSERT INTO tb_usuario (nome, cpf, email, senha, perfil, ativo)
VALUES ('Administrador', '000.000.000-00', 'admin@biblioteca.com', '1234', 'FUNCIONARIO', 1);

INSERT INTO tb_usuario (nome, cpf, email, senha, perfil, ativo)
VALUES ('Maria Souza', '111.111.111-11', 'maria@aluno.com', '1234', 'ALUNO', 1);
SET @maria = LAST_INSERT_ID();

INSERT INTO tb_usuario (nome, cpf, email, senha, perfil, ativo)
VALUES ('Joao Lima', '222.222.222-22', 'joao@aluno.com', '1234', 'ALUNO', 1);
SET @joao = LAST_INSERT_ID();

INSERT INTO tb_usuario (nome, cpf, email, senha, perfil, ativo)
VALUES ('Carlos Mendes', '333.333.333-33', 'carlos@professor.com', '1234', 'PROFESSOR', 1);
SET @carlos = LAST_INSERT_ID();

INSERT INTO tb_usuario (nome, cpf, email, senha, perfil, ativo)
VALUES ('Ana Ribeiro', '444.444.444-44', 'ana@aluno.com', '1234', 'ALUNO', 0);

-- ---------------------------------------------------------------------
-- Livros
-- ---------------------------------------------------------------------
INSERT INTO tb_item_biblioteca (titulo, categoria, data_aquisicao, disponivel)
VALUES ('Dom Casmurro', 'ROMANCE', '2024-02-10', 0);
SET @dom_casmurro = LAST_INSERT_ID();
INSERT INTO tb_livro (id_item, autor, isbn, numero_paginas)
VALUES (@dom_casmurro, 'Machado de Assis', '978-8508133034', 256);

INSERT INTO tb_item_biblioteca (titulo, categoria, data_aquisicao, disponivel)
VALUES ('O Pequeno Principe', 'INFANTOJUVENIL', '2024-03-05', 1);
SET @id = LAST_INSERT_ID();
INSERT INTO tb_livro (id_item, autor, isbn, numero_paginas)
VALUES (@id, 'Antoine de Saint-Exupery', '978-8595081512', 96);

INSERT INTO tb_item_biblioteca (titulo, categoria, data_aquisicao, disponivel)
VALUES ('Codigo Limpo', 'TECNOLOGIA', '2024-05-20', 0);
SET @codigo_limpo = LAST_INSERT_ID();
INSERT INTO tb_livro (id_item, autor, isbn, numero_paginas)
VALUES (@codigo_limpo, 'Robert C. Martin', '978-8576082675', 425);

INSERT INTO tb_item_biblioteca (titulo, categoria, data_aquisicao, disponivel)
VALUES ('Sapiens: Uma Breve Historia da Humanidade', 'HISTORIA', '2024-06-12', 1);
SET @sapiens = LAST_INSERT_ID();
INSERT INTO tb_livro (id_item, autor, isbn, numero_paginas)
VALUES (@sapiens, 'Yuval Noah Harari', '978-8525432186', 464);

INSERT INTO tb_item_biblioteca (titulo, categoria, data_aquisicao, disponivel)
VALUES ('1984', 'FICCAO', '2024-08-01', 1);
SET @id = LAST_INSERT_ID();
INSERT INTO tb_livro (id_item, autor, isbn, numero_paginas)
VALUES (@id, 'George Orwell', '978-8535914849', 416);

INSERT INTO tb_item_biblioteca (titulo, categoria, data_aquisicao, disponivel)
VALUES ('Use a Cabeca! Java', 'TECNOLOGIA', '2025-01-15', 1);
SET @id = LAST_INSERT_ID();
INSERT INTO tb_livro (id_item, autor, isbn, numero_paginas)
VALUES (@id, 'Kathy Sierra e Bert Bates', '978-8576081739', 496);

-- ---------------------------------------------------------------------
-- Revistas
-- ---------------------------------------------------------------------
INSERT INTO tb_item_biblioteca (titulo, categoria, data_aquisicao, disponivel)
VALUES ('Superinteressante', 'CIENCIAS', '2025-03-01', 1);
SET @id = LAST_INSERT_ID();
INSERT INTO tb_revista (id_item, edicao, issn, mes_ano_publicacao)
VALUES (@id, 470, '0104-1789', '03/2025');

INSERT INTO tb_item_biblioteca (titulo, categoria, data_aquisicao, disponivel)
VALUES ('Exame', 'NEGOCIOS', '2025-04-10', 1);
SET @id = LAST_INSERT_ID();
INSERT INTO tb_revista (id_item, edicao, issn, mes_ano_publicacao)
VALUES (@id, 1270, '0102-2881', '04/2025');

-- ---------------------------------------------------------------------
-- Emprestimos
-- ---------------------------------------------------------------------
-- Em aberto (por isso Dom Casmurro e Codigo Limpo estao com disponivel = 0)
INSERT INTO tb_emprestimo (fk_usuario, fk_item, data_emprestimo, data_prevista_devolucao, data_devolucao_real, valor_multa)
VALUES (@maria, @dom_casmurro, CURDATE() - INTERVAL 3 DAY, CURDATE() + INTERVAL 11 DAY, NULL, NULL);

-- Em aberto e ATRASADO
INSERT INTO tb_emprestimo (fk_usuario, fk_item, data_emprestimo, data_prevista_devolucao, data_devolucao_real, valor_multa)
VALUES (@joao, @codigo_limpo, CURDATE() - INTERVAL 20 DAY, CURDATE() - INTERVAL 6 DAY, NULL, NULL);

-- Devolvido no prazo
INSERT INTO tb_emprestimo (fk_usuario, fk_item, data_emprestimo, data_prevista_devolucao, data_devolucao_real, valor_multa)
VALUES (@carlos, @sapiens, '2025-10-01', '2025-10-15', '2025-10-12', 0.00);

-- Devolvido com atraso e multa
INSERT INTO tb_emprestimo (fk_usuario, fk_item, data_emprestimo, data_prevista_devolucao, data_devolucao_real, valor_multa)
VALUES (@maria, @sapiens, '2025-11-01', '2025-11-15', '2025-11-20', 10.00);

COMMIT;

-- ---------------------------------------------------------------------
-- Conferencia
-- ---------------------------------------------------------------------
SELECT i.id_item, i.titulo, l.autor, l.isbn, i.categoria, i.disponivel
FROM tb_item_biblioteca i
JOIN tb_livro l ON l.id_item = i.id_item;

SELECT e.id_emprestimo, u.nome AS usuario, i.titulo AS item,
       e.data_emprestimo, e.data_prevista_devolucao, e.data_devolucao_real, e.valor_multa
FROM tb_emprestimo e
JOIN tb_usuario u ON u.id_usuario = e.fk_usuario
JOIN tb_item_biblioteca i ON i.id_item = e.fk_item;
