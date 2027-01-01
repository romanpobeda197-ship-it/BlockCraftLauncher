package com.blockcraft.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.ComponentName;
import android.graphics.Insets;
import android.os.Build;
import android.view.WindowInsets;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, content;
    EditText search;
    boolean drawer = false;
    int grass = Color.rgb(82,153,56), dirt = Color.rgb(111,74,45), dark = Color.rgb(32,43,32);
    ArrayList<ResolveInfo> apps = new ArrayList<>();
    int dp(float n) { return (int)(n*getResources().getDisplayMetrics().density+.5f); }
    GradientDrawable block(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setStroke(dp(3), Color.rgb(32,51,27)); d.setCornerRadius(dp(3));
        return d;
    }
    TextView text(String s, int size) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(Color.WHITE);
        t.setTypeface(Typeface.MONOSPACE,Typeface.BOLD); t.setGravity(Gravity.CENTER); return t;
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(dark);
        getWindow().setNavigationBarColor(dark);
        getWindow().getDecorView().setSystemUiVisibility(0);
        showHome();
    }
    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        showHome();
    }
    @Override public void onBackPressed() { if(drawer) showHome(); }
    void base(String title) {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12),dp(16),dp(12),dp(10)); root.setBackgroundColor(dark); setContentView(root);
        if (Build.VERSION.SDK_INT >= 30) {
            root.setOnApplyWindowInsetsListener((view, windowInsets) -> {
                Insets safe = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(dp(12) + safe.left, dp(16) + safe.top, dp(12) + safe.right, dp(10) + safe.bottom);
                return windowInsets;
            });
            root.requestApplyInsets();
        }
        TextView banner = text(title,24); banner.setBackground(block(grass));
        root.addView(banner,new LinearLayout.LayoutParams(-1,dp(64)));
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        ScrollView sc = new ScrollView(this); sc.setFillViewport(true); sc.addView(content);
        root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
    }
    void loadApps() {
        Intent query = new Intent(Intent.ACTION_MAIN); query.addCategory(Intent.CATEGORY_LAUNCHER);
        apps = new ArrayList<>(getPackageManager().queryIntentActivities(query,0));
        apps.removeIf(a -> getPackageName().equals(a.activityInfo.packageName));
        Collections.sort(apps, (a,b)->a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b.loadLabel(getPackageManager()).toString()));
    }
    void showHome() {
        drawer=false; loadApps(); base("▦  BLOCKCRAFT  ▦");
        TextView caption=text("ТВОЙ КУБИЧЕСКИЙ МИР",17);
        content.addView(caption,new LinearLayout.LayoutParams(-1,dp(90)));
        TextView open=text("▣  ИНВЕНТАРЬ ПРИЛОЖЕНИЙ",18);
        open.setBackground(block(dirt)); open.setOnClickListener(v->showDrawer(""));
        content.addView(open,new LinearLayout.LayoutParams(-1,dp(68)));
        TextView hint=text("Оригинальные иконки и названия приложений\nНажми на инвентарь, чтобы открыть список",13);
        content.addView(hint,new LinearLayout.LayoutParams(-1,dp(100)));
        addGrid(content, apps.subList(0,Math.min(8,apps.size())));
    }
    void showDrawer(String filter) {
        drawer=true; loadApps(); base("▣  ИНВЕНТАРЬ");
        TextView back=text("◀ НАЗАД НА РАБОЧИЙ СТОЛ",15);
        back.setBackground(block(dirt)); back.setOnClickListener(v->showHome());
        content.addView(back,new LinearLayout.LayoutParams(-1,dp(50)));
        search=new EditText(this); search.setSingleLine(true); search.setTextColor(Color.WHITE);
        search.setHintTextColor(0xffbdbdbd); search.setHint("Поиск приложения");
        search.setBackground(block(0xff394b32)); search.setPadding(dp(12),0,dp(12),0);
        content.addView(search,new LinearLayout.LayoutParams(-1,dp(55)));
        LinearLayout results=new LinearLayout(this); results.setOrientation(LinearLayout.VERTICAL);
        content.addView(results);
        Runnable update=()->{
            ArrayList<ResolveInfo> filtered=new ArrayList<>();
            String q=search.getText().toString().toLowerCase(Locale.ROOT);
            for(ResolveInfo a:apps) if(a.loadLabel(getPackageManager()).toString().toLowerCase(Locale.ROOT).contains(q)) filtered.add(a);
            results.removeAllViews(); addGrid(results,filtered);
        };
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){update.run();}
            public void afterTextChanged(android.text.Editable e){}
        });
        search.setText(filter); update.run();
    }
    void addGrid(LinearLayout parent,List<ResolveInfo> list) {
        for(int i=0;i<list.size();i+=4) {
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            parent.addView(row,new LinearLayout.LayoutParams(-1,dp(112)));
            for(int j=i;j<Math.min(i+4,list.size());j++) {
                ResolveInfo app=list.get(j);
                LinearLayout tile=new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER); tile.setPadding(dp(3),dp(5),dp(3),dp(4));
                tile.setBackground(block((j%2==0)?0xff6e4c31:0xff597a3d));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(104),1); lp.setMargins(dp(2),dp(4),dp(2),0);
                row.addView(tile,lp);
                ImageView icon=new ImageView(this); icon.setImageDrawable(app.loadIcon(getPackageManager()));
                tile.addView(icon,new LinearLayout.LayoutParams(dp(48),dp(48)));
                TextView label=text(app.loadLabel(getPackageManager()).toString(),10);
                label.setMaxLines(2); label.setEllipsize(android.text.TextUtils.TruncateAt.END);
                tile.addView(label,new LinearLayout.LayoutParams(-1,dp(42)));
                tile.setOnClickListener(v->{
                    Intent launch=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(new ComponentName(app.activityInfo.packageName, app.activityInfo.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                    if(launch!=null) { try { startActivity(launch); } catch(Exception e) { Toast.makeText(this,"Не удалось открыть приложение",Toast.LENGTH_SHORT).show(); } }
                });
            }
            for (int j=Math.min(i+4,list.size()); j<i+4; j++) {
                View spacer = new View(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(104), 1);
                lp.setMargins(dp(2),dp(4),dp(2),0);
                row.addView(spacer, lp);
            }
        }
    }
}
