package com.dayora.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dayora.app.MainActivity;
import com.dayora.app.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class HomeFragment extends Fragment {
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) { return inflater.inflate(R.layout.fragment_home, container, false); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        MainActivity host=(MainActivity)requireActivity();
        String name=host.getSharedPreferences("dayora_session",0).getString("display_name","there");
        TextView greeting=view.findViewById(R.id.greeting);
        greeting.setText("Good to see you, " + name + ".");
        ((TextView)view.findViewById(R.id.today_date)).setText(new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(new Date()));
        Button tasks=view.findViewById(R.id.home_tasks); tasks.setOnClickListener(v->host.navigate(R.id.nav_tasks));
        Button notes=view.findViewById(R.id.home_notes); notes.setOnClickListener(v->host.navigate(R.id.nav_notes));
        refresh(view);
    }
    @Override public void onResume(){super.onResume(); if(getView()!=null)refresh(getView());}
    private void refresh(View view){
        int[] counts=((MainActivity)requireActivity()).database().taskCounts();
        ((TextView)view.findViewById(R.id.pending_count)).setText(String.valueOf(counts[2]));
        ((TextView)view.findViewById(R.id.done_count)).setText(String.valueOf(counts[1]));
        int percent=counts[0]==0?0:Math.round(counts[1]*100f/counts[0]);
        ((ProgressBar)view.findViewById(R.id.progress_bar)).setProgress(percent);
        ((TextView)view.findViewById(R.id.progress_label)).setText("Today's progress · "+percent+"%");
        int overdue=((MainActivity)requireActivity()).database().overdueCount();
        ((TextView)view.findViewById(R.id.overdue_count)).setText(overdue==0?"You're all caught up.":overdue+" overdue task"+(overdue==1?"":"s")+" need attention.");
    }
}
