package br.com.socialconnect.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "springdoc.api-docs.enabled=true")
@AutoConfigureMockMvc
class OpenApiContractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void devePublicarContratoComSeisOperacoesEExemplosValidos() throws Exception {
        String body = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Files.createDirectories(Path.of("target"));
        Files.writeString(Path.of("target", "openapi.json"), body);

        JsonNode contract = objectMapper.readTree(body);
        JsonNode collection = contract.at("/paths/~1api~1v1~1beneficiarios");
        JsonNode item = contract.at("/paths/~1api~1v1~1beneficiarios~1{idBeneficiario}");

        assertThat(collection.has("get")).isTrue();
        assertThat(collection.has("post")).isTrue();
        assertThat(item.has("get")).isTrue();
        assertThat(item.has("put")).isTrue();
        assertThat(item.has("patch")).isTrue();
        assertThat(item.has("delete")).isTrue();
        assertThat(contract.at("/info/title").asText()).isEqualTo("SocialConnect API");
        assertThat(contract.at("/info/version").asText()).isEqualTo("1.0.0");
        assertThat(body).contains(
                "paginaComUmBeneficiario", "beneficiarioValido", "cadastroCriado",
                "alterarTelefone", "BeneficiarioRequestDTO",
                "BeneficiarioResponseDTO", "BeneficiarioPatchDTO");
    }

    @Test
    void devePublicarGrupoExclusivoDeBeneficiariosSemAlterarContratoGlobal() throws Exception {
        String groupedBody = mockMvc.perform(get("/v3/api-docs/beneficiarios"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Files.createDirectories(Path.of("target"));
        Files.writeString(Path.of("target", "openapi-beneficiarios.json"), groupedBody);
        JsonNode grouped = objectMapper.readTree(groupedBody);

        List<String> groupedPaths = new ArrayList<>();
        grouped.path("paths").fieldNames().forEachRemaining(groupedPaths::add);
        assertThat(groupedPaths).allMatch(path -> path.startsWith("/api/v1/beneficiarios"));
        assertThat(groupedBody).doesNotContain("/api/v1/doacoes", "DoacaoRequestDTO", "DoacaoResponseDTO");
        assertThat(grouped.at("/components/schemas/BeneficiarioPatchDTO/required").toString())
                .doesNotContain("nome");
        assertThat(grouped.at("/components/schemas/BeneficiarioPage/description").asText())
                .isEqualTo("Resultado paginado da consulta de beneficiários");
        assertThat(grouped.at("/components/schemas/PageableMetadata/description").asText())
                .isEqualTo("Metadados da paginação da consulta");
        assertThat(grouped.at("/components/schemas/SortMetadata/description").asText())
                .isEqualTo("Metadados da ordenação da consulta");
        assertThat(grouped.at("/components/schemas/ProblemDetail/description").asText())
                .contains("Problem Details");
        assertThat(grouped.at("/components/schemas/ProblemDetail/properties/properties").isMissingNode()).isTrue();
        assertThat(grouped.at("/components/schemas/ProblemDetail/properties/erros/items/$ref").asText())
                .isEqualTo("#/components/schemas/ErroValidacao");

        JsonNode requestSchema = grouped.at("/components/schemas/BeneficiarioRequestDTO");
        assertThat(requestSchema.path("required").toString()).contains("nome", "cpf");
        assertThat(requestSchema.at("/properties/nome/minLength").asInt()).isEqualTo(1);
        assertThat(requestSchema.at("/properties/nome/maxLength").asInt()).isEqualTo(150);
        assertThat(requestSchema.at("/properties/cpf/minLength").asInt()).isEqualTo(11);
        assertThat(requestSchema.at("/properties/cpf/maxLength").asInt()).isEqualTo(14);
        assertThat(grouped.at("/components/schemas/BeneficiarioResponseDTO/required").toString())
                .contains("idBeneficiario", "nome", "cpf", "dataCadastro");

        JsonNode listParameters = grouped.at("/paths/~1api~1v1~1beneficiarios/get/parameters");
        for (JsonNode parameter : listParameters) {
            if (Set.of("nome", "cpf").contains(parameter.path("name").asText())) {
                assertThat(parameter.has("example")).isFalse();
                assertThat(parameter.path("schema").path("example").isNull()).isTrue();
            }
        }

        Set<String> operationIds = StreamSupport.stream(grouped.path("paths").spliterator(), false)
                .flatMap(pathItem -> StreamSupport.stream(pathItem.spliterator(), false))
                .map(operation -> operation.path("operationId").asText())
                .filter(operationId -> !operationId.isBlank())
                .collect(Collectors.toSet());
        assertThat(operationIds).containsExactlyInAnyOrder(
                "listarBeneficiarios", "buscarBeneficiarioPorId", "cadastrarBeneficiario",
                "substituirBeneficiario", "atualizarParcialmenteBeneficiario", "excluirBeneficiario");

        String globalBody = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(globalBody).contains("/api/v1/doacoes", "/api/v1/beneficiarios");
        assertThat(objectMapper.readTree(globalBody).at("/info/title").asText()).isEqualTo("SocialConnect API");

        String swaggerConfig = mockMvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(swaggerConfig).contains(
                "API completa", "/v3/api-docs", "Beneficiários", "/v3/api-docs/beneficiarios");
    }

    @Test
    void deveServirCssPersonalizado() throws Exception {
        String css = mockMvc.perform(get("/socialconnect-theme.css"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String javascript = mockMvc.perform(get("/documentacao/documentation-portal.js"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        mockMvc.perform(get("/documentacao"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/favicon.ico"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/documentacao/favicon.svg"))
                .andExpect(status().isOk());
        String swaggerHtml = mockMvc.perform(get("/documentacao/index.html"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(css).contains(
                "--sc-navy: #0d1b32",
                "--sc-blue: #2563eb",
                ".portal-sidebar",
                ".metrics-grid",
                "font-family: Poppins",
                ".examples-grid",
                ".contract-viewer",
                ".opblock.opblock-patch",
                "@media (max-width: 820px)");
        assertThat(swaggerHtml).contains(
                "/socialconnect-theme.css",
                "/swagger-ui/swagger-ui-bundle.js",
                "/documentacao/documentation-portal.js",
                "portal-sidebar",
                "overview",
                "api-reference",
                "models-section",
                "examples-grid",
                "openapi-contract",
                "sdk",
                "SocialConnect API",
                "operations-icon",
                "OpenAPI 3.1",
                "SDK TypeScript");
        assertThat(swaggerHtml.split("data-operation-id=", -1)).hasSize(7);
        assertThat(javascript).contains(
                "SwaggerUIBundle",
                "CONTRACT_URL = '/v3/api-docs/beneficiarios'",
                "layout: 'BaseLayout'",
                "operationIndex",
                "findRenderedOperation",
                "layoutActions.show(['operations-tag'",
                "layoutActions.show(['operations'",
                "deepLinking: false",
                "openOperation",
                "MutationObserver",
                "renderModels",
                "renderExamples",
                "renderContract",
                "setMenu",
                "navigator.clipboard.writeText");
    }

    @Test
    void deveCadastrarEConsultarBeneficiario() throws Exception {
        String request = """
                {"nome":"Pessoa Fictícia do Teste","cpf":"98765432100","telefone":"11911112222",
                 "endereco":"Rua de Teste, 10","situacaoVulnerabilidade":"Dado fictício para teste automatizado"}
                """;

        MvcResult created = mockMvc.perform(post("/api/v1/beneficiarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString())
                .path("idBeneficiario").asLong();
        assertThat(id).isPositive();

        String found = mockMvc.perform(get("/api/v1/beneficiarios/{id}", id))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(found).contains("\"nome\":\"Pessoa Fictícia do Teste\"");
    }

    @Test
    void deveAtualizarParcialmenteSemNomeEPreservarCamposOmitidos() throws Exception {
        String request = """
                {"nome":"Beneficiário Original","cpf":"11122233344","telefone":"11900001111",
                 "endereco":"Rua Original, 10","situacaoVulnerabilidade":"Situação original"}
                """;
        MvcResult created = mockMvc.perform(post("/api/v1/beneficiarios")
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).path("idBeneficiario").asLong();

        String patchedBody = mockMvc.perform(patch("/api/v1/beneficiarios/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"telefone":"11977776666","situacaoVulnerabilidade":"Baixa renda"}
                                """))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode patched = objectMapper.readTree(patchedBody);
        assertThat(patched.path("nome").asText()).isEqualTo("Beneficiário Original");
        assertThat(patched.path("cpf").asText()).isEqualTo("11122233344");
        assertThat(patched.path("endereco").asText()).isEqualTo("Rua Original, 10");
        assertThat(patched.path("telefone").asText()).isEqualTo("11977776666");
        assertThat(patched.path("situacaoVulnerabilidade").asText()).isEqualTo("Baixa renda");
    }

    @Test
    void deveRejeitarNomeEmBrancoQuandoEnviadoNoPatch() throws Exception {
        String request = """
                {"nome":"Beneficiário para Validação","cpf":"55566677788"}
                """;
        MvcResult created = mockMvc.perform(post("/api/v1/beneficiarios")
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).path("idBeneficiario").asLong();

        String errorBody = mockMvc.perform(patch("/api/v1/beneficiarios/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"   \"}"))
                .andExpect(status().isBadRequest()).andReturn().getResponse().getContentAsString();
        assertThat(errorBody).contains("\"campo\":\"nome\"");
    }
}
