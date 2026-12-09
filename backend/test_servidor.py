# Autor: João Pedro Guimarães de Morais e Silva — matrícula 20251012000740
"""Testes do WebService do Desvia da Bomba."""
import json
import os
import tempfile
import threading
import unittest
import urllib.error
import urllib.request

from servidor import criar_servidor

PARTIDA = {
    "jogador": "Joao",
    "data": "2026-12-09T14:30:00",
    "pontuacao": 120,
    "duracao": 60,
    "novoRecorde": True,
}


class ServidorTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.arquivo = os.path.join(self.tmp.name, "partidas.json")
        self.srv = criar_servidor(0, self.arquivo, silencioso=True)
        self.base = "http://127.0.0.1:%d" % self.srv.server_address[1]
        self.thread = threading.Thread(target=self.srv.serve_forever, daemon=True)
        self.thread.start()

    def tearDown(self):
        self.srv.shutdown()
        self.srv.server_close()
        self.tmp.cleanup()

    def _req(self, metodo, caminho, corpo=None):
        dados = corpo if isinstance(corpo, bytes) else (
            json.dumps(corpo).encode() if corpo is not None else None)
        req = urllib.request.Request(self.base + caminho, data=dados, method=metodo,
                                     headers={"Content-Type": "application/json"})
        try:
            with urllib.request.urlopen(req, timeout=3) as r:
                return r.status, json.loads(r.read().decode())
        except urllib.error.HTTPError as e:
            try:
                return e.code, json.loads(e.read().decode())
            finally:
                e.close()

    def test_post_valido_retorna_201_com_id(self):
        status, corpo = self._req("POST", "/partidas", PARTIDA)
        self.assertEqual(status, 201)
        self.assertEqual(corpo["id"], 1)
        self.assertEqual(corpo["jogador"], "Joao")

    def test_post_campo_faltando_400(self):
        ruim = dict(PARTIDA)
        del ruim["pontuacao"]
        status, corpo = self._req("POST", "/partidas", ruim)
        self.assertEqual(status, 400)
        self.assertIn("erro", corpo)

    def test_post_tipo_errado_400(self):
        ruim = dict(PARTIDA, pontuacao="muitos")
        self.assertEqual(self._req("POST", "/partidas", ruim)[0], 400)
        ruim = dict(PARTIDA, novoRecorde="sim")
        self.assertEqual(self._req("POST", "/partidas", ruim)[0], 400)
        ruim = dict(PARTIDA, pontuacao=True)
        self.assertEqual(self._req("POST", "/partidas", ruim)[0], 400)

    def test_post_json_invalido_400(self):
        status, _ = self._req("POST", "/partidas", b"{isso nao e json")
        self.assertEqual(status, 400)
        status, _ = self._req("POST", "/partidas", b"[1,2]")
        self.assertEqual(status, 400)

    def test_get_lista_partidas_postadas(self):
        self._req("POST", "/partidas", PARTIDA)
        self._req("POST", "/partidas", dict(PARTIDA, jogador="Maria", pontuacao=200))
        status, corpo = self._req("GET", "/partidas")
        self.assertEqual(status, 200)
        self.assertEqual([p["jogador"] for p in corpo], ["Joao", "Maria"])
        self.assertEqual([p["id"] for p in corpo], [1, 2])

    def test_get_vazio_retorna_lista_vazia(self):
        self.assertEqual(self._req("GET", "/partidas"), (200, []))

    def test_get_arquivo_corrompido_retorna_lista_vazia(self):
        with open(self.arquivo, "w") as f:
            f.write("{{ corrompido")
        self.assertEqual(self._req("GET", "/partidas"), (200, []))

    def test_rota_desconhecida_404(self):
        self.assertEqual(self._req("GET", "/outra")[0], 404)

    def test_health_200(self):
        status, corpo = self._req("GET", "/health")
        self.assertEqual(status, 200)
        self.assertEqual(corpo, {"status": "ok"})

    def test_post_sem_opcionais_assume_padrao(self):
        _, corpo = self._req("POST", "/partidas", PARTIDA)
        self.assertEqual(corpo["dificuldade"], "NORMAL")
        self.assertEqual(corpo["tempoLimite"], 60)

    def test_post_dificuldade_invalida_400(self):
        status, _ = self._req("POST", "/partidas", dict(PARTIDA, dificuldade="IMPOSSIVEL"))
        self.assertEqual(status, 400)

    def _popular(self):
        for j, pts, dif, tl in [("Ana", 100, "FACIL", 30), ("Ana", 200, "DIFICIL", 60),
                                ("Bia", 150, "DIFICIL", 60), ("Caio", 50, "NORMAL", 90)]:
            self._req("POST", "/partidas", dict(PARTIDA, jogador=j, pontuacao=pts,
                                                dificuldade=dif, tempoLimite=tl))

    def test_ranking_melhores_padrao(self):
        self._popular()
        status, lista = self._req("GET", "/ranking")
        self.assertEqual(status, 200)
        self.assertEqual([p["pontuacao"] for p in lista], [200, 150, 100, 50])

    def test_ranking_filtra_por_dificuldade_e_limite(self):
        self._popular()
        _, lista = self._req("GET", "/ranking?dificuldade=dificil&limite=1")
        self.assertEqual(len(lista), 1)
        self.assertEqual(lista[0]["jogador"], "Ana")

    def test_ranking_filtra_por_tempo(self):
        self._popular()
        _, lista = self._req("GET", "/ranking?tempoLimite=90")
        self.assertEqual([p["jogador"] for p in lista], ["Caio"])

    def test_ranking_total_agrega_por_jogador(self):
        self._popular()
        _, lista = self._req("GET", "/ranking?tipo=total")
        self.assertEqual(lista[0]["jogador"], "Ana")
        self.assertEqual(lista[0]["total"], 300)
        self.assertEqual(lista[0]["partidas"], 2)

    def test_ranking_jogadores_e_media(self):
        self._popular()
        _, por_jogador = self._req("GET", "/ranking?tipo=jogadores")
        self.assertEqual(por_jogador[0]["melhor"], 200)
        _, media = self._req("GET", "/ranking?tipo=media")
        self.assertEqual(media[0]["jogador"], "Ana")
        self.assertEqual(media[0]["media"], 150.0)

    def test_ranking_parametros_invalidos_400(self):
        for q in ("tipo=xyz", "limite=abc", "limite=0", "dificuldade=x", "tempoLimite=x"):
            status, _ = self._req("GET", "/ranking?" + q)
            self.assertEqual(status, 400, q)

if __name__ == "__main__":
    unittest.main()
