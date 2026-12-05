package com.dayora.app.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dayora.app.MainActivity;
import com.dayora.app.R;
import com.dayora.app.data.DayoraDatabase;
import com.google.android.material.card.MaterialCardView;

public final class ProfileFragment extends Fragment {
    @Nullable @Override public View onCreateView(@NonNull android.view.LayoutInflater inflater,@Nullable android.view.ViewGroup container,@Nullable Bundle state){
        MainActivity host=(MainActivity)requireActivity(); String name=host.getSharedPreferences("dayora_session",0).getString("display_name","Dayora user"); String email=host.getSharedPreferences("dayora_session",0).getString("email",""); int[] counts=host.database().taskCounts();
        LinearLayout root=new LinearLayout(requireContext());root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(24),dp(28),dp(24),dp(24));root.setBackgroundColor(getResources().getColor(R.color.dayora_background,requireContext().getTheme()));
        TextView heading=text("Your profile",26,true);root.addView(heading);TextView subtitle=text("Your Dayora account and progress",14,false);root.addView(subtitle);
        MaterialCardView card=new MaterialCardView(requireContext());card.setRadius(dp(20));card.setCardElevation(dp(2));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(24);root.addView(card,cp);LinearLayout details=new LinearLayout(requireContext());details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(20),dp(20),dp(20),dp(20));card.addView(details);
        TextView avatar=text(name.isEmpty()?"D":name.substring(0,1).toUpperCase(),28,true);avatar.setGravity(android.view.Gravity.CENTER);avatar.setTextColor(getResources().getColor(android.R.color.white,requireContext().getTheme()));avatar.setBackgroundResource(R.drawable.logo_circle);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(64),dp(64));details.addView(avatar,ap);
        TextView nameView=text(name,21,true);LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);np.topMargin=dp(14);details.addView(nameView,np);details.addView(text(email,14,false));
        TextView stats=text(""+counts[0]+" total tasks     ·     "+counts[1]+" completed",15,true);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(20);details.addView(stats,sp);
        android.widget.Button edit=new android.widget.Button(requireContext());edit.setText("Edit profile");edit.setAllCaps(false);LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2);ep.topMargin=dp(18);details.addView(edit,ep);edit.setOnClickListener(v->editProfile(host,name,email));return root;
    }
    private void editProfile(MainActivity host,String oldName,String oldEmail){LinearLayout form=new LinearLayout(requireContext());form.setPadding(dp(20),dp(8),dp(20),0);form.setOrientation(LinearLayout.VERTICAL);EditText name=new EditText(requireContext());name.setHint("Full name");name.setText(oldName);form.addView(name);EditText email=new EditText(requireContext());email.setHint("Email");email.setInputType(33);email.setText(oldEmail);form.addView(email);new AlertDialog.Builder(requireContext()).setTitle("Edit profile").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{String n=name.getText().toString().trim(),e=email.getText().toString().trim();if(n.length()<2||!e.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")){android.widget.Toast.makeText(requireContext(),"Enter a name and valid email.",android.widget.Toast.LENGTH_SHORT).show();return;}if(host.database().updateUser(n,e)<1){android.widget.Toast.makeText(requireContext(),"Could not update profile.",android.widget.Toast.LENGTH_SHORT).show();return;}host.getSharedPreferences("dayora_session",0).edit().putString("display_name",n).putString("email",e).apply();host.navigate(R.id.nav_profile);}).show();}
    private TextView text(String value,int size,boolean bold){TextView t=new TextView(requireContext());t.setText(value);t.setTextSize(size);t.setTextColor(getResources().getColor(bold?R.color.dayora_ink:R.color.dayora_muted,requireContext().getTheme()));if(bold)t.setTypeface(null,android.graphics.Typeface.BOLD);return t;}
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
}
