-- nome, e-mail, senha, ativo e tipo_usuario moram na tabela usuario desde a V14.
-- as copias em bolsista e professor ficaram NOT NULL e sem dono no mapeamento,
-- o que quebrava o INSERT de qualquer bolsista ou professor novo.
ALTER TABLE bolsista  DROP COLUMN nome, DROP COLUMN email, DROP COLUMN senha, DROP COLUMN ativo, DROP COLUMN tipo_usuario;
ALTER TABLE professor DROP COLUMN nome, DROP COLUMN email, DROP COLUMN senha, DROP COLUMN ativo, DROP COLUMN tipo_usuario;
