package br.com.requeue.pvp;

/** Detecta o botão circular teal na parte inferior da tela de resultado. */
public final class CircularButtonDetector {
    public interface Pixels { int rgb(int x,int y); }
    public static final class Point {
        public final int x,y;
        Point(int x,int y){this.x=x;this.y=y;}
    }
    private static int distance(int a,int b){
        return Math.abs((a>>16&255)-(b>>16&255))+Math.abs((a>>8&255)-(b>>8&255))+Math.abs((a&255)-(b&255));
    }
    private static boolean isTealButton(int rgb){
        int r=rgb>>16&255,g=rgb>>8&255,b=rgb&255;
        return r<=115&&g>=95&&b>=105&&g-r>=40&&b-r>=45&&g-b<=35;
    }
    public static Point find(Pixels pixels,int width,int height,int minY){
        Point best=null;int bestScore=Integer.MIN_VALUE;
        int r1=Math.max(1,width*20/1000),r2=Math.max(1,width*38/1000),outer=width*75/1000;
        for(int y=Math.max(880,minY);y<=965;y+=5)for(int x=450;x<=550;x+=5){
            int cx=x*width/1000,cy=y*height/1000;
            if(cx-r2<0||cx+r2>=width||cy-r2<0||cy+r2>=height)continue;
            int[] in={pixels.rgb(cx+r1,cy),pixels.rgb(cx-r1,cy),pixels.rgb(cx,cy+r1),pixels.rgb(cx,cy-r1),
                    pixels.rgb(cx+r2,cy),pixels.rgb(cx-r2,cy),pixels.rgb(cx,cy+r2),pixels.rgb(cx,cy-r2)};
            int hits=0,red=0,green=0,blue=0;
            for(int c:in){
                if(isTealButton(c)){hits++;red+=c>>16&255;green+=c>>8&255;blue+=c&255;}
            }
            if(hits<6)continue;
            int disk=(red/hits<<16)|(green/hits<<8)|(blue/hits);
            int[] ox={cx+outer,cx-outer,cx,cx},oy={cy,cy,cy+outer,cy-outer};
            int contrast=0,count=0;boolean valid=true;
            for(int i=0;i<4;i++){
                if(ox[i]<0||ox[i]>=width||oy[i]<0||oy[i]>=height)continue;
                int c=pixels.rgb(ox[i],oy[i]);
                if(isTealButton(c)){valid=false;break;}
                contrast+=distance(disk,c);count++;
            }
            if(!valid||count==0||contrast/count<90)continue;
            int score=hits*1000+contrast/count-Math.abs(x-500);
            if(score>bestScore){bestScore=score;best=new Point(x,y);}
        }
        return best;
    }
    private CircularButtonDetector(){}
}
