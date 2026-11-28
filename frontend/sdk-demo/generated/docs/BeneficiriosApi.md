# BeneficiriosApi

All URIs are relative to *http://localhost:8080*

|Method | HTTP request | Description|
|------------- | ------------- | -------------|
|[**atualizarParcialmenteBeneficiario**](#atualizarparcialmentebeneficiario) | **PATCH** /api/v1/beneficiarios/{idBeneficiario} | Atualizar parcialmente beneficiário|
|[**buscarBeneficiarioPorId**](#buscarbeneficiarioporid) | **GET** /api/v1/beneficiarios/{idBeneficiario} | Buscar beneficiário por ID|
|[**cadastrarBeneficiario**](#cadastrarbeneficiario) | **POST** /api/v1/beneficiarios | Cadastrar beneficiário|
|[**excluirBeneficiario**](#excluirbeneficiario) | **DELETE** /api/v1/beneficiarios/{idBeneficiario} | Excluir beneficiário|
|[**listarBeneficiarios**](#listarbeneficiarios) | **GET** /api/v1/beneficiarios | Listar beneficiários|
|[**substituirBeneficiario**](#substituirbeneficiario) | **PUT** /api/v1/beneficiarios/{idBeneficiario} | Substituir beneficiário|

# **atualizarParcialmenteBeneficiario**
> BeneficiarioResponseDTO atualizarParcialmenteBeneficiario(beneficiarioPatchDTO)

Atualiza somente nome, telefone, endereço e situação de vulnerabilidade. CPF/CNPJ não pode ser alterado por PATCH. Campos omitidos permanecem inalterados.

### Example

```typescript
import {
    BeneficiriosApi,
    Configuration,
    BeneficiarioPatchDTO
} from '@socialconnect/api-client';

const configuration = new Configuration();
const apiInstance = new BeneficiriosApi(configuration);

let idBeneficiario: number; //Identificador único do beneficiário (default to undefined)
let beneficiarioPatchDTO: BeneficiarioPatchDTO; //Objeto somente com os campos a modificar. Quando nome for enviado, não pode ser vazio.

const { status, data } = await apiInstance.atualizarParcialmenteBeneficiario(
    idBeneficiario,
    beneficiarioPatchDTO
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **beneficiarioPatchDTO** | **BeneficiarioPatchDTO**| Objeto somente com os campos a modificar. Quando nome for enviado, não pode ser vazio. | |
| **idBeneficiario** | [**number**] | Identificador único do beneficiário | defaults to undefined|


### Return type

**BeneficiarioResponseDTO**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json, application/problem+json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** | Beneficiário atualizado |  -  |
|**400** | Campo enviado com valor inválido |  -  |
|**404** | Beneficiário não encontrado |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **buscarBeneficiarioPorId**
> BeneficiarioResponseDTO buscarBeneficiarioPorId()

Localiza um beneficiário pelo identificador numérico informado.

### Example

```typescript
import {
    BeneficiriosApi,
    Configuration
} from '@socialconnect/api-client';

const configuration = new Configuration();
const apiInstance = new BeneficiriosApi(configuration);

let idBeneficiario: number; //Identificador único do beneficiário (default to undefined)

const { status, data } = await apiInstance.buscarBeneficiarioPorId(
    idBeneficiario
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **idBeneficiario** | [**number**] | Identificador único do beneficiário | defaults to undefined|


### Return type

**BeneficiarioResponseDTO**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/problem+json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** | Beneficiário encontrado |  -  |
|**404** | Beneficiário não encontrado |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **cadastrarBeneficiario**
> BeneficiarioResponseDTO cadastrarBeneficiario(beneficiarioRequestDTO)

Cria um cadastro após validar campos obrigatórios, tamanhos e unicidade de CPF/CNPJ.

### Example

```typescript
import {
    BeneficiriosApi,
    Configuration,
    BeneficiarioRequestDTO
} from '@socialconnect/api-client';

const configuration = new Configuration();
const apiInstance = new BeneficiriosApi(configuration);

let beneficiarioRequestDTO: BeneficiarioRequestDTO; //Todos os campos do cadastro. Telefone, endereço e situação de vulnerabilidade podem ser nulos.

const { status, data } = await apiInstance.cadastrarBeneficiario(
    beneficiarioRequestDTO
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **beneficiarioRequestDTO** | **BeneficiarioRequestDTO**| Todos os campos do cadastro. Telefone, endereço e situação de vulnerabilidade podem ser nulos. | |


### Return type

**BeneficiarioResponseDTO**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json, application/problem+json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**201** | Beneficiário cadastrado; Location aponta para o novo recurso |  -  |
|**400** | Dados inválidos |  -  |
|**409** | CPF ou CNPJ já cadastrado |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **excluirBeneficiario**
> excluirBeneficiario()

Remove definitivamente o cadastro identificado pelo ID.

### Example

```typescript
import {
    BeneficiriosApi,
    Configuration
} from '@socialconnect/api-client';

const configuration = new Configuration();
const apiInstance = new BeneficiriosApi(configuration);

let idBeneficiario: number; //Identificador único do beneficiário (default to undefined)

const { status, data } = await apiInstance.excluirBeneficiario(
    idBeneficiario
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **idBeneficiario** | [**number**] | Identificador único do beneficiário | defaults to undefined|


### Return type

void (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/problem+json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**204** | Beneficiário excluído; resposta sem corpo |  -  |
|**404** | Beneficiário não encontrado |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **listarBeneficiarios**
> BeneficiarioPage listarBeneficiarios()

Retorna uma página de beneficiários. O CPF/CNPJ tem precedência quando os dois filtros são enviados. Use page (iniciando em 0), size e sort=campo,direcao para controlar paginação e ordenação.

### Example

```typescript
import {
    BeneficiriosApi,
    Configuration
} from '@socialconnect/api-client';

const configuration = new Configuration();
const apiInstance = new BeneficiriosApi(configuration);

let nome: string; //Trecho opcional do nome. Deixe vazio para não filtrar. (optional) (default to undefined)
let cpf: string; //CPF com 11 dígitos ou CNPJ com 14 dígitos, sem pontuação. Quando informado, tem precedência sobre o filtro por nome. (optional) (default to undefined)
let page: number; //Número da página, começando em zero. (optional) (default to 0)
let size: number; //Quantidade de registros por página. (optional) (default to 10)
let sort: Array<string>; //Ordenação no formato campo,direção. Exemplo: nome,asc. (optional) (default to undefined)

const { status, data } = await apiInstance.listarBeneficiarios(
    nome,
    cpf,
    page,
    size,
    sort
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **nome** | [**string**] | Trecho opcional do nome. Deixe vazio para não filtrar. | (optional) defaults to undefined|
| **cpf** | [**string**] | CPF com 11 dígitos ou CNPJ com 14 dígitos, sem pontuação. Quando informado, tem precedência sobre o filtro por nome. | (optional) defaults to undefined|
| **page** | [**number**] | Número da página, começando em zero. | (optional) defaults to 0|
| **size** | [**number**] | Quantidade de registros por página. | (optional) defaults to 10|
| **sort** | **Array&lt;string&gt;** | Ordenação no formato campo,direção. Exemplo: nome,asc. | (optional) defaults to undefined|


### Return type

**BeneficiarioPage**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** | Página de beneficiários retornada |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **substituirBeneficiario**
> BeneficiarioResponseDTO substituirBeneficiario(beneficiarioRequestDTO)

Substitui todos os campos editáveis. Nome e CPF/CNPJ são obrigatórios; campos opcionais enviados como nulos são limpos.

### Example

```typescript
import {
    BeneficiriosApi,
    Configuration,
    BeneficiarioRequestDTO
} from '@socialconnect/api-client';

const configuration = new Configuration();
const apiInstance = new BeneficiriosApi(configuration);

let idBeneficiario: number; //Identificador único do beneficiário (default to undefined)
let beneficiarioRequestDTO: BeneficiarioRequestDTO; //Representação completa dos campos editáveis

const { status, data } = await apiInstance.substituirBeneficiario(
    idBeneficiario,
    beneficiarioRequestDTO
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **beneficiarioRequestDTO** | **BeneficiarioRequestDTO**| Representação completa dos campos editáveis | |
| **idBeneficiario** | [**number**] | Identificador único do beneficiário | defaults to undefined|


### Return type

**BeneficiarioResponseDTO**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json, application/problem+json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** | Beneficiário atualizado |  -  |
|**400** | Dados inválidos |  -  |
|**404** | Beneficiário não encontrado |  -  |
|**409** | CPF ou CNPJ pertence a outro cadastro |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

