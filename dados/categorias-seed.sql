INSERT INTO categorias (id, historico, nome) VALUES ('CAT001', 0, 'TELEVISAO')
ON CONFLICT(id) DO NOTHING;
