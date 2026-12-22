# Compatibilidade, dependências e resultados dos testes

## Ambiente

| Item | Valor |
|---|---|
| Dispositivo | Samsung Galaxy S25 Ultra, SM-S938B, Android 17, captura 1440 x 3120 |
| PGSharp | 1.282.2 (APK `pgs1.282.2_0.441.2`, Pokémon GO 0.441.2, arm64) |
| Idioma do jogo | Português do Brasil (regras também em inglês) |
| Android SDK | compileSdk 35, minSdk 34, targetSdk 35; build-tools 35.0.1 |
| JDK / Gradle | Microsoft JDK 21.0.13 / Gradle 8.14.3 |
| Bibliotecas | ML Kit text-recognition 16.0.1, JUnit 4.13.2 |

## Resultados registrados

| Verificação | Resultado | Data |
|---|---|---|
| `testDebugUnitTest --rerun-tasks` | 56 testes, 0 falhas (CardTarget 3, CircularButton 4, DiagnosticSnapshot 1, EncounterCapture 6, PanelSafety 3, RegressionFlow 7, S25UltraRegression 8, SafetyRules 15, SemanticScreenKey 1, TransitionTracker 6, UltraPreference 2) | 22/12/2026 |
| `tests_standalone/FlowRulesTest` | 19 cenários originais aprovados | 21/12/2026 |
| `:app:assembleDebug` | BUILD SUCCESSFUL | 21/12/2026 |
| APK instalado no aparelho | Versão 0.5.0 / código 9, hash idêntico ao APK compilado | 22/12/2026 |
| Assinatura | Certificado "Android Debug", SHA-256 e6d02120...1a4c9, esquema v2 | 22/12/2026 |
| Execução supervisionada no S25 Ultra | Relatada pelo mantenedor: o fluxo repetiu as batalhas PvP até o limite diário | 21/12/2026 |

A execução no aparelho foi observada pelo mantenedor, sem log automatizado arquivado; ao validar novas versões, guarde o diagnóstico copiado do painel.
