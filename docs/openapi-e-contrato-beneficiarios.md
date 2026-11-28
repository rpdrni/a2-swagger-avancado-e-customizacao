# OpenAPI e o contrato de Beneficiários da SocialConnect

## OpenAPI, Swagger e OpenAI

O tema deste projeto é **OpenAPI e Swagger**, não a plataforma **OpenAI**. Os nomes são parecidos, mas representam tecnologias diferentes.

- **OpenAPI** é uma especificação para descrever uma API HTTP. Ela informa quais rotas existem, quais dados cada rota recebe, quais respostas ela retorna e quais erros podem ocorrer.
- **Swagger** é um conjunto de ferramentas que utiliza a especificação OpenAPI. No projeto, o Swagger UI transforma o contrato em uma página interativa onde é possível consultar e testar os endpoints.
- **OpenAI** é uma empresa e plataforma de inteligência artificial. Ela não integra a API da SocialConnect e não participa do funcionamento dos endpoints. Neste trabalho, ferramentas de IA foram utilizadas como apoio ao estudo, à revisão e ao desenvolvimento, conforme declarado em AI_USAGE.md.

Portanto, a relação direta com o tema é entre OpenAPI, Swagger UI, Springdoc e o contrato da API de Beneficiários.

## O que a SocialConnect faz

A SocialConnect é uma API REST para apoiar o cadastro e a gestão de pessoas beneficiárias, além de operações relacionadas a doações. O front-end consome a API para apresentar os dados e permitir o gerenciamento dos registros.

No recorte do mini-laboratório, o foco está na documentação do recurso **Beneficiários**. Esse recurso representa as pessoas atendidas pela organização e contém dados como nome, CPF ou CNPJ, telefone, endereço, situação de vulnerabilidade, identificador e data de cadastro.

## O que é o contrato da API

O contrato é um acordo técnico entre quem desenvolve o backend e quem consome a API, como o front-end. Ele define regras objetivas.

- Qual endereço deve ser chamado.
- Qual método HTTP deve ser utilizado.
- Quais parâmetros podem ser enviados.
- Quais campos são obrigatórios ou opcionais.
- Qual é o formato dos dados enviados e recebidos.
- Quais códigos HTTP podem ser retornados.
- Como as mensagens de erro são estruturadas.

No projeto, o contrato é disponibilizado em JSON pelo endpoint http://localhost:8080/v3/api-docs. Há também uma versão focada apenas em Beneficiários em http://localhost:8080/v3/api-docs/beneficiarios.

Esses documentos são gerados pelo Springdoc a partir do código Java e das anotações OpenAPI presentes nos controllers e DTOs. Assim, a documentação acompanha o comportamento real da aplicação.

## Relação entre o contrato e Beneficiários

O contrato de Beneficiários descreve todas as operações disponíveis em /api/v1/beneficiarios. Ele funciona como uma referência única para que o front-end saiba exatamente como integrar cada tela e cada ação de gerenciamento de beneficiários.

| Operação | Rota | Finalidade | Resposta principal |
| --- | --- | --- | --- |
| GET | /api/v1/beneficiarios | Lista beneficiários com filtros, paginação e ordenação | 200 OK com uma página de registros |
| GET | /api/v1/beneficiarios/{idBeneficiario} | Busca um beneficiário pelo identificador | 200 OK ou 404 Not Found |
| POST | /api/v1/beneficiarios | Cria um cadastro | 201 Created, 400 Bad Request ou 409 Conflict |
| PUT | /api/v1/beneficiarios/{idBeneficiario} | Substitui os campos editáveis do cadastro | 200 OK, 400 Bad Request, 404 Not Found ou 409 Conflict |
| PATCH | /api/v1/beneficiarios/{idBeneficiario} | Atualiza somente os campos enviados | 200 OK, 400 Bad Request ou 404 Not Found |
| DELETE | /api/v1/beneficiarios/{idBeneficiario} | Exclui um cadastro | 204 No Content ou 404 Not Found |

O GET de listagem aceita os filtros opcionais nome e cpf. Também aceita page, size e sort, que controlam a paginação e a ordenação. Quando CPF ou CNPJ é informado junto com nome, o filtro de CPF ou CNPJ tem prioridade.

## Modelos de dados definidos pelo contrato

O contrato separa os formatos de criação, resposta e atualização parcial. Essa separação evita que o consumidor envie campos que pertencem apenas à resposta da API.

### Cadastro e substituição completa

BeneficiarioRequestDTO é utilizado em POST e PUT.

~~~json
{
  "nome": "Maria da Silva",
  "cpf": "12345678901",
  "telefone": "11999999999",
  "endereco": "Rua das Flores, 100",
  "situacaoVulnerabilidade": "Família em situação de insegurança alimentar"
}
~~~

- nome é obrigatório, não pode conter apenas espaços e aceita até 150 caracteres.
- cpf é obrigatório e deve ter 11 dígitos, ou 14 dígitos no caso de CNPJ, sem pontuação.
- telefone, endereco e situacaoVulnerabilidade são opcionais.

