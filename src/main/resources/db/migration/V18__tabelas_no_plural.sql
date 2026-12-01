-- padrao do projeto: tabela no plural, entidade no singular (@Entity(name) + @Table(name)).
ALTER TABLE usuario          RENAME TO usuarios;
ALTER TABLE administrador    RENAME TO administradores;
ALTER TABLE professor        RENAME TO professores;
ALTER TABLE bolsista         RENAME TO bolsistas;
ALTER TABLE curso            RENAME TO cursos;
ALTER TABLE laboratorio      RENAME TO laboratorios;
ALTER TABLE projeto          RENAME TO projetos;
ALTER TABLE frequencia       RENAME TO frequencias;
ALTER TABLE bolsista_projeto RENAME TO bolsistas_projetos;
