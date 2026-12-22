import br.com.requeue.pvp.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class S25UltraRegressionTest {
    private FlowRules.Line line(String text,int l,int t,int r,int b){return new FlowRules.Line(text,l,t,r,b);}
    private FlowRules.Screen screen(FlowRules.Line... lines){return new FlowRules.Screen(Arrays.asList(lines));}
    private FlowRules.Decision choose(FlowRules.Screen s){return FlowRules.decide(s,true,true,false,null,false);}
    @Test public void rankRewardSplitAfterDeUsesBothLines(){
        FlowRules.Decision d=choose(screen(line("Batalhas disputadas: 5/5",200,200,700,230),
            line("RESGATAR RECOMPENSAS DE",198,805,786,818),line("RANQUE!",422,826,602,842)));
        assertEquals(FlowRules.Kind.REWARD,d.kind);
        assertEquals(805,d.target.t);assertEquals(842,d.target.b);assertEquals(823,d.target.y());
    }
    @Test public void welcomeRequiresLeagueContext(){
        FlowRules.Line button=line("VAMOS NESSA!",327,886,669,899);
        assertEquals(button,choose(screen(line("Boas-vindas à Liga de",187,660,811,691),
            line("Batalha GO!",322,700,674,723),button)).target);
        assertEquals(FlowRules.Kind.NONE,choose(screen(button)).kind);
        assertEquals(FlowRules.Kind.BLOCKED,choose(screen(line("bolsa está cheia",100,100,800,130),
            line("Boas-vindas à Liga de Batalha GO!",100,660,800,723),button)).kind);
    }
    @Test public void finishedHubSwipesInsteadOfGreyBattle(){
        FlowRules.Screen s=screen(line("Batalhas disputadas: 5/5",200,200,700,230),
            line("RECOMPENSAS BÁSICAS",180,500,820,530),line("BATALHAR",350,850,650,870));
        FlowRules.Decision d=choose(s);
        assertEquals(FlowRules.Kind.SWIPE_REWARDS,d.kind);assertNull(d.target);
        assertTrue(SemanticScreenKey.of(s,d).contains("SWIPE_REWARDS"));
    }
    @Test public void semanticKeyUsesRawTargetAndCenteredBuckets(){
        FlowRules.Line a=line("BATALHAR",499,824,499,824),b=line("BATALHAR",500,824,500,824);
        FlowRules.Screen s=screen(a);
        assertEquals(SemanticScreenKey.of(s,new FlowRules.Decision(FlowRules.Kind.BASIC,a,"",Collections.emptyList())),
            SemanticScreenKey.of(s,new FlowRules.Decision(FlowRules.Kind.BASIC,b,"",Collections.emptyList())));
        assertTrue(SemanticScreenKey.of(s,new FlowRules.Decision(FlowRules.Kind.BASIC,line("BATALHAR",500,825,500,825),"",Collections.emptyList())).endsWith("|17"));
        FlowRules.Screen reward=screen(line("Batalhas disputadas",100,100,500,130),line("RESGATAR",125,759,289,772));
        FlowRules.Decision raw=FlowRules.decide(reward,true,true,false,null,false);
        assertEquals(FlowRules.Kind.REWARD,raw.kind);
        FlowRules.Decision visual=new FlowRules.Decision(raw.kind,line("RESGATAR",206,713,208,715),raw.status,raw.leagues);
        assertNotEquals(SemanticScreenKey.of(reward,raw),SemanticScreenKey.of(reward,visual));
        TransitionTracker tracker=new TransitionTracker();tracker.afterTap(SemanticScreenKey.of(reward,raw));
        assertEquals(TransitionTracker.State.WAITING,tracker.observe(SemanticScreenKey.of(reward,raw),raw.kind));
    }
    @Test public void leagueTitlesAndFutureBoundary(){
        FlowRules.Screen s=screen(line("ESCOLHA A SUA LIGA",200,100,800,130),
            line("Copa Festiva: edição",250,220,750,240),line("da Grande Liga",250,245,750,265),
            line("Ultra-liga",250,350,750,370));
        assertEquals(2,FlowRules.leagues(s).size());assertEquals("Ultra-liga",choose(s).target.text);
        FlowRules.Screen cup=screen(line("ESCOLHA A SUA LIGA",200,100,800,130),
            line("Copa Festiva: edição",250,220,750,240),line("da Ultra-liga",250,245,750,265));
        assertEquals(FlowRules.Kind.CHOICE,choose(cup).kind);
        FlowRules.Screen future=screen(line("ESCOLHA A SUA LIGA",200,100,800,130),
            line("Grande Liga",250,220,750,240),line("VEJA O QUE VEMA SEGUIR EM 22 DE",200,300,800,330),
            line("Ultra-liga",250,350,750,370));
        assertEquals(1,FlowRules.leagues(future).size());assertEquals(FlowRules.Kind.CHOICE,choose(future).kind);
    }
    @Test public void megaTwoLinesAndCap(){
        FlowRules.Screen s=screen(line("ESCOLHA A SUA LIGA",200,100,800,130),
            line("Ultra-liga",250,200,750,220),line("PC máximo: 2.500",250,240,750,260),
            line("Ultra-liga:",250,330,750,350),line("Megaedição",250,355,750,375),
            line("PC máximo: 2.500",250,390,750,410));
        assertEquals("Ultra-liga:",choose(s).target.text);
        FlowRules.Screen bad=screen(line("ESCOLHA A SUA LIGA",200,100,800,130),
            line("Ultra-liga",250,200,750,220),line("PC máximo: 1.500",250,240,750,260));
        assertEquals(FlowRules.Kind.CHOICE,choose(bad).kind);
    }
    @Test public void resultFlickerAndBlockedStorage(){
        assertTrue(screen(line("VENCEU!",250,300,700,330),line("PRÓXIMA BATALHA",278,842,718,858)).result());
        assertTrue(screen(line("vỌCE",250,290,700,310),line("VENCEUA",250,320,700,340)).result());
        for(String term:new String[]{"bolsa está cheia","item bag is full","armazenamento de pokémon","pokémon box is full","pokemon storage is full"})
            assertEquals(term,FlowRules.Kind.BLOCKED,FlowRules.decide(screen(line(term,100,100,800,130)),true,true,false,null,false).kind);
    }
    @Test public void detectorStaysInsideCards(){
        FlowRules.Line reward=line("RESGATAR",125,759,289,772);
        CircularButtonDetector.Point gold=CardTargetDetector.find((x,y)->y<664?0xffffcc20:0xff202020,1000,1000,reward,CardTargetDetector.Type.GOLD);
        assertEquals(711,gold.y,5);
        FlowRules.Line league=line("Ultra-liga",350,400,650,420);
        assertNull(CardTargetDetector.find((x,y)->y<385?0xfff7f7f7:0xff202020,1000,1000,league,CardTargetDetector.Type.WHITE));
        FlowRules.Line team=line("USAR ESTA EQUIPE",350,860,650,882);
        assertNull(CardTargetDetector.find((x,y)->y<835?0xff20d050:0xff202020,1000,1000,team,CardTargetDetector.Type.GREEN));
    }
}
