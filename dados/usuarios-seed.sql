INSERT INTO usuarios (id, nome, login, senha, ativo, perfil)
VALUES ('ADM001', 'Admin Dev', 'admin@loja.com', 'Admin@123', 1, 'ADMINISTRADOR')
    ON CONFLICT(id) DO NOTHING;
INSERT INTO administradores (id, nivel_acesso, departamento)
VALUES ('ADM001', 1, 'Geral')
    ON CONFLICT(id) DO NOTHING;

INSERT INTO usuarios (id, nome, login, senha, ativo, perfil)
VALUES ('FUN001', 'Funcionario', 'funcionario@loja.com', 'Func@1234', 1, 'FUNCIONARIO')
    ON CONFLICT(id) DO NOTHING;
INSERT INTO funcionarios (id, cargo, historico)
VALUES ('FUN001', 'Caixa', 0)
    ON CONFLICT(id) DO NOTHING;

INSERT INTO usuarios (id, nome, login, senha, ativo, perfil)
VALUES ('CLI001', 'Cliente', 'cliente@loja.com', 'Cliente@123', 1, 'CLIENTE')
    ON CONFLICT(id) DO NOTHING;
INSERT INTO clientes (id, inadimplente, historico)
VALUES ('CLI001', 0, 0)
    ON CONFLICT(id) DO NOTHING;