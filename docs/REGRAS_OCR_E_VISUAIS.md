# Regras de OCR e reconhecimento visual

## OCR (`FlowRules`)

- Normalização: NFD sem marcas, minúsculas, só letras e números, espaços colapsados.
- `Screen.exact`, `uniqueExactBelow(minY, ...)`, `bottomExact(...)` (rejeita ambiguidade: dois candidatos resultam em nenhum alvo).
- Resultado: título exato abaixo de y=650, texto cortado ("venceu", "otima", "tentativa") junto de "próxima batalha", ou título dividido em duas linhas próximas (distância vertical até 130 e horizontal até 260).
- Ligas: linha com "liga|copa|league|cup" entre o cabeçalho e o primeiro texto de evento futuro (e acima de y=930); segunda linha de complemento ("Edição", "Megaedição", "da ...") é anexada ao nome. Ultra-liga é reconhecida por "ultra liga/league" sem copa, premier, remix ou seleção limitada. Se o PC máximo estiver visível, só vale Ultra-liga com 2.500.
- Preferência: Ultra-liga Megaedição, depois Ultra-liga convencional; senão escolha manual. Uma liga escolhida pelo usuário que desapareça não é substituída.
- Recompensas básicas: botão `BATALHAR` abaixo do título "recompensas básicas" (no máximo 580 abaixo) e acima do título premium; se lado a lado, vale o mais próximo horizontalmente do título básico; só age com um único candidato.
- Resgate: `RESGATAR` no hub (y>230) sem "bloqueado/premium" por perto; resgate de ranque em uma ou duas linhas (PT-BR e EN) com caixa conjunta (y>300).
- Confiança mínima de toque: 0,80 (BASIC e RESULT 0,90; demais 0,85).

## Detectores visuais

| Detector | Uso | Critério de cor |
|---|---|---|
| `CardTargetDetector.GOLD` | Cartão de recompensa acima do rótulo `RESGATAR` | r>135, g>90, b<0,85g, r>1,4b |
| `CardTargetDetector.GREEN` | Botões verdes (`BATALHAR`, `VAMOS NESSA`, equipe) | g>90, g>1,12r, g>=b |
| `CardTargetDetector.WHITE` | Cartão branco da liga | r,g,b>175 e amplitude <42 |
| `CircularButtonDetector` | Botão circular teal no rodapé (y 880 a 965, x 450 a 550) | r<=115, g>=95, b>=105, g-r>=40, b-r>=45 |

Pontuação por vizinhança (grade de 5 unidades); mínimo 1300. Sem detecção, o resgate ainda tenta um ponto geométrico acima do rótulo. A marca visual calibrada (`Marcar saída sem texto`) guarda um recorte 32x32 e coordenadas vinculados à resolução.

## Captura de recompensa (v0.5.0)

Encontro: indicador RA/AR (x>750, y<120), frutas (Razz/Nanab/Pinap e equivalentes PT-BR) e PC/CP (y 220 a 480). Duas leituras estáveis antes do primeiro arremesso; arremessos por gesto de baixo para cima com três forças alternadas (yEnd 335/220 ms, 275/190 ms, 395/250 ms); 4,2 s entre arremessos; 15 no máximo; depois, pausa. Resumo: "pegou/gotcha" com poeira estelar e PE/XP e único `OK`; ficha: "aumentar poder/evoluir" e botão circular detectado.

## Tratamento de recompensas

Recompensa gratuita é identificada em relação ao cartão premium; botões bloqueados ou premium não recebem toque. Confirmação de diálogo simples só depois de um resgate reconhecido (`afterReward`) e com um único botão `ok/entendi/concluir/continuar` acima de y=280.
