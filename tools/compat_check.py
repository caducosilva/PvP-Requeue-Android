#!/usr/bin/env python3
"""Verificação de compatibilidade após atualização do PGSharp / Pokémon GO.

Uso:
  python tools/compat_check.py --apk <novo_pgsharp.apk> --record   # grava a linha de base (versão funcional)
  python tools/compat_check.py --apk <novo_pgsharp.apk>            # compara com a linha de base
  python tools/compat_check.py --apk <novo.apk> --device <serial> --tests

Etapas: (1) lê os textos de localização embarcados no APK (assets/text/i18n_*.jgz) e confere se cada frase
de tools/ui_phrases.json ainda existe, com as mesmas chaves e o mesmo texto; (2) opcionalmente registra as
versões instaladas no aparelho via ADB; (3) opcionalmente roda a suíte JUnit. Código de saída 0 = nenhuma
diferença; 1 = diferenças a revisar; 2 = erro de uso. Só lê o APK; nunca o modifica.
"""
import argparse, gzip, hashlib, json, pathlib, re, subprocess, sys, unicodedata, zipfile

RAIZ = pathlib.Path(__file__).resolve().parent
BASE = RAIZ / "baseline" / "ui_strings_baseline.json"
LOCALES = {"pt-br": "assets/text/i18n_pt-br.jgz", "en-us": "assets/text/i18n_en-us.jgz"}


def norm(s):
    s = unicodedata.normalize("NFD", s)
    s = "".join(c for c in s if not unicodedata.combining(c)).lower()
    return re.sub(r"\s+", " ", re.sub(r"[^\w]+", " ", s)).strip()


def carregar_pares(apk, locale):
    with zipfile.ZipFile(apk) as z:
        bruto = gzip.decompress(z.read(LOCALES[locale])).decode("utf-8", "replace")
    dados = json.loads(bruto, strict=False)["data"]
    return list(zip(dados[0::2], dados[1::2]))  # (chave, texto)


def varrer(apk):
    frases = json.loads((RAIZ / "ui_phrases.json").read_text(encoding="utf-8"))
    saida = {"apk_sha256": hashlib.sha256(pathlib.Path(apk).read_bytes()).hexdigest(), "frases": {}}
    for loc in LOCALES:
        pares = [(k, norm(v), v) for k, v in carregar_pares(apk, loc)]
        for frase in frases[loc]:
            alvo = norm(frase)
            achados = sorted([k, hashlib.sha1(v.encode()).hexdigest()[:10]] for k, n, v in pares if n == alvo)
            if not achados:  # frase embutida em um texto maior (ex.: "Batalhas disputadas: {0}/{1}")
                achados = sorted([k, hashlib.sha1(v.encode()).hexdigest()[:10]] for k, n, v in pares
                                 if alvo in n and len(n) <= len(alvo) + 40)[:5]
            saida["frases"][f"{loc}|{frase}"] = achados
    return saida


def cmd(args):
    try:
        return subprocess.run(args, capture_output=True, text=True, timeout=120).stdout.strip()
    except Exception as e:
        return f"indisponível ({e})"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--apk", required=True)
    ap.add_argument("--record", action="store_true")
    ap.add_argument("--device")
    ap.add_argument("--tests", action="store_true")
    a = ap.parse_args()
    if not pathlib.Path(a.apk).is_file():
        print("APK não encontrado"); return 2
    atual = varrer(a.apk)
    if a.device:
        for pacote in ("com.nianticlabs.pokemongo", "br.com.requeue.pvp"):
            out = cmd(["adb", "-s", a.device, "shell", "dumpsys", "package", pacote])
            v = re.findall(r"versionName=(\S+)", out)
            print(f"[dispositivo] {pacote}: {v[0] if v else 'não instalado'}")
    if a.record:
        BASE.parent.mkdir(exist_ok=True)
        BASE.write_text(json.dumps(atual, ensure_ascii=False, indent=1, sort_keys=True), encoding="utf-8")
        print(f"Linha de base gravada em {BASE}")
        return 0
    if not BASE.is_file():
        print("Sem linha de base: rode com --record sobre o APK da versão funcional."); return 2
    base = json.loads(BASE.read_text(encoding="utf-8"))
    problemas = 0
    for chave, antes in base["frases"].items():
        depois = atual["frases"].get(chave, [])
        if not depois and antes:
            print(f"[AUSENTE]   {chave}  (existia nas chaves {[k for k,_ in antes]})"); problemas += 1
        elif [k for k, _ in depois] != [k for k, _ in antes]:
            print(f"[CHAVES]    {chave}: {[k for k,_ in antes]} -> {[k for k,_ in depois]}"); problemas += 1
        elif depois != antes:
            print(f"[TEXTO]     {chave}: texto alterado (hash diferente)"); problemas += 1
        elif not antes:
            print(f"[SEM BASE]  {chave}: não existia na linha de base nem agora (revisar a lista de frases)")
    novas = [k for k in atual["frases"] if k not in base["frases"]]
    for k in novas:
        print(f"[NOVA]      {k}: ainda sem linha de base")
    print(f"APK base {base['apk_sha256'][:12]} | APK atual {atual['apk_sha256'][:12]} | diferenças: {problemas}")
    if a.tests:
        gradle = str(RAIZ.parent / ("gradlew.bat" if sys.platform == "win32" else "gradlew"))
        r = subprocess.run([gradle, "testDebugUnitTest", "--rerun-tasks", "--console=plain"], cwd=RAIZ.parent)
        problemas += 1 if r.returncode else 0
    if problemas:
        print("Resultado: REVISAR. Capture as telas afetadas (docs/ATUALIZACAO_PGSHARP.md) e ajuste FlowRules.java.")
        return 1
    print("Resultado: textos de interface preservados. Ainda faça o teste supervisionado no aparelho.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
