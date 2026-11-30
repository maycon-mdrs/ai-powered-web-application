# Roteiro de vídeo — demonstrações (backup da banca)

Vídeo **sem narração**: só tela + legendas/overlays curtos. Serve de backup se a demo ao vivo falhar.

**Alvo:** EIP da EC2 TP3 (tabela em `ambiente-aws.md`)  
**Duração alvo:** ~12–15 min (pode cortar cenas 00 e 14 se precisar)

---

## Antes de gravar (checklist silencioso)

```text
[ ] EC2 ligada; docker ps com vault, eureka×2, config, gateway, coord×2, ms-ia, zipkin, prometheus, grafana
[ ] AI_STUB=false; Vault com GEMINI_API_KEY (não abrir o valor na gravação)
[ ] Chaos Monkey disabled nos dois coordenadores
[ ] ms-coordenador-b UP
[ ] Postman/Insomnia OU terminal PowerShell preparado
[ ] Resolução 1920×1080; zoom 125–150% nos browsers
[ ] Overlay de texto: fonte grande, 1 linha, ~3–5 s na tela
```

**Layout sugerido:** browser em abas numeradas + 1 terminal SSH à direita (só quando precisar de `docker`).

---

## Legendas (padrão)

Use texto curto no canto superior, tipo:

| Overlay | Exemplo |
|---------|---------|
| Título da cena | `02 · Eureka cluster` |
| Resultado | `✓ 2× MS-COORDENADOR UP` |
| Ação | `docker stop ms-coordenador-b` |

Não mostre chaves, tokens nem `.env`.

---

## Cenas

### 00 · Abertura (15 s)

1. Overlay: `TP3 — Assistente de livros · backup de demos`
2. Overlay: `EC2 + Docker Compose + Lambda AWS`
3. Abrir Eureka `:8761` por 3 s → corte.

---

### 01 · Eureka em cluster (45 s)

| Passo | Tela | Overlay |
|-------|------|---------|
| 1 | `:8761` | `Eureka peer 1 · :8761` |
| 2 | Apps: `EUREKA-SERVER`, `API-GATEWAY`, `MS-COORDENADOR`×2, `MS-IA` | `Cluster + 2 coordenadores` |
| 3 | Abrir `:8762` | `Peer 2 · :8762` |
| 4 | Terminal: `docker stop ms-coordenador-b` | `Kill réplica B` |
| 5 | Refresh Eureka → some `ms-coordenador-b` | `Réplica some do registry` |
| 6 | `docker start ms-coordenador-b` → volta | `Réplica restaura` |

---

### 02 · API Gateway dinâmico (30 s)

1. Overlay: `Gateway só dinâmico · discovery.locator`
2. Mostrar no editor (ou GitHub) trecho `spring.cloud.gateway.discovery.locator.enabled=true` — 5 s.
3. Postman/curl **chat** via `:8080/ms-coordenador/api/assistant/chat` → 200.
4. Overlay: `Rota /ms-coordenador/** resolvida pelo Eureka`

Body chat:

```json
{"conversationId":"video-1","message":"Quero ficcao cientifica curta"}
```

---

### 03 · GraphQL (MS-IA) (40 s)

1. Abrir GraphiQL em `:8082/graphiql`
2. Overlay: `GraphiQL · mutation askBookAssistant`
3. Executar:

```graphql
mutation {
  askBookAssistant(conversationId: "video-gql", message: "Indique um livro curto de sci-fi") {
    conversationId
    response
  }
}
```

4. Destacar JSON de resposta (sem scroll longo). Overlay: `Gateway → MS1 → GraphQL MS-IA`

---

### 04 · Spring AI · Memory (50 s)

Mesmo `conversationId` em **duas** chamadas via Gateway:

1. Turno 1: `"Meu nome e Ana e gosto de cyberpunk"`
2. Overlay: `Memory · conversationId=video-mem`
3. Turno 2: `"Qual meu nome e o genero que citei?"`
4. Resposta deve citar Ana / cyberpunk. Overlay: `✓ Memória de conversa`

---

### 05 · RAG + MCP (Open Library) (50 s)

1. Chat: `"Quero ficcao cientifica curta"` (LLM real).
2. Overlay: `RAG searchGenreDocuments + MCP Open Library`
3. Mostrar na resposta menção a livros/autores reais (scroll curto).
4. Opcional: no Zipkin, abrir span do chat e apontar tools — sem zoom em secrets.

---

### 06 · Lambda · plano de leitura (40 s)

```http
POST http://<EIP>:8080/ms-coordenador/api/assistant/plano
Content-Type: application/json

{"titulo":"Neuromancer","autor":"William Gibson","paginasEstimadas":271,"diasDisponiveis":14}
```

1. Overlay: `HTTP Interface → Lambda Function URL`
2. Destacar `paginasPorDia` / `checklist`.
3. Abrir Zipkin `:9411` → buscar trace recente → Gateway → coordenador → Lambda.  
   Overlay: `Trace distribuído · Zipkin`

---

### 07 · Vault (25 s)

1. Abrir Vault UI `:8200` (não ler o valor da key na tela).
2. Navegar até path `secret/ms-ia`.
3. Overlay: `Segredos LLM só no Vault · fora do Git`
4. Fechar antes de qualquer valor aparecer em claro.

