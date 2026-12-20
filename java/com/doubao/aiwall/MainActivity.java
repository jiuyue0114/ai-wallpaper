package com.doubao.aiwall;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** v1.0：只有四段动画，选一段设为桌面动态壁纸。 */
public class MainActivity extends Activity {

    static final String[] NAMES = {
        "Claude · 月下持剑少女",
        "ChatGPT · 星空塔罗龙娘",
        "Gemini · 双剑少女",
        "DeepSeek · 深海弓手"
    };

    private final Button[] rows = new Button[NAMES.length];
    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = getSharedPreferences(Wallpaper.PREF, Context.MODE_PRIVATE);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(28), dp(20), dp(24));
        page.setBackgroundColor(Color.parseColor("#0E1420"));

        TextView title = new TextView(this);
        title.setText("AI 动态壁纸");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, 1);
        page.addView(title);

        TextView sub = new TextView(this);
        sub.setText("选一段循环动画，然后设为桌面壁纸");
        sub.setTextSize(13);
        sub.setTextColor(Color.parseColor("#8A97AB"));
        sub.setPadding(0, dp(6), 0, dp(18));
        page.addView(sub);

        for (int i = 0; i < NAMES.length; i++) {
            final int idx = i + 1;
            Button row = new Button(this);
            row.setAllCaps(false);
            row.setTextSize(16);
            row.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            row.setPadding(dp(18), dp(14), dp(18), dp(14));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(10);
            row.setLayoutParams(lp);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    sp.edit().putInt(Wallpaper.KEY_HOME, idx).apply();
                    Wallpaper.reload();
                    paint();
                    Toast.makeText(MainActivity.this, "已选：" + NAMES[idx - 1], Toast.LENGTH_SHORT).show();
                }
            });
            rows[i] = row;
            page.addView(row);
        }

        Button apply = new Button(this);
        apply.setText("设为桌面壁纸");
        apply.setAllCaps(false);
        apply.setTextSize(17);
        apply.setTextColor(Color.WHITE);
        apply.setBackgroundColor(Color.parseColor("#2F6BFF"));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        alp.topMargin = dp(16);
        apply.setLayoutParams(alp);
        apply.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openPicker(); }
        });
        page.addView(apply);

        TextView tip = new TextView(this);
        tip.setText("说明\n"
                + "1. 点按钮会跳到系统动态壁纸预览页，点「设置壁纸」生效。\n"
                + "2. 也可以桌面长按 → 壁纸 → 动态壁纸 里找到「AI 动态壁纸」。\n"
                + "3. 视频静音、锁屏自动暂停，耗电比静态壁纸高。\n"
                + "4. 电脑版：用配套压缩包里的 index.html。\n"
                + "5. 动画素材来自 wynneceles/ai-boot-animations，CC BY-NC-ND 4.0，禁止商用。");
        tip.setTextSize(12);
        tip.setTextColor(Color.parseColor("#7C8AA0"));
        tip.setLineSpacing(dp(4), 1f);
        tip.setPadding(0, dp(22), 0, 0);
        page.addView(tip);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0E1420"));
        scroll.setFillViewport(true);
        scroll.addView(page, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(scroll);
        paint();
    }

    private void paint() {
        int cur = sp.getInt(Wallpaper.KEY_HOME, 1);
        for (int i = 0; i < rows.length; i++) {
            boolean on = (i + 1) == cur;
            rows[i].setText((on ? "✓ " : "") + NAMES[i]);
            rows[i].setTextColor(on ? Color.WHITE : Color.parseColor("#C3CEDF"));
            rows[i].setBackgroundColor(on ? Color.parseColor("#1E3A6B") : Color.parseColor("#151D2B"));
        }
    }

    private void openPicker() {
        try {
            Intent i = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            i.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    new ComponentName(this, Wallpaper.class));
            startActivity(i);
        } catch (Exception e) {
            try {
                startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));
            } catch (Exception e2) {
                Toast.makeText(this, "系统没有动态壁纸入口，请到 设置 → 桌面和壁纸 里设置", Toast.LENGTH_LONG).show();
            }
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
