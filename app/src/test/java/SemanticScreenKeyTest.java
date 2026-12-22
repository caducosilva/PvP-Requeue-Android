import br.com.requeue.pvp.FlowRules;
import br.com.requeue.pvp.SemanticScreenKey;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class SemanticScreenKeyTest {
    @Test public void resultKeyStaysStableWhenOcrTargetChanges(){
        FlowRules.Screen first=new FlowRules.Screen(Arrays.asList(
            new FlowRules.Line("ÓTIMA TENTATIVA!",300,400,700,450),
            new FlowRules.Line("PRÓXIMA BATALHA",278,842,718,858)));
        FlowRules.Screen second=new FlowRules.Screen(Arrays.asList(
            new FlowRules.Line("ÖTIMA TENTATIVA!",300,400,700,450),
            new FlowRules.Line("PRÓXIMA BATALHA",280,845,720,861)));
        FlowRules.Decision decision=new FlowRules.Decision(FlowRules.Kind.RESULT_MARK,null,"Resultado",null);
        assertEquals("RESULT|",SemanticScreenKey.of(first,decision));
        assertEquals("RESULT|",SemanticScreenKey.of(second,decision));
    }
}
