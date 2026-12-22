import br.com.requeue.pvp.TransitionTracker;
import br.com.requeue.pvp.FlowRules.Kind;
import br.com.requeue.pvp.FlowRules;
import br.com.requeue.pvp.SemanticScreenKey;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class TransitionTrackerTest {
    @Test public void clockNoiseDoesNotResetUnchangedCount() {
        TransitionTracker t=new TransitionTracker();
        t.afterTap("NEXT|next battle");
        assertEquals(TransitionTracker.State.WAITING,t.observe("NEXT|next battle",Kind.NEXT));
        assertEquals(TransitionTracker.State.WAITING,t.observe("NEXT|next battle",Kind.NEXT));
        assertEquals(2,t.unchangedFrames());
        assertEquals(TransitionTracker.State.CONFIRMING,t.observe("BASIC|battle",Kind.BASIC));
        assertEquals(TransitionTracker.State.CONFIRMED,t.observe("BASIC|battle",Kind.BASIC));
    }
    @Test public void unchangedScreenPausesAtLimit() {
        TransitionTracker t=new TransitionTracker();t.afterTap("REWARD|claim");
        for(int i=0;i<11;i++)assertEquals(TransitionTracker.State.WAITING,t.observe("REWARD|claim",Kind.REWARD));
        assertEquals(TransitionTracker.State.STUCK,t.observe("REWARD|claim",Kind.REWARD));
    }
    @Test public void blockedInterruptsTransitionImmediately() {
        TransitionTracker t=new TransitionTracker();t.afterTap("NEXT|next battle");
        assertEquals(TransitionTracker.State.BLOCKED,t.observe("BLOCKED|connection error",Kind.BLOCKED));
        assertFalse(t.waiting());
    }
    @Test public void unstableCandidateNeedsTwoConsecutiveReadings() {
        TransitionTracker t=new TransitionTracker();t.afterTap("NEXT");
        assertEquals(TransitionTracker.State.CONFIRMING,t.observe("BASIC",Kind.BASIC));
        assertEquals(TransitionTracker.State.WAITING,t.observe("NEXT",Kind.NEXT));
        assertEquals(TransitionTracker.State.CONFIRMING,t.observe("BASIC",Kind.BASIC));
        assertEquals(TransitionTracker.State.CONFIRMED,t.observe("BASIC",Kind.BASIC));
    }
    @Test public void teamScreenRemainsSameAfterFlowContextChanges() {
        FlowRules.Screen screen=new FlowRules.Screen(Arrays.asList(
            new FlowRules.Line("Choose your team",100,100,900,150),
            new FlowRules.Line("Use this team",100,700,900,750)));
        FlowRules.Decision before=FlowRules.decide(screen,true,true,true,"",false);
        FlowRules.Decision after=FlowRules.decide(screen,false,false,true,"",false);
        assertEquals(Kind.TEAM,before.kind);assertEquals(Kind.NONE,after.kind);
        assertEquals(SemanticScreenKey.of(screen,before),SemanticScreenKey.of(screen,after));
    }
    @Test public void clockTextDoesNotChangeSemanticKey() {
        FlowRules.Screen a=new FlowRules.Screen(Arrays.asList(
            new FlowRules.Line("GO Battle League",100,40,900,80),
            new FlowRules.Line("Battles played: 2/5",100,100,900,140),
            new FlowRules.Line("Next Battle",100,500,900,550),
            new FlowRules.Line("12:01",800,0,950,30)));
        FlowRules.Screen b=new FlowRules.Screen(Arrays.asList(
            new FlowRules.Line("GO Battle League",100,40,900,80),
            new FlowRules.Line("Battles played: 2/5",100,100,900,140),
            new FlowRules.Line("Next Battle",100,500,900,550),
            new FlowRules.Line("12:02",800,0,950,30)));
        assertEquals(SemanticScreenKey.of(a,FlowRules.decide(a,true,true,true,"",false)),
            SemanticScreenKey.of(b,FlowRules.decide(b,true,true,true,"",false)));
    }
}
