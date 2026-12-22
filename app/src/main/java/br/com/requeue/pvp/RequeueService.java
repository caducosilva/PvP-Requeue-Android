package br.com.requeue.pvp;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.SharedPreferences;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.util.Log;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.hardware.HardwareBuffer;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.io.*;
import java.util.*;

/** Serviço independente. Não faz injeção nem altera o aplicativo alvo. */
public class RequeueService extends AccessibilityService {
    private static final String GAME="com.nianticlabs.pokemongo";
    private static final int PREFS_VERSION=2;
    private static final int TEAL=Color.rgb(65,223,195), DARK=Color.rgb(17,26,33);
    private final Handler handler=new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private LinearLayout panel, details, leagueButtons;
    private ScrollView detailsScroll;
    private TextView status, toggle, mode, compact, diagnostics, history, diagnosticToggle, catchToggle;
    private WindowManager.LayoutParams panelParams;
    private SharedPreferences prefs;
    private TextRecognizer recognizer;
    private boolean enabled=false, paused=false, between=false, busy=false, expanded=false, first=true;
    private boolean gesture=false, armFromHub=true, leaguePassed=false, readyFromLeague=false, afterReward=false;
    private boolean autoCatch=true, afterEncounter=false;
    private int encounterThrows=0, encounterStable=0;
    private long lastEncounterThrow=0;
    private String selected="", lastChoices="";
    private int cycles=0, epoch=0, pendingCount=0, absentCount=0;
    private String pendingKey="", lastKey="";
    private String actionKind="";
    private final TransitionTracker transition=new TransitionTracker();
    private final ArrayDeque<String> recent=new ArrayDeque<>();
    private boolean diagnosticMode=false;
    private int captureFailures=0, tapRetries=0;
    private int rewardSwipes=0;
    private long lastRewardSwipe=0;
    private String diagnosticText="";
    private final DiagnosticSnapshot snapshot=new DiagnosticSnapshot();
    private long lastProgress=0, lastTap=0;
    private long backgroundSince=0;
    private boolean leagueVisualWarning=false;
    private View calibrationView;
    private Bitmap calibrationBitmap;
    private FlowRules.Screen calibrationScreen;

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        prefs=getSharedPreferences("requeue",MODE_PRIVATE);
        if(prefs.getInt("prefs_version",1)<PREFS_VERSION)
            prefs.edit().putInt("prefs_version",PREFS_VERSION).putBoolean("first",false).remove("selected").apply();
        first=prefs.getBoolean("first",false);
        selected=prefs.getString("selected",null);
        autoCatch=prefs.getBoolean("auto_catch",true);
        recognizer=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        createPanel();
        handler.post(tick);
    }

    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable background(int color,int radius) {
        GradientDrawable d=new GradientDrawable();d.setCornerRadius(dp(radius));d.setColor(color);return d;
    }
    private TextView label(String value,float size,int color) {
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        t.setPadding(dp(8),dp(6),dp(8),dp(6));return t;
    }
    private TextView action(String text,Runnable task) {
        TextView t=label(text,14,Color.WHITE);t.setGravity(Gravity.CENTER);
        t.setBackground(background(Color.rgb(36,52,62),9));t.setOnClickListener(v->task.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,dp(4),0,0);t.setLayoutParams(p);return t;
    }
    private void createPanel() {
        panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(7),dp(5),dp(7),dp(5));panel.setBackground(background(DARK,13));
        compact=label("PvP • OFF",15,Color.LTGRAY);compact.setGravity(Gravity.CENTER);
        compact.setOnTouchListener(new View.OnTouchListener(){
            float downX,downY;int startX,startY;boolean moved;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getRawX();downY=e.getRawY();startX=panelParams.x;startY=panelParams.y;moved=false;return true;}
                if(e.getAction()==MotionEvent.ACTION_MOVE){int dx=Math.round(e.getRawX()-downX),dy=Math.round(e.getRawY()-downY);
                    if(Math.abs(dx)>dp(5)||Math.abs(dy)>dp(5))moved=true;
                    if(moved){panelParams.x=Math.max(0,startX-dx);panelParams.y=Math.max(0,startY+dy);wm.updateViewLayout(panel,panelParams);}return true;}
                if(e.getAction()==MotionEvent.ACTION_UP){if(!moved)v.performClick();return true;}return false;
            }
        });
        compact.setOnClickListener(v->{expanded=!expanded;detailsScroll.setVisibility(expanded?View.VISIBLE:View.GONE);
            panelParams.width=expanded?dp(265):WindowManager.LayoutParams.WRAP_CONTENT;wm.updateViewLayout(panel,panelParams);});
        panel.addView(compact);
        detailsScroll=new ScrollView(this){
            @Override protected void onMeasure(int widthSpec,int heightSpec){
                int top=panelParams==null?dp(100):panelParams.y;
                int limit=PanelLimits.details(getResources().getDisplayMetrics().heightPixels,top,dp(1));
                super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));
            }
        };detailsScroll.setFillViewport(false);
        detailsScroll.setVisibility(View.GONE);
        panel.addView(detailsScroll,new LinearLayout.LayoutParams(-1,-2));
        details=new LinearLayout(this);details.setOrientation(LinearLayout.VERTICAL);
        detailsScroll.addView(details);
        status=label("Desativado",13,Color.WHITE);details.addView(status);
        toggle=action("Ativar requeue",()->{if(enabled)stop("Pausado");else start();});details.addView(toggle);
        details.addView(action("Desativar",()->{stop("Desativado");between=false;readyFromLeague=false;}));
        catchToggle=action("",()->{autoCatch=!autoCatch;prefs.edit().putBoolean("auto_catch",autoCatch).apply();
            catchToggle.setText("Capturar recompensa: "+(autoCatch?"ON":"OFF"));
            encounterStable=0;
        });details.addView(catchToggle);
        catchToggle.setText("Capturar recompensa: "+(autoCatch?"ON":"OFF"));
        history=label("Últimas ações: nenhuma",11,Color.LTGRAY);details.addView(history);
        diagnosticToggle=action("Diagnóstico OCR: OFF",()->{
            diagnosticMode=!diagnosticMode;
            diagnosticToggle.setText(diagnosticMode?"Diagnóstico OCR: ON":"Diagnóstico OCR: OFF");
            if(diagnosticMode)scanOnce(ManualScan.DIAGNOSTIC);
            else diagnostics.setText("OCR desligado");
        });details.addView(diagnosticToggle);
        details.addView(action("Atualizar diagnóstico",()->scanOnce(ManualScan.DIAGNOSTIC)));
        details.addView(action("Copiar diagnóstico",()->{
            ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("PvPRequeue",diagnosticText));
            setStatus("Diagnóstico copiado.");
        }));
        diagnostics=label("OCR desligado",10,Color.LTGRAY);
        ScrollView diagnosticScroll=new ScrollView(this){
            @Override protected void onMeasure(int widthSpec,int heightSpec){
                super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(PanelLimits.diagnostics(dp(1)),View.MeasureSpec.AT_MOST));
            }
        };
        diagnosticScroll.addView(diagnostics);
        details.addView(diagnosticScroll,new LinearLayout.LayoutParams(-1,-2));
        mode=action("",()->{
            if(enabled)stop("Pausado para mudar liga");
            if(first){first=false;selected="";}
            else if(selected!=null&&selected.isEmpty()){first=false;selected=null;}
            else {first=true;selected="";}
            prefs.edit().putBoolean("first",first).putString("selected",selected).apply();
            updateMode();
            if(!first&&selected!=null&&selected.isEmpty())setStatus("Abra a lista de ligas para escolher.");
            else if(selected==null)setStatus("Modo: Ultra-liga (Mega > Padrão).");
        });details.addView(mode);updateMode();
        details.addView(action("Ler ligas agora",()->{
            if(enabled)stop("Pausado para leitura");
            scanOnce(ManualScan.LEAGUES);
        }));
        leagueButtons=new LinearLayout(this);leagueButtons.setOrientation(LinearLayout.VERTICAL);
        details.addView(leagueButtons);
        details.addView(action("Marcar saída sem texto",()->{
            stop("Calibração. Abra a tela de resultado.");
            scanOnce(ManualScan.CALIBRATE);
        }));
        panelParams=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT);
        panelParams.gravity=Gravity.TOP|Gravity.RIGHT;panelParams.x=dp(10);panelParams.y=dp(100);
        wm.addView(panel,panelParams);panel.setVisibility(View.GONE);
    }
    private void updateMode(){if(mode!=null)mode.setText(first?"Liga: primeira disponível":
            selected==null?"Liga: Ultra-liga (Mega > Padrão)":selected.isEmpty()?"Liga: escolher na lista":"Liga: "+selected);}
    private void setStatus(String message){ if(status!=null)status.setText(message+"\nReentradas: "+cycles);}
    private void updateToggle(){if(compact!=null){compact.setText(enabled?"PvP • ON":paused?"PvP • PAUSA":"PvP • OFF");
        compact.setTextColor(enabled?TEAL:paused?Color.rgb(255,191,74):Color.LTGRAY);}
        if(toggle!=null)toggle.setText(enabled?"Pausar requeue":"Ativar requeue");}
    private void start(){
        if(target()==null){setStatus("Abra o jogo antes.");return;}
        enabled=true;paused=false;epoch++;between=true;readyFromLeague=false;armFromHub=true;leaguePassed=false;afterReward=false;afterEncounter=false;encounterThrows=encounterStable=0;lastEncounterThrow=0;captureFailures=0;tapRetries=0;
        transition.reset();
        pendingKey="";lastKey="";pendingCount=absentCount=0;lastProgress=SystemClock.elapsedRealtime();
        snapshot.result(DiagnosticSnapshot.Result.OCIOSO,0,null);publishDiagnostic();
        updateToggle();setStatus("Aguardando resultado ou menu da Liga GO");
    }
    private void stop(String reason) {
        DiagnosticSnapshot.Result outcome=reason.contains("cancelado")?DiagnosticSnapshot.Result.CANCELADO:
            reason.contains("OCR")||reason.contains("Captura")?DiagnosticSnapshot.Result.ERRO_OCR:DiagnosticSnapshot.Result.BLOQUEADO;
        snapshot.result(outcome,transition.waiting()?SystemClock.elapsedRealtime()-lastTap:0,reason);publishDiagnostic();
        enabled=false;paused=!"Desativado".equals(reason);epoch++;pendingCount=0;pendingKey="";transition.reset();updateToggle();setStatus(reason);record(reason);
    }
    private void record(String item){Log.i("PvPRequeue",item);recent.addFirst(item);while(recent.size()>4)recent.removeLast();
        if(history!=null)history.setText("Últimas ações:\n"+String.join("\n",recent));}
    /** Apenas janela de aplicativo ativa/focada com pacote exato do APK analisado. */
    private static final class Target {
        final int id; final Rect bounds;
        Target(int id,Rect bounds){this.id=id;this.bounds=new Rect(bounds);}
    }
    private Target target(){
        try{
            AccessibilityNodeInfo active=getRootInActiveWindow();
            if(active==null||!GAME.contentEquals(active.getPackageName()==null?"":active.getPackageName()))return null;
            int activeId=active.getWindowId();
            for(AccessibilityWindowInfo w:getWindows()) {
                if(w.getType()!=AccessibilityWindowInfo.TYPE_APPLICATION)continue;
                if(w.getId()!=activeId||(!w.isActive()&&!w.isFocused()))continue;
                Rect r=new Rect();w.getBoundsInScreen(r);
                if(!r.isEmpty())return new Target(w.getId(),r);
            }
        }catch(Exception ignored){}
        return null;
    }
    private final Runnable tick=new Runnable(){
        @Override public void run(){
            if(panel==null)return;
            Target t=target();
            if(t==null){
                if(backgroundSince==0)backgroundSince=SystemClock.elapsedRealtime();
                if(enabled&&SystemClock.elapsedRealtime()-backgroundSince>=2000)stop("Jogo fora de primeiro plano. Pausado.");
                readyFromLeague=false;
                if(!gesture&&calibrationView==null)panel.setVisibility(View.GONE);
            }else if(!gesture&&calibrationView==null){
                backgroundSince=0;
                panel.setVisibility(View.VISIBLE);
                if(enabled&&!busy)capture(t,ManualScan.NONE);
            }
            handler.postDelayed(this,between?1150:1900);
        }
    };
    private void scanOnce(ManualScan purpose){
        Target t=target();
        if(t==null){if(purpose!=ManualScan.DIAGNOSTIC)setStatus("Abra o PGSharp.");return;}
        if(busy||gesture){if(purpose!=ManualScan.DIAGNOSTIC)setStatus("Aguarde a captura atual.");return;}
        capture(t,purpose);
    }
    private void capture(Target t,ManualScan purpose){
        if(busy)return;busy=true;final int session=epoch;
        try {
            takeScreenshotOfWindow(t.id,getMainExecutor(),new TakeScreenshotCallback(){
                @Override public void onFailure(int error){
                    if(panel!=null)panel.setVisibility(View.INVISIBLE);
                    handler.postDelayed(()->takeScreenshot(0,getMainExecutor(),new TakeScreenshotCallback(){
                        @Override public void onFailure(int fallback){busy=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);captureFailure("Captura indisponível ("+error+"/"+fallback+").");}
                        @Override public void onSuccess(ScreenshotResult shot){if(panel!=null)panel.setVisibility(View.VISIBLE);handleShot(shot,t,session,purpose,true);}
                    }),180);
                }
                @Override public void onSuccess(ScreenshotResult shot){
                    handleShot(shot,t,session,purpose,false);
                }
            });
        }catch(Exception e){busy=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);captureFailure("Captura indisponível.");}
    }
    private void handleShot(ScreenshotResult shot,Target t,int session,ManualScan purpose,boolean fullScreen){
                    Bitmap img=null;
                    try(HardwareBuffer buffer=shot.getHardwareBuffer()){
                        Bitmap hw=Bitmap.wrapHardwareBuffer(buffer,shot.getColorSpace());
                        if(hw!=null)img=hw.copy(Bitmap.Config.ARGB_8888,false);
                    }catch(Exception ignored){}
                    if(img==null){busy=false;captureFailure("Não foi possível ler a captura.");return;}
                    Bitmap frame=img;
                    if(fullScreen){
                        CaptureBounds crop=CaptureBounds.clamp(t.bounds.left,t.bounds.top,t.bounds.right,t.bounds.bottom,frame.getWidth(),frame.getHeight());
                        if(crop==null){
                            frame.recycle();busy=false;captureFailure("Captura total não corresponde à janela do jogo.");return;
                        }
                        Bitmap cropped=Bitmap.createBitmap(frame,crop.left,crop.top,crop.width,crop.height);
                        frame.recycle();frame=cropped;
                    }
                    final Bitmap input=frame;
                    double ratio=(input.getWidth()/(double)input.getHeight())/(t.bounds.width()/(double)t.bounds.height());
                    if(Math.abs(ratio-1)>0.06){input.recycle();busy=false;captureFailure("Dimensão da captura não coincide com a janela.");return;}
                    recognizer.process(InputImage.fromBitmap(input,0))
                        .addOnSuccessListener(text->{
                            try{
                                Target now=target();
                                if(now==null||now.id!=t.id||!now.bounds.equals(t.bounds)||session!=epoch)return;
                                 FlowRules.Screen screen=screen(text,input.getWidth(),input.getHeight());
                                  captureFailures=0;
                                   showDiagnostics(screen);
                                if(purpose!=ManualScan.NONE){
                                    if(purpose.calibrates()){
                                        if(screen.result())openCalibration(input,screen);
                                        else setStatus("Calibração somente em uma tela de resultado reconhecida.");
                                    }else if(purpose.readsLeagues()){
                                        if(screen.leagueScreen()){
                                            readyFromLeague=true;
                                            showLeagues(FlowRules.leagues(screen));
                                            setStatus("Ligas visíveis lidas.");
                                        }else setStatus("Abra a tela Escolha a sua liga.");
                                    }
                                 }else if(enabled)process(screen,input,t);
                             }finally{busy=false;input.recycle();}
                        })
                        .addOnFailureListener(e->{busy=false;input.recycle();captureFailure("ERRO_OCR: "+e.getClass().getSimpleName());});
    }
    private void captureFailure(String reason){
        snapshot.result(DiagnosticSnapshot.Result.ERRO_OCR,0,reason);publishDiagnostic();
        captureFailures++;record(reason);Log.w("PvPRequeue",reason);
        if(captureFailures>=3)stop(reason+" Três falhas consecutivas.");
        else setStatus(reason+" Tentativa "+captureFailures+"/3.");
    }
    private void showDiagnostics(FlowRules.Screen s){
        FlowRules.Decision d=FlowRules.decide(s,between,armFromHub,first,selected,afterReward,autoCatch,afterEncounter);
        snapshot.screen(s,d,enabled?(between?"ENTRE_BATALHAS":"EM_BATALHA"):"INATIVO");
        if(transition.waiting())snapshot.result(DiagnosticSnapshot.Result.AGUARDANDO_TRANSICAO,SystemClock.elapsedRealtime()-lastTap,null);
        if(!enabled)publishDiagnostic();
    }
    private void publishDiagnostic(){diagnosticText=snapshot.format();if(diagnostics!=null)diagnostics.setText(diagnosticText);Log.i("PvPRequeue",diagnosticText);}
    private FlowRules.Screen screen(Text result,int w,int h) {
        List<FlowRules.Line> lines=new ArrayList<>();
        for(Text.TextBlock block:result.getTextBlocks())for(Text.Line l:block.getLines()){
            Rect b=l.getBoundingBox();if(b==null||b.isEmpty())continue;
            lines.add(new FlowRules.Line(l.getText(),b.left*1000/w,b.top*1000/h,
                    b.right*1000/w,b.bottom*1000/h));
        }
        return new FlowRules.Screen(lines);
    }
    private void showLeagues(List<FlowRules.League> choices){
        if(leagueButtons==null)return;
        StringBuilder ids=new StringBuilder();
        for(FlowRules.League league:choices)ids.append(league.key).append("|");
        if(ids.toString().equals(lastChoices)&&leagueButtons.getChildCount()>0)return;
        lastChoices=ids.toString();leagueButtons.removeAllViews();
        int n=0;
        for(FlowRules.League league:choices){
            if(n++>=7)break;
            leagueButtons.addView(action(league.name,()->{
                first=false;selected=league.name;
                prefs.edit().putBoolean("first",false).putString("selected",selected).apply();
                updateMode(); pendingCount=0;
                leagueButtons.removeAllViews();setStatus("Liga escolhida: "+selected);
                // Se a captura manual foi feita com o fluxo parado, não toca até o usuário ativar.
            }));
        }
    }
    private String key(FlowRules.Decision action) {
        if(action.target==null)return "";
        return action.kind+"|"+action.target.n+"|"+((action.target.x()+25)/50)+"|"+((action.target.y()+25)/50);
    }
    private void process(FlowRules.Screen screen,Bitmap frame,Target target){
        long now=SystemClock.elapsedRealtime();
        try {
        if(screen.hub()||screen.result()){encounterThrows=encounterStable=0;afterEncounter=false;lastEncounterThrow=0;}
        if(screen.result()&&!between){
            between=true;leaguePassed=false;lastProgress=now;
        }
        if(armFromHub&&screen.hub()&&!between){
            between=true;leaguePassed=false;lastProgress=now;
        }
        FlowRules.Decision d=FlowRules.decide(screen,between,armFromHub,first,selected,afterReward,autoCatch,afterEncounter);
        if(d.kind==FlowRules.Kind.BLOCKED){stop(d.status);return;}
        if(d.kind==FlowRules.Kind.ENCOUNTER_THROW){
            transition.reset();lastKey="";pendingKey="";pendingCount=0;
            if(gesture||now-lastEncounterThrow<EncounterThrowPlan.COOLDOWN_MS){setStatus("Aguardando animação da captura.");return;}
            if(encounterThrows>=EncounterThrowPlan.MAX_THROWS){stop("Encontro sem captura após 15 arremessos.");return;}
            if(++encounterStable>=2)sendThrowBall(target,encounterThrows);
            else setStatus("Encontro detectado: confirmando tela.");
            return;
        }
        encounterStable=0;
        if(d.kind==FlowRules.Kind.ENCOUNTER_CLOSE){
            FlowRules.Line close=detectCircularExit(frame,880);
            if(close==null){setStatus("Ficha capturada: aguardando botão circular de saída.");return;}
            d=new FlowRules.Decision(d.kind,close,d.status,Collections.emptyList());
        }
        if(d.kind==FlowRules.Kind.REWARD || !screen.hub() ||
           !screen.all.matches("(?s).*(batalhas disputadas|battles played) 5 5.*"))rewardSwipes=0;
        if(d.kind==FlowRules.Kind.SWIPE_REWARDS){
            transition.reset();lastKey="";pendingKey="";pendingCount=0;
            if(rewardSwipes>=2){
                if(now-lastRewardSwipe<1700){setStatus("Conferindo carrossel após dois deslizes.");return;}
                stop("5/5 sem recompensa visível após deslizar carrossel.");return;
            }
            if(now-lastRewardSwipe>=1700)sendSwipe(200,710,820,710,280,target);
            else setStatus("Aguardando carrossel de recompensas.");
            return;
        }
        if(d.kind==FlowRules.Kind.NONE&&d.status.equals("Aguardando combate manual")){between=false;armFromHub=true;}
        final FlowRules.Decision rawDecision=d;
        final String semanticKey=SemanticScreenKey.of(screen,rawDecision);
        TransitionTracker.State transitionState=transition.observe(semanticKey,rawDecision.kind);
        if(transitionState==TransitionTracker.State.STUCK){
            if(tapRetries++==0){snapshot.result(DiagnosticSnapshot.Result.NOVA_TENTATIVA,now-lastTap,null);transition.reset();lastKey="";pendingKey="";pendingCount=0;record("NOVA_TENTATIVA: "+actionKind);}
            else stop("Sem transição após nova tentativa em "+actionKind+" ("+(now-lastTap)+" ms).");
            return;
        }
        if(transitionState==TransitionTracker.State.WAITING){
            snapshot.result(DiagnosticSnapshot.Result.AGUARDANDO_TRANSICAO,now-lastTap,null);
            setStatus("Aguardando transição: "+actionKind+" ("+transition.unchangedFrames()+"/12)");return;
        }
        if(transitionState==TransitionTracker.State.CONFIRMING){setStatus("Confirmando transição…");return;}
        if(transitionState==TransitionTracker.State.CONFIRMED){
            snapshot.result(DiagnosticSnapshot.Result.TRANSICAO_CONFIRMADA,now-lastTap,null);
            absentCount=0;lastKey="";lastProgress=now;tapRetries=0;record("TRANSICAO_CONFIRMADA: "+actionKind+" ("+(now-lastTap)+" ms)");
            if(actionKind.equals(FlowRules.Kind.TEAM.name())){between=false;armFromHub=true;}
        }
        if(d.canTap()&&d.confidence()<0.80){stop("Confiança insuficiente: "+d.kind);return;}
        if(d.kind==FlowRules.Kind.CHOICE||d.kind==FlowRules.Kind.LEAGUE){
            showLeagues(d.leagues);
            if(d.kind==FlowRules.Kind.CHOICE&&!d.leagues.isEmpty()&&!expanded){
                expanded=true;detailsScroll.setVisibility(View.VISIBLE);panelParams.width=dp(265);wm.updateViewLayout(panel,panelParams);
            }
        } else if(leagueButtons.getChildCount()>0){leagueButtons.removeAllViews();lastChoices="";}
        if(d.kind==FlowRules.Kind.RESULT_MARK){
            FlowRules.Line calibrated=matchMark(frame,screen);
            if(calibrated==null){FlowRules.Line next=screen.exact("próxima batalha","next battle");calibrated=detectCircularExit(frame,next==null?880:Math.max(880,next.b+25));}
            if(calibrated!=null){
                FlowRules.Line visualTarget=new FlowRules.Line("Retorno circular às recompensas",
                    calibrated.l,calibrated.t,calibrated.r,calibrated.b);
                d=new FlowRules.Decision(FlowRules.Kind.RESULT,visualTarget,
                    "Retorno circular às recompensas",Collections.emptyList());
                snapshot.target(d);
            }
        }
        if(d.kind==FlowRules.Kind.TEAM&&!leaguePassed){
            // Permite que o usuário escolha a liga manualmente enquanto a automação já estava entre partidas,
            // mas nunca confirma uma equipe de uma tela isolada ao ativar.
            if(!between){setStatus("Aguardando fluxo da Liga GO");return;}
        }
        if(d.kind==FlowRules.Kind.CHOICE){lastProgress=now;}
        if(d.canTap()&&(d.kind==FlowRules.Kind.REWARD||d.kind==FlowRules.Kind.BASIC||d.kind==FlowRules.Kind.NEXT||
                d.kind==FlowRules.Kind.TEAM||d.kind==FlowRules.Kind.LEAGUE)){
            CardTargetDetector.Type type=d.kind==FlowRules.Kind.REWARD?CardTargetDetector.Type.GOLD:
                d.kind==FlowRules.Kind.LEAGUE?CardTargetDetector.Type.WHITE:CardTargetDetector.Type.GREEN;
            if(d.kind!=FlowRules.Kind.REWARD||d.target.exact("resgatar","claim")){
                CircularButtonDetector.Point point=(d.kind==FlowRules.Kind.REWARD&&tapRetries==1)?
                    new CircularButtonDetector.Point(rawDecision.target.x(),Math.max(0,rawDecision.target.t-50)):
                    CardTargetDetector.find(frame::getPixel,frame.getWidth(),frame.getHeight(),d.target,type);
                if(point!=null){FlowRules.Line hit=new FlowRules.Line(d.target.text,point.x-1,point.y-1,point.x+1,point.y+1);
                    d=new FlowRules.Decision(d.kind,hit,d.status,d.leagues);}
                else if(d.kind==FlowRules.Kind.LEAGUE){if(!leagueVisualWarning)record("Cartão da liga não confirmado visualmente: "+rawDecision.target.text);
                    leagueVisualWarning=true;setStatus("Cartão da liga não confirmado visualmente.");return;}
                else leagueVisualWarning=false;
            }
        }
        String current=key(rawDecision.target!=null?rawDecision:d);
        if(!lastKey.isEmpty()){
            if(!current.equals(lastKey)){if(++absentCount>=2){lastKey="";absentCount=0;}}
            else absentCount=0;
        }
        if(current.isEmpty()){
            pendingKey="";pendingCount=0;setStatus(d.status);
        }else if(current.equals(lastKey)||now-lastTap<1700){
            setStatus("Aguardando a mudança de tela (sem repetir toque).");
            pendingCount=0;pendingKey="";
        }else{
            if(current.equals(pendingKey))pendingCount++;else{pendingKey=current;pendingCount=1;}
            setStatus(d.status+(pendingCount<2?" • verificando":""));
            if(pendingCount>=2)sendTap(d,target,current,semanticKey);
        }
        // A busca e o combate podem durar mais de 90 s; só o tracker limita ações enviadas.
        } finally {publishDiagnostic();}
    }
    private void sendTap(FlowRules.Decision d,Target previous,String k,String semanticKey){
        Target current=target();
        if(!enabled||current==null||current.id!=previous.id||!current.bounds.equals(previous.bounds))return;
        float x=current.bounds.left+current.bounds.width()*d.target.x()/1000f;
        float y=current.bounds.top+current.bounds.height()*d.target.y()/1000f;
        if(!current.bounds.contains((int)x,(int)y))return;
        final int session=epoch;final FlowRules.Kind kind=d.kind;
        gesture=true;panel.setVisibility(View.INVISIBLE);
        handler.postDelayed(()->{
            Target foreground=target();
            if(!enabled||epoch!=session||foreground==null||foreground.id!=current.id||
                    !foreground.bounds.equals(current.bounds)){
                gesture=false;if(panel!=null&&foreground!=null)panel.setVisibility(View.VISIBLE);return;
            }
            Path path=new Path();path.moveTo(x,y);
            GestureDescription g=new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path,0,70)).build();
            boolean accepted=dispatchGesture(g,new GestureResultCallback(){
                @Override public void onCompleted(GestureDescription description){
                    gesture=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);
                    if(!enabled||session!=epoch)return;
                    lastKey=k;pendingKey="";pendingCount=absentCount=0;
                    transition.afterTap(semanticKey);actionKind=kind.name();record("ENVIADO "+kind+" "+d.target.text+
                        " x="+d.target.x()+" y="+d.target.y()+" ret=["+d.target.l+","+d.target.t+","+d.target.r+","+d.target.b+"]");
                    lastProgress=lastTap=SystemClock.elapsedRealtime();
                    snapshot.target(d);
                    snapshot.result(DiagnosticSnapshot.Result.ENVIADO,0,null);
                    afterReward=kind==FlowRules.Kind.REWARD;
                    if(kind==FlowRules.Kind.ENCOUNTER_CLOSE)afterEncounter=false;
                    if(kind==FlowRules.Kind.LEAGUE)leaguePassed=true;
                    if(kind==FlowRules.Kind.TEAM){cycles++;between=false;armFromHub=true;leaguePassed=false;}
                    setStatus(kind==FlowRules.Kind.TEAM?"Equipe confirmada. Combate manual.":"Toque enviado; aguardando próxima tela.");
                }
                @Override public void onCancelled(GestureDescription description){
                    gesture=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);
                    snapshot.result(DiagnosticSnapshot.Result.CANCELADO,0,"Toque cancelado pelo Android.");publishDiagnostic();
                    stop("Toque cancelado pelo Android.");
                }
            },handler);
            if(!accepted){gesture=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);stop("Toque não autorizado.");}
        },150);
    }

    private void sendThrowBall(Target previous,int attempt){
        Target current=target();
        if(!enabled||current==null||current.id!=previous.id||!current.bounds.equals(previous.bounds))return;
        EncounterThrowPlan plan=EncounterThrowPlan.forAttempt(attempt);
        float x=current.bounds.left+current.bounds.width()*0.5f;
        float yStart=current.bounds.top+current.bounds.height()*0.890f;
        float yEnd=current.bounds.top+current.bounds.height()*plan.yEnd/1000f;
        if(!current.bounds.contains((int)x,(int)yStart)||!current.bounds.contains((int)x,(int)yEnd))return;
        final int session=epoch;
        gesture=true;panel.setVisibility(View.INVISIBLE);
        Path path=new Path();path.moveTo(x,yStart);path.lineTo(x,yEnd);
        GestureDescription g=new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(path,0,plan.durationMs)).build();
        boolean accepted=dispatchGesture(g,new GestureResultCallback(){
            @Override public void onCompleted(GestureDescription description){
                gesture=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);
                if(!enabled||session!=epoch)return;
                encounterThrows=attempt+1;afterEncounter=true;encounterStable=0;
                lastEncounterThrow=SystemClock.elapsedRealtime();
                String event="ENVIADO ENCOUNTER_THROW tentativa="+encounterThrows+" yEnd="+plan.yEnd;
                record(event);snapshot.result(DiagnosticSnapshot.Result.ENVIADO,0,event);
                setStatus("Arremesso "+encounterThrows+"/15; aguardando captura.");
            }
            @Override public void onCancelled(GestureDescription description){
                gesture=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);
                stop("Arremesso cancelado pelo Android.");
            }
        },handler);
        if(!accepted){gesture=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);
            stop("Arremesso não autorizado.");}
    }

    private void sendSwipe(float x1Pct,float y1Pct,float x2Pct,float y2Pct,long durationMs,Target previous){
        Target current=target();
        if(!enabled||current==null||previous==null||current.id!=previous.id||
           !current.bounds.equals(previous.bounds)||gesture)return;
        float x1=current.bounds.left+current.bounds.width()*x1Pct/1000f;
        float y1=current.bounds.top+current.bounds.height()*y1Pct/1000f;
        float x2=current.bounds.left+current.bounds.width()*x2Pct/1000f;
        float y2=current.bounds.top+current.bounds.height()*y2Pct/1000f;
        if(!current.bounds.contains((int)x1,(int)y1)||!current.bounds.contains((int)x2,(int)y2))return;
        final int session=epoch;
        gesture=true;panel.setVisibility(View.INVISIBLE);
        handler.postDelayed(()->{
            Target foreground=target();
            if(!enabled||epoch!=session||foreground==null||foreground.id!=current.id||
               !foreground.bounds.equals(current.bounds)){
                gesture=false;if(panel!=null&&foreground!=null)panel.setVisibility(View.VISIBLE);return;
            }
            Path path=new Path();path.moveTo(x1,y1);path.lineTo(x2,y2);
            GestureDescription g=new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path,0,durationMs)).build();
            boolean accepted=dispatchGesture(g,new GestureResultCallback(){
                @Override public void onCompleted(GestureDescription description){
                    gesture=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);
                    if(!enabled||session!=epoch)return;
                    rewardSwipes++;lastRewardSwipe=lastProgress=SystemClock.elapsedRealtime();
                    record("CARROSSEL 5/5: deslize "+rewardSwipes+"/2");
                    setStatus("Carrossel de recompensas: deslize "+rewardSwipes+"/2.");
                }
                @Override public void onCancelled(GestureDescription description){
                    gesture=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);
                    stop("Deslize do carrossel cancelado pelo Android.");
                }
            },handler);
            if(!accepted){gesture=false;if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);
                stop("Deslize do carrossel não autorizado.");}
        },150);
    }

    // O botão de saída pode ser um ícone sem texto. Calibração opcional só no resultado.
    // Guarda APENAS uma pequena amostra do botão, não a captura completa.
    private static final int RADIUS=45, PATCH_SIZE=32;
    private Bitmap patch(Bitmap frame,int x,int y){
        int cx=x*frame.getWidth()/1000,cy=y*frame.getHeight()/1000;
        int rx=Math.max(10,frame.getWidth()*RADIUS/1000);
        int ry=Math.max(10,frame.getHeight()*RADIUS/1000);
        int l=cx-rx,t=cy-ry,r=cx+rx,b=cy+ry;
        if(l<0||t<0||r>frame.getWidth()||b>frame.getHeight())return null;
        Bitmap region=Bitmap.createBitmap(frame,l,t,r-l,b-t);
        Bitmap resized=Bitmap.createScaledBitmap(region,PATCH_SIZE,PATCH_SIZE,true);
        if(region!=resized)region.recycle();return resized;
    }
    private boolean distinct(Bitmap a){
        int[] p=new int[PATCH_SIZE*PATCH_SIZE];a.getPixels(p,0,PATCH_SIZE,0,0,PATCH_SIZE,PATCH_SIZE);
        double sum=0,sq=0;
        for(int c:p){double v=(Color.red(c)+Color.green(c)+Color.blue(c))/3.;sum+=v;sq+=v*v;}
        return Math.sqrt(Math.max(0,sq/p.length-Math.pow(sum/p.length,2)))>12;
    }
    private double similarity(Bitmap a,Bitmap b){
        long err=0;
        for(int y=0;y<PATCH_SIZE;y++)for(int x=0;x<PATCH_SIZE;x++){
            int p=a.getPixel(x,y),q=b.getPixel(x,y);
            err+=Math.abs(Color.red(p)-Color.red(q))+Math.abs(Color.green(p)-Color.green(q))+Math.abs(Color.blue(p)-Color.blue(q));
        }
        return 1.0-err/(255.0*3*PATCH_SIZE*PATCH_SIZE);
    }
    private String markId(FlowRules.Screen screen){
        return screen.has("voce venceu","você venceu","you win","vitoria","vitória")?"win":"loss";
    }
    private FlowRules.Line detectCircularExit(Bitmap frame,int minY){
        CircularButtonDetector.Point p=CircularButtonDetector.find(frame::getPixel,frame.getWidth(),frame.getHeight(),minY);
        return p==null?null:new FlowRules.Line("retorno circular visual",p.x-12,p.y-12,p.x+12,p.y+12);
    }
    private FlowRules.Line matchMark(Bitmap frame,FlowRules.Screen screen){
        String id=markId(screen);
        int x=prefs.getInt(id+"_x",-1),y=prefs.getInt(id+"_y",-1);
        if(x<0||y<0)return null;
        if(prefs.getInt(id+"_w",0)!=frame.getWidth()||prefs.getInt(id+"_h",0)!=frame.getHeight())return null;
        Bitmap ref=BitmapFactory.decodeFile(new File(getFilesDir(),"result_"+id+".png").getAbsolutePath());
        Bitmap sample=patch(frame,x,y);
        if(ref==null||sample==null){if(ref!=null)ref.recycle();if(sample!=null)sample.recycle();return null;}
        boolean ok=ref.getWidth()==PATCH_SIZE&&ref.getHeight()==PATCH_SIZE&&distinct(ref)&&similarity(ref,sample)>=0.955;
        ref.recycle();sample.recycle();
        return ok?new FlowRules.Line("saída calibrada",x-1,y-1,x+1,y+1):null;
    }
    private void openCalibration(Bitmap frame,FlowRules.Screen screen){
        closeCalibration();
        calibrationBitmap=frame.copy(Bitmap.Config.ARGB_8888,false);
        calibrationScreen=screen;
        panel.setVisibility(View.GONE);
        View v=new View(this){
            Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
            RectF dest=new RectF();
            @Override protected void onDraw(Canvas c){
                super.onDraw(c);c.drawColor(DARK);
                if(calibrationBitmap==null)return;
                float scale=Math.min(getWidth()/(float)calibrationBitmap.getWidth(),
                        (getHeight()-dp(80))/(float)calibrationBitmap.getHeight());
                float w=calibrationBitmap.getWidth()*scale,h=calibrationBitmap.getHeight()*scale;
                dest.set((getWidth()-w)/2,dp(68),(getWidth()+w)/2,dp(68)+h);
                c.drawBitmap(calibrationBitmap,null,dest,paint);
                paint.setColor(Color.WHITE);paint.setTextSize(dp(15));
                c.drawText("Toque APENAS no botão de sair do resultado.",dp(10),dp(25),paint);
                c.drawText("Toque fora da imagem para cancelar.",dp(10),dp(48),paint);
            }
            @Override public boolean onTouchEvent(android.view.MotionEvent e){
                if(e.getAction()!=MotionEvent.ACTION_UP)return true;
                if(!dest.contains(e.getX(),e.getY())){closeCalibration();return true;}
                int x=Math.round((e.getX()-dest.left)*1000/dest.width());
                int y=Math.round((e.getY()-dest.top)*1000/dest.height());
                if(y<500){Toast.makeText(RequeueService.this,"Selecione o botão de saída na metade inferior.",Toast.LENGTH_SHORT).show();return true;}
                Bitmap mark=patch(calibrationBitmap,x,y);
                if(mark==null||!distinct(mark)){if(mark!=null)mark.recycle();
                    Toast.makeText(RequeueService.this,"Área pouco distinta; tente novamente.",Toast.LENGTH_SHORT).show();return true;}
                String id=markId(calibrationScreen);
                try(FileOutputStream out=openFileOutput("result_"+id+".png",MODE_PRIVATE)){
                    if(!mark.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException();
                    prefs.edit().putInt(id+"_x",x).putInt(id+"_y",y).putInt(id+"_w",calibrationBitmap.getWidth())
                        .putInt(id+"_h",calibrationBitmap.getHeight()).apply();
                    setStatus("Saída marcada. Ative para testar.");
                }catch(IOException ignored){setStatus("Não consegui salvar a marca.");}
                mark.recycle();closeCalibration();return true;
            }
        };
        calibrationView=v;
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.OPAQUE);
        wm.addView(v,p);
    }
    private void closeCalibration(){
        if(calibrationView!=null){try{wm.removeView(calibrationView);}catch(Exception ignored){}calibrationView=null;}
        if(calibrationBitmap!=null){calibrationBitmap.recycle();calibrationBitmap=null;}
        calibrationScreen=null;
        if(panel!=null&&target()!=null)panel.setVisibility(View.VISIBLE);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(panel==null)return;
        handler.post(()->{
            if(target()==null){
                if(backgroundSince==0)backgroundSince=SystemClock.elapsedRealtime();
                if(calibrationView!=null)closeCalibration();
                panel.setVisibility(View.GONE);
            }else backgroundSince=0;
        });
    }
    @Override public void onInterrupt(){stop("Serviço interrompido.");}
    @Override public void onDestroy(){
        enabled=false;epoch++;handler.removeCallbacksAndMessages(null);closeCalibration();
        if(panel!=null){try{wm.removeView(panel);}catch(Exception ignored){}panel=null;}
        if(recognizer!=null)recognizer.close();super.onDestroy();
    }
}
