package com.example.demonhunterrange;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;

public class OverlayService extends Service {
    public static final String ACTION_START = "range.START";
    public static final String ACTION_UPDATE = "range.UPDATE";
    private WindowManager wm;
    private RingView ring;
    private WindowManager.LayoutParams params;
    private int diameter = 260, alpha = 150, color = Color.CYAN;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        createChannel();
    }

    @Override public int onStartCommand(Intent intent, int flags, int id) {
        if (intent != null) {
            diameter = intent.getIntExtra("diameter", diameter);
            alpha = intent.getIntExtra("alpha", alpha);
            color = intent.getIntExtra("color", color);
            if (ACTION_START.equals(intent.getAction())) {
                startForeground(7, notification());
                showRing();
            } else if (ACTION_UPDATE.equals(intent.getAction()) && ring != null) {
                ring.invalidate();
                updateSize();
            }
        }
        return START_STICKY;
    }

    private void showRing() {
        if (ring != null) return;
        ring = new RingView(this);
        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        params = new WindowManager.LayoutParams(
                diameter, diameter, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                  | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 120; params.y = 420;
        try { wm.addView(ring, params); }
        catch (Exception e) { stopSelf(); }
    }

    private void updateSize() {
        if (ring == null || params == null) return;
        params.width = diameter; params.height = diameter;
        try { wm.updateViewLayout(ring, params); ring.invalidate(); } catch (Exception ignored) {}
    }

    @Override public void onDestroy() {
        if (ring != null) { try { wm.removeView(ring); } catch (Exception ignored) {} ring = null; }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel("range_overlay",
                    "Range overlay", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
    }
    private Notification notification() {
        return new Notification.Builder(this, "range_overlay")
                .setContentTitle("Demon Hunter Range")
                .setContentText("Маркер дальности отображается поверх приложений")
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setOngoing(true).build();
    }

    private class RingView extends View {
        private Paint paint = new Paint(3);
        private float downX, downY, startX, startY;
        RingView(Context c) { super(c); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float pad = 5;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(4f);
            paint.setColor(color);
            paint.setAlpha(alpha);
            c.drawCircle(getWidth()/2f, getHeight()/2f, Math.min(getWidth(), getHeight())/2f-pad, paint);
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e) {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getRawX(); downY = e.getRawY();
                    startX = params.x; startY = params.y; return true;
                case MotionEvent.ACTION_MOVE:
                    params.x = (int)(startX + e.getRawX() - downX);
                    params.y = (int)(startY + e.getRawY() - downY);
                    try { wm.updateViewLayout(this, params); } catch (Exception ignored) {}
                    return true;
            }
            return true;
        }
    }
}
