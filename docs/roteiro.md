# Roteiro do vídeo — Desvia da Bomba

**Autor:** João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
**Narração:** voz clonada `joaoclone` (ElevenLabs, pt-BR)
**Duração:** 5 min 46 s

Este arquivo contém exatamente o texto narrado. A transcrição oficial é gerada a partir dele.

---

## Bloco 1 — Abertura

Este é o Desvia da Bomba: um jogo Android em Java e XML, com um WebService próprio em Python. Eu sou João Pedro Guimarães de Morais e Silva, matrícula 20251012000740. Nos próximos minutos, eu mostro o jogo, a arquitetura e a integração HTTP por dentro.

## Bloco 2 — O jogo

Frutas e bombas caem do alto da tela. Cada fruta vale dez pontos; a fruta dourada, mais rara, vale trinta. Tocar numa bomba custa uma das três vidas, e deixar um item cair não penaliza. A partida dura o tempo escolhido — aqui, trinta segundos no modo Fácil — e termina quando o tempo acaba ou as vidas zeram. A tela inicial escolhe o tempo, a dificuldade e o apelido; o recorde fica salvo em SharedPreferences e aparece no topo. Conforme a pontuação sobe, os itens caem mais rápido, aparecem com mais frequência e a chance de bomba cresce: no Fácil, de dez até trinta e cinco por cento. O HUD pulsa a cada ponto, e a tela treme e pisca em vermelho quando uma bomba é tocada.

## Bloco 3 — Arquitetura

O projeto separa três camadas. A camada de aplicativo reúne as telas em Java e XML, as regras puras em JogoRegras e a persistência local do recorde em SharedPreferences. A GameActivity controla o timer com CountDownTimer e anima cada item com ObjectAnimator; o HistoricoActivity usa um RecyclerView com o PartidaAdapter. A classe Partida converte o modelo para JSON e de volta, e a Ranking decide o tipo de consulta e as medalhas. A camada de rede é o ApiClient: ele usa HttpURLConnection e org.json, sem bibliotecas externas, e executa cada chamada numa thread de fundo; o resultado volta para a thread principal. A camada de serviço é o servidor.py, que usa apenas a biblioteca padrão do Python. Ele valida o JSON, aplica o ranking e grava as partidas em partidas.json. A regra de ouro é manter a lógica que não depende do Android isolada, para testá-la diretamente na JVM.

## Bloco 4 — Partida completa

Vou jogar uma partida completa. A tela inicial mostra o recorde e as opções. Depois da contagem regressiva, a partida começa; no topo ficam pontos, tempo, vidas e a barra de progresso. Cada fruta tocada soma pontos e dispara som, animação e feedback tátil; as bombas custam uma vida. O modo Fácil começa com dez por cento de chance de bomba e chega a trinta e cinco; a cada ponto, o intervalo entre itens cai e a velocidade de queda aumenta. No fim, o diálogo mostra a pontuação, avisa que é um novo recorde e confirma o envio ao servidor: "Partida registrada no servidor".

## Bloco 5 — Registro e histórico

Depois da partida, o registro aparece no histórico. A tela abre com as melhores partidas, com medalhas para o top três, e oferece seis tipos de consulta: melhores partidas, melhor por jogador, pontos acumulados, média, mais longas e recentes. Também é possível filtrar por dificuldade. Aqui, Recentes com o filtro Fácil mostra a partida que acabei de jogar em primeiro lugar. A consulta vira um GET /ranking com tipo, limite e dificuldade; o servidor filtra, ordena e devolve um array JSON, e o RecyclerView exibe o resultado. A tela também trata carregando, lista vazia e erro de conexão.

## Bloco 6 — Integração com o WebService

O WebService é um servidor HTTP em Python. Ao terminar a partida, o app envia POST /partidas com jogador, data, pontuação, duração, novoRecorde, dificuldade e tempoLimite. O servidor valida os campos, grava no partidas.json e responde 201 com o mesmo objeto acrescido de id. Antes de enviar, o app grava o recorde localmente; se a rede falhar, o recorde continua salvo e o diálogo avisa. O campo novoRecorde indica se aquela partida superou o recorde anterior. Este é o log real do servidor e, abaixo, a mesma chamada no Logcat do app, com a tag API. Para o histórico, o app usa GET /ranking: o servidor filtra por dificuldade, ordena pelo tipo pedido e devolve um array JSON. Também existem GET /partidas, para inspeção, e GET /health. Erros de validação retornam 400 com uma mensagem em JSON.

## Bloco 7 — Implementação e testes

A implementação tem dezenove testes JUnit para regras, modelo, JSON e formatação, e dezessete testes do servidor. Eles cobrem a curva de dificuldade, o sorteio, o parse do ranking e a formatação de datas. As decisões principais foram: lógica independente do Android, HTTP e JSON sem bibliotecas externas, recorde local preservado e falha de rede tratada sem perder a partida. O APK está na release, junto com este vídeo e a transcrição. O código e as instruções de execução estão no GitHub.

## Bloco 8 — Fechamento

O código, o APK e a transcrição estão na release. Obrigado.
