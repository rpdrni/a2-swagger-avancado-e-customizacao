# BeneficiarioPage

Resultado paginado da consulta de beneficiários

## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**content** | [**Array&lt;BeneficiarioResponseDTO&gt;**](BeneficiarioResponseDTO.md) | Beneficiários encontrados na página atual | [default to undefined]
**pageable** | [**PageableMetadata**](PageableMetadata.md) | Configuração de paginação aplicada à consulta | [default to undefined]
**last** | **boolean** | Indica se esta é a última página | [default to undefined]
**totalPages** | **number** | Quantidade total de páginas | [default to undefined]
**totalElements** | **number** | Quantidade total de beneficiários encontrados | [default to undefined]
**size** | **number** | Tamanho máximo solicitado para a página | [default to undefined]
**number** | **number** | Número da página atual, começando em zero | [default to undefined]
**sort** | [**SortMetadata**](SortMetadata.md) | Metadados da ordenação aplicada | [default to undefined]
**first** | **boolean** | Indica se esta é a primeira página | [default to undefined]
**numberOfElements** | **number** | Quantidade de beneficiários presentes na página atual | [default to undefined]
**empty** | **boolean** | Indica se a página não possui beneficiários | [default to undefined]

## Example

```typescript
import { BeneficiarioPage } from '@socialconnect/api-client';

const instance: BeneficiarioPage = {
    content,
    pageable,
    last,
    totalPages,
    totalElements,
    size,
    number,
    sort,
    first,
    numberOfElements,
    empty,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
