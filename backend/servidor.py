# Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
"""WebService mínimo do Desvia da Bomba (somente biblioteca padrão).

Rotas:
  POST /partidas  -> registra uma partida (JSON) e devolve 201 com o objeto + id
  GET  /partidas  -> devolve a lista (JSON) de todas as partidas registradas
  GET  /health    -> {"status": "ok"} (verificação de disponibilidade)
  GET  /ranking   -> ranking; parâmetros (query string):
        tipo        melhores (padrão) | jogadores | total | media | recentes | duracao
        dificuldade FACIL | NORMAL | DIFICIL   (filtra)
        tempoLimite tempo configurado, em segundos (filtra)
        limite      máximo de linhas (padrão 10, máx. 100)

Uso: python3 servidor.py [porta]      (padrão: 8000)
"""
import json
import os
import sys
import threading
from urllib.parse import parse_qs, urlsplit
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

ARQUIVO_PADRAO = os.path.join(os.path.dirname(os.path.abspath(__file__)), "partidas.json")

# campo -> (tipo aceito, aceita vazio?)
CAMPOS = {
    "jogador": str,
    "data": str,
    "pontuacao": int,
    "duracao": int,
    "novoRecorde": bool,
}

# campos opcionais (clientes antigos não os enviam): campo -> (tipo, padrão)
OPCIONAIS = {
    "dificuldade": (str, "NORMAL"),
    "tempoLimite": (int, 60),
}
DIFICULDADES = ("FACIL", "NORMAL", "DIFICIL")
TIPOS_RANKING = ("melhores", "jogadores", "total", "media", "recentes", "duracao")


def validar(corpo):
    """Retorna None se válido, ou a mensagem de erro."""
    if not isinstance(corpo, dict):
        return "O corpo deve ser um objeto JSON"
    for campo, tipo in CAMPOS.items():
        if campo not in corpo:
            return "Campo obrigatório ausente: %s" % campo
        valor = corpo[campo]
        # bool é subclasse de int em Python; não aceitar True como número
        if tipo is int and (isinstance(valor, bool) or not isinstance(valor, int)):
            return "Campo %s deve ser inteiro" % campo
        if tipo is not int and not isinstance(valor, tipo):
            return "Campo %s deve ser %s" % (campo, "texto" if tipo is str else "booleano")
    for campo, (tipo, _) in OPCIONAIS.items():
        if campo in corpo:
            valor = corpo[campo]
            if tipo is int and (isinstance(valor, bool) or not isinstance(valor, int)):
                return "Campo %s deve ser inteiro" % campo
            if tipo is str and not isinstance(valor, str):
                return "Campo %s deve ser texto" % campo
    if str(corpo.get("dificuldade", "NORMAL")).upper() not in DIFICULDADES:
        return "dificuldade deve ser uma de: %s" % ", ".join(DIFICULDADES)
    if corpo.get("tempoLimite", 60) <= 0:
        return "tempoLimite deve ser > 0"
    if not corpo["jogador"].strip():
        return "Campo jogador não pode ser vazio"
    if corpo["pontuacao"] < 0 or corpo["duracao"] < 0:
        return "pontuacao e duracao devem ser >= 0"
    return None


class Armazenamento:
    def __init__(self, arquivo):
        self.arquivo = arquivo
        self.lock = threading.Lock()

    def listar(self):
        try:
            with open(self.arquivo, encoding="utf-8") as f:
                dados = json.load(f)
            return dados if isinstance(dados, list) else []
        except (OSError, ValueError):
            return []

    def adicionar(self, corpo):
        with self.lock:
            partidas = self.listar()
            proximo = max((p.get("id", 0) for p in partidas if isinstance(p, dict)), default=0) + 1
            partida = {"id": proximo}
            partida.update({campo: corpo[campo] for campo in CAMPOS})
            partida["dificuldade"] = str(corpo.get("dificuldade", "NORMAL")).upper()
            partida["tempoLimite"] = corpo.get("tempoLimite", 60)
            partidas.append(partida)
            with open(self.arquivo, "w", encoding="utf-8") as f:
                json.dump(partidas, f, ensure_ascii=False, indent=2)
            return partida


def _normalizar(p):
    """Partidas antigas (sem os campos opcionais) assumem os valores padrão."""
    q = dict(p)
    for campo, (_, padrao) in OPCIONAIS.items():
        q.setdefault(campo, padrao)
    return q


