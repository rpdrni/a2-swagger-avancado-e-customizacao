# BeneficiarioRequestDTO

Dados necessários para cadastrar ou substituir um beneficiário

## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**nome** | **string** | Nome completo do beneficiário. Deve conter ao menos um caractere diferente de espaço. | [default to undefined]
**cpf** | **string** | CPF com 11 dígitos ou CNPJ com 14 dígitos, sem pontuação | [default to undefined]
**telefone** | **string** | Telefone de contato; campo opcional | [optional] [default to undefined]
**endereco** | **string** | Endereço do beneficiário; campo opcional | [optional] [default to undefined]
**situacaoVulnerabilidade** | **string** | Descrição da situação de vulnerabilidade; campo opcional | [optional] [default to undefined]

## Example

```typescript
import { BeneficiarioRequestDTO } from '@socialconnect/api-client';

const instance: BeneficiarioRequestDTO = {
    nome,
    cpf,
    telefone,
    endereco,
    situacaoVulnerabilidade,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
