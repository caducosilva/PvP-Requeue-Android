package br.com.requeue.pvp;

/** Limites do painel em pixels, calculados a partir de medidas de tela e densidade. */
public final class PanelLimits {
    private PanelLimits() {}
    public static int details(int screenHeight,int top,int densityPxPerDp) {
        return Math.max(0,Math.min(460*densityPxPerDp,screenHeight-top-48*densityPxPerDp));
    }
    public static int diagnostics(int densityPxPerDp) { return 140*densityPxPerDp; }
}
