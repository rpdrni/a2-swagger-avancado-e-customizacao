# A2 - Swagger Avançado e Customização Backend

## Integrantes

- Clara Rodrigues (1710832413008)
- Elisa Rodrigues (1710832413044)
- Leticia Nicoleti (1710832413049)
- Patricia Pedrini (1710832413010)
- Raissa Pedrini (1710832413002)

## Tema

O tema investiga como personalizar o Swagger UI, documentar autenticação em APIs, criar exemplos de requisições e respostas e gerar SDKs automaticamente a partir de um contrato OpenAPI.

A SocialConnect é uma aplicação que apoia a gestão de beneficiários e doações. A API permite cadastrar, consultar, atualizar e excluir beneficiários, além de registrar e consultar doações. O front-end oferece uma interface para gerenciar os cadastros de beneficiários.

## Objetivo

O mini-laboratório demonstra como tornar a API da SocialConnect mais fácil de testar e integrar ao front-end. O projeto disponibiliza um Swagger UI com identidade visual própria e uma especificação OpenAPI dedicada a Beneficiários. A documentação traz exemplos JSON de cadastro, listagem paginada, atualização e erros de validação. O laboratório também demonstra a geração de um cliente TypeScript com Axios a partir do contrato OpenAPI. A configuração de autenticação Bearer é abordada no relatório técnico como possibilidade de extensão.

## Como Executar

### Pré-requisitos

- JDK 21 configurado no ambiente. Confira a versão com `java -version`.
- Node.js e npm para executar o front-end ou o laboratório de geração de SDK.

O backend usa H2 em memória e aplica as migrações com Flyway na inicialização.

### Passos

1. Abra o PowerShell na raiz do projeto.
2. Entre na pasta do backend e inicie a aplicação com o Maven Wrapper.

   ```powershell
   Set-Location .\backend
   .\mvnw.cmd spring-boot:run
   ```
3. Acesse o [Swagger personalizado](http://localhost:8080/documentacao). O [Swagger UI padrão](http://localhost:8080/swagger-ui.html) também está disponível.

## Estrutura

- [`backend/src/`](backend/src/) — código da API, configuração OpenAPI e arquivos do Swagger personalizado.
- [`frontend/src/`](frontend/src/) — interface web de gerenciamento de beneficiários.
- [`frontend/sdk-demo/`](frontend/sdk-demo/) — demonstração de geração e uso do SDK TypeScript.
- [`scripts/`](scripts/) — script PowerShell para gerar o SDK.
- [`docs/`](docs/) — documentação técnica e material de apresentação.
- [Registro de uso de IA](docs/extensao/registro-ia.md) — declaração de uso de IA.

## Slides

[Acessar os slides no Canva](https://canva.link/5et7xd6p7tdc1q1)

## Relatório

O relatório apresenta a personalização do Swagger UI da SocialConnect, a organização do contrato OpenAPI, os exemplos de requisições e respostas do endpoint de Beneficiários e a geração de um SDK TypeScript para o front-end. Também documenta os pré-requisitos, os procedimentos de execução e a possibilidade de adicionar autenticação Bearer à API.

[Acessar o relatório técnico em Markdown](docs/swagger-avancado-mini-laboratorio.md)

[Acessar a documentação técnica e o guia de execução em PDF](docs/SocialConnectAPI_Documentacao_Tecnica_e_Guia_de_Execucao.pdf)

