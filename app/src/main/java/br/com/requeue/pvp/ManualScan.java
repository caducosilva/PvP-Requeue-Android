package br.com.requeue.pvp;

/** Motivo da captura solicitada pelo painel. */
public enum ManualScan {
    NONE, LEAGUES, DIAGNOSTIC, CALIBRATE;
    public boolean readsLeagues() { return this==LEAGUES; }
    public boolean calibrates() { return this==CALIBRATE; }
    public boolean showsDiagnostics() { return this==DIAGNOSTIC; }
}
