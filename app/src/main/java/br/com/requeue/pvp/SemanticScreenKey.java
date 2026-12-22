package br.com.requeue.pvp;

/** Identidade das telas e dos alvos; ignora relógio e texto OCR não decisivo. */
public final class SemanticScreenKey {
    private SemanticScreenKey() {}

    private static String target(FlowRules.Line line) {
        return line==null?"":line.n+"|"+((line.x()+25)/50)+"|"+((line.y()+25)/50);
    }

    public static String of(FlowRules.Screen screen, FlowRules.Decision decision) {
        // O contexto do fluxo pode mudar após o toque sem que a tela tenha mudado.
        if(screen.teamScreen())return "TEAM|"+target(screen.exact("usar esta equipe","use this party","use this team"));
        if(screen.leagueScreen())return "LEAGUE|"+target(decision.target);
        if(screen.result())return "RESULT|";
        if(screen.hub())return "HUB|"+decision.kind+"|"+target(decision.target);
        return decision.kind+"|"+target(decision.target);
    }
}
