package br.com.socialconnect.api.beneficiarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "BeneficiarioPage", description = "Resultado paginado da consulta de beneficiários")
public record BeneficiarioPageResponseDTO(
        @Schema(description = "Beneficiários encontrados na página atual", requiredMode = Schema.RequiredMode.REQUIRED)
        List<BeneficiarioResponseDTO> content,
        @Schema(description = "Configuração de paginação aplicada à consulta", requiredMode = Schema.RequiredMode.REQUIRED)
        PageableMetadata pageable,
        @Schema(description = "Indica se esta é a última página", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean last,
        @Schema(description = "Quantidade total de páginas", requiredMode = Schema.RequiredMode.REQUIRED)
        int totalPages,
        @Schema(description = "Quantidade total de beneficiários encontrados", requiredMode = Schema.RequiredMode.REQUIRED)
        long totalElements,
        @Schema(description = "Tamanho máximo solicitado para a página", requiredMode = Schema.RequiredMode.REQUIRED)
        int size,
        @Schema(description = "Número da página atual, começando em zero", requiredMode = Schema.RequiredMode.REQUIRED)
        int number,
        @Schema(description = "Metadados da ordenação aplicada", requiredMode = Schema.RequiredMode.REQUIRED)
        SortMetadata sort,
        @Schema(description = "Indica se esta é a primeira página", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean first,
        @Schema(description = "Quantidade de beneficiários presentes na página atual", requiredMode = Schema.RequiredMode.REQUIRED)
        int numberOfElements,
        @Schema(description = "Indica se a página não possui beneficiários", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean empty
) {
    @Schema(name = "PageableMetadata", description = "Metadados da paginação da consulta")
    public record PageableMetadata(
            @Schema(description = "Número da página atual, começando em zero", requiredMode = Schema.RequiredMode.REQUIRED)
            int pageNumber,
            @Schema(description = "Quantidade máxima de registros por página", requiredMode = Schema.RequiredMode.REQUIRED)
            int pageSize,
            @Schema(description = "Ordenação associada à paginação", requiredMode = Schema.RequiredMode.REQUIRED)
            SortMetadata sort,
            @Schema(description = "Posição do primeiro registro da página no resultado completo", requiredMode = Schema.RequiredMode.REQUIRED)
            long offset,
            @Schema(description = "Indica que a consulta utiliza paginação", requiredMode = Schema.RequiredMode.REQUIRED)
            boolean paged,
            @Schema(description = "Indica que a consulta não utiliza paginação", requiredMode = Schema.RequiredMode.REQUIRED)
            boolean unpaged
    ) {
    }

    @Schema(name = "SortMetadata", description = "Metadados da ordenação da consulta")
    public record SortMetadata(
            @Schema(description = "Indica que nenhuma ordenação foi definida", requiredMode = Schema.RequiredMode.REQUIRED)
            boolean empty,
            @Schema(description = "Indica que o resultado está ordenado", requiredMode = Schema.RequiredMode.REQUIRED)
            boolean sorted,
            @Schema(description = "Indica que o resultado não está ordenado", requiredMode = Schema.RequiredMode.REQUIRED)
            boolean unsorted
    ) {
    }
}
