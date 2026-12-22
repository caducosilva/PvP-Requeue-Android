# Telas mapeadas, máquina de estados e fluxos

Textos em PT-BR e EN (normalizados: sem acento, minúsculas, só letras e números). Coordenadas em escala 0 a 1000 da janela.

## Telas reconhecidas (`FlowRules.Screen`)

| Tela | Critério | Decisão |
|---|---|---|
| Hub da liga | "batalhas disputadas" ou ("liga de batalha go" e "recompensas") ou (recompensas básicas e premium e "escolha um nível de recompensa") | Resgatar, Próxima batalha, Batalhar (básicas), 5/5 |
| Escolha da liga | "escolha a sua liga" | `LEAGUE` (alvo escolhido) ou `CHOICE` (manual) |
| Escolha da equipe | "escolha a sua equipe" | `TEAM`: botão "usar esta equipe" (y>300); bloqueia se citar reide, ginásio ou Equipe GO Rocket |
| Boas-vindas à liga | "boas vindas a liga de batalha go" | `NEXT`: botão "vamos nessa" (y>500), só com esse contexto |
| Resultado | título "você venceu", "ótima tentativa", "vitória", "derrota" (y<650), inclusive título em duas linhas | `RESULT` (botão OK/continuar/concluir abaixo de y=500) ou `RESULT_MARK` (saída circular sem texto) |
| Ranque e recompensas | "recompensas de ranque", "resgatar recompensas", "você atingiu um novo ranque" etc. | `REWARD` (cartão amarelo), OK de confirmação |
| Encontro | indicador RA/AR no canto, frutas, "capturar" e PC/CP | `ENCOUNTER_THROW` se captura ON; senão `BLOCKED` |
| Resumo da captura | "pegou/gotcha", poeira estelar e PE/XP | `ENCOUNTER_OK` (botão OK abaixo de y=500) |
| Ficha do Pokémon | "aumentar poder", "evoluir", "novo ataque" depois de encontro | `ENCOUNTER_CLOSE` (botão circular do rodapé) |
| Busca e combate | "buscando oponente", "batalha começando", "adversário encontrado" | `NONE`: aguarda combate manual |
| Bloqueio | erro, limite, compra, rendição, bolsa/armazenamento cheio, sem Pokébolas | `BLOCKED`: pausa |

## Máquina de estados do serviço

```
OFF --Ativar--> ARMADO (armFromHub, aguardando hub ou resultado)
ARMADO --hub confirmado ou resultado--> ENTRE_PARTIDAS (between=true)
ENTRE_PARTIDAS --alvo estável 2x--> TOQUE --> AGUARDA_TRANSIÇÃO (TransitionTracker)
AGUARDA_TRANSIÇÃO --novo estado 2x--> CONFIRMADA --> ENTRE_PARTIDAS
AGUARDA_TRANSIÇÃO --12 capturas iguais--> NOVA_TENTATIVA (1x) --> PAUSA se repetir
ENTRE_PARTIDAS --"buscando oponente"--> COMBATE_MANUAL (between=false, armFromHub=true)
qualquer --BLOCKED, foco perdido 2 s, captura falha, sem progresso--> PAUSA
```

`TransitionTracker.State`: IDLE, WAITING, CONFIRMING, CONFIRMED, STUCK, BLOCKED.

## Fluxo completo de um ciclo

1. Hub com "PRÓXIMA BATALHA" (ou BATALHAR no painel) resulta em toque; sequência liga, equipe e busca (manual).
2. Combate manual. Resultado: o OK textual ou, sem texto, o botão circular teal do rodapé volta ao hub (prioridade ao retorno às recompensas quando "PRÓXIMA BATALHA" aparece).
3. Hub: "RESGATAR" (cartão amarelo) pega a recompensa disponível; ranque exige o botão em duas linhas "RESGATAR RECOMPENSAS DE / RANQUE".
4. Se a recompensa for um encontro: captura automática (ON) ou pausa (OFF); resumo `OK`; fecha a ficha pelo botão circular.
5. Repete até "5/5". Em 5/5 o serviço aciona o resgate final (deslizando o carrossel até 2 vezes se a recompensa anterior estiver oculta e BATALHAR estiver cinza) e não toca em BATALHAR.
6. Limite diário: tela "batalhas por hoje/daily battle limit" é `BLOCKED` e o serviço pausa.

## Fluxos alternativos

- Hub em inglês (`Next Battle`, `Basic Rewards`, `Claim`).
- Hub sem recompensas premium: botão `BATALHAR` do painel quando único e abaixo do título.
- Cartões lado a lado: a proximidade horizontal separa o botão básico do premium.
- Eventos futuros e copas na escolha de liga são ignorados ("veja o que vem a seguir", "disponível em", "em breve").
- Liga com "seleção limitada" não é escolhida automaticamente.
