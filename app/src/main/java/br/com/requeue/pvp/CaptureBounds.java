package br.com.requeue.pvp;

/** Recorte de uma janela limitado à imagem capturada. */
public final class CaptureBounds {
    public final int left, top, width, height;
    private CaptureBounds(int left, int top, int width, int height) {
        this.left=left; this.top=top; this.width=width; this.height=height;
    }
    public static CaptureBounds clamp(int left,int top,int right,int bottom,int frameWidth,int frameHeight) {
        int l=Math.max(0,Math.min(frameWidth,left));
        int t=Math.max(0,Math.min(frameHeight,top));
        int r=Math.max(0,Math.min(frameWidth,right));
        int b=Math.max(0,Math.min(frameHeight,bottom));
        return r>l&&b>t?new CaptureBounds(l,t,r-l,b-t):null;
    }
}
