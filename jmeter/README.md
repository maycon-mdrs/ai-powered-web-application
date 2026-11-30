# JMeter — TP3 Assistente de Livros (carga + resiliência)

Mesmo padrão do middleware (`middleware/jmeter`): variáveis no Test Plan, Sumário, Árvore, TPS e Response Times (plugins jp@gc).

**Sem UDP.** Só HTTP `:8080` via Gateway. Foco: stub, Chaos Monkey e Circuit Breaker.

## Plano

| Arquivo | Uso |
|---------|-----|
| [`carga-completa.jmx`](carga-completa.jmx) | **Avaliação** — Chat stub → Plano Lambda |
| [`tutorial-gui.md`](tutorial-gui.md) | Passo a passo na GUI |
| [`knee-usable-template.csv`](knee-usable-template.csv) | Tabela Knee / Usable |

### `carga-completa.jmx`

```text
TP3 — Chat + Plano (completo)
 ├── variáveis: gatewayHost, users, ramp, duration
 ├── 1 — Chat stub     → Sumário Chat + Árvore Chat
 ├── 2 — Plano Lambda  → Sumário Plano + Árvore Plano
 ├── jp@gc - Transactions per Second
 └── jp@gc - Response Times Over Time
```

Roda em sequência. Demo sem erro: **`users=8`**, stub ON, Chaos OFF.

Assertions Chat: body contém `STUB` + HTTP 200.  
Assertions Plano: body contém `paginasPorDia` + HTTP 200.

## Pré-requisitos

- JMeter 5.6+ (ex.: `C:\apache-jmeter-5.6.3`)
- Plugins **jp@gc** (Transactions per Second, Response Times Over Time)
- Stack na EC2 com **`AI_STUB=true`** no `ms-ia`
- Security Group: **8080/TCP** (+ SSH)

## Variáveis (Test Plan)

| Nome | Default | Efeito |
|------|--------:|--------|
| `gatewayHost` | `77.114.59.85` | EIP da EC2 (default). Túnel: `127.0.0.1` |
| `users` | 8 | threads (**>5** e &lt; knee) |
| `ramp` | 5 | segundos para subir |
| `duration` | 60 | segundos **por** grupo (total ≈ 2 × duration) |

```powershell
jmeter -n -t carga-completa.jmx "-JgatewayHost=77.114.59.85" "-Jusers=8" "-Jramp=5" "-Jduration=60" "-l resultados\run-completa.jtl"
```

## Como executar (GUI)

1. Abrir `carga-completa.jmx`.
2. `gatewayHost` = túnel `127.0.0.1` ou EIP.
3. Stub ON, Chaos OFF, `users=8` → Error % ≈ 0 nos dois Sumários.
4. **Start** → print Sumário Chat + Sumário Plano (+ TPS).

Detalhe: [tutorial-gui.md](tutorial-gui.md).

## Demo Chaos Monkey

1. Saudável → Error ≈ 0 (assertion STUB).
2. Ligar assaults no `ms-ia`.
3. Rodar de novo → Error % sobe no **Sumário Chat** (500 / sem STUB).
4. Desligar assaults → erros caem.

## Demo Circuit Breaker / kill

1. Na GUI, **desabilitar** a assertion `Deve conter STUB` (fallback do CB não traz STUB).
2. Manter assertion **HTTP 200**.
3. `docker compose stop ms-ia` → após abrir o CB, chat ainda **200** com texto de fallback.
4. Subir `ms-ia` → stub volta; reabilitar assertion STUB.

## Knee / Usable

Template: [`knee-usable-template.csv`](knee-usable-template.csv).

| | Chat / Plano |
|--|------------------|
| **Usable (demo)** | **8** |
| Degradação típica | medir com `users=15+` |

Ver [docs/05-observabilidade-e-carga.md](../docs/05-observabilidade-e-carga.md) e [docs/12-resultados-validacao-2026-11-26.md](../docs/12-resultados-validacao-2026-11-26.md).
