package br.com.requeue.pvp;

/** Estado observável da última captura e do último toque. */
public final class DiagnosticSnapshot {
    public enum Result { OCIOSO, ENVIADO, AGUARDANDO_TRANSICAO, TRANSICAO_CONFIRMADA, NOVA_TENTATIVA, BLOQUEADO, CANCELADO, ERRO_OCR }
    private String ocr="nenhum",state="INATIVO",action="nenhuma",coordinates="nenhuma",pause="nenhuma";
    private double confidence;
    private Result result=Result.OCIOSO;
    private long waitedMs;
    public void screen(FlowRules.Screen s,FlowRules.Decision d,String machine){
        StringBuilder b=new StringBuilder();
        for(FlowRules.Line l:s.lines)b.append(l.text).append(" [").append(l.l).append(',').append(l.t).append(',').append(l.r).append(',').append(l.b).append("]\n");
        ocr=b.length()==0?"nenhum":b.toString().trim();state=machine+" / "+d.kind;confidence=d.confidence();
        target(d);
    }
    public void target(FlowRules.Decision d){action=d.kind+" / "+(d.target==null?"nenhum":d.target.text);
        coordinates=d.target==null?"nenhuma":d.target.x()+", "+d.target.y()+" ["+d.target.l+","+d.target.t+","+d.target.r+","+d.target.b+"]";}
    public void result(Result value,long elapsed,String reason){result=value;waitedMs=Math.max(0,elapsed);pause=reason==null||reason.isEmpty()?"nenhuma":reason;}
    public String format(){return "OCR: "+ocr+"\nEstado: "+state+" | confiança: "+confidence+"\nAção: "+action+
        "\nCoordenadas: "+coordinates+"\nResultado: "+result+"\nPausa: "+pause+"\nEspera_ms: "+waitedMs;}
}
