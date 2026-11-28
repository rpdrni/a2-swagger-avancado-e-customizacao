# BeneficiarioPatchDTO

Campos opcionais para atualizar parcialmente um beneficiário. CPF/CNPJ não é alterável por PATCH.

## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**nome** | **string** | Nome completo; quando enviado, não pode ser vazio | [optional] [default to undefined]
**telefone** | **string** | Telefone de contato | [optional] [default to undefined]
**endereco** | **string** | Endereço do beneficiário | [optional] [default to undefined]
**situacaoVulnerabilidade** | **string** | Descrição da situação de vulnerabilidade | [optional] [default to undefined]

## Example

```typescript
import { BeneficiarioPatchDTO } from '@socialconnect/api-client';

const instance: BeneficiarioPatchDTO = {
    nome,
    telefone,
    endereco,
    situacaoVulnerabilidade,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
