package com.updream.assistant;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FloatingAssistant extends FrameLayout {

    private static final int BUTTON_SIZE = 120;
    private static final int MENU_ITEM_SIZE = 100;

    public interface OnMenuActionListener {
        void onCleanCache();
        void onOpenTutorial();
        void onForceDesktopMode();
    }

    private final Context context;
    private final OnMenuActionListener listener;
    private final View floatingButton;
    private final LinearLayout menuLayout;
    private boolean isMenuOpen = false;
    private float initialTouchX, initialTouchY;
    private float initialButtonX, initialButtonY;
    private boolean isDragging = false;
    private final Handler autoHideHandler = new Handler(Looper.getMainLooper());

    public FloatingAssistant(Context context, OnMenuActionListener listener) {
        super(context);
        this.context = context;
        this.listener = listener;

        floatingButton = createFloatingButton();
        menuLayout = createMenuLayout();

        addView(menuLayout);
        addView(floatingButton);

        setupDrag();
        setLayoutParams(new LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));

        post(() -> {
            floatingButton.setX(getWidth() - BUTTON_SIZE - 30);
            floatingButton.setY(getHeight() / 2f - BUTTON_SIZE / 2f);
        });
    }

    private View createFloatingButton() {
        FrameLayout container = new FrameLayout(context);
        container.setLayoutParams(new LayoutParams(BUTTON_SIZE, BUTTON_SIZE));

        ImageView bg = new ImageView(context);
        bg.setImageResource(R.drawable.bg_floating_button);
        bg.setLayoutParams(new LayoutParams(BUTTON_SIZE, BUTTON_SIZE));
        container.addView(bg);

        TextView icon = new TextView(context);
        icon.setText("🎬");
        icon.setTextSize(28);
        icon.setGravity(Gravity.CENTER);
        icon.setLayoutParams(new LayoutParams(BUTTON_SIZE, BUTTON_SIZE));
        container.addView(icon);

        return container;
    }

    private LinearLayout createMenuLayout() {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.END);
        layout.setVisibility(GONE);

        layout.addView(createMenuItem("🧹", "清理缓存", this::onCleanCacheClick));
        layout.addView(createMenuItem("📖", "保姆教程", this::onTutorialClick));
        layout.addView(createMenuItem("⚙️", "电脑模式", this::onDesktopModeClick));

        return layout;
    }

    private LinearLayout createMenuItem(String icon, String label, OnClickListener onClickListener) {
        LinearLayout item = new LinearLayout(context);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(16, 12, 24, 12);
        item.setBackgroundResource(R.drawable.bg_menu_item);

        TextView iconView = new TextView(context);
        iconView.setText(icon);
        iconView.setTextSize(22);
        item.addView(iconView);

        TextView labelView = new TextView(context);
        labelView.setText(label);
        labelView.setTextSize(14);
        labelView.setTextColor(0xFFFFFFFF);
        labelView.setPadding(12, 0, 0, 0);
        item.addView(labelView);

        item.setOnClickListener(onClickListener);
        item.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        return item;
    }

    private void setupDrag() {
        floatingButton.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    initialTouchX = event.getRawX();
                    initialTouchY = event.getRawY();
                    initialButtonX = floatingButton.getX();
                    initialButtonY = floatingButton.getY();
                    isDragging = false;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - initialTouchX;
                    float dy = event.getRawY() - initialTouchY;
                    if (Math.abs(dx) > 10 || Math.abs(dy) > 10) {
                        isDragging = true;
                    }
                    float newX = initialButtonX + dx;
                    float newY = initialButtonY + dy;
                    newX = Math.max(0, Math.min(newX, getWidth() - BUTTON_SIZE));
                    newY = Math.max(0, Math.min(newY, getHeight() - BUTTON_SIZE));
                    floatingButton.setX(newX);
                    floatingButton.setY(newY);
                    return true;

                case MotionEvent.ACTION_UP:
                    if (!isDragging) {
                        toggleMenu();
                    } else {
                        snapToEdge();
                    }
                    return true;
            }
            return false;
        });
    }

    private void snapToEdge() {
        float centerX = floatingButton.getX() + BUTTON_SIZE / 2f;
        float parentCenterX = getWidth() / 2f;
        float targetX;
        if (centerX < parentCenterX) {
            targetX = 20;
        } else {
            targetX = getWidth() - BUTTON_SIZE - 20;
        }
        floatingButton.animate()
            .x(targetX)
            .setDuration(250)
            .setInterpolator(new OvershootInterpolator(0.8f))
            .start();
    }

    private void toggleMenu() {
        if (isMenuOpen) {
            closeMenu();
        } else {
            openMenu();
        }
    }

    private void openMenu() {
        isMenuOpen = true;
        float menuX = floatingButton.getX() - 220;
        float menuY = floatingButton.getY();
        menuX = Math.max(10, menuX);
        menuY = Math.max(10, Math.min(menuY, getHeight() - menuLayout.getHeight() - 10));

        menuLayout.setX(menuX);
        menuLayout.setY(menuY);
        menuLayout.setVisibility(VISIBLE);
        menuLayout.setAlpha(0f);
        menuLayout.animate().alpha(1f).setDuration(200).start();

        scheduleAutoHide();
    }

    public void closeMenu() {
        isMenuOpen = false;
        autoHideHandler.removeCallbacksAndMessages(null);
        menuLayout.animate().alpha(0f).setDuration(150).withEndAction(() -> {
            menuLayout.setVisibility(GONE);
        }).start();
    }

    private void scheduleAutoHide() {
        autoHideHandler.removeCallbacksAndMessages(null);
        autoHideHandler.postDelayed(this::closeMenu, 5000);
    }

    public boolean isMenuOpen() {
        return isMenuOpen;
    }

    private void onCleanCacheClick(View v) {
        closeMenu();
        if (listener != null) listener.onCleanCache();
    }

    private void onTutorialClick(View v) {
        closeMenu();
        if (listener != null) listener.onOpenTutorial();
    }

    private void onDesktopModeClick(View v) {
        closeMenu();
        if (listener != null) listener.onForceDesktopMode();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (isMenuOpen) {
            float x = ev.getX();
            float y = ev.getY();
            float menuX = menuLayout.getX();
            float menuY = menuLayout.getY();
            float menuRight = menuX + menuLayout.getWidth();
            float menuBottom = menuY + menuLayout.getHeight();
            float btnX = floatingButton.getX();
            float btnY = floatingButton.getY();
            float btnRight = btnX + BUTTON_SIZE;
            float btnBottom = btnY + BUTTON_SIZE;

            boolean inMenu = x >= menuX && x <= menuRight && y >= menuY && y <= menuBottom;
            boolean inBtn = x >= btnX && x <= btnRight && y >= btnY && y <= btnBottom;

            if (!inMenu && !inBtn) {
                closeMenu();
                return true;
            }
        }
        return super.onInterceptTouchEvent(ev);
    }
}
