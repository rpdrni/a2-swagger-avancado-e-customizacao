package br.com.socialconnect.api.beneficiarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Representação de um beneficiário retornada pela API")
public record BeneficiarioResponseDTO(
        @Schema(description = "Identificador do beneficiário", example = "1", accessMode = Schema.AccessMode.READ_ONLY,
                requiredMode = Schema.RequiredMode.REQUIRED)
        Long idBeneficiario,
        @Schema(description = "Nome completo", example = "Maria da Silva", requiredMode = Schema.RequiredMode.REQUIRED)
        String nome,
        @Schema(description = "CPF ou CNPJ sem pontuação", example = "12345678901", requiredMode = Schema.RequiredMode.REQUIRED)
        String cpf,
        @Schema(description = "Telefone de contato", example = "11999999999", nullable = true,
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        String telefone,
        @Schema(description = "Endereço", example = "Rua das Flores, 100", nullable = true,
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        String endereco,
        @Schema(description = "Situação de vulnerabilidade", example = "Família em situação de insegurança alimentar", nullable = true,
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        String situacaoVulnerabilidade,
        @Schema(description = "Data em que o cadastro foi criado, no formato ISO 8601", example = "2026-10-16",
                type = "string", format = "date", accessMode = Schema.AccessMode.READ_ONLY,
                requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate dataCadastro
) {
}
