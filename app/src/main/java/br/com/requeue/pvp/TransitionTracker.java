package br.com.requeue.pvp;

/** Confirma uma mudança semântica após o toque, sem depender do texto OCR completo. */
public final class TransitionTracker {
    public enum State { IDLE, WAITING, CONFIRMING, CONFIRMED, STUCK, BLOCKED }
    private static final int MAX_UNCHANGED = 12;
    private String before = "", candidate = "";
    private int unchangedFrames, candidateFrames;

    public void reset() {
        before = candidate = "";
        unchangedFrames = candidateFrames = 0;
    }

    public void afterTap(String screenKey) {
        reset();
        before = screenKey;
    }

    public boolean waiting() { return !before.isEmpty(); }
    public int unchangedFrames() { return unchangedFrames; }

    public State observe(String screenKey, FlowRules.Kind kind) {
        if (kind == FlowRules.Kind.BLOCKED) { reset(); return State.BLOCKED; }
        if (!waiting()) return State.IDLE;
        if (before.equals(screenKey)) {
            candidate = "";
            candidateFrames = 0;
            return ++unchangedFrames >= MAX_UNCHANGED ? State.STUCK : State.WAITING;
        }
        if (!screenKey.equals(candidate)) {
            candidate = screenKey;
            candidateFrames = 1;
            return State.CONFIRMING;
        }
        if (++candidateFrames < 2) return State.CONFIRMING;
        reset();
        return State.CONFIRMED;
    }
}
