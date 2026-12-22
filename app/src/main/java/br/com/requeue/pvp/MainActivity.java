package br.com.requeue.pvp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import android.graphics.Color;
import android.view.ViewGroup;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(38), dp(24), dp(24));
        root.setBackgroundColor(Color.rgb(17,26,33));
        TextView title = text("PvP Requeue", 30);
        title.setTextColor(Color.rgb(65,223,195));
        root.addView(title);
        root.addView(text("Navegação entre partidas, com o combate manual.", 18));
        root.addView(text("\n1. Autorize o serviço de acessibilidade PvP Requeue.\n\n2. Abra a Liga de Batalha GO. O painel aparece sobre o jogo.\n\n3. Escolha a primeira liga disponível ou uma liga específica. Ative e supervisione o primeiro ciclo.\n\nO reconhecimento é local. Nenhuma captura completa é salva ou enviada. Desative o serviço quando não estiver usando.", 16));
        Button setup = new Button(this);
        setup.setText("Abrir configurações de acessibilidade");
        setup.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(setup, new LinearLayout.LayoutParams(-1,-2));
        root.addView(text("\nProtótipo independente. Não modifica ou faz login no PGSharp. A automação pode ser incompatível com versões do jogo ou suas regras.",14));
        ScrollView scroll = new ScrollView(this); scroll.addView(root); setContentView(scroll);
    }
    private TextView text(String s, int size) {
        TextView t = new TextView(this); t.setText(s); t.setTextColor(Color.WHITE);
        t.setTextSize(size); t.setPadding(0, dp(5),0,dp(8)); return t;
    }
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
}
