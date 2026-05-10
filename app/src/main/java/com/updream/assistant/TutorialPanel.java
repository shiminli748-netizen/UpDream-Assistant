package com.updream.assistant;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class TutorialPanel extends FrameLayout {

    private static final String BILIBILI_URL = "https://www.bilibili.com/video/BV1PQZBYDEsx/";
    private static final String[][] STEPS = {
        {"① 准备工作", "注册UpDream账号，准备创作素材，了解平台功能布局"},
        {"② AI生成素材", "使用AI工具生成图片和视频素材，选择合适的风格模板"},
        {"③ 剪辑拼接", "将素材导入时间轴，进行剪辑拼接和排列组合"},
        {"④ 特效添加", "添加AI特效和转场效果，提升视频视觉冲击力"},
        {"⑤ 音效配乐", "添加背景音乐和音效，调整音频节奏与画面同步"},
        {"⑥ 导出发布", "导出最终视频作品，选择合适的分辨率和格式发布"},
    };

    private final Runnable onCloseListener;
    private WebView videoWebView;

    public TutorialPanel(Context context, Runnable onCloseListener) {
        super(context);
        this.onCloseListener = onCloseListener;
        init();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void init() {
        Context ctx = getContext();
        int panelWidth = (int) TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 420, ctx.getResources().getDisplayMetrics());

        setLayoutParams(new LayoutParams(panelWidth, LayoutParams.MATCH_PARENT, Gravity.END));
        setBackgroundColor(0xFF1A1A2E);

        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(24, 32, 24, 32);

        // Header
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(ctx);
        title.setText("📖 保姆教程");
        title.setTextSize(20);
        title.setTextColor(0xFFFFD700);
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(titleParams);
        header.addView(title);

        TextView closeBtn = new TextView(ctx);
        closeBtn.setText("✕");
        closeBtn.setTextSize(22);
        closeBtn.setTextColor(0xFF888888);
        closeBtn.setPadding(16, 8, 16, 8);
        closeBtn.setOnClickListener(v -> {
            if (onCloseListener != null) onCloseListener.run();
        });
        header.addView(closeBtn);

        container.addView(header);

        // Divider
        View divider = new View(ctx);
        divider.setBackgroundColor(0x33FFD700);
        LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2);
        divParams.topMargin = 16;
        divParams.bottomMargin = 16;
        divider.setLayoutParams(divParams);
        container.addView(divider);

        // Bilibili link button
        TextView bilibiliBtn = new TextView(ctx);
        bilibiliBtn.setText("▶ B站视频教程 - 点击观看完整版");
        bilibiliBtn.setTextSize(15);
        bilibiliBtn.setTextColor(0xFFFFFFFF);
        bilibiliBtn.setBackgroundColor(0xFFFB7299);
        bilibiliBtn.setPadding(24, 16, 24, 16);
        bilibiliBtn.setGravity(Gravity.CENTER);
        bilibiliBtn.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(BILIBILI_URL));
                ctx.startActivity(intent);
            } catch (Exception e) {
                loadVideoInWebView();
            }
        });
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnParams.bottomMargin = 20;
        bilibiliBtn.setLayoutParams(btnParams);
        container.addView(bilibiliBtn);

        // Inline video player
        videoWebView = new WebView(ctx);
        videoWebView.getSettings().setJavaScriptEnabled(true);
        videoWebView.getSettings().setDomStorageEnabled(true);
        videoWebView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        int videoHeight = (int) TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 220, ctx.getResources().getDisplayMetrics());
        LinearLayout.LayoutParams videoParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, videoHeight);
        videoParams.bottomMargin = 20;
        videoWebView.setLayoutParams(videoParams);
        videoWebView.setBackgroundColor(Color.BLACK);
        loadVideoInWebView();
        container.addView(videoWebView);

        // Steps title
        TextView stepsTitle = new TextView(ctx);
        stepsTitle.setText("📝 六步上手指南");
        stepsTitle.setTextSize(16);
        stepsTitle.setTextColor(0xFFFFD700);
        stepsTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams stParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        stParams.bottomMargin = 12;
        stepsTitle.setLayoutParams(stParams);
        container.addView(stepsTitle);

        // Steps
        for (String[] step : STEPS) {
            LinearLayout stepLayout = new LinearLayout(ctx);
            stepLayout.setOrientation(LinearLayout.VERTICAL);
            stepLayout.setPadding(16, 12, 16, 12);
            stepLayout.setBackgroundColor(0x1AFFFFFF);

            TextView stepTitle = new TextView(ctx);
            stepTitle.setText(step[0]);
            stepTitle.setTextSize(14);
            stepTitle.setTextColor(0xFFFFD700);
            stepTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            stepLayout.addView(stepTitle);

            TextView stepDesc = new TextView(ctx);
            stepDesc.setText(step[1]);
            stepDesc.setTextSize(13);
            stepDesc.setTextColor(0xFFCCCCCC);
            LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            descParams.topMargin = 4;
            stepDesc.setLayoutParams(descParams);
            stepLayout.addView(stepDesc);

            LinearLayout.LayoutParams stepParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            stepParams.bottomMargin = 8;
            stepLayout.setLayoutParams(stepParams);
            container.addView(stepLayout);
        }

        // Footer tip
        TextView footer = new TextView(ctx);
        footer.setText("💡 关闭面板后可继续使用主网页");
        footer.setTextSize(12);
        footer.setTextColor(0xFF888888);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        footerParams.topMargin = 16;
        footer.setLayoutParams(footerParams);
        container.addView(footer);

        ScrollView scrollView = new ScrollView(ctx);
        scrollView.addView(container);
        addView(scrollView);

        setTranslationX(500);
    }

    private void loadVideoInWebView() {
        String html = "<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'>" +
            "<style>*{margin:0;padding:0}body{background:#000;overflow:hidden}" +
            "iframe{width:100%;height:100%;border:none}</style></head>" +
            "<body><iframe src='https://player.bilibili.com/player.html?bvid=BV1PQZBYDEsx&autoplay=0' " +
            "allowfullscreen frameborder='0' sandbox='allow-scripts allow-same-origin allow-popups allow-forms'></iframe>" +
            "</body></html>";
        videoWebView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (videoWebView != null) {
            videoWebView.destroy();
        }
        super.onDetachedFromWindow();
    }
}
