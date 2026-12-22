# Problemas encontrados e soluções

| Versão | Problema | Solução |
|---|---|---|
| 0.1 | Faltavam Gradle Wrapper, painel arrastável e diagnóstico; captura dependia só da janela; confirmação de diálogos aceitava contexto fraco | Wrapper 8.14.3, painel, diagnóstico OCR, captura de tela inteira como reserva, `OK` exige contexto de recompensa |
| 0.1 | Hub em inglês bloqueado por "go battle"; transição sensível a ruído | Regras PT/EN, `TransitionTracker` semântico, pausa imediata em `BLOCKED` |
| 0.2.0 | Resultado dividido em linhas e retorno às recompensas | Título em duas linhas, retorno circular prioritário sobre PRÓXIMA BATALHA |
| 0.2.1 | Botão errado no painel principal; sequência de resgates do 5/5 | Seleção de `BATALHAR` com posição relativa ao título, resgates sucessivos |
| 0.3.0 | `BATALHAR` da aba superior confundido com o do cartão; ligas | Detector de cartão por cor, preferência Ultra-liga Megaedição |
| 0.3.1 | Chave semântica mudava durante a transição; ligas futuras e copas | Chave pelo alvo OCR original; filtro de eventos futuros; PC 2.500 |
| 0.3.1 | Bucket de 50 unidades põe y=824 e y=825 em buckets diferentes | Registrado como limite conhecido; verificar no aparelho |
| 0.3.2 | Botão circular sobre fundo assimétrico não era achado | Detector ajustado para o fundo assimétrico, comparando anel interno e externo (captura 1440x3120 resulta em x=500, y=933) |
| 0.4.0 | Resgate de ranque em duas linhas; modal de boas-vindas; 5/5 com recompensa oculta | Caixa conjunta das duas linhas; "vamos nessa" só com contexto; deslizar carrossel até 2 vezes |
| 0.5.0 | "Novo conjunto" não iniciava (palavra "vitória" cortada em y=821) | Resultado exige título acima de y=650 e ignora hub, liga e equipe |
| 0.5.0 | Encontros de recompensa exigiam captura manual | Captura automática alternável com limite de 15 arremessos |

Armadilhas gerais: OCR depende do idioma exibido; telas sintéticas não garantem o comportamento de uma versão nova do jogo; a captura via `AccessibilityService` pode falhar e exige a captura de tela inteira como reserva.
