package com.dayora.app.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.dayora.app.MainActivity;
import com.dayora.app.R;

public final class SettingsFragment extends Fragment {
    @Nullable @Override public View onCreateView(@NonNull android.view.LayoutInflater inflater,@Nullable android.view.ViewGroup container,@Nullable Bundle state){
        MainActivity host=(MainActivity)requireActivity();android.content.SharedPreferences prefs=host.getSharedPreferences("dayora_settings",0);LinearLayout root=new LinearLayout(requireContext());root.setOrientation(1);root.setPadding(dp(22),dp(26),dp(22),dp(20));root.setBackgroundColor(getResources().getColor(R.color.dayora_background,requireContext().getTheme()));
        TextView title=label("Settings",26,true);root.addView(title);TextView sub=label("Make Dayora work the way you do.",14,false);root.addView(sub);
        android.widget.Button theme=new android.widget.Button(requireContext());theme.setText("Appearance · "+prefs.getString("theme","System"));theme.setAllCaps(false);add(root,theme,20);theme.setOnClickListener(v->chooseTheme(host,prefs));
        android.widget.Button reminders=new android.widget.Button(requireContext());reminders.setText((prefs.getBoolean("notifications_enabled",true)?"✓":"○")+"  Task notifications");reminders.setAllCaps(false);add(root,reminders,8);reminders.setOnClickListener(v->{boolean enabled=!prefs.getBoolean("notifications_enabled",true);prefs.edit().putBoolean("notifications_enabled",enabled).apply();reminders.setText((enabled?"✓":"○")+"  Task notifications");if(enabled&&android.os.Build.VERSION.SDK_INT>=33&&requireContext().checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},43);android.widget.Toast.makeText(requireContext(),enabled?"Notifications enabled":"Notifications disabled",android.widget.Toast.LENGTH_SHORT).show();});
        android.widget.Button clear=new android.widget.Button(requireContext());clear.setText("Clear my tasks, notes, and focus history");clear.setAllCaps(false);add(root,clear,8);clear.setOnClickListener(v->new AlertDialog.Builder(requireContext()).setTitle("Clear your data?").setMessage("This permanently deletes all tasks and notes for your account. Your account will remain.").setNegativeButton("Cancel",null).setPositiveButton("Clear data",(d,w)->{host.database().clearUserData();host.navigate(R.id.nav_home);android.widget.Toast.makeText(requireContext(),"Your tasks and notes were cleared.",android.widget.Toast.LENGTH_SHORT).show();}).show());
        android.widget.Button logout=new android.widget.Button(requireContext());logout.setText("Log out");logout.setAllCaps(false);add(root,logout,8);logout.setOnClickListener(v->host.signOut());return root;
    }
    private void chooseTheme(MainActivity host,android.content.SharedPreferences prefs){String[] options={"System","Light","Dark"};String current=prefs.getString("theme","System");int selected=java.util.Arrays.asList(options).indexOf(current);new AlertDialog.Builder(requireContext()).setTitle("Appearance").setSingleChoiceItems(options,selected,(dialog,which)->{prefs.edit().putString("theme",options[which]).apply();int mode=which==0?AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM:which==1?AppCompatDelegate.MODE_NIGHT_NO:AppCompatDelegate.MODE_NIGHT_YES;AppCompatDelegate.setDefaultNightMode(mode);dialog.dismiss();host.recreate();}).setNegativeButton("Cancel",null).show();}
    private void add(LinearLayout root,View v,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);root.addView(v,p);}private TextView label(String value,int size,boolean bold){TextView t=new TextView(requireContext());t.setText(value);t.setTextSize(size);t.setTextColor(getResources().getColor(bold?R.color.dayora_ink:R.color.dayora_muted,requireContext().getTheme()));if(bold)t.setTypeface(null,android.graphics.Typeface.BOLD);return t;}private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
}
