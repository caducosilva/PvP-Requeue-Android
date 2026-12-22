import br.com.requeue.pvp.FlowRules;
import br.com.requeue.pvp.FlowRules.*;
import br.com.requeue.pvp.EncounterThrowPlan;
import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class EncounterCaptureTest {
    private static Line l(String text,int left,int top,int right,int bottom){return new Line(text,left,top,right,bottom);}
    private static Screen s(Line... lines){return new Screen(Arrays.asList(lines));}
    private static Decision decide(Screen screen,boolean auto,boolean after){
        return FlowRules.decide(screen,true,true,true,"",false,auto,after);
    }
    @Test public void clippedVictoryInNewSetIsBasic(){
        Screen screen=s(l("LIGA DE BATALHA GO",350,100,650,115),
            l("Escolha um nível de recompensa para entrar",200,200,800,215),
            l("na Liga de Batalha GO.",300,220,700,235),
            l("RECOMPENSAS BÁSICAS",250,300,750,320),
            l("vitória",86,816,170,826),l("BATALHAR",378,879,622,892),
            l("REC",273,989,318,1000),l("IDENSAS PREMIL IM",403,988,736,1000));
        Decision d=decide(screen,true,false);
        assertEquals(Kind.BASIC,d.kind);assertEquals(378,d.target.l);assertEquals(879,d.target.t);
    }
    private Screen mareanie(boolean berries){return berries?
        s(l("RA",850,40,900,70),l("Mareanie / PC550",350,300,650,330),l("Fruta Frambo",100,800,300,830)):
        s(l("RA",850,40,900,70),l("Mareanie / PC550",350,300,650,330));}
    @Test public void mareanieAndManualMode(){
        assertEquals(Kind.ENCOUNTER_THROW,decide(mareanie(true),true,false).kind);
        assertEquals(Kind.BLOCKED,decide(mareanie(true),false,false).kind);
        assertEquals(Kind.ENCOUNTER_THROW,decide(mareanie(false),true,false).kind);
    }
    @Test public void combatIsNotEncounter(){
        assertEquals(Kind.NONE,decide(s(l("Ataques ágeis",100,200,400,230),l("Shield",700,300,900,330),l("PC 2497",400,350,600,380)),true,false).kind);
    }
    @Test public void captureSummaryAndProfile(){
        Screen summary=s(l("Mareanie foi pego!",300,200,700,240),l("Poeira Estelar +100",300,350,700,380),
            l("PE +100",300,400,700,430),l("OK",450,750,550,780));
        assertEquals(Kind.ENCOUNTER_OK,decide(summary,true,true).kind);
        Decision profile=decide(s(l("Mareanie",300,200,700,230),l("AUMENTAR PODER",300,700,700,730),
            l("EVOLUIR",350,800,650,830)),true,true);
        assertEquals(Kind.ENCOUNTER_CLOSE,profile.kind);assertNull(profile.target);
    }
    @Test public void safetyBlocks(){
        assertEquals(Kind.BLOCKED,decide(s(l("Sem Pokébolas",300,300,700,340)),true,true).kind);
        assertEquals(Kind.BLOCKED,decide(s(l("Armazenamento de Pokémon cheio",200,300,800,340)),true,true).kind);
    }
    @Test public void throwPlanCyclesAndStops(){
        int[] end={335,275,395};int[] duration={220,190,250};
        for(int i=0;i<15;i++){EncounterThrowPlan p=EncounterThrowPlan.forAttempt(i);
            assertEquals(end[i%3],p.yEnd);assertEquals(duration[i%3],p.durationMs);}
        assertEquals(4200,EncounterThrowPlan.COOLDOWN_MS);
        try{EncounterThrowPlan.forAttempt(15);fail("15 excede o limite");}catch(IllegalArgumentException expected){}
    }
}
