import br.com.requeue.pvp.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class CardTargetDetectorTest {
    private static CircularButtonDetector.Point find(FlowRules.Line line,CardTargetDetector.Type type,int color,int l,int t,int r,int b){
        return CardTargetDetector.find((x,y)->x>=l&&x<=r&&y>=t&&y<=b?color:0xff202020,1000,1000,line,type);
    }
    @Test public void rewardAboveLabel(){
        CircularButtonDetector.Point p=find(new FlowRules.Line("RESGATAR",125,759,289,772),CardTargetDetector.Type.GOLD,0xffffca20,105,690,305,745);
        assertNotNull(p);assertTrue(p.y<759);assertTrue(p.x>=105&&p.x<=305);
    }
    @Test public void greenBottomNotTab(){
        CircularButtonDetector.Point p=find(new FlowRules.Line("BATALHAR",378,818,622,832),CardTargetDetector.Type.GREEN,0xff20d050,350,795,650,855);
        assertNotNull(p);assertTrue(p.y>795);
    }
    @Test public void whiteLeagueAndNegative(){
        FlowRules.Line line=new FlowRules.Line("Ultra-liga",350,400,650,420);
        assertNotNull(find(line,CardTargetDetector.Type.WHITE,0xfff7f7f7,300,370,700,470));
        assertNull(find(line,CardTargetDetector.Type.WHITE,0xff777777,300,370,700,470));
    }
}
