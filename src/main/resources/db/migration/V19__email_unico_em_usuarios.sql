-- O UNIQUE de e-mail ficava nas colunas de bolsista/professor removidas na V17.
ALTER TABLE usuarios ADD CONSTRAINT uk_usuarios_email UNIQUE (email);
