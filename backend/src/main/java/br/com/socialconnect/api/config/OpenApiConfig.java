package br.com.socialconnect.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springdoc.core.models.GroupedOpenApi;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public GroupedOpenApi beneficiariosOpenApi() {
        return GroupedOpenApi.builder()
                .group("beneficiarios")
                .displayName("Beneficiários")
                .pathsToMatch("/api/v1/beneficiarios", "/api/v1/beneficiarios/**")
                .addOpenApiCustomizer(openApi -> {
                    customizarSchemas(openApi);
                    openApi.setTags(List.of(new Tag().name("Beneficiários")
                            .description("Cadastro, consulta, atualização e exclusão de pessoas beneficiárias")));
                    openApi.getInfo()
                            .title("SocialConnect API — Beneficiários")
                            .description("Contrato acadêmico dedicado às seis operações de Beneficiários. "
                                    + "O contrato global da aplicação permanece disponível em /v3/api-docs.");

                    var listOperation = openApi.getPaths()
                            .get("/api/v1/beneficiarios")
                            .getGet();
                    if (listOperation.getParameters() != null) {
                        listOperation.getParameters().forEach(parameter -> {
                            switch (parameter.getName()) {
                                case "nome" -> {
                                    parameter.setDescription("Trecho opcional do nome. Deixe vazio para não filtrar.");
                                    parameter.setExample(null);
                                    if (parameter.getSchema() != null) parameter.getSchema().setExample(null);
                                }
                                case "cpf" -> {
                                    parameter.setDescription("CPF com 11 dígitos ou CNPJ com 14 dígitos, sem pontuação. "
                                            + "Quando informado, tem precedência sobre o filtro por nome.");
                                    parameter.setExample(null);
                                    if (parameter.getSchema() != null) parameter.getSchema().setExample(null);
                                }
                                case "page" -> parameter.setDescription("Número da página, começando em zero.");
                                case "size" -> parameter.setDescription("Quantidade de registros por página.");
                                case "sort" -> parameter.setDescription("Ordenação no formato campo,direção. Exemplo: nome,asc.");
                                default -> { }
                            }
                        });
                    }
                })
                .build();
    }

    private static void customizarSchemas(OpenAPI openApi) {
        if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) {
            return;
        }

        var schemas = openApi.getComponents().getSchemas();
        var beneficiarioRequest = schemas.get("BeneficiarioRequestDTO");
        if (beneficiarioRequest != null && beneficiarioRequest.getProperties() != null) {
            var nome = (io.swagger.v3.oas.models.media.Schema<?>) beneficiarioRequest.getProperties().get("nome");
            if (nome != null) {
                nome.setMinLength(1);
            }
            var cpf = (io.swagger.v3.oas.models.media.Schema<?>) beneficiarioRequest.getProperties().get("cpf");
            if (cpf != null) {
                cpf.setMinLength(11);
                cpf.setMaxLength(14);
                cpf.setPattern("^\\d{11}$|^\\d{14}$");
            }
        }

        var problemDetail = schemas.get("ProblemDetail");
        if (problemDetail != null) {
            problemDetail.setDescription("Detalhes padronizados de um erro HTTP no formato Problem Details.");
            if (problemDetail.getProperties() != null) {
                descrever(problemDetail, "type", "Identificador URI da categoria do problema.");
                descrever(problemDetail, "title", "Título resumido do problema.");
                descrever(problemDetail, "status", "Código de status HTTP da resposta.");
                descrever(problemDetail, "detail", "Descrição legível do erro ocorrido.");
                descrever(problemDetail, "instance", "URI que identifica a ocorrência específica, quando disponível.");
                problemDetail.getProperties().remove("properties");
            }
            problemDetail.addProperty("erros", new ArraySchema()
                    .items(new io.swagger.v3.oas.models.media.Schema<>().$ref("#/components/schemas/ErroValidacao"))
                    .description("Erros de campos enviados. Presente somente nas respostas de validação."));
        }

        var erroValidacao = new ObjectSchema()
                .description("Erro de validação associado a um campo da requisição.")
                .addProperty("campo", new StringSchema().description("Nome do campo inválido.").example("nome"))
                .addProperty("mensagem", new StringSchema().description("Mensagem que explica a validação não atendida.")
                        .example("Nome é obrigatório"));
        erroValidacao.addRequiredItem("campo");
        erroValidacao.addRequiredItem("mensagem");
        schemas.put("ErroValidacao", erroValidacao);
    }

    private static void descrever(io.swagger.v3.oas.models.media.Schema<?> schema, String propriedade,
                                  String descricao) {
        var propriedadeSchema = schema.getProperties().get(propriedade);
        if (propriedadeSchema != null) {
            propriedadeSchema.setDescription(descricao);
        }
    }

    @Bean
    public OpenAPI socialConnectOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SocialConnect API")
                        .version("1.0.0")
                        .description("""
                                API REST do SocialConnect para cadastro, consulta, atualização e exclusão de beneficiários,
                                além das operações de doações já existentes. Os exemplos usam dados fictícios e refletem
                                as validações e os formatos reais da aplicação.

                                Esta API não possui autenticação implementada. Um esquema Bearer é apresentado apenas no
                                mini-laboratório acadêmico, sem alterar a segurança do servidor.
                                """))
                .servers(List.of(new Server()
                        .url("http://localhost:8080")
                        .description("Ambiente local de desenvolvimento")))
                .tags(List.of(
                        new Tag().name("Beneficiários")
                                .description("Cadastro, consulta, atualização e exclusão de pessoas beneficiárias"),
                        new Tag().name("Doações")
                                .description("Cadastro e consulta de doações")));
    }
}
