import br.com.requeue.pvp.*;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class DiagnosticSnapshotTest {
    @Test public void formatsSevenLiveFields(){
        FlowRules.Line line=new FlowRules.Line("BATALHAR",450,800,550,840);
        FlowRules.Screen screen=new FlowRules.Screen(Arrays.asList(line));
        FlowRules.Decision decision=new FlowRules.Decision(FlowRules.Kind.NEXT,line,"Próxima",Collections.emptyList());
        DiagnosticSnapshot snapshot=new DiagnosticSnapshot();
        snapshot.screen(screen,decision,"ENTRE_BATALHAS");
        snapshot.result(DiagnosticSnapshot.Result.ENVIADO,1234,"espera manual");
        String value=snapshot.format();
        for(String part:new String[]{"OCR: BATALHAR [450,800,550,840]","Estado: ENTRE_BATALHAS / NEXT","confiança: 0.85",
            "Ação: NEXT / BATALHAR","Coordenadas: 500, 820 [450,800,550,840]","Resultado: ENVIADO","Pausa: espera manual","Espera_ms: 1234"})assertTrue(value,value.contains(part));
    }
}
