## @socialconnect/api-client@1.0.0

This generator creates TypeScript/JavaScript client that utilizes [axios](https://github.com/axios/axios). The generated Node module can be used in the following environments:

Environment
* Node.js
* Webpack
* Browserify

Language level
* ES5 - you must have a Promises/A+ library installed
* ES6

Module system
* CommonJS
* ES6 module system

It can be used in both TypeScript and JavaScript. In TypeScript, the definition will be automatically resolved via `package.json`. ([Reference](https://www.typescriptlang.org/docs/handbook/declaration-files/consumption.html))

### Building

To build and compile the typescript sources to javascript use:
```
npm install
npm run build
```

### Publishing

First build the package then run `npm publish`

### Consuming

navigate to the folder of your consuming project and run one of the following commands.

_published:_

```
npm install @socialconnect/api-client@1.0.0 --save
```

_unPublished (not recommended):_

```
npm install PATH_TO_GENERATED_PACKAGE --save
```

### Documentation for API Endpoints

All URIs are relative to *http://localhost:8080*

Class | Method | HTTP request | Description
------------ | ------------- | ------------- | -------------
*BeneficiriosApi* | [**atualizarParcialmenteBeneficiario**](docs/BeneficiriosApi.md#atualizarparcialmentebeneficiario) | **PATCH** /api/v1/beneficiarios/{idBeneficiario} | Atualizar parcialmente beneficiário
*BeneficiriosApi* | [**buscarBeneficiarioPorId**](docs/BeneficiriosApi.md#buscarbeneficiarioporid) | **GET** /api/v1/beneficiarios/{idBeneficiario} | Buscar beneficiário por ID
*BeneficiriosApi* | [**cadastrarBeneficiario**](docs/BeneficiriosApi.md#cadastrarbeneficiario) | **POST** /api/v1/beneficiarios | Cadastrar beneficiário
*BeneficiriosApi* | [**excluirBeneficiario**](docs/BeneficiriosApi.md#excluirbeneficiario) | **DELETE** /api/v1/beneficiarios/{idBeneficiario} | Excluir beneficiário
*BeneficiriosApi* | [**listarBeneficiarios**](docs/BeneficiriosApi.md#listarbeneficiarios) | **GET** /api/v1/beneficiarios | Listar beneficiários
*BeneficiriosApi* | [**substituirBeneficiario**](docs/BeneficiriosApi.md#substituirbeneficiario) | **PUT** /api/v1/beneficiarios/{idBeneficiario} | Substituir beneficiário


### Documentation For Models

 - [BeneficiarioPage](docs/BeneficiarioPage.md)
 - [BeneficiarioPatchDTO](docs/BeneficiarioPatchDTO.md)
 - [BeneficiarioRequestDTO](docs/BeneficiarioRequestDTO.md)
 - [BeneficiarioResponseDTO](docs/BeneficiarioResponseDTO.md)
 - [ErroValidacao](docs/ErroValidacao.md)
 - [PageableMetadata](docs/PageableMetadata.md)
 - [ProblemDetail](docs/ProblemDetail.md)
 - [SortMetadata](docs/SortMetadata.md)


<a id="documentation-for-authorization"></a>
## Documentation For Authorization

Endpoints do not require authorization.

