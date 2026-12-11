# Roteiro do vídeo — Desvia da Bomba

**Autor:** João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
**Duração alvo:** 5 a 6 minutos
**Narração:** voz ElevenLabs (pt-BR)

Este arquivo contém exatamente o texto narrado. A transcrição oficial é gerada a partir dele.

---

## Bloco 0 — Abertura (tela de título)

Olá. Eu sou João Pedro Guimarães de Morais e Silva, matrícula 20251012000740. Este é o Desvia da Bomba, meu trabalho final de Desenvolvimento Mobile: um jogo Android em Java e XML, integrado a um WebService próprio em Python. Neste vídeo eu apresento as regras, demonstro uma partida completa, mostro o registro e a consulta do histórico, e explico a integração HTTP com JSON e os principais pontos da implementação.

## Bloco 1 — Regras e funcionalidades

O objetivo é simples: frutas e bombas caem do alto da tela, e o jogador deve tocar apenas nas frutas. Cada fruta vale dez pontos; a fruta dourada, mais rara e brilhante, vale trinta. Tocar numa bomba custa uma das três vidas, e deixar qualquer item cair não gera penalidade. A partida dura o tempo escolhido — nesta demonstração, trinta segundos — e também termina se as vidas acabarem. Conforme a pontuação sobe, a dificuldade aumenta: os itens caem mais rápido, aparecem com mais frequência e a chance de bomba sobe de vinte até quarenta e cinco por cento. Na tela inicial, o jogador escolhe o tempo, a dificuldade e o apelido, e vê o recorde salvo no próprio aparelho. Também é possível desistir a qualquer momento, com confirmação.

## Bloco 2 — Arquitetura e implementação

O projeto separa interface, regras e rede. A MainActivity cuida da tela inicial; a GameActivity controla a partida, o timer, a geração dos itens e as animações; a HistoricoActivity consulta o servidor e exibe o ranking num RecyclerView, com o PartidaAdapter. A classe JogoRegras concentra pontuação, tempos e sorteio sem depender do Android, o que permite testá-la diretamente na JVM. O acesso à rede fica no ApiClient, que usa HttpURLConnection e org.json, sem bibliotecas externas: cada requisição roda numa thread de fundo e o resultado volta para a thread principal. O recorde e o apelido ficam em SharedPreferences, então o jogo continua funcionando mesmo sem o servidor. No backend, o servidor.py usa apenas a biblioteca padrão do Python e persiste as partidas num arquivo JSON.

## Bloco 3 — Partida completa

Vou jogar uma partida completa. A tela inicial mostra o recorde e as opções; estou com trinta segundos no modo Fácil. Depois da contagem regressiva, a partida começa. No topo ficam a pontuação, o tempo restante, as vidas e a barra de progresso. Cada toque numa fruta soma dez pontos e dispara som, animação e feedback visual. As bombas devem ser evitadas. Quando o tempo chega a zero, o jogo termina, mostra a pontuação, avisa que é um novo recorde e confirma o envio ao servidor: "Partida registrada no servidor".

## Bloco 4 — Registro e histórico

O registro aparece no histórico. A tela abre com as melhores partidas, e as três primeiras posições recebem medalhas de ouro, prata e bronze. Também oferece seis tipos de consulta: melhor por jogador, pontos acumulados, média, mais longas, recentes, além das melhores partidas. É possível filtrar por dificuldade. Aqui, Recentes com o filtro Fácil mostra a partida que acabei de jogar em primeiro lugar, porque a data é a mais nova. A lista é um RecyclerView e existem estados de carregamento, lista vazia e erro de conexão.

## Bloco 5 — Integração com o WebService

O WebService é um servidor HTTP em Python. Ao terminar a partida, o app envia POST /partidas com este JSON: jogador, data, pontuação, duração, novoRecorde, dificuldade e tempoLimite. O servidor valida os campos, grava no partidas.json e responde 201 com o mesmo objeto acrescido de id. Este é o log real do servidor durante a partida: o corpo recebido e a resposta 201. No Logcat do app, a tag API mostra a mesma chamada: o método, a URL, o corpo enviado e o JSON recebido. Para o histórico, o app usa GET /ranking com tipo, limite e, opcionalmente, dificuldade; o servidor filtra, ordena e devolve um array JSON, que o app converte em linhas do ranking. Também existem GET /partidas, que devolve todas as partidas, e GET /health. Erros de validação retornam 400 com uma mensagem em JSON.

## Bloco 6 — Demonstração com curl

Para mostrar o JSON completo, eu repito a chamada com curl. O POST devolve 201 Created com o id gerado; o GET /ranking devolve o array ordenado, com os mesmos campos que o aplicativo consome. É o mesmo contrato, visto de fora do app.

## Bloco 7 — Testes e encerramento

A implementação tem dezenove testes JUnit para regras, JSON e formatação, e dezessete testes do servidor. O APK está no repositório e na release, junto com este vídeo e a transcrição. As decisões principais foram manter a lógica independente do Android, usar HTTP e JSON sem bibliotecas externas, persistir o recorde localmente e tratar falha de rede sem perder a partida. O código, o README e as instruções de execução estão no GitHub. Obrigado.
