# Coleção Postman

`SisBolsa.postman.json` tem duas pastas, para rodar em ordem com **Run collection**:

1. **Fluxo comum**: login do admin (guarda o token), `me`, lista laboratórios, cadastra bolsista, aponta horas, resumo, comprovante PDF, relatório de ocupação e exclusão do bolsista criado.
2. **Casos negativos**: 401 (sem token, senha errada), 400 (validação), 404 (id inexistente), 409 (e-mail duplicado), 403 (bolsista em rota de admin) e 429 (5ª tentativa de login errada).

Cada requisição testa o status esperado. A variável `baseUrl` aponta para `http://localhost:8080`.

O teste de 429 bloqueia o e-mail `bloqueio@sisbolsa.com` por 5 minutos. Para rodar a coleção de novo, espere esse tempo ou reinicie a API.

Para ter todas as rotas, importe o OpenAPI com a API no ar: **Import** e a URL `http://localhost:8080/v3/api-docs`.
