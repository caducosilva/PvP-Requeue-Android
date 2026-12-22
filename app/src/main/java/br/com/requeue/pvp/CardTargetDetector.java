package br.com.requeue.pvp;

/** Localiza o centro de uma região colorida ao redor de um rótulo OCR. Coordenadas 0–1000. */
public final class CardTargetDetector {
    public interface Pixels { int rgb(int x,int y); }
    public enum Type { GOLD, GREEN, WHITE }
    private static boolean matches(int c,Type type) {
        int r=(c>>16)&255,g=(c>>8)&255,b=c&255;
        if(type==Type.GOLD)return r>135&&g>90&&b<g*0.85&&r>b*1.4;
        if(type==Type.GREEN)return g>90&&g>r*1.12&&g>=b;
        return r>180&&g>180&&b>175&&Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))<42;
    }
    public static CircularButtonDetector.Point find(Pixels pixels,int width,int height,FlowRules.Line label,Type type) {
        if(width<1||height<1||label==null)return null;
        int cx=label.x(),cy=type==Type.GOLD?Math.max(0,label.t-48):label.y();
        int minY=type==Type.GOLD?Math.max(0,label.t-95):type==Type.WHITE?Math.max(0,label.t-15):Math.max(0,label.t-25);
        int maxY=type==Type.GOLD?Math.max(0,label.t-15):type==Type.WHITE?Math.min(999,label.b+40):Math.min(999,label.b+25);
        int minX=type==Type.GOLD?Math.max(0,label.l-10):type==Type.WHITE?Math.max(0,label.l):Math.max(0,label.l-20);
        int maxX=type==Type.GOLD?Math.min(999,label.r+10):type==Type.WHITE?Math.min(999,label.r):Math.min(999,label.r+20);
        int bestX=-1,bestY=-1,best=0;
        for(int y=minY;y<=maxY;y+=5)
            for(int x=minX;x<=maxX;x+=5){
                if(!matches(pixels.rgb(x*width/1000,y*height/1000),type))continue;
                int score=0;
                for(int dy=-20;dy<=20;dy+=10)for(int dx=-25;dx<=25;dx+=10){
                    int px=x+dx,py=y+dy;
                    if(px>=minX&&px<=maxX&&py>=minY&&py<=maxY&&matches(pixels.rgb(px*width/1000,py*height/1000),type))score++;
                }
                score=score*100-Math.abs(x-cx)-Math.abs(y-cy);
                if(score>best){best=score;bestX=x;bestY=y;}
            }
        if(best>=1300)return new CircularButtonDetector.Point(bestX,bestY);
        if(type==Type.GOLD&&label.t>400)return new CircularButtonDetector.Point(label.x(),Math.max(0,label.t-48));
        return null;
    }
    private CardTargetDetector(){}
}
