package com.dayora.app.ui;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dayora.app.MainActivity;
import com.dayora.app.R;

public final class OnboardingFragment extends Fragment {
    private int page = 0;
    private final String[] titles = {"A calmer way to plan", "Keep your day in focus", "Your notes, always close"};
    private final String[] descriptions = {
            "Bring your priorities together in one simple space, without the noise.",
            "Organize tasks by category and priority, set due dates, and get reminders when it matters.",
            "Capture ideas in searchable notes and keep your progress saved securely on this device."
    };
    private LinearLayout root;

    @Nullable @Override public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable android.view.ViewGroup container, @Nullable Bundle state) {
        if (state != null) page = state.getInt("page", 0);
        root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(28), dp(36), dp(28), dp(24));
        root.setBackgroundColor(getResources().getColor(R.color.dayora_background, requireContext().getTheme()));
        TextView skip = text("Skip", 15, false);
        skip.setGravity(Gravity.RIGHT);
        root.addView(skip, new LinearLayout.LayoutParams(-1, dp(40)));
        skip.setOnClickListener(v -> finishOnboarding());
        android.widget.ImageView mark = new android.widget.ImageView(requireContext());
        mark.setImageResource(R.drawable.logo_circle);
        mark.setContentDescription("Dayora logo");
        LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(dp(96), dp(96));
        markParams.topMargin = dp(55);
        root.addView(mark, markParams);
        TextView headline = text("", 28, true);
        headline.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams headlineParams = new LinearLayout.LayoutParams(-1, -2);
        headlineParams.topMargin = dp(30);
        root.addView(headline, headlineParams);
        TextView copy = text("", 16, false);
        copy.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams copyParams = new LinearLayout.LayoutParams(-1, -2);
        copyParams.topMargin = dp(14);
        root.addView(copy, copyParams);
        TextView indicator = text("", 14, true);
        indicator.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams indicatorParams = new LinearLayout.LayoutParams(-1, -2);
        indicatorParams.topMargin = dp(32);
        root.addView(indicator, indicatorParams);
        Button next = new Button(requireContext());
        next.setText("Continue");
        next.setAllCaps(false);
        LinearLayout.LayoutParams nextParams = new LinearLayout.LayoutParams(-1, -2);
        nextParams.topMargin = dp(24);
        root.addView(next, nextParams);
        next.setOnClickListener(v -> { if (page == titles.length - 1) finishOnboarding(); else { page++; render(headline, copy, indicator, next); } });
        render(headline, copy, indicator, next);
        return root;
    }

    private void render(TextView headline, TextView copy, TextView indicator, Button next) {
        headline.setText(titles[page]);
        copy.setText(descriptions[page]);
        indicator.setText((page + 1) + " / " + titles.length);
        next.setText(page == titles.length - 1 ? "Get started" : "Continue");
    }

    private void finishOnboarding() { ((MainActivity) requireActivity()).onboardingComplete(); }
    private TextView text(String value, int size, boolean bold) { TextView view = new TextView(requireContext()); view.setText(value); view.setTextSize(size); view.setTextColor(getResources().getColor(bold ? R.color.dayora_ink : R.color.dayora_muted, requireContext().getTheme())); if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD); return view; }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    @Override public void onSaveInstanceState(@NonNull Bundle out) { out.putInt("page", page); super.onSaveInstanceState(out); }
}
