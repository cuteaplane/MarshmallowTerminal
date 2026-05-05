package com.RobinNotBad.BiliClient.activity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import android.widget.TextView;

import com.RobinNotBad.BiliClient.BiliTerminal;
import com.RobinNotBad.BiliClient.R;
import com.RobinNotBad.BiliClient.activity.base.InstanceActivity;
import com.RobinNotBad.BiliClient.activity.settings.setup.SetupUIActivity;
import com.RobinNotBad.BiliClient.activity.video.RecommendActivity;
import com.RobinNotBad.BiliClient.activity.video.local.LocalListActivity;
import com.RobinNotBad.BiliClient.api.AppInfoApi;
import com.RobinNotBad.BiliClient.api.CookieRefreshApi;
import com.RobinNotBad.BiliClient.api.CookiesApi;
import com.RobinNotBad.BiliClient.compose.ui.ComposeSplashScreenKt;
import com.RobinNotBad.BiliClient.util.CenterThreadPool;
import com.RobinNotBad.BiliClient.util.MsgUtil;
import com.RobinNotBad.BiliClient.util.NetWorkUtil;
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

import androidx.compose.ui.platform.ComposeView;

//启动页面
//一切的一切的开始

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends Activity {

    private String splashText = "欢迎使用\n哔哩终端";
    private volatile boolean animFinished = false;
    private volatile boolean bgFinished = false;
    private Intent targetIntent;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(BiliTerminal.getFitDisplayContext(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.Theme_BiliClient);

        splashText = SharedPreferencesUtil.getString("ui_splashtext", "欢迎使用\n哔哩终端");

        ComposeView composeView = new ComposeView(this);
        ComposeSplashScreenKt.setupComposeSplash(composeView, splashText, this::onAnimEnd, this);
        setContentView(composeView);

        CenterThreadPool.run(() -> {
            if (SharedPreferencesUtil.getBoolean(SharedPreferencesUtil.setup, false)) {
                try {
                    if (SharedPreferencesUtil.getLong("mid", 0) != 0) checkCookieRefresh();
                    CookiesApi.checkCookies();

                    String firstActivity = getFirstActivity();
                    Class<? extends InstanceActivity> activityClass = Objects.requireNonNull(MenuActivity.btnNames.get(firstActivity)).second;

                    targetIntent = new Intent();
                    targetIntent.setClass(SplashActivity.this, (activityClass != null ? activityClass : RecommendActivity.class));
                    targetIntent.putExtra("from", firstActivity);

                    bgFinished = true;
                    tryNavigate();

                } catch (IOException e) {
                    runOnUiThread(() -> {
                        MsgUtil.err(e);
                        targetIntent = new Intent(SplashActivity.this, LocalListActivity.class);
                        bgFinished = true;
                        tryNavigate();
                    });
                } catch (JSONException e) {
                    runOnUiThread(() -> MsgUtil.err(e));
                    targetIntent = new Intent(SplashActivity.this, LocalListActivity.class);
                    bgFinished = true;
                    tryNavigate();
                }
            } else {
                targetIntent = new Intent(SplashActivity.this, SetupUIActivity.class);
                bgFinished = true;
                tryNavigate();
            }
        });
    }

    private void onAnimEnd() {
        animFinished = true;
        tryNavigate();
    }

    private void tryNavigate() {
        if (animFinished && bgFinished && targetIntent != null) {
            startActivity(targetIntent);
            finish();
        }
    }

    private String getFirstActivity() {
        String sortConf = SharedPreferencesUtil.getString(SharedPreferencesUtil.MENU_SORT, "");
        if (!TextUtils.isEmpty(sortConf)) {
            String[] splitName = sortConf.split(";");
            for (String name : splitName) {
                if (!MenuActivity.btnNames.containsKey(name)) {
                    for (Map.Entry<String, Pair<String, Class<? extends InstanceActivity>>> entry : MenuActivity.btnNames.entrySet()) {
                        return entry.getKey();
                    }
                } else {
                    return name;
                }
            }
        }
        for (Map.Entry<String, Pair<String, Class<? extends InstanceActivity>>> entry : MenuActivity.btnNames.entrySet()) {
            return entry.getKey();
        }
        return null;
    }

    private void checkCookieRefresh() throws IOException {
        try {
            JSONObject cookieInfo = CookieRefreshApi.cookieInfo();
            if (cookieInfo.optBoolean("refresh")) {
                Log.e("Cookies", "需要刷新");
                if (!Objects.equals(SharedPreferencesUtil.getString(SharedPreferencesUtil.refresh_token, ""), "")) {
                    String correspondPath = CookieRefreshApi.getCorrespondPath(cookieInfo.getLong("timestamp"));
                    Log.e("CorrespondPath", correspondPath);
                    String refreshCsrf = CookieRefreshApi.getRefreshCsrf(correspondPath);
                    Log.e("RefreshCsrf", refreshCsrf);
                    if (CookieRefreshApi.refreshCookie(refreshCsrf)) {
                        MsgUtil.showMsg("Cookies已刷新");
                    } else {
                        MsgUtil.showMsgLong("登录信息过期，请重新登录！");
                        resetLogin();
                    }
                }
            }
        } catch (JSONException e) {
            MsgUtil.showMsgLong("登录信息过期，请重新登录！");
            resetLogin();
        }
    }

    private void resetLogin() {
        SharedPreferencesUtil.putLong(SharedPreferencesUtil.mid, 0L);
        SharedPreferencesUtil.putString(SharedPreferencesUtil.csrf, "");
        SharedPreferencesUtil.putString(SharedPreferencesUtil.cookies, "");
        SharedPreferencesUtil.putString(SharedPreferencesUtil.refresh_token, "");
        NetWorkUtil.refreshHeaders();
    }
}