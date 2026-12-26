![PvP Requeue](documentacao/imagens/capa.png)

# PvP Requeue Android

Aplicativo Android independente que navega entre as partidas da Liga de Batalha GO no Pokémon GO (usado junto ao PGSharp) por reconhecimento de texto (OCR) e visual. O combate e a busca de adversário permanecem manuais. O aplicativo não altera o jogo nem o PGSharp, não precisa de root e não precisa de computador depois de instalado.

- Versão estável: **0.5.0** (`versionCode 9`), tag `v0.5.0-estavel`.
- Dispositivo validado: Samsung Galaxy S25 Ultra (SM-S938B), Android 17.
- PGSharp usado nos testes: **1.282.2** (Pokémon GO 0.441.2, arm64), interface em português do Brasil.
- Pacote `br.com.requeue.pvp`, `minSdk 34`, `targetSdk 35`.

## O que faz

1. Abre o fluxo da Liga de Batalha GO, escolhe a liga (preferência Ultra-liga Megaedição, depois Ultra-liga) e confirma a equipe padrão.
2. Depois de cada resultado, retorna ao painel de recompensas, resgata as recompensas disponíveis (inclusive as de ranque) e inicia a próxima batalha, até o limite diário de 5 conjuntos.
3. Opcionalmente captura o Pokémon de recompensa (lança a Pokébola, até 15 arremessos por encontro).
4. Pausa em qualquer tela desconhecida, erro de conexão, limite diário, compra, rendição, bolsa cheia ou sem Pokébolas.

## Compilar

Requisitos: JDK 17 ou 21 e Android SDK API 35. Crie `local.properties` com `sdk.dir=<caminho do SDK>` (o arquivo não é versionado).

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Detalhes, instalação e assinatura em [docs/BUILD_E_INSTALACAO.md](docs/BUILD_E_INSTALACAO.md).

## Documentação

| Documento | Conteúdo |
|---|---|
| [docs/ARQUITETURA.md](docs/ARQUITETURA.md) | Classes, ciclo de captura e decisão, painel |
| [docs/TELAS_E_ESTADOS.md](docs/TELAS_E_ESTADOS.md) | Telas mapeadas, máquina de estados e fluxos alternativos |
| [docs/REGRAS_OCR_E_VISUAIS.md](docs/REGRAS_OCR_E_VISUAIS.md) | Regras de OCR e detectores visuais, recompensas, captura |
| [docs/ERROS_E_RECUPERACAO.md](docs/ERROS_E_RECUPERACAO.md) | Tratamento de erros e recuperação de travamentos |
| [docs/PROBLEMAS_E_SOLUCOES.md](docs/PROBLEMAS_E_SOLUCOES.md) | Histórico de problemas e correções por versão |
| [docs/COMPATIBILIDADE_E_TESTES.md](docs/COMPATIBILIDADE_E_TESTES.md) | S25 Ultra, PGSharp e resultados dos testes |
| [docs/ATUALIZACAO_PGSHARP.md](docs/ATUALIZACAO_PGSHARP.md) | Procedimento a cada atualização do PGSharp |
| [AGENTS.md](AGENTS.md) | Orientações para quem continuar o desenvolvimento |
| [CHANGELOG.md](CHANGELOG.md) | Histórico de versões |

## Aviso

Este projeto não é afiliado à Niantic, à Scopely nem ao PGSharp. Não contém código, APKs, chaves de licença nem textos proprietários de terceiros. Automação e modificações do jogo podem resultar em penalidades na conta, conforme as regras oficiais do Pokémon GO; o uso é de responsabilidade de quem instala.


## Apoie

Se ajudou, um Pix é bem-vindo: `f74458dc-2a36-49bd-9250-1cef4365ebb8`

Feito por [Carlos Eduardo](https://github.com/caducosilva).
