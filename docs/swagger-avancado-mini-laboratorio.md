# Swagger Avançado e Customização — Backend

## 1. Objetivo

Este mini-laboratório demonstra documentação profissional e executável da SocialConnect API: contrato OpenAPI
centralizado, exemplos coerentes com os DTOs reais, interface Swagger UI com identidade visual própria, validação
automatizada do contrato e geração reproduzível de um cliente TypeScript.

O foco é documentação. Nenhuma rota, migration ou mecanismo de autenticação foi criado. A validação do DTO de PATCH
foi corrigida para permitir nome omitido e continuar rejeitando nome em branco quando enviado.

## 2. Tecnologias e pré-requisitos

- Java 21.
- Spring Boot 4.1.1 e Maven Wrapper.
- Springdoc OpenAPI 3.1.1 / OpenAPI 3.
- H2 em memória e Flyway.
- Node.js e npm para o laboratório de SDK.
- OpenAPI Generator CLI, instalado localmente pelo package.json do laboratório.

## 3. Execução

No diretório backend:

    .\mvnw.cmd spring-boot:run

Endereços:

- Swagger UI personalizado: http://localhost:8080/documentacao
- OpenAPI global: http://localhost:8080/v3/api-docs
- OpenAPI de Beneficiários: http://localhost:8080/v3/api-docs/beneficiarios
- Swagger original com as definições “API completa” e “Beneficiários”: http://localhost:8080/swagger-ui.html

Para executar os testes:

    cd backend
    .\mvnw.cmd test

## 4. O que foi personalizado

O arquivo static/documentacao/index.html inicializa o Swagger UI com os assets do WebJar já fornecido pelo
Springdoc e carrega explicitamente static/socialconnect-theme.css. Ele cria um cabeçalho SocialConnect com título e subtítulo, paleta
azul-marinho/azul/branco/cinza, cartões e tabelas, blocos JSON escuros, botões, foco visível, estados de hover,
espaçamento consistente e comportamento responsivo. GET, POST, PUT, PATCH e DELETE possuem cores distintas e
acessíveis. Não há alteração em arquivos internos de dependências Maven.

A classe OpenApiConfig concentra título, versão, descrição, servidor local e ordem das tags. O controller define
operationId estável, descrições, parâmetros, códigos reais, schemas e exemplos nomeados. Os DTOs informam formato,
limites, nulabilidade e campos somente de leitura.

## 5. Conceitos

### Swagger, OpenAPI e Springdoc

OpenAPI é a especificação independente que descreve uma API HTTP em JSON ou YAML. Swagger é o ecossistema de
ferramentas que nasceu com essa especificação; Swagger UI é o visualizador interativo do contrato. Portanto, OpenAPI
é o contrato e Swagger UI é uma das ferramentas que o apresenta.

Springdoc examina controllers, tipos, Bean Validation e anotações OpenAPI durante a inicialização e publica o contrato
em /v3/api-docs. A interface Swagger UI consome esse JSON. As anotações @Operation, @ApiResponses, @ApiResponse,
@Parameter, @RequestBody, @Schema e @ExampleObject complementam o que não pode ser inferido com clareza.

### Exemplos e erros

Os exemplos usam apenas dados fictícios e JSON válido. O POST apresenta o corpo solicitado e uma resposta 201 com
idBeneficiario e dataCadastro. A listagem inclui a estrutura realmente serializada de Page. PUT mostra o objeto
completo; PATCH mostra somente telefone. Os erros seguem o ProblemDetail produzido pelo GlobalExceptionHandler:
type, title, status, detail, instance e, em validação, erros com campo e mensagem.

### Autenticação: documentação não é implementação

O projeto não contém Spring Security, login, JWT ou OAuth2. Por isso, o contrato ativo não declara segurança e o
Swagger UI não exibe um botão Authorize que poderia sugerir proteção inexistente.

Se outro grupo implementar autenticação Bearer funcional, a documentação poderá receber:

    components:
      securitySchemes:
        bearerAuth:
          type: http
          scheme: bearer
          bearerFormat: JWT
    security:
      - bearerAuth: []

