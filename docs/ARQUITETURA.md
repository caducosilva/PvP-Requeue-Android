# Arquitetura

Aplicativo Java sem dependência de UI além de um `AccessibilityService`. Única biblioteca externa de execução: `com.google.mlkit:text-recognition:16.0.1` (OCR embarcado, funciona offline). Testes: `junit:junit:4.13.2`.

## Componentes (`app/src/main/java/br/com/requeue/pvp`)

| Classe | Papel | Depende de Android |
|---|---|---|
| `RequeueService` | `AccessibilityService`: captura a janela do jogo, executa OCR, chama `FlowRules.decide`, envia toques, deslizes e arremessos por gesto, mantém o painel e o diagnóstico | Sim |
| `FlowRules` | Regras puras: normaliza texto, classifica a tela (hub, resultado, liga, equipe, encontro), lista e escolhe ligas, decide o alvo do toque | Não |
| `SemanticScreenKey` | Identidade da tela e do alvo; ignora relógio e texto não decisivo | Não |
| `TransitionTracker` | Confirma que a tela mudou depois de um toque (duas leituras do novo estado); detecta travamento (12 capturas iguais) | Não |
| `CardTargetDetector` | Acha o centro de uma região colorida (dourada, verde, branca) ao redor de um rótulo OCR | Não |
| `CircularButtonDetector` | Acha o botão circular teal sem texto no rodapé | Não |
| `EncounterThrowPlan` | Ritmo e força dos arremessos (15 no máximo, 4,2 s entre eles) | Não |
| `CaptureBounds`, `PanelLimits`, `ManualScan` | Recorte da captura, limites do painel, finalidade da leitura manual | Não |
| `DiagnosticSnapshot` | Texto do diagnóstico: estado, confiança, linhas OCR, caixas, alvo e espera | Não |
| `MainActivity` | Tela inicial com atalho para as configurações de acessibilidade | Sim |

Tudo o que é regra fica fora do Android para ser testado em JUnit com telas sintéticas (listas de `Line` com coordenadas 0 a 1000).

## Ciclo

1. `Runnable` no `Handler` principal a cada 1150 ms (entre partidas) ou 1900 ms (durante o combate).
2. Se o jogo (`com.nianticlabs.pokemongo`) não está em primeiro plano por 2 s, o serviço pausa.
3. `takeScreenshot` da janela do jogo; se falhar, captura da tela inteira com o painel oculto (restaurado em seguida). Recorte limitado à imagem.
4. OCR (ML Kit) gera `Line(texto, l, t, r, b)` em escala 0 a 1000 relativa à janela.
5. `FlowRules.decide(...)` devolve uma `Decision(kind, target, status)`.
6. `SemanticScreenKey` e `TransitionTracker` validam a transição depois do último toque.
7. O alvo precisa aparecer em duas observações consecutivas estáveis antes do toque (`pendingCount>=2`) e não pode haver outro toque nos últimos 1700 ms.
8. `sendTap` (gesto de acessibilidade) no centro do retângulo OCR ou do ponto refinado por cor ou marca calibrada.

## Painel

`TYPE_ACCESSIBILITY_OVERLAY` arrastável; título compacto ON, PAUSA ou OFF; áreas roláveis de detalhes e diagnóstico; botões Pausar, Desativar, Ler ligas agora, Atualizar diagnóstico, Copiar diagnóstico, Marcar saída sem texto, Capturar recompensa ON/OFF e seletor de modo de liga (Ultra-liga, primeira disponível, escolher na lista). Não bloqueia toques fora da sua área.

## Preferências (`SharedPreferences "requeue"`)

`first`, `selected`, `auto_catch`, `prefs_version` (migração para a preferência Ultra-liga), marcas visuais `<id>_x`, `_y`, `_w`, `_h` (vinculadas à resolução da captura).