def montar_ranking(partidas, consulta):
    """Retorna (lista, None) ou (None, mensagem de erro). `consulta` é o dict de parse_qs."""
    def param(nome, padrao=None):
        return consulta.get(nome, [padrao])[0]

    tipo = param("tipo", "melhores")
    if tipo not in TIPOS_RANKING:
        return None, "tipo deve ser um de: %s" % ", ".join(TIPOS_RANKING)
    try:
        limite = int(param("limite", 10))
    except ValueError:
        return None, "limite deve ser inteiro"
    if limite < 1:
        return None, "limite deve ser >= 1"
    limite = min(limite, 100)

    lista = [_normalizar(p) for p in partidas if isinstance(p, dict)]
    dif = param("dificuldade")
    if dif is not None:
        if dif.upper() not in DIFICULDADES:
            return None, "dificuldade deve ser uma de: %s" % ", ".join(DIFICULDADES)
        lista = [p for p in lista if p["dificuldade"] == dif.upper()]
    tempo = param("tempoLimite")
    if tempo is not None:
        try:
            tempo = int(tempo)
        except ValueError:
            return None, "tempoLimite deve ser inteiro"
        lista = [p for p in lista if p["tempoLimite"] == tempo]

    if tipo == "melhores":
        lista.sort(key=lambda p: (-p["pontuacao"], p["data"]))
    elif tipo == "recentes":
        lista.sort(key=lambda p: (p["data"], p["id"]), reverse=True)
    elif tipo == "duracao":  # partidas mais longas sobrevividas
        lista.sort(key=lambda p: (-p["duracao"], -p["pontuacao"]))
    else:  # agregados por jogador
        grupos = {}
        for p in lista:
            grupos.setdefault(p["jogador"], []).append(p["pontuacao"])
        linhas = [{"jogador": j, "partidas": len(v), "melhor": max(v), "total": sum(v),
                   "media": round(sum(v) / len(v), 1)} for j, v in grupos.items()]
        chave = {"jogadores": "melhor", "total": "total", "media": "media"}[tipo]
        linhas.sort(key=lambda l: (-l[chave], l["jogador"]))
        lista = linhas
    return lista[:limite], None


def criar_servidor(porta, arquivo=ARQUIVO_PADRAO, silencioso=False):
    armazenamento = Armazenamento(arquivo)

    class Handler(BaseHTTPRequestHandler):
        def log_message(self, formato, *args):
            pass  # log próprio abaixo

        def _log(self, texto):
            if not silencioso:
                print(texto, flush=True)

        def _responder(self, status, objeto):
            corpo = json.dumps(objeto, ensure_ascii=False).encode("utf-8")
            self.send_response(status)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(corpo)))
            self.end_headers()
            self.wfile.write(corpo)
            self._log("  <- %d %s" % (status, corpo.decode("utf-8")))

        def do_GET(self):
            self._log("-> GET %s" % self.path)
            url = urlsplit(self.path)
            rota = url.path.rstrip("/")
            if rota == "/partidas":
                self._responder(200, armazenamento.listar())
            elif rota == "/health":
                self._responder(200, {"status": "ok"})
            elif rota == "/ranking":
                lista, erro = montar_ranking(armazenamento.listar(), parse_qs(url.query))
                if erro:
                    self._responder(400, {"erro": erro})
                else:
                    self._responder(200, lista)
            else:
                self._responder(404, {"erro": "Rota não encontrada"})

        def do_POST(self):
            self._log("-> POST %s" % self.path)
            if urlsplit(self.path).path.rstrip("/") != "/partidas":
                self._responder(404, {"erro": "Rota não encontrada"})
                return
            try:
                tamanho = int(self.headers.get("Content-Length", 0))
                bruto = self.rfile.read(tamanho)
                self._log("  corpo: %s" % bruto.decode("utf-8", "replace"))
                corpo = json.loads(bruto.decode("utf-8"))
            except (ValueError, UnicodeDecodeError):
                self._responder(400, {"erro": "JSON inválido"})
                return
            erro = validar(corpo)
            if erro:
                self._responder(400, {"erro": erro})
                return
            self._responder(201, armazenamento.adicionar(corpo))

    return ThreadingHTTPServer(("0.0.0.0", porta), Handler)


if __name__ == "__main__":
    porta = int(sys.argv[1]) if len(sys.argv) > 1 else 8000
    servidor = criar_servidor(porta)
    print("Desvia da Bomba — WebService em http://0.0.0.0:%d/partidas (Ctrl+C para parar)" % porta)
    try:
        servidor.serve_forever()
    except KeyboardInterrupt:
        print("\nEncerrado.")
