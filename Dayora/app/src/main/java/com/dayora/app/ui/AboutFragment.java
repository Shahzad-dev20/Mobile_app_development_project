package com.dayora.app.ui;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dayora.app.R;

public final class AboutFragment extends Fragment {
    @Nullable @Override public android.view.View onCreateView(@NonNull android.view.LayoutInflater inflater,@Nullable android.view.ViewGroup container,@Nullable Bundle state){LinearLayout root=new LinearLayout(requireContext());root.setOrientation(1);root.setGravity(Gravity.CENTER_HORIZONTAL);root.setPadding(dp(26),dp(48),dp(26),dp(24));root.setBackgroundColor(getResources().getColor(R.color.dayora_background,requireContext().getTheme()));TextView logo=new TextView(requireContext());logo.setText("D");logo.setTextSize(40);logo.setTypeface(null,android.graphics.Typeface.BOLD);logo.setTextColor(getResources().getColor(R.color.dayora_primary,requireContext().getTheme()));logo.setGravity(Gravity.CENTER);root.addView(logo,new LinearLayout.LayoutParams(dp(80),dp(80)));TextView title=label("Dayora",30,true);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-2,-2);tp.topMargin=dp(14);root.addView(title,tp);root.addView(label("Plan your day. Own your time.",16,false));TextView description=label("Dayora is your personal offline-first space for tasks, notes, and focused work. Your information is stored locally on this device.",16,false);description.setGravity(Gravity.CENTER);LinearLayout.LayoutParams dp=new LinearLayout.LayoutParams(-1,-2);dp.topMargin=dp(24);root.addView(description,dp);TextView version=label("Version 1.0.0",14,false);LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-2,-2);vp.topMargin=dp(24);root.addView(version,vp);return root;}
    private TextView label(String value,int size,boolean bold){TextView t=new TextView(requireContext());t.setText(value);t.setTextSize(size);t.setTextColor(getResources().getColor(bold?R.color.dayora_ink:R.color.dayora_muted,requireContext().getTheme()));if(bold)t.setTypeface(null,android.graphics.Typeface.BOLD);return t;}private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
}
