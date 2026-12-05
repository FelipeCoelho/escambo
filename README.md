# Escambo — MVP

Plataforma de troca de serviços e produtos com moeda interna, o **Coin Unidos (CU)**. Implementa
`documento_requisito/coins_unidos` com as regras de crédito mútuo (LETS) de
`documento_requisito/economia_antiga_e_troca_de_servicos.md`.

| Projeto | Stack | Papel |
|---|---|---|
| `escambo-api/` | Java 21 · Spring Boot 4.1 · Lombok · MongoDB · **arquitetura hexagonal** | API REST `/api/v1` |
| `escambo-web/` | Angular 22 (standalone, signals, zoneless) · CSS puro · **PWA** | Portal web responsivo (membros + admin) |
| `escambo-app/` | Flutter · Material 3 · go_router · provider | App do membro (Android/iOS/Web) |

## Regras de negócio implementadas

| Regra | Onde |
|---|---|
| Opção B: saldo negativo até **−50 CU**, **−100 CU** após 5 trocas avaliadas com nota ≥ 4 | `CreditPolicy`, `WalletCalculator` |
| Saldo = **soma do livro-razão** (nunca editado à mão); disponível = saldo − reservado | `Wallet`, `LedgerRepository` |
| Contratar reserva os CU; limite checado com trava da carteira (RN06) | `TradeService.contract`, `AccountLock` |
| Liquidação atômica: 2 lançamentos que somam zero, sem criação de moeda (RN04, RN07) | `LedgerEntry.settlement` + transação |
| Mesma troca nunca liquidada duas vezes (RN05) | índice único `(tradeId, accountId)` |
| Preço copiado no aceite e imutável (RN03) | `Trade.reserve` |
| Confirmação automática 7 dias após a entrega | `Trade.autoConfirmIfExpired` + `AutoConfirmScheduler` |
| Cancelamento só quando as duas partes pedem | `Trade.requestCancel` |
| Disputa → admin decide: a favor do vendedor (liquida) ou do comprador (devolve) | `AdminService.resolveDispute` |
| Avaliação 1–5, uma por parte, nunca autoavaliação (RN14) | `Review`, índice único |
| Membro suspenso não entra, não contrata e não publica (RN12) | `IdentityService`, `TradeService`, `OfferService` |
| Quem não participa da troca recebe 404 (RN15) | `TradeService.participantTrade` |
| Auditoria: soma de todos os saldos = 0 | `GET /api/v1/admin/ledger/health` |

## Como rodar

### API

Localmente, suba o MongoDB de desenvolvimento e rode `EscamboApplication` pela IDE ou `mvn spring-boot:run`.
Sem perfil explícito, a API sobe com `dev,demo`: segredo de desenvolvimento, MongoDB em
`localhost:27018` e os dados que reproduzem o exemplo da seção 2 do documento (semeados só com o banco vazio).

```bash
cd escambo-api
docker compose -f docker-compose.dev.yml up -d   # Mongo replica set rs0, sem senha, só 127.0.0.1:27018
mvn spring-boot:run
```

- MongoDB Compass: `mongodb://localhost:27018/?directConnection=true` (banco `escambo`).
- Sem Docker: `SPRING_PROFILES_ACTIVE=dev,inmemory,demo` usa os adaptadores em memória (dados somem ao reiniciar).
- Zerar o banco de desenvolvimento: `docker compose -f docker-compose.dev.yml down -v`.

Em produção o perfil é sempre `prod` (definido no Dockerfile e no compose). Sem `ESCAMBO_JWT_SECRET`, a API
se recusa a subir, de propósito.

Com MongoDB (replica set de nó único, necessário para as transações):

```bash
cd escambo-api
cp .env.example .env   # troque TODOS os valores
docker compose up -d
```

- Swagger: <http://localhost:8080/swagger-ui.html>
- Contas demo (senha `Troca2026demo`): `joao@`, `maria@`, `ana@`, `pedro@`, `admin@escambo.local`

### Portal web

```bash
cd escambo-web
npm install
npm start              # http://localhost:4200
```

### App Flutter

O repositório traz `lib/` e `test/`. Gere as pastas de plataforma uma única vez:

```bash
cd escambo-app
flutter create . --platforms=android,ios,web --project-name escambo_app
flutter pub get
flutter test
flutter run -d chrome --web-port 5200                                    # web (CORS liberado)
flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080/api/v1       # emulador Android
```

## CORS

Configuração central em `SecurityConfig.corsConfigurationSource`:

- **Origens em produção:** lista explícita em `ESCAMBO_CORS_ALLOWED_ORIGINS`.
- **Origens em desenvolvimento (perfil `dev`):** `http://localhost:[*]` e `http://127.0.0.1:[*]`, ou seja, a
  máquina local em qualquer porta. O `ng serve` e o `flutter run -d chrome` escolhem porta aleatória quando a
  padrão está ocupada.
- **Métodos:** `GET, POST, PUT, PATCH, OPTIONS`.
- **Headers:** `Authorization, Content-Type`.
- **Credenciais:** `allowCredentials=false`, porque a autenticação usa Bearer, sem cookies. Nunca `*`.

Em produção, o portal chama `/api/v1` na mesma origem (proxy reverso).

## Pendências

- Verificação de telefone contra contas falsas (riscos, seção 12): ainda não há envio de SMS.
- Upload de fotos de oferta e perfil: hoje só existe um campo de URL na API.
- Notificações por WhatsApp/e-mail.
- Login por telefone: o MVP entra só por e-mail.
- Estorno de troca concluída via lançamento compensatório (RN08): o livro-razão já é só de inclusão, mas falta o fluxo de admin.
- Revisão jurídica e tributária antes de escalar (permuta e moeda social têm regras próprias no Brasil).
