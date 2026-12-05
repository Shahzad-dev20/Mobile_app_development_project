package com.dayora.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dayora.app.MainActivity;
import com.dayora.app.R;
import com.dayora.app.data.DayoraDatabase;

public final class DashboardFragment extends Fragment {
    @Nullable @Override public View onCreateView(@NonNull android.view.LayoutInflater inflater,@Nullable android.view.ViewGroup container,@Nullable Bundle state){MainActivity host=(MainActivity)requireActivity();DayoraDatabase db=host.database();int[] c=db.taskCounts();LinearLayout root=new LinearLayout(requireContext());root.setOrientation(1);root.setPadding(dp(22),dp(24),dp(22),dp(24));root.setBackgroundColor(getResources().getColor(R.color.dayora_background,requireContext().getTheme()));TextView title=label("Your progress",26,true);root.addView(title);root.addView(label("A snapshot of your productivity",14,false));
        addCard(root,"Total tasks",String.valueOf(c[0]));addCard(root,"Completed",String.valueOf(c[1]));addCard(root,"Still to do",String.valueOf(c[2]));addCard(root,"Overdue",String.valueOf(db.overdueCount()));int pct=c[0]==0?0:Math.round(c[1]*100f/c[0]);addCard(root,"Completion rate",pct+"%");
        android.widget.Button focus=new android.widget.Button(requireContext());focus.setText("Start a 25-minute focus session");focus.setAllCaps(false);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(16);root.addView(focus,p);focus.setOnClickListener(v->host.getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,new FocusFragment()).addToBackStack(null).commit());
        TextView recent=label("Recent tasks",19,true);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.topMargin=dp(20);root.addView(recent,rp);java.util.ArrayList<DayoraDatabase.Task> tasks=db.tasks("All","");if(tasks.isEmpty())root.addView(label("Your activity will show here when you add tasks.",14,false));else for(int i=0;i<Math.min(5,tasks.size());i++){DayoraDatabase.Task task=tasks.get(i);root.addView(label((task.completed?"✓  ":"○  ")+task.title+" · "+task.category,15,false));}return root;}
    private void addCard(LinearLayout root,String title,String value){TextView card=label(title+"\n"+value,16,true);card.setPadding(dp(16),dp(13),dp(16),dp(13));card.setBackgroundResource(R.drawable.input_background);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(10);root.addView(card,p);}private TextView label(String value,int size,boolean bold){TextView t=new TextView(requireContext());t.setText(value);t.setTextSize(size);t.setTextColor(getResources().getColor(bold?R.color.dayora_ink:R.color.dayora_muted,requireContext().getTheme()));if(bold)t.setTypeface(null,android.graphics.Typeface.BOLD);return t;}private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
}
