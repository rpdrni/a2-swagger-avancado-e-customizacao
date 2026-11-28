# PageableMetadata

Metadados da paginação da consulta

## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**pageNumber** | **number** | Número da página atual, começando em zero | [default to undefined]
**pageSize** | **number** | Quantidade máxima de registros por página | [default to undefined]
**sort** | [**SortMetadata**](SortMetadata.md) | Ordenação associada à paginação | [default to undefined]
**offset** | **number** | Posição do primeiro registro da página no resultado completo | [default to undefined]
**paged** | **boolean** | Indica que a consulta utiliza paginação | [default to undefined]
**unpaged** | **boolean** | Indica que a consulta não utiliza paginação | [default to undefined]

## Example

```typescript
import { PageableMetadata } from '@socialconnect/api-client';

const instance: PageableMetadata = {
    pageNumber,
    pageSize,
    sort,
    offset,
    paged,
    unpaged,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
