import br.com.requeue.pvp.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class UltraPreferenceTest {
    private FlowRules.Screen screen(String... names){
        List<FlowRules.Line> lines=new ArrayList<>();lines.add(new FlowRules.Line("ESCOLHA A SUA LIGA",200,100,800,130));
        int y=200;for(String name:names){lines.add(new FlowRules.Line(name,250,y,750,y+20));y+=90;}
        return new FlowRules.Screen(lines);
    }
    @Test public void megaThenStandardThenManual(){
        assertEquals("Ultra-liga: Megaedição",FlowRules.decide(screen("Ultra-liga","Ultra-liga: Megaedição"),true,true,false,null,false).target.text);
        assertEquals("Ultra-liga",FlowRules.decide(screen("Ultra-liga"),true,true,false,null,false).target.text);
        assertEquals(FlowRules.Kind.CHOICE,FlowRules.decide(screen("Grande Liga"),true,true,false,null,false).kind);
    }
    @Test public void capAndFuture(){
        FlowRules.Screen s=screen("Ultra-liga", "PC máximo por Pokémon: 2.500", "PRÓXIMOS EVENTOS", "Ultra-liga: Megaedição");
        assertEquals(1,FlowRules.leagues(s).size());
        assertTrue(FlowRules.hasUltraCap(s,FlowRules.leagues(s).get(0)));
        assertFalse(FlowRules.hasUltraCap(screen("Ultra-liga"),FlowRules.leagues(screen("Ultra-liga")).get(0)));
    }
}
