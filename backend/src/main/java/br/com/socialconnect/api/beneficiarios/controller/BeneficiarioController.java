package br.com.socialconnect.api.beneficiarios.controller;

import br.com.socialconnect.api.beneficiarios.dto.BeneficiarioPatchDTO;
import br.com.socialconnect.api.beneficiarios.dto.BeneficiarioPageResponseDTO;
import br.com.socialconnect.api.beneficiarios.dto.BeneficiarioRequestDTO;
import br.com.socialconnect.api.beneficiarios.dto.BeneficiarioResponseDTO;
import br.com.socialconnect.api.beneficiarios.service.BeneficiarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/beneficiarios")
@Tag(name = "Beneficiários", description = "Cadastro, consulta, atualização e exclusão de pessoas beneficiárias")
public class BeneficiarioController {

    private final BeneficiarioService service;

    public BeneficiarioController(BeneficiarioService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(operationId = "listarBeneficiarios", summary = "Listar beneficiários",
            description = "Retorna uma página de beneficiários. O CPF/CNPJ tem precedência quando os dois filtros são enviados. "
                    + "Use page (iniciando em 0), size e sort=campo,direcao para controlar paginação e ordenação.")
    @ApiResponse(responseCode = "200", description = "Página de beneficiários retornada", content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = BeneficiarioPageResponseDTO.class),
            examples = @ExampleObject(name = "paginaComUmBeneficiario", summary = "Primeira página com um resultado", value = """
                    {
                      "content": [{
                        "idBeneficiario": 1,
                        "nome": "Maria da Silva",
                        "cpf": "12345678901",
                        "telefone": "11999999999",
                        "endereco": "Rua das Flores, 100",
                        "situacaoVulnerabilidade": "Família em situação de insegurança alimentar",
                        "dataCadastro": "2026-10-16"
                      }],
                      "pageable": {"pageNumber": 0, "pageSize": 10, "sort": {"empty": false, "sorted": true, "unsorted": false}, "offset": 0, "paged": true, "unpaged": false},
                      "last": true,
                      "totalPages": 1,
                      "totalElements": 1,
                      "size": 10,
                      "number": 0,
                      "sort": {"empty": false, "sorted": true, "unsorted": false},
                      "first": true,
                      "numberOfElements": 1,
                      "empty": false
                    }
                    """)))
    public ResponseEntity<Page<BeneficiarioResponseDTO>> listar(
            @Parameter(description = "Trecho opcional do nome; busca sem diferenciar maiúsculas e minúsculas", example = "Maria")
            @RequestParam(required = false) String nome,
            @Parameter(description = "CPF com 11 dígitos ou CNPJ com 14 dígitos, sem pontuação", example = "12345678901")
            @RequestParam(required = false) String cpf,
            @ParameterObject @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(service.listar(nome, cpf, pageable));
    }

    @GetMapping("/{idBeneficiario}")
    @Operation(operationId = "buscarBeneficiarioPorId", summary = "Buscar beneficiário por ID",
            description = "Localiza um beneficiário pelo identificador numérico informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Beneficiário encontrado", content = @Content(
                    mediaType = "application/json", schema = @Schema(implementation = BeneficiarioResponseDTO.class),
                    examples = @ExampleObject(name = "beneficiarioEncontrado", value = """
                            {"idBeneficiario":1,"nome":"Maria da Silva","cpf":"12345678901","telefone":"11999999999","endereco":"Rua das Flores, 100","situacaoVulnerabilidade":"Família em situação de insegurança alimentar","dataCadastro":"2026-10-16"}
                            """))),
            @ApiResponse(responseCode = "404", description = "Beneficiário não encontrado", content = @Content(
                    mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "naoEncontrado", value = """
                            {"type":"https://socialconnect.api/erros/http","title":"Not Found","status":404,"detail":"Beneficiário não encontrado com o ID: 99","instance":"/api/v1/beneficiarios/99"}
                            """)))
    })
    public ResponseEntity<BeneficiarioResponseDTO> buscarPorId(
            @Parameter(description = "Identificador único do beneficiário", example = "1", required = true)
            @PathVariable Long idBeneficiario) {
        return ResponseEntity.ok(service.buscarPorId(idBeneficiario));
    }

    @PostMapping
    @Operation(operationId = "cadastrarBeneficiario", summary = "Cadastrar beneficiário",
            description = "Cria um cadastro após validar campos obrigatórios, tamanhos e unicidade de CPF/CNPJ.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Beneficiário cadastrado; Location aponta para o novo recurso", content = @Content(
                    mediaType = "application/json", schema = @Schema(implementation = BeneficiarioResponseDTO.class),
                    examples = @ExampleObject(name = "cadastroCriado", summary = "Cadastro criado com identificador e data", value = """
                            {"idBeneficiario":1,"nome":"Maria da Silva","cpf":"12345678901","telefone":"11999999999","endereco":"Rua das Flores, 100","situacaoVulnerabilidade":"Família em situação de insegurança alimentar","dataCadastro":"2026-10-16"}
                            """))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(
                    mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "erroDeValidacao", value = """
                            {"type":"https://socialconnect.api/erros/validacao","title":"Erro de validação","status":400,"detail":"Um ou mais campos enviados são inválidos.","instance":"/api/v1/beneficiarios","erros":[{"campo":"nome","mensagem":"O nome é obrigatório."}]}
                            """))),
            @ApiResponse(responseCode = "409", description = "CPF ou CNPJ já cadastrado", content = @Content(
                    mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "cadastroDuplicado", value = """
                            {"type":"https://socialconnect.api/erros/http","title":"Conflict","status":409,"detail":"Já existe um beneficiário cadastrado com este CPF.","instance":"/api/v1/beneficiarios"}
                            """)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            description = "Todos os campos do cadastro. Telefone, endereço e situação de vulnerabilidade podem ser nulos.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BeneficiarioRequestDTO.class),
                    examples = @ExampleObject(name = "beneficiarioValido", summary = "Cadastro fictício válido", value = """
                            {"nome":"Maria da Silva","cpf":"12345678901","telefone":"11999999999","endereco":"Rua das Flores, 100","situacaoVulnerabilidade":"Família em situação de insegurança alimentar"}
                            """)))
    public ResponseEntity<BeneficiarioResponseDTO> salvar(@Valid @RequestBody BeneficiarioRequestDTO dto) {
        BeneficiarioResponseDTO salvo = service.salvar(dto);
        URI location = URI.create("/api/v1/beneficiarios/" + salvo.idBeneficiario());
        return ResponseEntity.created(location).body(salvo);
    }

    @PutMapping("/{idBeneficiario}")
    @Operation(operationId = "substituirBeneficiario", summary = "Substituir beneficiário",
            description = "Substitui todos os campos editáveis. Nome e CPF/CNPJ são obrigatórios; campos opcionais enviados como nulos são limpos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Beneficiário atualizado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = BeneficiarioResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Beneficiário não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "CPF ou CNPJ pertence a outro cadastro", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, description = "Representação completa dos campos editáveis",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BeneficiarioRequestDTO.class),
                    examples = @ExampleObject(name = "substituicaoCompleta", value = """
                            {"nome":"Maria da Silva","cpf":"12345678901","telefone":"11999999999","endereco":"Rua das Flores, 100","situacaoVulnerabilidade":"Família em situação de insegurança alimentar"}
                            """)))
    public ResponseEntity<BeneficiarioResponseDTO> atualizar(
            @Parameter(description = "Identificador único do beneficiário", example = "1", required = true) @PathVariable Long idBeneficiario,
            @Valid @RequestBody BeneficiarioRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(idBeneficiario, dto));
    }

    @PatchMapping("/{idBeneficiario}")
    @Operation(operationId = "atualizarParcialmenteBeneficiario", summary = "Atualizar parcialmente beneficiário",
            description = "Atualiza somente nome, telefone, endereço e situação de vulnerabilidade. CPF/CNPJ não pode ser alterado por PATCH. Campos omitidos permanecem inalterados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Beneficiário atualizado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = BeneficiarioResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Campo enviado com valor inválido", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Beneficiário não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            description = "Objeto somente com os campos a modificar. Quando nome for enviado, não pode ser vazio.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = BeneficiarioPatchDTO.class),
                    examples = @ExampleObject(name = "alterarTelefone", summary = "Atualização de um único campo", value = """
                            {"telefone":"11988887777"}
                            """)))
    public ResponseEntity<BeneficiarioResponseDTO> atualizarParcial(
            @Parameter(description = "Identificador único do beneficiário", example = "1", required = true) @PathVariable Long idBeneficiario,
            @Valid @RequestBody BeneficiarioPatchDTO dto) {
        return ResponseEntity.ok(service.atualizarParcial(idBeneficiario, dto));
    }

    @DeleteMapping("/{idBeneficiario}")
    @Operation(operationId = "excluirBeneficiario", summary = "Excluir beneficiário",
            description = "Remove definitivamente o cadastro identificado pelo ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Beneficiário excluído; resposta sem corpo"),
            @ApiResponse(responseCode = "404", description = "Beneficiário não encontrado", content = @Content(
                    mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class),
                    examples = @ExampleObject(name = "naoEncontrado", value = """
                            {"type":"https://socialconnect.api/erros/http","title":"Not Found","status":404,"detail":"Beneficiário não encontrado com o ID: 99","instance":"/api/v1/beneficiarios/99"}
                            """)))
    })
    public ResponseEntity<Void> deletar(
            @Parameter(description = "Identificador único do beneficiário", example = "1", required = true)
            @PathVariable Long idBeneficiario) {
        service.deletar(idBeneficiario);
        return ResponseEntity.noContent().build();
    }
}
