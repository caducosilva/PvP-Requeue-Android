import br.com.requeue.pvp.CircularButtonDetector;
import org.junit.Test;
import static org.junit.Assert.*;

public class CircularButtonDetectorTest {
    @Test public void realTealDiskOnAsymmetricBackground(){
        CircularButtonDetector.Pixels image=(x,y)->{
            int dx=x-720,dy=y-2933,rr=dx*dx+dy*dy;
            if(rr<12*12)return 0xffffff;
            if(rr<62*62)return 0x1c8594;
            if(rr<78*78)return 0x55d3bd;
            return x<720?0x774e44:0x0e1914;
        };
        CircularButtonDetector.Point p=CircularButtonDetector.find(image,1440,3120,883);
        assertNotNull(p);assertTrue(Math.abs(p.x-500)<=20);assertTrue(Math.abs(p.y-940)<=20);
    }
    @Test public void noDisk(){assertNull(CircularButtonDetector.find((x,y)->0x0e1914,1440,3120,880));}
    @Test public void greenNextBattleAboveMinY(){
        CircularButtonDetector.Pixels image=(x,y)->(x-720)*(x-720)+(y-2650)*(y-2650)<80*80?0x63d4a0:0x0e1914;
        assertNull(CircularButtonDetector.find(image,1440,3120,883));
    }
    @Test public void fullTealScreenIsNotCircular(){
        assertNull(CircularButtonDetector.find((x,y)->0x1c8594,1440,3120,880));
    }
}
