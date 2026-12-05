package com.dayora.app.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dayora.app.MainActivity;
import com.dayora.app.R;
import com.dayora.app.data.DayoraDatabase;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;

public final class TasksFragment extends Fragment {
    private MainActivity host; private LinearLayout list; private TextView empty; private EditText search; private Spinner filter;
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater,@Nullable ViewGroup container,@Nullable Bundle state){return inflater.inflate(R.layout.fragment_tasks,container,false);}
    @Override public void onViewCreated(@NonNull View v,@Nullable Bundle state){
        host=(MainActivity)requireActivity(); list=v.findViewById(R.id.task_list); empty=v.findViewById(R.id.empty_tasks); search=v.findViewById(R.id.task_search); filter=v.findViewById(R.id.task_filter);
        v.findViewById(R.id.add_task).setOnClickListener(x->editTask(null));
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int before,int count){render();}public void afterTextChanged(Editable e){}});
        filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> p,View x,int pos,long id){render();}public void onNothingSelected(android.widget.AdapterView<?> p){}});
        render();
    }
    private void render(){if(!isAdded())return; list.removeAllViews(); String mode=filter.getSelectedItem()==null?"All tasks":filter.getSelectedItem().toString(); ArrayList<DayoraDatabase.Task> tasks=host.database().tasks(mode,search.getText().toString()); empty.setVisibility(tasks.isEmpty()?View.VISIBLE:View.GONE);
        for(DayoraDatabase.Task task:tasks){
            MaterialCardView card=new MaterialCardView(requireContext()); LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,0,0,12);card.setLayoutParams(cp);card.setRadius(dp(16));card.setCardElevation(dp(1));card.setStrokeWidth(dp(1));card.setStrokeColor(getResources().getColor(R.color.dayora_line,requireContext().getTheme()));
            LinearLayout row=new LinearLayout(requireContext());row.setPadding(dp(14),dp(12),dp(12),dp(12));row.setGravity(android.view.Gravity.CENTER_VERTICAL);row.setOrientation(LinearLayout.HORIZONTAL);
            CheckBox check=new CheckBox(requireContext());check.setButtonTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(task.completed?R.color.dayora_accent:R.color.dayora_primary,requireContext().getTheme())));check.setChecked(task.completed);row.addView(check);
            LinearLayout body=new LinearLayout(requireContext());body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(4),0,dp(8),0);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1);row.addView(body,bp);
            TextView title=new TextView(requireContext());title.setText(task.title);title.setTextSize(16);title.setTextColor(getResources().getColor(R.color.dayora_ink,requireContext().getTheme()));if(task.completed)title.setPaintFlags(title.getPaintFlags()|android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);body.addView(title);
            String subtitle=task.category+" · "+task.priority+(task.dueDate==null||task.dueDate.isEmpty()?"":" · "+task.dueDate)+(task.dueTime==null||task.dueTime.isEmpty()?"":" at "+task.dueTime);TextView meta=new TextView(requireContext());meta.setText(subtitle);meta.setTextSize(12);meta.setTextColor(getResources().getColor(R.color.dayora_muted,requireContext().getTheme()));LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(-2,-2);mp.topMargin=dp(4);body.addView(meta,mp);
            Button share=new Button(requireContext());share.setText("Share");share.setTextSize(11);share.setAllCaps(false);row.addView(share);share.setOnClickListener(x->{android.content.Intent intent=new android.content.Intent(android.content.Intent.ACTION_SEND);intent.setType("text/plain");intent.putExtra(android.content.Intent.EXTRA_TEXT,task.title+"\n"+subtitle+(task.description==null||task.description.isEmpty()?"":"\n"+task.description));startActivity(android.content.Intent.createChooser(intent,"Share task"));});
            check.setOnClickListener(x->{boolean completed=check.isChecked();host.database().setCompleted(task.id,completed);long userId=host.getSharedPreferences("dayora_session",0).getLong("user_id",0);if(completed)com.dayora.app.ReminderScheduler.cancel(requireContext(),task.id,userId);else com.dayora.app.ReminderScheduler.schedule(requireContext(),task.id,userId,task.title,task.dueDate,task.reminderTime);render();});body.setOnClickListener(x->editTask(task));card.setOnLongClickListener(x->{new AlertDialog.Builder(requireContext()).setTitle("Delete task?").setMessage("This task will be permanently removed.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{host.database().deleteTask(task.id);com.dayora.app.ReminderScheduler.cancel(requireContext(),task.id,host.getSharedPreferences("dayora_session",0).getLong("user_id",0));render();}).show();return true;});card.addView(row);list.addView(card);
        }
    }
    private void editTask(@Nullable DayoraDatabase.Task task){
        LinearLayout form=new LinearLayout(requireContext());form.setPadding(dp(20),dp(8),dp(20),0);form.setOrientation(LinearLayout.VERTICAL);
        EditText title=input("Task title");title.setText(task==null?"":task.title);form.addView(title);
        EditText desc=input("Description (optional)");desc.setMinLines(2);desc.setGravity(android.view.Gravity.TOP);desc.setText(task==null?"":task.description);form.addView(desc);
        Spinner category=spinner(R.array.task_categories,task==null?"Personal":task.category);form.addView(category);
        Spinner priority=spinner(R.array.task_priorities,task==null?"Medium":task.priority);form.addView(priority);
        EditText due=input("Due date (optional)");due.setFocusable(false);due.setText(task==null?"":task.dueDate);form.addView(due);due.setOnClickListener(x->{java.util.Calendar c=java.util.Calendar.getInstance();new android.app.DatePickerDialog(requireContext(),(picker,y,m,d)->due.setText(String.format(java.util.Locale.US,"%04d-%02d-%02d",y,m+1,d)),c.get(java.util.Calendar.YEAR),c.get(java.util.Calendar.MONTH),c.get(java.util.Calendar.DAY_OF_MONTH)).show();});
        EditText dueTime=input("Due time · HH:mm (optional)");dueTime.setFocusable(false);dueTime.setText(task==null?"":task.dueTime);form.addView(dueTime);dueTime.setOnClickListener(x->{java.util.Calendar c=java.util.Calendar.getInstance();new android.app.TimePickerDialog(requireContext(),(picker,h,m)->dueTime.setText(String.format(java.util.Locale.US,"%02d:%02d",h,m)),c.get(java.util.Calendar.HOUR_OF_DAY),c.get(java.util.Calendar.MINUTE),true).show();});
        CheckBox reminder=new CheckBox(requireContext());reminder.setText("Remind me at this time");reminder.setChecked(task!=null&&task.reminderTime!=null&&!task.reminderTime.isEmpty());reminder.setOnCheckedChangeListener((button,checked)->{if(checked&&android.os.Build.VERSION.SDK_INT>=33&&requireContext().checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},42);});form.addView(reminder);
        AlertDialog dialog=new AlertDialog.Builder(requireContext()).setTitle(task==null?"Add task":"Edit task").setView(form).setNegativeButton("Cancel",null).setPositiveButton(task==null?"Add":"Save",null).create();
        dialog.setOnShowListener(x->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b->{String text=title.getText().toString().trim();if(text.isEmpty()){title.setError("Add a task title");return;}String date=due.getText().toString().trim(),time=dueTime.getText().toString().trim();if(!date.isEmpty()&&!date.matches("\\d{4}-\\d{2}-\\d{2}")){due.setError("Choose a valid due date");return;}if(!time.isEmpty()&&!time.matches("(?:[01]\\d|2[0-3]):[0-5]\\d")){dueTime.setError("Choose a valid due time");return;}if(reminder.isChecked()&&(date.isEmpty()||time.isEmpty())){Toast.makeText(requireContext(),"Choose both a due date and time for a reminder.",Toast.LENGTH_SHORT).show();return;}String reminderTime=reminder.isChecked()?time:"";long id=host.database().saveTask(task==null?0:task.id,text,desc.getText().toString(),category.getSelectedItem().toString(),priority.getSelectedItem().toString(),date,time,reminderTime);if(id<0){Toast.makeText(requireContext(),"Could not save task.",Toast.LENGTH_SHORT).show();return;}long userId=host.getSharedPreferences("dayora_session",0).getLong("user_id",0);if(reminder.isChecked())com.dayora.app.ReminderScheduler.schedule(requireContext(),id,userId,text,date,reminderTime);else com.dayora.app.ReminderScheduler.cancel(requireContext(),id,userId);dialog.dismiss();render();}));dialog.show();
    }
    private EditText input(String hint){EditText e=new EditText(requireContext());e.setHint(hint);e.setSingleLine(hint.startsWith("Task title"));e.setTextSize(15);return e;}
    private Spinner spinner(int array,String selected){Spinner s=new Spinner(requireContext());ArrayAdapter<CharSequence>a=ArrayAdapter.createFromResource(requireContext(),array,android.R.layout.simple_spinner_item);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);for(int i=0;i<a.getCount();i++)if(a.getItem(i).toString().equalsIgnoreCase(selected)){s.setSelection(i);break;}return s;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public void onResume(){super.onResume();render();}
}
