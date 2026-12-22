package br.com.requeue.pvp;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

/** Regras puras de OCR, independentes de Android e de coordenadas em pixels. */
public final class FlowRules {
    public static String norm(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT)
            .replaceAll("[^\\p{L}\\p{N}]+", " ").trim().replaceAll(" +"," ");
    }
    public static final class Line {
        public final String text,n;
        // Coordenadas relativas à janela, escala 0–1000.
        public final int l,t,r,b;
        public Line(String text,int l,int t,int r,int b) {
            this.text=text; this.n=norm(text); this.l=l; this.t=t; this.r=r; this.b=b;
        }
        public int x(){return (l+r)/2;}
        public int y(){return (t+b)/2;}
        public boolean exact(String... variants) {
            for(String s:variants) if(n.equals(norm(s))) return true;
            return false;
        }
    }
    public static final class League {
        public final String name,key; public final Line target;
        League(String name,Line target) { this.name=name;this.key=norm(name);this.target=target; }
    }
    public enum Kind { NONE, RESULT, RESULT_MARK, NEXT, REWARD, SWIPE_REWARDS, BASIC, LEAGUE, CHOICE, TEAM, BLOCKED, ENCOUNTER_THROW, ENCOUNTER_OK, ENCOUNTER_CLOSE }
    public static final class Decision {
        public final Kind kind; public final Line target; public final String status;
        public final List<League> leagues;
        public Decision(Kind kind, Line target,String status,List<League> leagues) {
            this.kind=kind;this.target=target;this.status=status;this.leagues=leagues;
        }
        public boolean canTap(){return target!=null;}
        public double confidence(){return kind==Kind.BLOCKED?1.0:target==null?0.0:
            kind==Kind.BASIC?0.90:kind==Kind.RESULT?0.90:0.85;}
    }
    public static class Screen {
        public final List<Line> lines; public final String all;
        public Screen(List<Line> lines) {
            this.lines=new ArrayList<>(lines);
            this.lines.sort(Comparator.comparingInt(Line::y).thenComparingInt(Line::x));
            StringBuilder sb=new StringBuilder();
            for(Line l:this.lines) sb.append(l.n).append(" ");
            this.all=sb.toString();
        }
        public boolean has(String... terms) {
            for(String t:terms) if(all.contains(norm(t))) return true;
            return false;
        }
        public Line exact(String... terms) {
            for(Line l:lines) if(l.exact(terms)) return l;
            return null;
        }
        public boolean containsExact(String... terms){return exact(terms)!=null;}
        public Line uniqueExactBelow(int minY,String... terms){
            Line result=null;
            for(Line l:lines)if(l.y()>minY&&l.exact(terms)){if(result!=null)return null;result=l;}
            return result;
        }
        public Line bottomExact(String... terms){
            Line best=null;
            for(Line l:lines) if(l.y()>500 && l.exact(terms)) {
                if(best!=null) return null; // ambiguidade
                best=l;
            }
            return best;
        }
        public boolean result() {
            if(hub()||leagueScreen()||teamScreen())return false;
            for(Line l:lines)if(l.y()<650&&l.exact("você venceu","ótima tentativa","you win","good effort","vitória","derrota"))return true;
            if(!hub()&&containsExact("próxima batalha","next battle"))
                for(Line line:lines)if(line.y()<650&&(line.n.startsWith("venceu")||line.n.equals("otima")||
                    line.n.equals("tentativa")||line.n.equals("win")||line.n.equals("effort")))return true;
            for(int i=0;i<lines.size();i++)for(int j=i+1;j<lines.size();j++){
                Line a=lines.get(i), b=lines.get(j);
                if(b.t-a.b>130)break;
                if(a.y()>=600||b.y()>=650||Math.abs(a.x()-b.x())>260)continue;
                String joined=a.n+" "+b.n;
                if(joined.matches("voce venceu.*|otima tentativa.*|you win.*|good effort.*"))return true;
            }
            return false;
        }
        public boolean hub() {
            return has("batalhas disputadas","battles played") ||
                   (has("liga de batalha go","go battle league") && has("recompensas","rewards")) ||
                   (containsExact("recompensas básicas","basic rewards") && containsExact("recompensas premium","premium rewards")
                    && has("escolha um nível de recompensa","choose a reward"));
        }
        public boolean leagueScreen(){ return has("escolha a sua liga","choose your league");}
        public boolean teamScreen(){return has("escolha a sua equipe","choose your party","choose your team");}
        public boolean encounterScreen(){
            if(hub()||leagueScreen()||teamScreen()||result()||has("ataques ágeis","ataques ageis","ataques carregados","shield",
                "buscando oponente","batalha começando","finding opponent","battle starting"))return false;
            boolean berries=has("fruta frambo","fruta anaba","fruta caxi","razz berry","nanab berry","pinap berry");
            boolean cue=berries||has("capturar","wild pokemon","pokemon appeared");
            for(Line l:lines)if(l.y()<120&&l.x()>750&&l.exact("ra","ar"))cue=true;
            boolean cp=false;
            for(Line l:lines)if(l.y()>=220&&l.y()<=480&&l.n.matches(".*(?:pc|cp) ?[0-9]+.*"))cp=true;
            return cue&&(cp||berries);
        }
    }
    public static List<League> leagues(Screen s) {
        List<League> found=new ArrayList<>();
        if(!s.leagueScreen())return found;
        Line header=s.exact("escolha a sua liga","choose your league");
        int top=header==null?150:header.b;
        int future=1001;
        for(Line l:s.lines) if(l.n.matches(".*(veja o que vem|a ?seguir|proximos eventos|em breve|upcoming|coming soon|disponivel em|inicio em|available in|starts in|eventos futuros|em seguida).*")) future=Math.min(future,l.t);
        for(Line l:s.lines) {
            if(l.y()<=top || l.y()>=future || l.y()>930 || l.n.length()<4) continue;
            boolean unavailable=false;
            for(Line other:s.lines)if(other.y()>=l.y()&&other.y()-l.y()<95&&Math.abs(other.x()-l.x())<230&&
                other.n.matches(".*(disponivel em|em breve|bloquead|locked|coming soon|starts in).*") )unavailable=true;
            if(unavailable)continue;
            if(l.n.contains("escolha")||l.n.contains("choose")||l.n.contains("de batalha go")
               ||l.n.contains("go battle league")||l.n.startsWith("pc maximo")||l.n.startsWith("max cp")
               ||l.n.startsWith("edicao ")||l.n.startsWith("edition ")||l.n.startsWith("da ")
               ||l.n.startsWith("de ")||l.n.startsWith("do ")||l.n.equals("megaedicao")
               ||l.n.equals("mega edicao")||l.n.equals("mega edition")) continue;
            if(!Pattern.compile("(^| )(liga|copa|league|cup)( |$)").matcher(l.n).find())continue;
            String name=l.text;
            // Complemento de nome em uma segunda linha (não transforma PC em nome da liga).
            for(Line next:s.lines) {
                if(next.t>=l.b && next.t-l.b<25 && Math.abs(next.l-l.l)<120 &&
                    (next.n.startsWith("edicao ")||next.n.startsWith("edition ")||next.n.startsWith("megaedicao")||
                     next.n.startsWith("mega edicao")||next.n.startsWith("mega edition")||
                     next.n.startsWith("da ")||next.n.startsWith("de ")||next.n.startsWith("do "))) {
                    name+=" "+next.text;break;
                }
            }
            final String key=norm(name);
            if(found.stream().noneMatch(a->a.key.equals(key))) found.add(new League(name,l));
        }
        found.sort(Comparator.comparingInt(a->a.target.y()));
        return found;
    }
    public static boolean ultra(League l){return (l.key.contains("ultra liga")||l.key.contains("ultra league"))&&
        !l.key.matches(".*(copa|cup|premier|remix|edicao da|selecao limitada|limited selection).*");}
    public static boolean mega(League l){return l.key.contains("megaedicao")||l.key.contains("mega edicao")||l.key.contains("mega edition");}
    public static boolean hasUltraCap(Screen screen,League league){
        if(!ultra(league))return false;
        for(Line line:screen.lines)if(line.y()>league.target.y()&&line.y()-league.target.y()<120&&
                Math.abs(line.x()-league.target.x())<300&&
                (line.n.contains("2500")||line.n.contains("2 500")))return true;
        return false;
    }
    public static League preferredUltra(List<League> options){
        for(League l:options)if(ultra(l)&&mega(l))return l;
        for(League l:options)if(ultra(l))return l;
        return null;
    }
    public static League preferredUltra(Screen screen,List<League> options){
        boolean capVisible=false;
        for(Line line:screen.lines)if(line.n.contains("pc maximo")||line.n.contains("max cp"))capVisible=true;
        for(League l:options)if(ultra(l)&&mega(l)&&!restricted(screen,l)&&(!capVisible||hasUltraCap(screen,l)))return l;
        for(League l:options)if(ultra(l)&&(l.key.equals("ultra liga")||l.key.equals("ultra league"))&&
            !restricted(screen,l)&&(!capVisible||hasUltraCap(screen,l)))return l;
        return null;
    }
    private static boolean restricted(Screen screen,League league){
        for(Line line:screen.lines)if(line.y()>league.target.y()&&line.y()-league.target.y()<140&&
            Math.abs(line.x()-league.target.x())<300&&
            (line.n.contains("selecao limitada")||line.n.contains("limited selection")))return true;
        return false;
    }
    private static Decision d(Kind k,Line l,String status){
        return new Decision(k,l,status,Collections.emptyList());
    }
    public static Decision decide(Screen s, boolean between, boolean allowHubStart,
                                  boolean firstLeague,String selectedLeague,boolean afterReward) {
        return decide(s,between,allowHubStart,firstLeague,selectedLeague,afterReward,false,false);
    }
    public static Decision decide(Screen s, boolean between, boolean allowHubStart,
                                  boolean firstLeague,String selectedLeague,boolean afterReward,boolean autoCatch) {
        return decide(s,between,allowHubStart,firstLeague,selectedLeague,afterReward,autoCatch,false);
    }
    public static Decision decide(Screen s, boolean between, boolean allowHubStart,
                                  boolean firstLeague,String selectedLeague,boolean afterReward,boolean autoCatch,boolean afterEncounter) {
        if(s.has("quer se render e sair","sair da batalha","batalhas por hoje",
          "surrender","forfeit","quit battle","daily battle limit","maximum number of battles",
          "pokecoins","poke coins","pokémoedas","shop","loja","comprar","purchase",
          "network error","connection error","weak connection","retry","tentar novamente",
          "não está disponível no momento","entrará em manutenção","está em manutenção",
          "não pode ser usada em liga de batalha","equipe não tem pokémon suficientes",
          "erro ao encontrar partida","erro ao resgatar",
          "confirmar compra","confirm purchase","usar um passe de batalha premium",
          "trocar um passe de batalha premium","bolsa está cheia","item bag is full",
          "armazenamento de pokémon","pokémon box is full","pokemon storage is full",
          "sem pokébolas","no poké balls","out of poké balls")) {
            return d(Kind.BLOCKED,null,"Tela de erro, limite, saída ou compra: pausa.");
        }
        if(autoCatch){
            if(!s.hub()&&s.has("pegou","gotcha","foi pego","was caught")&&
                ((s.has("poeira estelar")&&s.all.matches("(?s).*\\bpe\\b.*"))||
                 (s.has("stardust")&&s.all.matches("(?s).*\\bxp\\b.*")))){
                Line ok=s.uniqueExactBelow(500,"ok");
                if(ok!=null)return d(Kind.ENCOUNTER_OK,ok,"Confirmar captura");
            }
            if(afterEncounter&&!s.hub()&&s.has("aumentar poder","power up","evoluir","evolve","novo ataque","new attack"))
                return d(Kind.ENCOUNTER_CLOSE,null,"Fechar ficha do Pokémon capturado");
            if(s.encounterScreen())return d(Kind.ENCOUNTER_THROW,null,"Encontro detectado: arremessar Pokébola");
        }
        if(s.encounterScreen()||s.has("capturar","catch","encontro","encounter","pokébola","wild pokemon","pokemon appeared"))
            return d(Kind.BLOCKED,null,"Encontro: capture manualmente.");
        if(s.has("buscando oponente","batalha começando","finding opponent","battle starting",
          "opponent found","adversário encontrado","batalha em andamento",
          "cancelar pareamento","cancel matchmaking")) return d(Kind.NONE,null,"Aguardando combate manual");
        if(s.result()) {
            Line exit=s.bottomExact("ok","continuar","concluir","done","continue");
            return exit!=null?d(Kind.RESULT,exit,"Resultado confirmado"):
                 d(Kind.RESULT_MARK,null,s.containsExact("próxima batalha","next battle")?
                 "Resultado: próxima batalha presente; retorno às recompensas prioritário.":"Resultado: procurar saída circular.");
        }
        // Entrada inicial a partir de um menu confirmado, não de uma tela genérica.
        if(!between && !(allowHubStart && s.hub()))return d(Kind.NONE,null,"Aguardando fim da batalha");
        if(s.leagueScreen()) {
            List<League> options=leagues(s);
            if(options.isEmpty())return new Decision(Kind.CHOICE,null,"Liga não legível. Selecione manualmente.",options);
            League wanted=null;
            if(firstLeague)wanted=options.get(0);
            else if(selectedLeague==null)wanted=preferredUltra(s,options);
            else if(selectedLeague!=null) for(League v:options) if(v.key.equals(norm(selectedLeague))) {wanted=v;break;}
            return new Decision(wanted==null?Kind.CHOICE:Kind.LEAGUE,wanted==null?null:wanted.target,
                wanted==null?"Escolha uma liga":"Liga: "+wanted.name,options);
        }
        if(s.teamScreen()) {
            if(s.has("reide","raid","ginásio","gym","equipe go rocket","team go rocket","recompensa de reide"))
                return d(Kind.BLOCKED,null,"Equipe fora da Liga de Batalha GO.");
            Line button=s.uniqueExactBelow(300,"usar esta equipe","use this party","use this team");
            return d(Kind.TEAM,button,button!=null?"Confirmar equipe padrão":"Aguardando equipe válida");
        }
        if(s.has("boas vindas a liga de batalha go","ascenda nos ranques",
                 "welcome to the go battle league","climb the ranks")) {
            Line welcome=s.uniqueExactBelow(500,"vamos nessa","lets go");
            if(welcome!=null)return d(Kind.NEXT,welcome,"Continuar na Liga de Batalha GO");
        }
        boolean rank=s.has("você atingiu um novo ranque","você atingiu o ranque","novo ranque","ranque ","classificação",
            "resultados da temporada","ranques e estatísticas","recompensas da série","recompensas do conjunto","série concluída",
            "you reached rank","rank up","season results","ranks and statistics","set rewards","set complete");
        boolean rewardScreen=s.has("recompensas de ranque","resgatar recompensas","recompensas recebidas","recompensas da batalha","claim rank rewards") || rank;
        // Apenas após um resgate reconhecido, permita fechar um diálogo simples de prêmio.
        if(afterReward && rewardScreen && !s.hub()) {
            Line ok=s.uniqueExactBelow(280,"ok","entendi","concluir","continuar","got it","done");
            if(ok!=null)return d(Kind.REWARD,ok,"Confirmar resgate");
        }
        if(s.hub()||rewardScreen) {
            if(s.hub()) for(Line l:s.lines)if(l.exact("resgatar","claim")&&l.y()>230 && !s.lines.stream().anyMatch(p->p.y()>=l.y()-90&&p.y()<=l.y()+35&&Math.abs(p.x()-l.x())<130&&p.n.matches(".*(bloquead|locked|premium).*") ))
                return d(Kind.REWARD,l,"Resgatar recompensa");
            Line claim=null;
            for(Line l:s.lines) {
                if(l.y()<=300)continue;
                for(Line second:s.lines)
                    if(second.t>=l.b && second.t-l.b<=55 && Math.abs(second.x()-l.x())<=300 &&
                       ((l.exact("resgatar recompensas de")&&second.exact("ranque")) ||
                        (l.exact("resgatar recompensas")&&second.exact("de ranque")) ||
                        (l.exact("resgatar")&&second.exact("recompensas de ranque")) ||
                        (l.exact("claim rank")&&second.exact("rewards")) ||
                        (l.exact("claim")&&second.exact("rank rewards")))) {
                        claim=new Line(l.text+" "+second.text,Math.min(l.l,second.l),l.t,
                            Math.max(l.r,second.r),second.b);break;
                    }
                if(claim!=null)break;
                if(l.exact("resgatar recompensas de ranque","resgatar recompensas","claim rank rewards","claim rewards")) {claim=l;break;}
            }
            if(claim!=null&&claim.y()>300)return d(Kind.REWARD,claim,"Resgatar recompensas de ranque");
            if(rank) {
                Line ok=s.bottomExact("ok","entendi","concluir","continuar","got it");
                if(ok!=null)return d(Kind.REWARD,ok,"Confirmar resultado do ranque");
            }
            if(s.hub()) {
                boolean finished=s.all.matches("(?s).*(batalhas disputadas|battles played) 5 5.*");
                if(finished && s.has("recompensas básicas","basic rewards") &&
                   s.uniqueExactBelow(300,"batalhar","battle")!=null)
                    return d(Kind.SWIPE_REWARDS,null,"5/5: revelar recompensa anterior no carrossel");
                Line next=s.uniqueExactBelow(240,"próxima batalha","next battle");
                if(next!=null&&!finished)return d(Kind.NEXT,next,"Próxima batalha");
                // Recompensas básicas: escolha apenas um botão inequívoco entre os títulos.
                Line basic=s.exact("recompensas básicas","basic rewards");
                Line premium=s.exact("recompensas premium","premium rewards");
                if(basic!=null&&premium!=null) {
                    List<Line> candidates=new ArrayList<>();
                    for(Line l:s.lines) {
                        if(l.exact("batalhar","battle") && l.y()>basic.b &&
                           l.y()>260 && l.y()-basic.b<=580 && (premium.y()<basic.y() || l.y()<premium.t))
                            candidates.add(l);
                    }
                    // Se cards lado a lado, a proximidade horizontal separa o botão básico.
                    if(basic!=null&&premium!=null&&Math.abs(basic.y()-premium.y())<80) {
                        candidates.clear();
                        for(Line l:s.lines) if(l.exact("batalhar","battle")&&l.y()>basic.b&&
                          l.y()>260&&l.y()-basic.b<=580&&Math.abs(l.x()-basic.x())<Math.abs(l.x()-premium.x()))
                            candidates.add(l);
                    }
                    if(candidates.size()==1)return d(Kind.BASIC,candidates.get(0),"Iniciar conjunto de recompensas básicas");
                }
                if(premium==null&&!finished) {
                    Line battle=s.uniqueExactBelow(Math.max(260,basic==null?260:basic.b),"batalhar","battle");
                    Line title=s.exact("liga de batalha go","go battle league");
                    if(battle!=null&&(title==null||battle.y()>title.b))
                        return d(s.has("batalhas disputadas","battles played")?Kind.NEXT:Kind.BASIC,battle,"Batalhar no painel");
                }
            }
        }
        return d(Kind.NONE,null,between?"Aguardando tela conhecida; se houver encontro, resolva manualmente.":"Aguardando fim da batalha");
    }
}
