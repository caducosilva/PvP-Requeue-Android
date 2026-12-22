import br.com.requeue.pvp.CaptureBounds;
import br.com.requeue.pvp.ManualScan;
import br.com.requeue.pvp.PanelLimits;
import org.junit.Test;
import static org.junit.Assert.*;

public class PanelSafetyTest {
    @Test public void diagnosticDoesNotSelectLeagueOrCalibrate() {
        assertTrue(ManualScan.DIAGNOSTIC.showsDiagnostics());
        assertFalse(ManualScan.DIAGNOSTIC.readsLeagues());
        assertFalse(ManualScan.DIAGNOSTIC.calibrates());
        assertTrue(ManualScan.LEAGUES.readsLeagues());
        assertTrue(ManualScan.CALIBRATE.calibrates());
        assertFalse(ManualScan.NONE.showsDiagnostics());
    }
    @Test public void fullScreenCropClampsOverscan() {
        CaptureBounds c=CaptureBounds.clamp(-12,-4,1100,2405,1080,2400);
        assertNotNull(c);assertEquals(0,c.left);assertEquals(0,c.top);
        assertEquals(1080,c.width);assertEquals(2400,c.height);
        assertNull(CaptureBounds.clamp(-30,10,-1,50,1080,2400));
    }
    @Test public void scrollAreasStayWithinScreen() {
        assertEquals(460,PanelLimits.details(1000,100,1));
        assertEquals(252,PanelLimits.details(500,200,1));
        assertEquals(140,PanelLimits.diagnostics(1));
    }
}
