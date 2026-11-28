# Demonstração do SDK TypeScript

Com o back-end em execução em http://localhost:8080:

1. Execute `npm install`.
2. Execute `npm run generate`.
3. Execute `npm run typecheck`.
4. Execute `npm run demo` para consultar a primeira página de Beneficiários.

O código gerado fica em generated/ e não é versionado. O arquivo demo.ts configura a URL base e usa o método
listarBeneficiarios produzido a partir do operationId real do contrato.

O laboratório usa exclusivamente `http://localhost:8080/v3/api-docs/beneficiarios`. O script `demo` compila o
exemplo e o cliente no mesmo formato CommonJS, aplica timeout de 10 segundos, trata erros HTTP e imprime o status e
os registros retornados. A demonstração realiza somente GET e não altera o banco.

No Windows PowerShell, se a política de execução bloquear `npm.ps1`, use `npm.cmd install`, `npm.cmd run generate`,
`npm.cmd run typecheck` e `npm.cmd run demo`.

O OpenAPI Generator 7.27 informa que o suporte a OpenAPI 3.1 ainda é beta. Também pode avisar sobre schema sem nome
em respostas sem corpo ou schemas inline e sobre exemplos `application/problem+json`. Esses avisos são limitações da
ferramenta e não impediram a geração nem a compilação; o tipo correto dos erros não foi alterado para silenciá-los.

Regere o SDK sempre que rotas, parâmetros, DTOs, respostas ou outros elementos relevantes do OpenAPI mudarem.
