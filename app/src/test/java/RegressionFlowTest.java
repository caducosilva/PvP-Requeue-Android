import br.com.requeue.pvp.FlowRules;
import br.com.requeue.pvp.FlowRules.*;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class RegressionFlowTest {
    private Line l(String s,int x,int y){return new Line(s,x-70,y-10,x+70,y+10);}
    private Screen s(Line... lines){return new Screen(Arrays.asList(lines));}
    private Decision d(Screen screen){return FlowRules.decide(screen,true,true,true,"",false);}
    @Test public void multilineResults(){
        for(String[] pair:new String[][]{{"VOCÊ","VENCEU!"},{"ÓTIMA","TENTATIVA!"},{"YOU","WIN!"},{"GOOD","EFFORT!"}})
            assertEquals(Kind.RESULT_MARK,d(s(l(pair[0],500,150),l(pair[1],500,180))).kind);
    }
    @Test public void resultReturnPriority(){
        Screen screen=s(l("VOCÊ",500,150),l("VENCEU!",500,180),l("PRÓXIMA BATALHA",500,700),l("OK",500,890));
        assertEquals("ok",d(screen).target.n);
        assertEquals(Kind.RESULT_MARK,d(s(l("YOU WIN",500,150),l("NEXT BATTLE",500,700))).kind);
    }
    @Test public void hubHeaderAndRewards(){
        assertEquals(Kind.NONE,d(s(l("Liga de Batalha GO",500,70),l("Batalhas disputadas: 2/5",500,250),l("BATALHAR",500,140))).kind);
        assertEquals(Kind.NEXT,d(s(l("Batalhas disputadas: 2/5",500,250),l("BATALHAR",500,140),l("BATALHAR",500,700))).kind);
        Screen rewards=s(l("Batalhas disputadas: 3/5",500,180),l("RESGATAR",250,500),l("RESGATAR",750,500),l("BATALHAR",500,850));
        assertEquals(Kind.REWARD,d(rewards).kind);
        assertEquals(250,d(rewards).target.x());
        assertEquals(Kind.REWARD,d(s(l("Batalhas disputadas: 3/5",500,180),l("RESGATAR",750,500),l("BATALHAR",500,850))).kind);
    }
    @Test public void leaguesAndTeamSafety(){
        Screen screen=s(l("ESCOLHA A SUA LIGA",500,100),l("Grande Liga",500,250),l("A SEGUIR",500,500),l("Liga Mestra",500,650));
        assertEquals(1,FlowRules.leagues(screen).size());
        assertEquals(Kind.TEAM,d(s(l("Escolha a sua equipe",500,100),l("USAR ESTA EQUIPE",500,700))).kind);
        assertEquals(Kind.BLOCKED,d(s(l("Escolha a sua equipe",500,100),l("Reide",500,300),l("USAR ESTA EQUIPE",500,700))).kind);
    }
    @Test public void activeSetWithBasicLabelAndHeader(){
        Decision decision=d(s(l("BATALHAR",500,110),l("LIGA DE BATALHA GO",500,200),l("RECOMPENSAS BÁSICAS",500,310),
            l("Batalhas disputadas: 2/5",500,690),l("BATALHAR",500,820)));
        assertEquals(Kind.NEXT,decision.kind);assertEquals(820,decision.target.y());
    }
    @Test public void separatedResultLines(){
        assertEquals(Kind.RESULT_MARK,d(s(l("VOCÊ",500,160),l("VENCEU!",500,290))).kind);
    }
    @Test public void completeSetSequence(){
        Screen first=s(l("Batalhas disputadas: 5/5",500,190),l("RESGATAR",250,450),l("RESGATAR",750,450),
            l("RESGATAR RECOMPENSAS DE RANQUE",500,750),l("BATALHAR",500,850));
        assertEquals(250,d(first).target.x());
        assertEquals("ok",FlowRules.decide(s(l("Recompensas recebidas",500,200),l("OK",500,800)),true,true,true,"",true).target.n);
        Screen second=s(l("Batalhas disputadas: 5/5",500,190),l("RESGATAR",750,450),l("RESGATAR RECOMPENSAS DE RANQUE",500,750));
        assertEquals(750,d(second).target.x());
        Screen rankClaim=s(l("Batalhas disputadas: 5/5",500,190),l("RESGATAR RECOMPENSAS",500,720),l("DE RANQUE",500,750));
        assertEquals(Kind.REWARD,d(rankClaim).kind);assertEquals(735,d(rankClaim).target.y());
        assertEquals("ok",d(s(l("Você atingiu o ranque 12",500,200),l("OK",500,800))).target.n);
        Screen newSet=s(l("LIGA DE BATALHA GO",500,200),l("RECOMPENSAS BÁSICAS",500,310),l("BATALHAR",500,820),
            l("RECOMPENSAS PREMIUM",800,310),l("BATALHAR",800,820));
        assertEquals(Kind.BASIC,d(newSet).kind);assertEquals(500,d(newSet).target.x());
    }
}
