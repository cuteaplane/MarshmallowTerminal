package com.RobinNotBad.BiliClient.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.RobinNotBad.BiliClient.R;
import com.RobinNotBad.BiliClient.activity.base.BaseActivity;
import com.RobinNotBad.BiliClient.compose.SettingKeys;
import com.RobinNotBad.BiliClient.compose.ui.ComposeDialogFragment;
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil;
import com.google.android.material.button.MaterialButton;

import java.util.Timer;
import java.util.TimerTask;

public class DialogActivity extends BaseActivity {

    int wait_time = 0;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        String title = intent.getStringExtra("title");
        String content = intent.getStringExtra("content");
        int waitTime = intent.getIntExtra("wait_time", -1);

        if (SharedPreferencesUtil.getBoolean(SettingKeys.NEW_UI_ENABLE, false)) {
            setContentView(new android.widget.FrameLayout(this));
            ComposeDialogFragment f = ComposeDialogFragment.newInstance(
                title != null ? title : "", content != null ? content : "", waitTime);
            getSupportFragmentManager().beginTransaction()
                .replace(android.R.id.content, f).commit();
            return;
        }

        setContentView(R.layout.activity_dialog);

        MaterialButton close_btn = findViewById(R.id.close_btn);
        if (intent.getIntExtra("wait_time", -1) > 0) {
            Timer timer = new Timer();
            timer.scheduleAtFixedRate(new TimerTask() {
                @SuppressLint("SetTextI18n")
                @Override
                public void run() {
                    runOnUiThread(() -> {
                        if (wait_time-- > 0) {
                            close_btn.setText("知道了(" + wait_time + "s)");
                            close_btn.setEnabled(false);
                        } else {
                            close_btn.setText("知道了");
                            close_btn.setEnabled(true);
                            timer.cancel();
                        }
                    });
                }
            }, 0, 1000);
        } else close_btn.setEnabled(true);
        close_btn.setOnClickListener(view -> finish());
    }

    @Override
    public void onBackPressed() {
    }
}