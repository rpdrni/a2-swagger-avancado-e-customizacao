package br.com.socialconnect.api.beneficiarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Campos opcionais para atualizar parcialmente um beneficiário. CPF/CNPJ não é alterável por PATCH.")
public record BeneficiarioPatchDTO(

        @Schema(description = "Nome completo; quando enviado, não pode ser vazio", example = "Maria da Silva",
                maxLength = 150, nullable = true, requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @Pattern(regexp = ".*\\S.*", message = "{beneficiario.nome.naoEmBranco}")
        @Size(max = 150, message = "{beneficiario.nome.tamanho}")
        String nome,

        @Schema(description = "Telefone de contato", example = "11988887777", maxLength = 20, nullable = true,
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @Size(max = 20, message = "{beneficiario.telefone.tamanho}")
        String telefone,

        @Schema(description = "Endereço do beneficiário", example = "Rua das Flores, 100", maxLength = 255, nullable = true,
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @Size(max = 255, message = "{beneficiario.endereco.tamanho}")
        String endereco,

        @Schema(description = "Descrição da situação de vulnerabilidade",
                example = "Família em situação de insegurança alimentar", maxLength = 500, nullable = true,
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @Size(max = 500, message = "{beneficiario.situacao.tamanho}")
        String situacaoVulnerabilidade
) {
}
