# AGENTS.md: orientações para continuar o PvP Requeue Android

Leia este arquivo e `docs/` antes de alterar qualquer coisa. Responda ao mantenedor em português do Brasil.

## Objetivo e escopo
App Android independente (`br.com.requeue.pvp`) que, por OCR e detecção visual, navega entre as batalhas da Liga de Batalha GO do Pokémon GO (com PGSharp) e opcionalmente captura o Pokémon de recompensa. Combate e busca de adversário são manuais. **Nunca** falsifique resultados, contorne verificações de integridade ou licença do jogo ou do PGSharp, nem modifique comunicação com servidores. O app não altera o PGSharp.

## Versão estável
`v0.5.0-estavel` (versionCode 9), validada no Galaxy S25 Ultra (SM-S938B) com PGSharp 1.282.2. Não regrida o comportamento dessa tag sem teste que prove o motivo.

## Regras de trabalho
1. Toda regra de tela fica em `FlowRules.java` (pura, sem Android) e vira teste JUnit com telas sintéticas antes de ir ao serviço. Novos casos reais entram como regressão (modelo: `S25UltraRegressionTest`).
2. Fluxo de segurança inalterável: duas observações estáveis antes do toque, transição confirmada depois, pausa em `BLOCKED`, telas desconhecidas sem toque, confiança mínima 0,80.
3. Rode sempre `./gradlew.bat testDebugUnitTest --rerun-tasks` e `assembleDebug` e confira a saída inteira. Aumente `versionCode` e `versionName` a cada APK novo e registre no `CHANGELOG.md`.
4. **Assinatura**: compile com a mesma chave de depuração do mantenedor para que `adb install -r` atualize sem desinstalar. Nunca versione chave, senha, `local.properties`, APK, capturas de tela, logcat ou dados do aparelho. O backup criptografado da chave fica fora deste repositório.
5. Depois de qualquer atualização do PGSharp, siga `docs/ATUALIZACAO_PGSHARP.md` (`tools/compat_check.py`).
6. Não cite nem inclua código, APK, chave de licença ou textos proprietários de terceiros. A linha de base de `tools/` guarda apenas chaves e hashes de frases de interface.
7. Antes de publicar: audite arquivos e histórico atrás de caminhos pessoais, e-mails, números de série, tokens e imagens.

## Mapa rápido
`docs/ARQUITETURA.md` (classes e ciclo), `docs/TELAS_E_ESTADOS.md` (telas e estados), `docs/REGRAS_OCR_E_VISUAIS.md`, `docs/ERROS_E_RECUPERACAO.md`, `docs/PROBLEMAS_E_SOLUCOES.md`, `docs/COMPATIBILIDADE_E_TESTES.md`, `docs/BUILD_E_INSTALACAO.md`.

## Pendências conhecidas
- Bucket de 50 unidades em `SemanticScreenKey` separa y=824 de y=825; observar no aparelho.
- Teste de execução no aparelho é manual; arquive o diagnóstico copiado do painel como evidência.
- Ideia futura (projeto separado, "Advanced Animation Skip"): reduzir transições por reconhecimento de tela, sem alterar o jogo nem o servidor.
