package com.dayora.app.ui;

import android.os.Bundle;
import android.os.CountDownTimer;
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

public final class FocusFragment extends Fragment {
    private static final long SESSION=25*60*1000L;private long remaining=SESSION;private CountDownTimer timer;private TextView clock;private Button start,pause;private boolean running=false;
    @Nullable @Override public View onCreateView(@NonNull android.view.LayoutInflater inflater,@Nullable android.view.ViewGroup container,@Nullable Bundle state){LinearLayout root=new LinearLayout(requireContext());root.setOrientation(1);root.setGravity(Gravity.CENTER);root.setPadding(dp(24),dp(24),dp(24),dp(24));root.setBackgroundColor(getResources().getColor(R.color.dayora_background,requireContext().getTheme()));TextView title=new TextView(requireContext());title.setText("Focus time");title.setTextSize(26);title.setTypeface(null,android.graphics.Typeface.BOLD);root.addView(title);clock=new TextView(requireContext());clock.setTextSize(64);clock.setTextColor(getResources().getColor(R.color.dayora_primary,requireContext().getTheme()));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.topMargin=dp(32);root.addView(clock,cp);TextView tip=new TextView(requireContext());tip.setText("One focused session. One meaningful step.");tip.setTextSize(14);root.addView(tip);start=new Button(requireContext());pause=new Button(requireContext());start.setText("Start");pause.setText("Pause");start.setAllCaps(false);pause.setAllCaps(false);root.addView(start);root.addView(pause);Button reset=new Button(requireContext());reset.setText("Reset 25 minutes");reset.setAllCaps(false);root.addView(reset);start.setOnClickListener(v->begin());pause.setOnClickListener(v->stop());reset.setOnClickListener(v->{stop();remaining=SESSION;render();});render();return root;}
    private void begin(){if(running)return;running=true;timer=new CountDownTimer(remaining,1000){public void onTick(long left){remaining=left;render();}public void onFinish(){remaining=0;running=false;render();((MainActivity)requireActivity()).database().saveFocusSession(SESSION/1000,true);android.widget.Toast.makeText(requireContext(),"Focus session complete. Well done!",android.widget.Toast.LENGTH_LONG).show();}}.start();}
    private void stop(){if(timer!=null)timer.cancel();timer=null;running=false;}
    private void render(){if(clock!=null){clock.setText(String.format(java.util.Locale.getDefault(),"%02d:%02d",remaining/60000,(remaining%60000)/1000));start.setEnabled(!running&&remaining>0);pause.setEnabled(running);}}
    @Override public void onStop(){super.onStop();stop();}
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
}
