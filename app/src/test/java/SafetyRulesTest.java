import br.com.requeue.pvp.FlowRules;
import br.com.requeue.pvp.FlowRules.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafetyRulesTest {
    private Screen screen(String... texts){List<Line> lines=new ArrayList<>();int y=100;for(String t:texts){lines.add(new Line(t,100,y,800,y+30));y+=80;}return new Screen(lines);}
    private Decision decide(String... texts){return FlowRules.decide(screen(texts),true,true,true,"",true);}
    @Test public void originalNineteenScenarios(){FlowRulesTest.main(new String[0]);assertEquals(19,FlowRulesTest.tests);}
    @Test public void connectionErrorsBlock(){assertEquals(Kind.BLOCKED,decide("Network error","Retry").kind);}
    @Test public void encounterBlocks(){assertEquals(Kind.BLOCKED,decide("A wild Pokemon appeared","OK").kind);}
    @Test public void encounterBlocksOutsideBetweenMatches(){
        assertEquals(Kind.BLOCKED,FlowRules.decide(screen("Encounter","OK"),false,false,true,"",false).kind);
    }
    @Test public void englishPurchaseBlocks(){assertEquals(Kind.BLOCKED,decide("Confirm purchase","OK").kind);}
    @Test public void englishForfeitBlocks(){assertEquals(Kind.BLOCKED,decide("Forfeit","OK").kind);}
    @Test public void lowEvidenceDoesNotTap(){assertFalse(decide("Unknown dialog","OK").canTap());}
    @Test public void matchmakingDoesNotTap(){assertFalse(decide("Finding opponent","Cancel").canTap());}
    @Test public void selectedLeagueWaits(){Decision d=FlowRules.decide(screen("Choose your league","Great League"),true,true,false,"Ultra League",false);assertEquals(Kind.CHOICE,d.kind);}
    @Test public void dailyLimitBlocks(){assertEquals(Kind.BLOCKED,decide("Maximum number of battles reached").kind);}
    @Test public void basicAndPremiumPosition(){Decision d=FlowRules.decide(screen("Battles played: 5/5","Basic rewards","Battle","Premium rewards","Battle"),true,true,true,"",false);assertEquals(Kind.SWIPE_REWARDS,d.kind);assertNull(d.target);}
    @Test public void englishHubNextBattle(){assertEquals(Kind.NEXT,decide("GO Battle League","Battles played: 2/5","Next Battle").kind);}
    @Test public void englishHubBasicExcludesPremium(){
        Screen s=new Screen(Arrays.asList(
            new Line("GO Battle League",100,40,900,80),
            new Line("Basic Rewards",100,240,400,280),
            new Line("Battle",100,380,400,420),
            new Line("Premium Rewards",600,240,900,280),
            new Line("Battle",600,380,900,420),
            new Line("Battles played: 0/5",100,120,900,150)));
        Decision d=FlowRules.decide(s,true,true,true,"",false);
        assertEquals(Kind.BASIC,d.kind);
        assertTrue(d.target.x()<500);
    }
    @Test public void englishHubClaim(){assertEquals(Kind.REWARD,decide("GO Battle League","Battles played: 5/5","Claim").kind);}
    @Test public void cancelMatchmakingNeverTaps(){assertFalse(decide("Cancel matchmaking","Next Battle").canTap());}
}
