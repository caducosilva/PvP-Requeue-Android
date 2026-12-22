# Procedimento a cada atualização do PGSharp

1. **Antes de atualizar**: confirme que o backup da versão funcional existe e foi restaurado em teste (APK, fonte, chave criptografada).
2. **Verificação estática** (sem instalar nada), com o APK novo do PGSharp:

   ```powershell
   python tools/compat_check.py --apk <novo_pgsharp.apk> --device <serial> --tests
   ```

   O script lê os textos de localização embarcados (`assets/text/i18n_pt-br.jgz` e `i18n_en-us.jgz`), confere cada frase de `tools/ui_phrases.json` contra a linha de base (`tools/baseline/ui_strings_baseline.json`, gerada do PGSharp 1.282.2) e relata `AUSENTE`, `CHAVES` (a frase mudou de chave) ou `TEXTO` (o texto mudou). Opcionalmente registra as versões instaladas e roda a suíte JUnit. Saída 0: nada mudou; 1: revisar.
3. **Atualize o PGSharp**. O aplicativo PvP Requeue é independente e não é apagado.
4. **Verificação visual no aparelho**: com PvP Requeue em modo diagnóstico, percorra cada tela da tabela de `docs/TELAS_E_ESTADOS.md` e use Copiar diagnóstico. Compare estado identificado, confiança e caixas com a versão anterior. Mudanças de coordenadas aparecem como alvo ausente ou fora das faixas de y documentadas.
5. **Se algo mudou**: transforme o diagnóstico copiado em um caso de teste em `app/src/test/java` (modelo: `S25UltraRegressionTest`), ajuste `FlowRules.java` ou os detectores, rode a suíte completa, aumente a versão e compile.
6. Ao concluir com sucesso, rode `--record` com o novo APK para atualizar a linha de base, registre no `CHANGELOG.md` e marque uma nova tag.

Limite conhecido: a verificação estática cobre textos, não layout nem cores; o teste visual no aparelho é obrigatório.
