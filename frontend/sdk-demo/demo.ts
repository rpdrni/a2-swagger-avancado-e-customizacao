import { isAxiosError } from 'axios'
import { BeneficiriosApi, Configuration } from './generated/index.js'

const configuracao = new Configuration({
  basePath: 'http://localhost:8080',
  baseOptions: { timeout: 10_000 },
})

async function executarDemonstracao(): Promise<void> {
  const beneficiarios = new BeneficiriosApi(configuracao)

  try {
    const resposta = await beneficiarios.listarBeneficiarios({
      page: 0,
      size: 10,
      sort: ['nome,asc'],
    })

    console.log(`Status HTTP: ${resposta.status}`)
    console.log('Beneficiários retornados:')
    console.log(JSON.stringify(resposta.data.content ?? [], null, 2))
  } catch (erro: unknown) {
    if (isAxiosError(erro)) {
      const detalhe = erro.response?.data ?? erro.message
      console.error(`Falha HTTP: ${erro.response?.status ?? 'sem resposta'}`)
      console.error(detalhe)
    } else {
      console.error('Falha inesperada ao executar a demonstração:', erro)
    }
    throw erro
  }
}

void executarDemonstracao()