---

### 08 · Config Server dinâmico · stub (60 s)

**Preparar no Git antes** (ou ter commit pronto para reverter):

1. Overlay: `Config Git → Config Server → refresh`
2. Mostrar `config-repo/ms-ia.yml` com `ai.stub: true` (GitHub ou editor) → push (já feito).
3. Terminal (na EC2):

```bash
curl -X POST http://127.0.0.1:8082/actuator/refresh
```

4. Chat via Gateway → resposta com `[STUB]…`. Overlay: `Stub ON · sem chamar LLM`
5. Reverter `ai.stub: false` + refresh de novo → chat real. Overlay: `Stub OFF · LLM volta`

> Se não quiser push ao vivo no vídeo: mostre o YAML + um refresh já aplicado e o efeito no chat; depois o refresh inverso.

---

### 09 · Rate limit no Gateway (45 s)

1. Overlay: `Rate limit servidor · HTTP 429`
2. (Opcional) refresh gateway após baixar `per-second` no Config.
3. Disparar ~10–15 POSTs rápidos no chat (script ou Postman runner).
4. Destacar resposta **429**. Overlay: `Gateway protege o backend`

Restaurar limite alto / disable burst antes da próxima cena.

---

### 10 · JMeter saudável (60 s)

1. Abrir `jmeter/carga-completa.jmx` — `gatewayHost=<EIP>`, `users=8`.
2. Overlay: `JMeter · users=8 · Chaos OFF`
3. Start → **Sumário Chat** e **Sumário Plano** com Error % ≈ 0.
4. Freeze no Sumário. Overlay: `Usable capacity · Error ≈ 0`

---

### 11 · Chaos Monkey (50 s)

1. Terminal (na EC2):

```bash
curl -X POST http://127.0.0.1:8081/actuator/chaosmonkey/enable
curl -X POST http://127.0.0.1:8083/actuator/chaosmonkey/enable
```

2. Overlay: `Chaos Monkey ON`
3. Rodar de novo JMeter (ou 20 curls) → erros / latência sobem. Overlay: `Erros sobem`
4. Disable + overlay: `Chaos OFF · erros caem`

```bash
curl -X POST http://127.0.0.1:8081/actuator/chaosmonkey/disable
curl -X POST http://127.0.0.1:8083/actuator/chaosmonkey/disable
```

---

### 12 · Circuit Breaker + Fallback (70 s)

1. Abrir lado a lado: Actuator `:8081/actuator/circuitbreakers` + Grafana `:3000` (dashboard TP3).
2. Overlay: `CB CLOSED`
3. Terminal: `docker stop ms-ia`
4. Chat via Gateway → mensagem de **fallback** (indisponível…). Overlay: `Fallback Resilience4j`
5. Refresh Actuator → CB **OPEN**. Overlay: `Circuit Breaker OPEN`
6. `docker start ms-ia` → esperar UP → chat volta. Overlay: `CB recupera · serviço UP`

---

### 13 · Observabilidade (30 s)

1. Grafana Overview — 5 s.
2. Prometheus `:9090/targets` — todos UP — 5 s.
3. Zipkin com 1–2 traces — 10 s.
4. Overlay: `Prometheus · Grafana · Zipkin`

---

### 14 · Encerramento (15 s)

Overlay final:

```text
Backup de demos TP3
Eureka · Gateway · Config · GraphQL · Vault
Lambda · Zipkin · JMeter · Chaos · CB
Spring AI · RAG · MCP Open Library
```

Freeze 5 s → fade out.

---

## Ordem de gravação (para não quebrar o ambiente)

Grave nesta sequência **na prática** (restaura entre blocos):

1. Eureka kill/start (01)  
2. Chat + GraphQL + Memory + RAG (02–05)  
3. Plano + Zipkin (06)  
4. Vault UI (07)  
5. Config stub on/off (08)  
6. Rate 429 + restaurar (09)  
7. JMeter saudável (10)  
8. Chaos on/off (11)  
9. CB kill ms-ia / start (12)  
10. Obs + encerramento (13–14)

Se algo falhar no meio: `docker compose --profile vault ps` e só recrie o serviço afetado — não derrube a stack inteira no vídeo.

---

## Atalhos de URL

| Serviço | Path |
|---------|------|
| Eureka 1 | `http://<EIP>:8761` |
| Eureka 2 | `http://<EIP>:8762` |
| Gateway | `http://<EIP>:8080` |
| GraphiQL | `http://<EIP>:8082/graphiql` |
| Vault | `http://<EIP>:8200` |
| Zipkin | `http://<EIP>:9411` |
| Grafana | `http://<EIP>:3000` |
| Prometheus | `http://<EIP>:9090` |
| CB Actuator | `http://<EIP>:8081/actuator/circuitbreakers` |

---

## Edição sugerida

- Cortes secos entre cenas; sem idle > 2 s.
- Zoom digital em Error %, `paginasPorDia`, estado OPEN do CB.
- Não acelerar Chaos/JMeter a ponto de não dar para ler o Sumário.
- Exportar 1080p30; arquivo único `demo-tp3-backup.mp4`.

Referência de fala ao vivo (não usar no vídeo): [09-roteiro-apresentacao-banca.md](09-roteiro-apresentacao-banca.md).
