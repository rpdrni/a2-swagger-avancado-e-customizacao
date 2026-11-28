# ErroValidacao

Erro de validação associado a um campo da requisição.

## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**campo** | **string** | Nome do campo inválido. | [default to undefined]
**mensagem** | **string** | Mensagem que explica a validação não atendida. | [default to undefined]

## Example

```typescript
import { ErroValidacao } from '@socialconnect/api-client';

const instance: ErroValidacao = {
    campo,
    mensagem,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
