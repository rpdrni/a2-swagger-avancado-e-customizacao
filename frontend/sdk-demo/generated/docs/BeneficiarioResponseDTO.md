# BeneficiarioResponseDTO

Representação de um beneficiário retornada pela API

## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**idBeneficiario** | **number** | Identificador do beneficiário | [readonly] [default to undefined]
**nome** | **string** | Nome completo | [default to undefined]
**cpf** | **string** | CPF ou CNPJ sem pontuação | [default to undefined]
**telefone** | **string** | Telefone de contato | [optional] [default to undefined]
**endereco** | **string** | Endereço | [optional] [default to undefined]
**situacaoVulnerabilidade** | **string** | Situação de vulnerabilidade | [optional] [default to undefined]
**dataCadastro** | **string** | Data em que o cadastro foi criado, no formato ISO 8601 | [readonly] [default to undefined]

## Example

```typescript
import { BeneficiarioResponseDTO } from '@socialconnect/api-client';

const instance: BeneficiarioResponseDTO = {
    idBeneficiario,
    nome,
    cpf,
    telefone,
    endereco,
    situacaoVulnerabilidade,
    dataCadastro,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
