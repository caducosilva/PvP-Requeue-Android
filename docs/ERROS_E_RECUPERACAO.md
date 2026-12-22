# Erros e recuperação de travamentos

| Situação | Comportamento |
|---|---|
| Tela desconhecida | Não toca. Espera tela conhecida; sem progresso, pausa |
| Erro de conexão, manutenção, erro ao encontrar partida ou resgatar | `BLOCKED`: pausa imediata |
| Limite diário, rendição, compra, passe premium, bolsa ou armazenamento cheio, sem Pokébolas | `BLOCKED`: pausa imediata |
| Falha da captura da janela | Segunda tentativa com captura da tela inteira (painel oculto e depois restaurado); falhas seguidas pausam |
| Jogo fora de primeiro plano | Painel some; após 2 s pausa |
| Toque sem mudança de tela | 12 capturas iguais = `STUCK`: uma nova tentativa (no resgate, alvo geométrico alternativo); repetindo, pausa com o tempo decorrido |
| Flicker do OCR ou relógio mudando | Ignorado: a chave semântica não depende de texto não decisivo; transição exige duas leituras do novo estado |
| 5/5 com recompensa oculta | Até dois deslizes do carrossel (intervalo de 1,7 s); depois pausa com motivo |
| Encontro sem captura | 15 arremessos e pausa |
| Alvo ambíguo | Nenhum toque |
| Botão circular não encontrado | Aguarda; marca manual disponível no painel |

Retomar depois de pausa: resolver a tela manualmente e tocar em Ativar. O painel e o botão Copiar diagnóstico exportam estado, confiança, textos e caixas para análise.
