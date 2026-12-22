package com.example.demonhunterrange;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class MainActivity extends Activity {
    private int diameter = 260;
    private int alpha = 150;
    private int color = Color.rgb(0, 220, 255);

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        buildUi();
    }

    private void buildUi() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 28, 24, 24);
        page.setBackgroundColor(Color.rgb(18, 22, 30));

        TextView title = new TextView(this);
        title.setText("Demon Hunter Range");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        page.addView(title, match());

        TextView note = new TextView(this);
        note.setText("Плавающий круг-маркер. Перетащите его на персонажа в игре. Это пока ручной маркер, а не измеритель реальной дальности атаки.");
        note.setTextColor(Color.LTGRAY);
        note.setTextSize(14);
        note.setPadding(0, 18, 0, 20);
        page.addView(note, match());

        addLabel(page, "Диаметр круга");
        SeekBar sizeBar = new SeekBar(this);
        sizeBar.setMax(600);
        sizeBar.setProgress(diameter - 80);
        page.addView(sizeBar, match());
        sizeBar.setOnSeekBarChangeListener(listener(v -> {
            diameter = v + 80; sendUpdate();
        }));

        addLabel(page, "Прозрачность");
        SeekBar alphaBar = new SeekBar(this);
        alphaBar.setMax(255);
        alphaBar.setProgress(alpha);
        page.addView(alphaBar, match());
        alphaBar.setOnSeekBarChangeListener(listener(v -> {
            alpha = v; sendUpdate();
        }));

        addLabel(page, "Цвет");
        LinearLayout colors = new LinearLayout(this);
        colors.setGravity(Gravity.CENTER);
        addColor(colors, "Голубой", Color.rgb(0,220,255));
        addColor(colors, "Зелёный", Color.rgb(70,255,120));
        addColor(colors, "Красный", Color.rgb(255,90,90));
        page.addView(colors, match());

        Button start = new Button(this);
        start.setText("Показать круг поверх игры");
        start.setOnClickListener(v -> startOverlay());
        page.addView(start, match());

        Button stop = new Button(this);
        stop.setText("Скрыть круг");
        stop.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        page.addView(stop, match());

        TextView footer = new TextView(this);
        footer.setText("Для работы Android попросит разрешить отображение поверх других приложений. После запуска можно перетаскивать окружность пальцем.");
        footer.setTextColor(Color.LTGRAY);
        footer.setTextSize(12);
        footer.setPadding(0, 18, 0, 0);
        page.addView(footer, match());

        setContentView(page);
    }

    private void addColor(LinearLayout row, String name, int value) {
        Button b = new Button(this);
        b.setText(name);
        b.setOnClickListener(v -> { color = value; sendUpdate(); });
        row.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private void startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
            return;
        }
        Intent i = new Intent(this, OverlayService.class);
        i.setAction(OverlayService.ACTION_START);
        i.putExtra("diameter", diameter);
        i.putExtra("alpha", alpha);
        i.putExtra("color", color);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
    }

    private void sendUpdate() {
        Intent i = new Intent(this, OverlayService.class);
        i.setAction(OverlayService.ACTION_UPDATE);
        i.putExtra("diameter", diameter);
        i.putExtra("alpha", alpha);
        i.putExtra("color", color);
        startService(i);
    }

    private SeekBar.OnSeekBarChangeListener listener(java.util.function.IntConsumer c) {
        return new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { if (u) c.accept(p); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        };
    }
    private void addLabel(LinearLayout p, String s) {
        TextView t = new TextView(this); t.setText(s); t.setTextColor(Color.WHITE);
        t.setTextSize(16); t.setPadding(0, 18, 0, 4); p.addView(t, match());
    }
    private LinearLayout.LayoutParams match() {
        return new LinearLayout.LayoutParams(-1, -2);
    }
}
