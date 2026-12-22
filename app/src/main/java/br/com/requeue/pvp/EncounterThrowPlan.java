package br.com.requeue.pvp;

/** Ritmo e força dos arremessos, independentes do Android. */
public final class EncounterThrowPlan {
    public static final int MAX_THROWS=15;
    public static final long COOLDOWN_MS=4200;
    public final int yEnd, durationMs;
    private EncounterThrowPlan(int yEnd,int durationMs){this.yEnd=yEnd;this.durationMs=durationMs;}
    public static EncounterThrowPlan forAttempt(int attempt){
        if(attempt<0||attempt>=MAX_THROWS)throw new IllegalArgumentException("Limite de arremessos");
        switch(attempt%3){
            case 1:return new EncounterThrowPlan(275,190);
            case 2:return new EncounterThrowPlan(395,250);
            default:return new EncounterThrowPlan(335,220);
        }
    }
}
