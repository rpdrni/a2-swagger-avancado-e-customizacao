(function () {
  'use strict'

  const CONTRACT_URL = '/v3/api-docs/beneficiarios'
  const HTTP_METHODS = ['get', 'post', 'put', 'patch', 'delete']
  const body = document.body
  const navLinks = Array.from(document.querySelectorAll('.nav-link'))
  const operationIndex = new Map()
  let contract = null
  let navigationLockUntil = 0
  let navigationSequence = 0
  let swaggerReadyResolve
  const swaggerReady = new Promise(function (resolve) { swaggerReadyResolve = resolve })

  function updateHeaderHeight() {
    const height = document.querySelector('.portal-header')?.getBoundingClientRect().height || 72
    document.documentElement.style.setProperty('--header-height', Math.ceil(height) + 'px')
  }

  updateHeaderHeight()
  const header = document.querySelector('.portal-header')
  if (header && 'ResizeObserver' in window) new ResizeObserver(updateHeaderHeight).observe(header)
  window.addEventListener('resize', updateHeaderHeight, { passive: true })

  function setMenu(open) {
    body.classList.toggle('menu-open', open)
    const toggle = document.querySelector('.menu-toggle')
    toggle?.setAttribute('aria-expanded', String(open))
    toggle?.setAttribute('aria-label', open ? 'Fechar menu' : 'Abrir menu')
  }

  document.querySelector('.menu-toggle')?.addEventListener('click', function () {
    setMenu(!body.classList.contains('menu-open'))
  })
  document.querySelector('.sidebar-backdrop')?.addEventListener('click', function () { setMenu(false) })
  document.addEventListener('keydown', function (event) { if (event.key === 'Escape') setMenu(false) })

  function markActive(link) {
    navLinks.forEach(function (item) {
      const active = item === link
      item.classList.toggle('is-active', active)
      if (active) item.setAttribute('aria-current', 'location')
      else item.removeAttribute('aria-current')
    })
  }

  function scrollToElement(element, behavior) {
    if (!element) return
    const header = document.querySelector('.portal-header')
    const offset = (header?.getBoundingClientRect().height || 72) + 22
    const top = element.getBoundingClientRect().top + window.scrollY - offset
    if (behavior === 'instant') window.scrollTo(0, Math.max(0, top))
    else window.scrollTo({ top: Math.max(0, top), behavior: behavior || 'smooth' })
  }

  function headerTargetTop() {
    const header = document.querySelector('.portal-header')
    return Math.ceil(header?.getBoundingClientRect().bottom || 72) + 22
  }

  function waitForStableGeometry(element, timeout) {
    return new Promise(function (resolve) {
      const started = performance.now()
      let previous = null
      let stableFrames = 0
      function inspect() {
        if (!element.isConnected) return resolve(false)
        const rect = element.getBoundingClientRect()
        const current = [rect.top, rect.height, document.documentElement.scrollHeight]
        const stable = previous && current.every(function (value, index) { return Math.abs(value - previous[index]) < 0.75 })
        stableFrames = stable ? stableFrames + 1 : 0
        previous = current
        if (stableFrames >= 5) return resolve(true)
        if (performance.now() - started >= (timeout || 5000)) return resolve(false)
        window.requestAnimationFrame(inspect)
      }
      window.requestAnimationFrame(inspect)
    })
  }

  async function positionStableTarget(element, sequence) {
    if (!element) return
    body.classList.add('portal-programmatic-scroll')
    try {
      await waitForStableGeometry(element, 5000)
      if (sequence !== undefined && sequence !== navigationSequence) return
      let alignedFrames = 0
      const started = performance.now()
      while (alignedFrames < 4 && performance.now() - started < 2500) {
        const delta = element.getBoundingClientRect().top - headerTargetTop()
        if (Math.abs(delta) > 1) {
          window.scrollBy(0, delta)
          alignedFrames = 0
        } else {
          alignedFrames += 1
        }
        await afterNextPaint()
        if (!element.isConnected || (sequence !== undefined && sequence !== navigationSequence)) return
      }
    } finally {
      body.classList.remove('portal-programmatic-scroll')
    }
  }

  function waitForPredicate(predicate, timeout) {
    return new Promise(function (resolve) {
      const immediate = predicate()
      if (immediate) return resolve(immediate)
      const root = document.getElementById('swagger-ui')
      const observer = new MutationObserver(function () {
        const result = predicate()
        if (result) { observer.disconnect(); resolve(result) }
      })
      observer.observe(root, { childList: true, subtree: true, attributes: true })
      window.setTimeout(function () { observer.disconnect(); resolve(null) }, timeout || 5000)
    })
  }

  function buildOperationIndex(spec) {
    Object.entries(spec.paths || {}).forEach(function ([path, pathItem]) {
      HTTP_METHODS.forEach(function (method) {
        const operation = pathItem[method]
        if (operation?.operationId) operationIndex.set(operation.operationId, {
          method: method,
          path: path,
          tag: operation.tags?.[0] || 'Beneficiários'
        })
      })
    })
  }

  function afterNextPaint() {
    return new Promise(function (resolve) {
      window.requestAnimationFrame(function () { window.requestAnimationFrame(resolve) })
    })
  }

  function showSwaggerOperation(operationId) {
    const indexed = operationIndex.get(operationId)
    const layoutActions = window.ui?.getSystem?.().layoutActions
    if (!indexed || !layoutActions?.show) return false
    layoutActions.show(['operations-tag', indexed.tag], true)
    operationIndex.forEach(function (operation, indexedOperationId) {
      if (indexedOperationId !== operationId) {
        layoutActions.show(['operations', operation.tag, indexedOperationId], false)
      }
    })
    layoutActions.show(['operations', indexed.tag, operationId], true)
    return true
  }

  function findRenderedOperation(operationId) {
    const operation = operationIndex.get(operationId)
    if (!operation) return null
    return document.getElementById('operations-' + operation.tag + '-' + operationId)
  }

  async function openOperation(operationId, link) {
    const sequence = ++navigationSequence
    navigationLockUntil = Date.now() + 2200
    markActive(link)
    setMenu(false)
    try {
      await Promise.all([contractPromise, swaggerReady])
      if (sequence !== navigationSequence || !operationIndex.has(operationId)) return
      if (!showSwaggerOperation(operationId)) throw new Error('API interna do Swagger UI indisponível')
      const operation = await waitForPredicate(function () {
        const rendered = findRenderedOperation(operationId)
        return rendered?.classList.contains('is-open') && rendered.querySelector('.opblock-body') ? rendered : null
      }, 5000)
      if (!operation || sequence !== navigationSequence) return
      await positionStableTarget(operation, sequence)
      if (sequence !== navigationSequence) return
      operation.classList.add('portal-highlight')
      window.setTimeout(function () { operation.classList.remove('portal-highlight') }, 1500)
    } catch (error) {
      console.error('Não foi possível abrir a operação do Swagger UI.', error)
      scrollToElement(document.getElementById('api-reference'))
    }
  }

  async function openModels(link) {
    navigationLockUntil = Date.now() + 1800
    markActive(link)
    setMenu(false)
    const section = document.getElementById('models-section')
    document.querySelector('#models-container details')?.setAttribute('open', '')
    await positionStableTarget(section)
  }

  navLinks.forEach(function (link) {
    link.addEventListener('click', function (event) {
      event.preventDefault()
      const operationId = link.dataset.operationId
      const sectionId = link.dataset.sectionLink
      if (operationId) return void openOperation(operationId, link)
      if (sectionId === 'models-section') return void openModels(link)
      navigationLockUntil = Date.now() + 1200
      markActive(link)
      setMenu(false)
      scrollToElement(document.getElementById(sectionId))
    })
  })

  document.querySelector('.primary-action')?.addEventListener('click', function (event) {
    event.preventDefault(); scrollToElement(document.getElementById('api-reference'))
  })
  document.querySelector('.secondary-action')?.addEventListener('click', function (event) {
    event.preventDefault(); scrollToElement(document.getElementById('openapi-contract'))
  })

  function jsonValue(value) {
    if (typeof value !== 'string') return value
    try { return JSON.parse(value) } catch { return value }
  }

  function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, function (character) {
      return ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#039;' })[character]
    })
  }

  function highlightJson(value) {
    const json = typeof value === 'string' ? value : JSON.stringify(value, null, 2)
    return escapeHtml(json).replace(/(&quot;(?:\\u[\da-fA-F]{4}|\\[^u]|[^\\&])*&quot;)(\s*:)?|\b(true|false|null)\b|-?\d+(?:\.\d+)?(?:[eE][+\-]?\d+)?/g,
      function (match, stringToken, keyMarker) {
        if (stringToken) return '<span class="json-' + (keyMarker ? 'key' : 'string') + '">' + stringToken + '</span>' + (keyMarker || '')
        if (/true|false/.test(match)) return '<span class="json-boolean">' + match + '</span>'
        if (/null/.test(match)) return '<span class="json-null">' + match + '</span>'
        return '<span class="json-number">' + match + '</span>'
      })
  }

  function codeBlock(label, value, id) {
    const normalized = jsonValue(value)
    const raw = typeof normalized === 'string' ? normalized : JSON.stringify(normalized, null, 2)
    return '<div class="example-code"><div class="example-code-header"><span>' + escapeHtml(label) + '</span><button class="copy-button" type="button" data-copy-value="' + escapeHtml(raw) + '">Copiar JSON</button></div><pre id="' + id + '"><code>' + highlightJson(normalized) + '</code></pre></div>'
  }

  function extractExamples(content) {
    const media = content && (content['application/json'] || content['application/problem+json'] || Object.values(content)[0])
    if (!media) return []
    if (media.examples) return Object.entries(media.examples).map(function ([name, item]) { return { name: item.summary || name, value: item.value } }).filter(function (item) { return item.value !== undefined })
    return media.example !== undefined ? [{ name: 'Exemplo', value: media.example }] : []
  }

  function renderExamples(spec) {
    const container = document.getElementById('examples-grid')
    const cards = []
    let index = 0
    Object.entries(spec.paths || {}).forEach(function ([path, pathItem]) {
      HTTP_METHODS.forEach(function (method) {
        const operation = pathItem[method]
        if (!operation) return
        const requestExamples = extractExamples(operation.requestBody?.content)
        const responseRows = Object.entries(operation.responses || {})
        let details = ''
        requestExamples.forEach(function (example) { details += codeBlock('Corpo da requisição — ' + example.name, example.value, 'example-' + (++index)) })
        responseRows.forEach(function ([status, response]) {
          const examples = extractExamples(response.content)
          if (examples.length) examples.forEach(function (example) { details += codeBlock('Resposta HTTP ' + status + ' — ' + example.name, example.value, 'example-' + (++index)) })
          else details += '<div class="response-note"><strong>HTTP ' + escapeHtml(status) + '</strong><span>' + escapeHtml(response.description || 'Resposta documentada') + (status === '204' ? ' — sem corpo de resposta.' : ' — consulte o schema na operação interativa.') + '</span></div>'
        })
        cards.push('<article class="example-card"><div class="example-card-title"><span class="method-pill method-' + method + '">' + method.toUpperCase() + '</span><div><h3>' + escapeHtml(operation.summary || operation.operationId) + '</h3><code>' + escapeHtml(path) + '</code></div></div><p>' + escapeHtml(operation.description || '') + '</p>' + details + '<button class="operation-jump" type="button" data-jump-operation="' + escapeHtml(operation.operationId) + '">Abrir e testar essa operação</button></article>')
      })
    })
    container.innerHTML = cards.join('')
  }

  function schemaTypeHtml(schema) {
    if (!schema) return '—'
    if (schema.$ref) {
      const name = schema.$ref.split('/').pop()
      return '<a class="schema-reference" href="#model-' + encodeURIComponent(name) + '" data-model-link="' + escapeHtml(name) + '">' + escapeHtml(name) + '</a>'
    }
    if (Array.isArray(schema.type)) return escapeHtml(schema.type.join(' | '))
    if (schema.type === 'array') return 'lista de ' + schemaTypeHtml(schema.items)
    return escapeHtml(schema.type || schema.format || 'objeto')
  }

  function friendlyConstraints(property, definition) {
    const constraints = []
    if (property === 'cpf' && definition.pattern?.includes('11') && definition.pattern?.includes('14')) {
      constraints.push('exatamente 11 dígitos (CPF) ou 14 dígitos (CNPJ)')
    } else {
      if (definition.minLength !== undefined) constraints.push('mínimo de ' + definition.minLength + ' caractere' + (definition.minLength === 1 ? '' : 's'))
      if (definition.maxLength !== undefined) constraints.push('máximo de ' + definition.maxLength + ' caracteres')
    }
    if (definition.pattern) {
      if (definition.pattern.includes('\\S')) constraints.push('deve conter ao menos um caractere diferente de espaço')
      constraints.push('expressão técnica: ' + definition.pattern)
    }
    if (definition.format) constraints.push('formato: ' + definition.format)
    return constraints
  }

  function renderModels(spec) {
    const schemas = spec.components?.schemas || {}
    const host = document.getElementById('models-container')
    const cards = Object.entries(schemas).map(function ([name, schema], index) {
      const required = new Set(schema.required || [])
      const rows = Object.entries(schema.properties || {}).map(function ([property, definition]) {
        const constraints = friendlyConstraints(property, definition)
        return '<tr><td><code>' + escapeHtml(property) + '</code>' + (required.has(property) ? '<span class="required-badge">Obrigatório</span>' : '') + '</td><td><code>' + schemaTypeHtml(definition) + '</code></td><td>' + escapeHtml(definition.description || 'Sem descrição adicional.') + (constraints.length ? '<small>' + escapeHtml(constraints.join(' · ')) + '</small>' : '') + '</td></tr>'
      }).join('')
      return '<details class="schema-card" id="model-' + encodeURIComponent(name) + '"' + (index === 0 ? ' open' : '') + '><summary><span>' + escapeHtml(name) + '</span><small>' + escapeHtml(schema.description || 'Modelo utilizado pelo contrato de Beneficiários') + '</small></summary><div class="schema-card-body"><table><colgroup><col class="schema-name-column"><col class="schema-type-column"><col class="schema-description-column"></colgroup><thead><tr><th>Nome</th><th>Tipo</th><th>Descrição</th></tr></thead><tbody>' + rows + '</tbody></table></div></details>'
    })
    host.innerHTML = cards.length ? cards.join('') : '<p class="loading-message">Nenhum modelo foi publicado pelo contrato.</p>'
  }

  function countOperations(spec) {
    return Object.values(spec.paths || {}).reduce(function (total, pathItem) {
      return total + HTTP_METHODS.filter(function (method) { return Boolean(pathItem[method]) }).length
    }, 0)
  }

  function renderContract(spec) {
    const formatted = JSON.stringify(spec, null, 2)
    document.getElementById('oas-version').textContent = spec.openapi || '—'
    document.getElementById('api-version').textContent = spec.info?.version || '—'
    document.getElementById('operation-count').textContent = countOperations(spec) + ' operações'
    document.getElementById('contract-json').innerHTML = '<code>' + highlightJson(formatted) + '</code>'
  }

  async function copyText(text, button) {
    try {
      await navigator.clipboard.writeText(text)
      const original = button.textContent
      button.textContent = 'Copiado'
      window.setTimeout(function () { button.textContent = original }, 1600)
    } catch {
      button.textContent = 'Não foi possível copiar'
    }
  }

  document.addEventListener('click', function (event) {
    const copy = event.target.closest('.copy-button')
    if (copy) {
      const target = copy.dataset.copyTarget && document.getElementById(copy.dataset.copyTarget)
      return void copyText(copy.dataset.copyValue || target?.value || target?.textContent || '', copy)
    }
    const jump = event.target.closest('[data-jump-operation]')
    if (jump) {
      const link = document.querySelector('[data-operation-id="' + jump.dataset.jumpOperation + '"]')
      return void openOperation(jump.dataset.jumpOperation, link)
    }
    const modelLink = event.target.closest('[data-model-link]')
    if (modelLink) {
      event.preventDefault()
      const model = document.getElementById('model-' + encodeURIComponent(modelLink.dataset.modelLink))
      if (model) {
        navigationLockUntil = Date.now() + 1800
        markActive(document.querySelector('[data-section-link="models-section"]'))
        model.open = true
        void positionStableTarget(model)
      }
    }
  })

  document.getElementById('copy-contract')?.addEventListener('click', function (event) {
    if (contract) copyText(JSON.stringify(contract, null, 2), event.currentTarget)
  })
  document.getElementById('download-contract')?.addEventListener('click', function () {
    if (!contract) return
    const url = URL.createObjectURL(new Blob([JSON.stringify(contract, null, 2)], { type: 'application/json' }))
    const anchor = document.createElement('a')
    anchor.href = url; anchor.download = 'socialconnect-beneficiarios-openapi.json'; anchor.click()
    URL.revokeObjectURL(url)
  })

  const translations = new Map([
    ['Servers', 'Servidores'], ['Filter by tag', 'Filtrar por categoria'], ['Schemas', 'Modelos de dados'],
    ['Parameters', 'Parâmetros'], ['Responses', 'Respostas'], ['Request body', 'Corpo da requisição'],
    ['Try it out', 'Testar requisição'], ['Execute', 'Executar'], ['Cancel', 'Cancelar'],
    ['required', 'obrigatório'], ['Examples', 'Exemplos'], ['Edit Value', 'Editar valor'],
    ['Name', 'Nome'], ['Description', 'Descrição'], ['Required', 'Obrigatório'], ['Clear', 'Limpar'],
    ['Add string item', 'Adicionar item'], ['Request URL', 'URL da requisição'],
    ['Server response', 'Resposta do servidor'], ['Code', 'Código'], ['Details', 'Detalhes'],
    ['Response body', 'Corpo da resposta'], ['Response headers', 'Cabeçalhos da resposta'],
    ['Request duration', 'Tempo da requisição'], ['Download', 'Baixar'],
    ['Example Value', 'Valor de exemplo'], ['Schema', 'Esquema'], ['No parameters', 'Sem parâmetros']
  ])

  function translateSwagger(root) {
    const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT)
    const nodes = []
    while (walker.nextNode()) nodes.push(walker.currentNode)
    nodes.forEach(function (node) {
      const normalized = node.nodeValue.trim()
      if (translations.has(normalized)) node.nodeValue = node.nodeValue.replace(normalized, translations.get(normalized))
      else if (normalized === 'Examples:') node.nodeValue = node.nodeValue.replace('Examples:', 'Exemplos:')
      else if (normalized.startsWith('Error: response status is')) {
        node.nodeValue = node.nodeValue.replace('Error: response status is', 'Erro: status da resposta')
      }
    })
    root.querySelectorAll('input[placeholder="Filter by tag"]').forEach(function (input) { input.placeholder = 'Filtrar por categoria' })
  }

  function enhanceSwagger() {
    document.querySelectorAll('#swagger-ui .opblock').forEach(function (operation) {
      const method = operation.dataset.method?.toUpperCase()
      if (method) operation.setAttribute('data-portal-method', method)
    })
    translateSwagger(document.getElementById('swagger-ui'))
    body.dataset.swaggerReady = 'true'
    swaggerReadyResolve()
  }

  const swaggerObserver = new MutationObserver(function () {
    window.requestAnimationFrame(function () { translateSwagger(document.getElementById('swagger-ui')) })
  })
  swaggerObserver.observe(document.getElementById('swagger-ui'), { childList: true, subtree: true })

  const contractPromise = fetch(CONTRACT_URL, { headers: { Accept: 'application/json' } })
    .then(function (response) { if (!response.ok) throw new Error('HTTP ' + response.status); return response.json() })
    .then(function (spec) {
      contract = spec; buildOperationIndex(spec); renderModels(spec); renderExamples(spec); renderContract(spec); return spec
    })
    .catch(function (error) {
      const message = 'Não foi possível carregar o contrato de Beneficiários: ' + error.message
      document.getElementById('examples-grid').innerHTML = '<p class="contract-error">' + escapeHtml(message) + '</p>'
      document.getElementById('contract-json').textContent = message
      const errorElement = document.getElementById('contract-error'); errorElement.hidden = false; errorElement.textContent = message
      throw error
    })

  window.ui = SwaggerUIBundle({
    url: CONTRACT_URL,
    dom_id: '#swagger-ui',
    deepLinking: false,
    displayRequestDuration: true,
    docExpansion: 'none',
    filter: true,
    operationsSorter: 'alpha',
    tagsSorter: 'alpha',
    tryItOutEnabled: true,
    persistAuthorization: false,
    defaultModelsExpandDepth: -1,
    defaultModelExpandDepth: 2,
    syntaxHighlight: { activate: true, theme: 'agate' },
    presets: [SwaggerUIBundle.presets.apis],
    layout: 'BaseLayout',
    onComplete: enhanceSwagger
  })

  const sectionObserver = new IntersectionObserver(function (entries) {
    if (Date.now() < navigationLockUntil) return
    const visible = entries.filter(function (entry) { return entry.isIntersecting }).sort(function (a, b) { return b.intersectionRatio - a.intersectionRatio })[0]
    if (!visible) return
    const link = document.querySelector('[data-section-link="' + visible.target.id + '"]')
    if (link) markActive(link)
  }, { rootMargin: '-90px 0px -65% 0px', threshold: [0.05, 0.2] })
  document.querySelectorAll('.portal-target').forEach(function (section) { sectionObserver.observe(section) })
})()
