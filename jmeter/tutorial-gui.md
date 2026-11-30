# Tutorial JMeter (GUI) — TP3 Assistente

Abrir o plano completo, ajustar `gatewayHost`, olhar os **Sumários**, depois Chaos / kill.

---

## 0. Pré-requisitos

1. EC2 com Gateway + Coordenador + ms-ia (**stub**) + Lambda.
2. Smoke:

```powershell
curl -Method POST http://<EIP>:8080/ms-coordenador/api/assistant/chat `
  -ContentType "application/json" `
  -Body '{"conversationId":"gui-1","message":"oi"}'
```

Resposta com `STUB`.

3. Plugins jp@gc: **Transactions per Second**, **Response Times Over Time**.

---

## 1. Abrir o plano

1. **File → Open…** → `carga-completa.jmx`
2. Árvore:

```text
TP3 — Chat + Plano (completo)
 ├── 1 — Chat stub
 │    ├── POST …/chat + STUB + HTTP 200
 │    ├── Sumário Chat + Árvore Chat
 ├── 2 — Plano Lambda
 │    ├── POST …/plano + paginasPorDia + HTTP 200
 │    ├── Sumário Plano + Árvore Plano
 ├── jp@gc - Transactions per Second
 └── jp@gc - Response Times Over Time
```

---

## 2. Variáveis

| Name | Value |
|------|--------|
| `gatewayHost` | `77.114.59.85` (EIP; ou `127.0.0.1` com túnel) |
| `users` | `8` |
| `ramp` | `5` |
| `duration` | `60` |

---

## 3. Saudável → Chaos → CB

1. Stub ON, Chaos OFF → **Start** → Error ≈ 0.
2. Chaos ON → Clear → Start → Error sobe no Sumário Chat.
3. Chaos OFF. Desabilitar assertion **STUB**. Parar `ms-ia` → chat ainda 200 (fallback).
4. Subir `ms-ia`, reabilitar STUB.

---

## 4. Knee / Usable

Preencher [`knee-usable-template.csv`](knee-usable-template.csv) com degraus de `users` (stub, Chaos OFF).