### Resposta da API

BeneficiarioResponseDTO é retornado pela API após uma consulta ou uma alteração bem-sucedida.

~~~json
{
  "idBeneficiario": 1,
  "nome": "Maria da Silva",
  "cpf": "12345678901",
  "telefone": "11999999999",
  "endereco": "Rua das Flores, 100",
  "situacaoVulnerabilidade": "Família em situação de insegurança alimentar",
  "dataCadastro": "2026-10-16"
}
~~~

Os campos idBeneficiario e dataCadastro são somente de leitura. A aplicação cria esses valores, por isso o cliente não deve enviá-los ao cadastrar ou atualizar um beneficiário.

### Atualização parcial

BeneficiarioPatchDTO é utilizado em PATCH. Ele permite enviar somente os campos que precisam ser alterados.

~~~json
{
  "telefone": "11988887777"
}
~~~

No PATCH, o CPF ou CNPJ não pode ser modificado. Os campos omitidos permanecem com seus valores atuais. Caso o nome seja enviado, ele não pode ser vazio.

## Como o Springdoc constrói o contrato

O Springdoc analisa os controllers, DTOs e anotações OpenAPI durante a inicialização da aplicação. Na SocialConnect, os elementos principais são os seguintes.

- @RequestMapping("/api/v1/beneficiarios") estabelece a rota base do recurso.
- @GetMapping, @PostMapping, @PutMapping, @PatchMapping e @DeleteMapping definem os métodos HTTP aceitos.
- @Operation adiciona um identificador estável, resumo e descrição de cada operação.
- @ApiResponse e @ApiResponses registram os status HTTP, tipos de conteúdo e exemplos de resposta.
- @Schema documenta os campos dos DTOs, incluindo descrição, exemplo, obrigatoriedade, tamanho e formato.
- @Valid aplica no backend as validações descritas pelos DTOs.

A classe OpenApiConfig cria um grupo chamado beneficiarios. Ele seleciona apenas as rotas de Beneficiários, resultando em um contrato mais focado para o mini-laboratório. A mesma classe melhora a documentação dos filtros de listagem e dos schemas de erro.

## Exemplos e respostas de erro

O contrato inclui exemplos de dados fictícios para facilitar o entendimento e permitir testes diretos pelo Swagger UI. Além das respostas de sucesso, ele documenta erros no formato application/problem+json.

Um erro de validação, por exemplo, pode apresentar a estrutura abaixo.

~~~json
{
  "type": "https://socialconnect.api/erros/validacao",
  "title": "Erro de validação",
  "status": 400,
  "detail": "Um ou mais campos enviados são inválidos.",
  "instance": "/api/v1/beneficiarios",
  "erros": [
    {
      "campo": "nome",
      "mensagem": "O nome é obrigatório."
    }
  ]
}
~~~

Essa padronização permite que o front-end trate falhas de forma previsível, exibindo mensagens adequadas para cada campo ou operação.

## Personalização do Swagger UI

O Swagger UI padrão pode ser acessado em http://localhost:8080/swagger-ui.html. O projeto também oferece uma interface personalizada em http://localhost:8080/documentacao.

A personalização utiliza HTML, CSS e JavaScript próprios, mantendo o contrato OpenAPI como fonte dos dados apresentados. Ela altera a identidade visual e organiza a documentação para melhorar a leitura, sem modificar as rotas, os schemas ou o comportamento da API.

Essa separação é importante. O contrato define as regras técnicas da integração, enquanto a interface personalizada define a forma como essas regras são apresentadas aos desenvolvedores.

## Geração automática do SDK

O contrato OpenAPI de Beneficiários também pode ser usado para gerar código cliente. No projeto, o OpenAPI Generator cria um SDK TypeScript compatível com Axios.

O fluxo é o seguinte.

1. O backend inicia e publica o contrato em /v3/api-docs/beneficiarios.
2. O OpenAPI Generator lê esse contrato.
3. A ferramenta cria tipos, modelos e métodos TypeScript para as operações de Beneficiários.
4. O front-end utiliza o cliente gerado para chamar a API com tipos consistentes com o backend.

Isso reduz a duplicação de tipos e diminui o risco de divergência entre backend e frontend. Quando uma rota ou DTO muda, o SDK deve ser gerado novamente para refletir o contrato atualizado.

## Conclusão

O contrato OpenAPI é a conexão formal entre o backend da SocialConnect e os consumidores da API. No caso de Beneficiários, ele documenta os seis endpoints, os formatos de dados, as validações, os exemplos e os possíveis erros. O Swagger UI apresenta esse contrato de forma interativa, e o OpenAPI Generator o reutiliza para produzir um SDK TypeScript.

Por isso, a documentação de Beneficiários é parte central do tema do projeto. Ela permite testar a API, orientar o desenvolvimento do front-end e manter a integração alinhada às regras implementadas no backend.