No Springdoc, o equivalente usa @SecurityScheme(name = "bearerAuth", type = HTTP, scheme = "bearer",
bearerFormat = "JWT") e @SecurityRequirement. Isso apenas ensina clientes a enviar Authorization: Bearer TOKEN.
Não valida tokens, não cria login e não protege endpoints; essas tarefas pertencem à implementação do servidor.

## 6. SDK TypeScript

Foi escolhido OpenAPI Generator porque é uma ferramenta madura, reproduzível e capaz de gerar clientes
typescript-axios compatíveis com o Axios já usado pelo front-end.

Com o Backend em execução:

    cd frontend\sdk-demo
    npm install
    npm run generate
    npm run typecheck
    npm run demo

Ou, na raiz do projeto:

    powershell -ExecutionPolicy Bypass -File .\scripts\gerar-sdk.ps1

O contrato é lido diretamente de http://localhost:8080/v3/api-docs/beneficiarios. O código gerado fica em
frontend/sdk-demo/generated e é ignorado pelo Git. O demo.ts configura basePath como http://localhost:8080 e chama
listarBeneficiarios com timeout de 10 segundos, tratamento de erro e exibição do status HTTP. Regere o SDK sempre que
houver mudança relevante em rotas, DTOs, parâmetros ou respostas. Se o PowerShell bloquear `npm.ps1`, use `npm.cmd`.

O OpenAPI Generator pode avisar que OpenAPI 3.1 ainda tem suporte beta, que não encontrou nome para um schema inline
ou que exemplos fora de `application/json` não são gerados. O contrato mantém corretamente `application/problem+json`
para erros; os avisos não impediram a geração nem o typecheck e não justificam alterar o contrato apenas para ocultá-los.

O benefício para o front-end é reduzir código repetitivo, manter tipos alinhados ao Backend e detectar quebras de
contrato durante a compilação. A limitação é que código gerado não substitui decisões de UX, tratamento de erros e
regras de estado da aplicação.

## 7. Demonstração em 5 a 10 minutos

1. Inicie o Backend com .\mvnw.cmd spring-boot:run (30 s).
2. Abra /documentacao e mostre cabeçalho, cores, responsividade e operações (45 s).
3. Expanda POST, PUT e PATCH e mostre os exemplos nomeados (60 s).
4. Em POST, clique Try it out, use o exemplo e execute; destaque HTTP 201 e Location (60 s).
5. Use o ID retornado no GET por ID e execute; destaque HTTP 200 (45 s).
6. Abra /v3/api-docs e procure listarBeneficiarios e components/schemas (45 s).
7. No terminal, execute npm run generate, npm run typecheck e npm run demo em frontend/sdk-demo (90 s).
8. Explique que não há autenticação no servidor e mostre o trecho Bearer desta documentação (45 s).
9. Encerre com .\mvnw.cmd test e mostre o teste do contrato (30 s).

JSON para a demonstração:

    {
      "nome": "Maria da Silva",
      "cpf": "12345678901",
      "telefone": "11999999999",
      "endereco": "Rua das Flores, 100",
      "situacaoVulnerabilidade": "Família em situação de insegurança alimentar"
    }

## 8. Decisões e limitações

- Não foi adicionada informação de contato porque ela não está disponível no projeto.
- Doações continuam no contrato global; o portal e o SDK usam o grupo exclusivo de Beneficiários.
- Não há botão Authorize porque a aplicação não autentica requisições.
- O cliente gerado não é versionado; somente configuração, script e exemplo didático são mantidos.
- A página customizada reutiliza os assets do WebJar sem alterar arquivos da dependência; o CSS usa pseudo-elementos no cabeçalho.
- A data dos exemplos é fixa e fictícia; em execução, dataCadastro corresponde à data corrente do servidor.

## 9. Referências oficiais

- OpenAPI Specification: https://spec.openapis.org/oas/latest.html
- Swagger UI configuration: https://swagger.io/docs/open-source-tools/swagger-ui/usage/configuration/
- Springdoc: https://springdoc.org/
- OpenAPI Generator — TypeScript Axios: https://openapi-generator.tech/docs/generators/typescript-axios/
- Spring Framework ProblemDetail: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html

