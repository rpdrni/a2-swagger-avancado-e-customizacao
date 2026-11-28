# Roteiro rápido — apresentação de Swagger Avançado

## Preparação

    cd backend
    .\mvnw.cmd spring-boot:run

Deixe abertas as páginas `/documentacao`, `/swagger-ui.html` e `/v3/api-docs/beneficiarios`, além de um terminal em `frontend/sdk-demo`.

## Fala sugerida

1. “Nosso objetivo foi transformar o contrato existente em documentação profissional, sem alterar regras de negócio.”
2. Mostre o tema SocialConnect e a diferenciação visual dos métodos HTTP.
3. Expanda a listagem: filtros, paginação, ordenação e exemplo de Page real.
4. Expanda POST: exemplo válido, 201, 400 e 409.
5. Execute o POST e depois GET /{idBeneficiario}.
6. Mostre PUT completo e execute PATCH somente com telefone; destaque que nome é opcional e CPF não faz parte do PATCH.
7. Abra o JSON exclusivo e aponte info, servers, tags, operationId, paths e schemas; no Swagger original mostre as definições “API completa” e “Beneficiários”.
8. Execute `npm run generate`, `npm run typecheck` e `npm run demo`; mostre o status HTTP e a lista retornada.
9. Explique: “Bearer no OpenAPI documenta o cabeçalho, mas não autentica ninguém. Como não há Security no projeto, não exibimos Authorize como se fosse funcional.”
10. Mostre o resultado dos testes e encerre com benefícios: descoberta, testes manuais e tipos gerados para o Front-end.

