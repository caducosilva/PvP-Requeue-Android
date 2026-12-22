# Changelog

Formato livre, mais recente primeiro. Todas as versões são APK debug assinadas com a mesma chave (ver docs/BUILD_E_INSTALACAO.md), então cada versão atualiza a anterior sem desinstalar.

## 0.5.0 (versionCode 9), estável, 21/12/2026
- Resultado de batalha ignora hub, escolha de liga e equipe e exige o título de resultado acima de y=650.
- Correção do "Novo conjunto": `BATALHAR` das recompensas básicas é escolhido mesmo com a palavra `vitória` cortada em y=821.
- Captura automática de encontros de recompensa, alternável no painel (padrão ON): reconhece o encontro, arremessa a Pokébola, espera 4,2 s, alterna três forças, limite de 15 arremessos; resumo confirmado por `OK`; ficha fechada pelo botão circular do rodapé.
- 56 testes JUnit e 19 cenários standalone aprovados.

## 0.4.0 (versionCode 8)
- Resgate de ranque em duas linhas (PT-BR e EN) com caixa conjunta.
- Modal de boas-vindas da Liga GO confirmado só com contexto da liga.
- 5/5 com recompensa oculta no carrossel: até dois deslizes da esquerda para a direita; pausa com motivo se não aparecer.

## 0.3.2 (versionCode 6)
- Detector do botão circular sobre fundo assimétrico (captura 1440x3120 retorna x=500, y=933).
- Chave de resultado fixada em `RESULT|`.

## 0.3.1 (versionCode 5)
- Chave semântica usa o alvo OCR original durante a transição; buscas de cor limitadas ao cartão ou botão.
- Seleção automática só aceita Ultra-liga Megaedição ou Ultra-liga com PC 2.500 visível; exclui eventos futuros e copas.
- Resultado tolera flicker de OCR; 12 capturas para detectar tela sem transição; espera de 2 s antes de pausar por perda de foco.

## 0.3.0
- Resgate pelo cartão amarelo, distinção do botão verde `BATALHAR`, preferência Ultra-liga Megaedição.

## 0.2.1 (versionCode 3) e 0.2.0 (versionCode 2)
- Resultado em duas linhas, retorno circular, sequência de resgates do conjunto 5/5, diagnóstico estruturado, botão Copiar diagnóstico, proteção para Reide, Ginásio e Equipe Rocket.

## 0.1 (versionCode 1)
- Base: OCR com ML Kit, regras de ligas e recompensas, painel arrastável, Gradle Wrapper.
