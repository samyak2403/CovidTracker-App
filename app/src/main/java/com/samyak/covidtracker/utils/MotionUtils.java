package com.samyak.covidtracker.utils;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

public final class MotionUtils {

    private static final float PRESSED_SCALE = 0.965f;
    private static final long COUNTER_DURATION_MS = 650L;

    private MotionUtils() {
    }

    public static boolean isReducedMotion(Context context) {
        try {
            float scale = Settings.Global.getFloat(
                    context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
            );
            return scale == 0f;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Instant pointer-down compression with a critically-damped spring release.
     * Interruptible mid-flight and preserves click handling.
     */
    @SuppressLint("ClickableViewAccessibility")
    public static void attachPressFeedback(View view) {
        SpringAnimation scaleX = createSpring(view, DynamicAnimation.SCALE_X, 1f, SpringForce.STIFFNESS_MEDIUM, SpringForce.DAMPING_RATIO_NO_BOUNCY);
        SpringAnimation scaleY = createSpring(view, DynamicAnimation.SCALE_Y, 1f, SpringForce.STIFFNESS_MEDIUM, SpringForce.DAMPING_RATIO_NO_BOUNCY);

        view.setOnTouchListener((v, event) -> {
            if (isReducedMotion(v.getContext())) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    scaleX.cancel();
                    scaleY.cancel();
                    v.animate()
                            .scaleX(PRESSED_SCALE)
                            .scaleY(PRESSED_SCALE)
                            .setDuration(90L)
                            .setInterpolator(new FastOutSlowInInterpolator())
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().cancel();
                    scaleX.animateToFinalPosition(1f);
                    scaleY.animateToFinalPosition(1f);
                    break;
            }
            return false;
        });
    }

    /**
     * Critically-damped entrance drift for dashboard cards.
     * Respects reduced motion by snapping straight to rest.
     */
    public static void animateEnter(View view, long delayMs) {
        if (isReducedMotion(view.getContext())) {
            view.setAlpha(1f);
            view.setTranslationY(0f);
            return;
        }

        float offsetPx = 18f * view.getResources().getDisplayMetrics().density;
        view.setAlpha(0f);
        view.setTranslationY(offsetPx);

        view.postDelayed(() -> {
            view.animate()
                    .alpha(1f)
                    .setDuration(260L)
                    .setInterpolator(new FastOutSlowInInterpolator())
                    .start();
            createSpring(view, DynamicAnimation.TRANSLATION_Y, 0f, SpringForce.STIFFNESS_LOW, SpringForce.DAMPING_RATIO_NO_BOUNCY)
                    .start();
        }, delayMs);
    }

    /**
     * Smooth numeric count-up for stat TextViews (pairs well with fontFeatureSettings="tnum").
     */
    public static void animateCountUp(TextView textView, long targetValue, String prefix, String suffix) {
        Object existingTag = textView.getTag();
        if (existingTag instanceof ValueAnimator) {
            ((ValueAnimator) existingTag).cancel();
        }

        if (isReducedMotion(textView.getContext()) || targetValue <= 0L) {
            textView.setText(prefix + FormatUtils.formatNumber(targetValue) + suffix);
            return;
        }

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(COUNTER_DURATION_MS);
        animator.setInterpolator(new FastOutSlowInInterpolator());
        animator.addUpdateListener(anim -> {
            float fraction = (float) anim.getAnimatedValue();
            long current = Math.round(targetValue * fraction);
            textView.setText(prefix + FormatUtils.formatNumber(current) + suffix);
        });
        textView.setTag(animator);
        animator.start();
    }

    private static SpringAnimation createSpring(View view,
                                                DynamicAnimation.ViewProperty property,
                                                float finalValue,
                                                float stiffness,
                                                float dampingRatio) {
        SpringAnimation spring = new SpringAnimation(view, property, finalValue);
        SpringForce force = new SpringForce(finalValue);
        force.setStiffness(stiffness);
        force.setDampingRatio(dampingRatio);
        spring.setSpring(force);
        return spring;
    }
}
