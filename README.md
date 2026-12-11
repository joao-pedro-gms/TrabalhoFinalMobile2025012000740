# 💣 Desvia da Bomba

Jogo Android em **Java + XML** com **WebService próprio em Python** (JSON via HTTP).
Trabalho final da disciplina de Desenvolvimento Mobile.

**Autor:** João Pedro Guimarães de Morais e Silva — **Matrícula:** 20251012000740

---

## 📦 Entrega

| Item | Onde está |
|------|-----------|
| Projeto Android Studio | este repositório (abra a pasta raiz; `gradlew` e o wrapper estão versionados) |
| APK funcional | [Release pública](https://github.com/joao-pedro-gms/TrabalhoFinalMobile2025012000740/releases/latest) — `desvia-da-bomba.apk` |
| Vídeo de apresentação | [Release pública](https://github.com/joao-pedro-gms/TrabalhoFinalMobile2025012000740/releases/latest) — `desvia-da-bomba-apresentacao.mp4` (5 min 46 s) |
| Transcrição do vídeo | [`docs/transcricao.pdf`](docs/transcricao.pdf) e [`docs/transcricao.txt`](docs/transcricao.txt) |
| Roteiro da narração | [`docs/roteiro.md`](docs/roteiro.md) |

---

## 1. Como jogar

Frutas e bombas caem do alto da tela. Seja rápido e **toque só nas frutas**.

| Item | O que acontece ao tocar |
|------|-------------------------|
| 🍎🍌🍇🍉🍊🍓🍍🍒 Fruta | **+10 pontos** |
| 🍋 Fruta dourada (rara, brilha) | **+30 pontos** |
| 💣 Bomba | **−1 vida** (a tela treme e pisca em vermelho) |
| Item que cai sem ser tocado | some, **sem penalidade** |

- Você começa com **3 vidas** e tem **60 segundos**.
- A partida termina quando o **tempo acaba** ou as **vidas zeram**.
- A dificuldade sobe com a pontuação: os itens caem mais rápido, aparecem com mais frequência e a chance de vir bomba aumenta (Fácil: 10% → 35%; Normal: 20% → 45%; Difícil: 30% → 55%).
- É possível **desistir** durante a partida (com confirmação). O jogo pausa enquanto a confirmação está aberta, e uma partida abandonada **não é registrada**.
- Ao final, um `AlertDialog` mostra a pontuação, avisa se foi **novo recorde** e oferece **Jogar novamente** ou **Início**.

## 2. Funcionalidades (requisitos do enunciado)

| Requisito | Onde está |
|-----------|-----------|
| Tela inicial com identidade visual, recorde, botões Nova partida / Histórico | `MainActivity`, `activity_main.xml` |
| Mecânica com desafio, pontuação em tempo real, tempo limite, feedback visual | `GameActivity`, `JogoRegras` |
| Recorde em **SharedPreferences** (persiste ao fechar o app) | `RecordeStore` (arquivo `desvia_da_bomba`, chaves `recorde` e `apelido`) |
| **AlertDialog** de fim de partida e de desistência | `GameActivity` |
| **POST** da partida ao final do jogo | `ApiClient.enviarPartida` |
| **GET** do ranking/histórico | `ApiClient.buscarRanking` |
| **Histórico de Jogadas** com **RecyclerView** alimentado por `GET /ranking`: 6 tipos de ranking, filtro por dificuldade, top 3 destacado, estados vazio/erro | `HistoricoActivity`, `PartidaAdapter`, `Ranking`, `LinhaRanking` |
| Funciona **sem o WebService**, preservando o recorde local | O recorde é gravado antes do envio; falha de rede só gera um aviso |
| Chamadas HTTP e JSON identificáveis | Logcat (tag `API`) e console do servidor |

Extras: animações nativas (queda, giro, estouro, tremida, pulso da pontuação, contagem 3-2-1), apelido do jogador, feedback tátil ao tocar na bomba.

## 3. Arquitetura

```
app/src/main/java/br/edu/desviadabomba/
├── MainActivity        tela inicial
├── GameActivity        partida (timer, spawn, animações, diálogos)
├── HistoricoActivity   consulta GET /ranking (tipo + dificuldade) e exibe a lista
├── PartidaAdapter      RecyclerView.Adapter (medalhas ouro/prata/bronze)
├── ApiClient           HttpURLConnection + thread de fundo + callbacks na UI
├── RecordeStore        SharedPreferences
├── Partida             modelo + conversão JSON
├── Ranking / LinhaRanking   tipos de ranking e linhas prontas para exibir
├── Dificuldade / Sons  níveis de jogo e efeitos sonoros
├── JogoRegras / TipoItem   pontuação e curva de dificuldade
├── Formato / Janela    utilitários (datas, insets)
backend/
├── servidor.py         WebService (somente biblioteca padrão do Python)
└── test_servidor.py    testes do servidor
```

A lógica que não depende do Android (regras, ordenação, JSON) fica em classes separadas e é coberta por testes JUnit. Nenhuma biblioteca externa de rede ou JSON é usada: apenas `HttpURLConnection` e `org.json`.

## 4. WebService

Servidor HTTP em Python que guarda as partidas em `backend/partidas.json`.

### Rotas adicionais

- `GET /health` → `200 {"status":"ok"}`.
- `GET /ranking?tipo=...` — `tipo`: `melhores` (padrão), `jogadores` (melhor por jogador), `total`, `media`, `recentes`, `duracao`. Filtros opcionais: `dificuldade` (`FACIL|NORMAL|DIFICIL`), `tempoLimite` (segundos) e `limite` (padrão 10, máx. 100).
- `POST /partidas` aceita ainda os campos opcionais `dificuldade` e `tempoLimite` (padrões `NORMAL` e `60`).

### Opções de partida e sons

Na tela inicial o jogador escolhe o **tempo** (30/60/90/120 s) e a **dificuldade** (Fácil/Normal/Difícil). Os efeitos sonoros (`res/raw/som_*.mp3`) foram gerados com a API de Sound Effects da ElevenLabs e já acompanham o projeto.

### `POST /partidas` — registra uma partida

Corpo enviado pelo app:

```json
{
  "jogador": "João",
  "data": "2026-12-09T14:30:00",
  "pontuacao": 120,
  "duracao": 60,
  "novoRecorde": true
}
```

| Campo | Tipo | Significado |
|-------|------|-------------|
| `jogador` | texto (não vazio) | apelido do jogador |
| `data` | texto `yyyy-MM-dd'T'HH:mm:ss` | data e hora da partida |
| `pontuacao` | inteiro ≥ 0 | pontos obtidos |
| `duracao` | inteiro ≥ 0 | duração em segundos |
| `novoRecorde` | booleano | se superou o recorde local |

Resposta `201 Created`: o mesmo objeto acrescido de `"id"`. Respostas `400` trazem `{"erro": "..."}` (JSON inválido, campo ausente ou tipo errado).

### `GET /partidas` — inspeção do armazenamento

Resposta `200 OK` com um array JSON de todas as partidas registradas. O aplicativo **não** usa essa rota: a tela de histórico consulta `GET /ranking`. Ela existe para inspecionar o serviço e para clientes externos (por exemplo, `curl`).

### Testando o servidor sem o app

```bash
curl -s -X POST localhost:8000/partidas -H 'Content-Type: application/json' \
  -d '{"jogador":"Teste","data":"2026-12-09T10:00:00","pontuacao":50,"duracao":60,"novoRecorde":false}'
curl -s localhost:8000/partidas
```

## 5. Como executar

### Pré-requisitos
- Android Studio (JDK embutido) e SDK com plataforma **API 37** (ou ajuste `compileSdk`/`targetSdk` em `app/build.gradle`)
- Python 3

### Passo a passo

1. **Suba o servidor** (deixe o terminal aberto, ele mostra cada requisição):
   ```bash
   cd backend
   python3 servidor.py        # porta 8000
   ```
2. **Abra a pasta do projeto no Android Studio** e rode (`Run ▶`) em um emulador. Pela linha de comando, informe o SDK:
   ```bash
   export ANDROID_HOME="$HOME/Android/Sdk"   # ajuste para o seu SDK
   JAVA_HOME=<jdk> ./gradlew assembleDebug
   ```
   O Android Studio cria o `local.properties` automaticamente; ele não é versionado.
3. No emulador, o app acessa o computador pelo endereço especial **`10.0.2.2`** (já configurado em `ApiClient.BASE_URL`).
4. Na primeira abertura, o **Android 17+** pergunta se o app pode acessar dispositivos próximos (rede local). **Permita**: sem isso o jogo funciona, mas não conversa com o servidor.

### Em um celular físico
Conecte o celular na **mesma rede Wi-Fi** do computador e troque `BASE_URL` em `ApiClient.java` pelo IP do computador, por exemplo `http://192.168.0.10:8000`. Se o firewall bloquear, libere a porta 8000.

> O tráfego é HTTP puro (`network_security_config.xml` libera cleartext) porque o servidor é local e de uso acadêmico.

## 6. Como ver as chamadas HTTP e o JSON

- **No servidor:** o terminal do `servidor.py` imprime método, rota, corpo recebido e resposta.
- **No app:** no Logcat do Android Studio, filtre pela tag **`API`**:
  ```
  D API: --> POST http://10.0.2.2:8000/partidas
  D API:     corpo: {"jogador":"João","data":"2026-12-09T14:30:00","pontuacao":120,...}
  D API: <-- 201 http://10.0.2.2:8000/partidas
  D API:     resposta: {"id": 1, "jogador": "João", ...}
  ```
  Pela linha de comando: `adb logcat -s API`.

## 7. Testes

```bash
# servidor (17 testes)
cd backend && python3 -m unittest test_servidor

# app: regras, modelo/JSON, formatação (19 testes JUnit)
JAVA_HOME=<jdk> ./gradlew testDebugUnitTest
```

## 8. Limitações conhecidas

- Partidas não enviadas por falta de conexão não são reenviadas depois (o recorde local, porém, nunca se perde).
- O servidor não tem autenticação nem banco de dados: é um serviço mínimo para fins didáticos.
- Sair da tela durante a partida (botão Home, por exemplo) descarta a partida.

## 9. Vídeo de apresentação e transcrição

O vídeo tem **5 min 46 s** e cobre, na ordem:

1. apresentação do jogo e das principais funcionalidades (regras, dificuldade e recorde local);
2. a arquitetura em três camadas, com o diagrama animado;
3. uma **partida completa de 30 s**, do início ao diálogo de fim de jogo com novo recorde;
4. o **registro e a consulta ao histórico** (Recentes + filtro Fácil), com o pipeline `GET /ranking` → JSON → `RecyclerView`;
5. a **integração com o WebService**: `POST /partidas` e `GET /ranking`, com o diagrama de sequência, os corpos JSON, o **log real do servidor** e o **Logcat** do app (tag `API`);
6. os principais aspectos da implementação e os testes.

O MP4 está na [Release pública](https://github.com/joao-pedro-gms/TrabalhoFinalMobile2025012000740/releases/latest), junto com o APK. A **transcrição completa** está em [`docs/transcricao.pdf`](docs/transcricao.pdf) e [`docs/transcricao.txt`](docs/transcricao.txt); o roteiro que originou a narração está em [`docs/roteiro.md`](docs/roteiro.md).

> O vídeo não é apenas uma gravação da execução do app: ele intercala a execução real (partida e histórico), slides explicativos, trechos de código e os logs HTTP/JSON capturados durante a própria gravação.
