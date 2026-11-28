# ProblemDetail

Detalhes padronizados de um erro HTTP no formato Problem Details.

## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**type** | **string** | Identificador URI da categoria do problema. | [optional] [default to undefined]
**title** | **string** | Título resumido do problema. | [optional] [default to undefined]
**status** | **number** | Código de status HTTP da resposta. | [optional] [default to undefined]
**detail** | **string** | Descrição legível do erro ocorrido. | [optional] [default to undefined]
**instance** | **string** | URI que identifica a ocorrência específica, quando disponível. | [optional] [default to undefined]
**erros** | [**Array&lt;ErroValidacao&gt;**](ErroValidacao.md) | Erros de campos enviados. Presente somente nas respostas de validação. | [optional] [default to undefined]

## Example

```typescript
import { ProblemDetail } from '@socialconnect/api-client';

const instance: ProblemDetail = {
    type,
    title,
    status,
    detail,
    instance,
    erros,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
