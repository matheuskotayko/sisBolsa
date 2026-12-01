-- foto e biografia deixaram de fazer parte do cadastro; as colunas antigas de
-- professor e bolsista tambem sobraram da migracao para a tabela usuario.
ALTER TABLE usuario   DROP COLUMN foto_url, DROP COLUMN bio;
ALTER TABLE professor DROP COLUMN foto_url, DROP COLUMN bio;
ALTER TABLE bolsista  DROP COLUMN foto_url, DROP COLUMN bio;
