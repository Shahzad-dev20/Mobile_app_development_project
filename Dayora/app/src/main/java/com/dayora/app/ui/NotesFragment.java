package com.dayora.app.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dayora.app.MainActivity;
import com.dayora.app.R;
import com.dayora.app.data.DayoraDatabase;
import com.google.android.material.card.MaterialCardView;

public final class NotesFragment extends Fragment {
    private MainActivity host;private LinearLayout list;private TextView empty;private EditText search;
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater,@Nullable ViewGroup container,@Nullable Bundle state){return inflater.inflate(R.layout.fragment_notes,container,false);}
    @Override public void onViewCreated(@NonNull View v,@Nullable Bundle state){host=(MainActivity)requireActivity();list=v.findViewById(R.id.note_list);empty=v.findViewById(R.id.empty_notes);search=v.findViewById(R.id.note_search);v.findViewById(R.id.add_note).setOnClickListener(x->edit(null));search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){render();}public void afterTextChanged(Editable e){}});render();}
    private void render(){if(!isAdded())return;list.removeAllViews();java.util.ArrayList<DayoraDatabase.Note> notes=host.database().notes(search.getText().toString());empty.setVisibility(notes.isEmpty()?View.VISIBLE:View.GONE);for(DayoraDatabase.Note note:notes){MaterialCardView card=new MaterialCardView(requireContext());LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,0,0,12);card.setLayoutParams(cp);card.setRadius(dp(15));card.setStrokeWidth(dp(1));card.setStrokeColor(getResources().getColor(R.color.dayora_line,requireContext().getTheme()));LinearLayout content=new LinearLayout(requireContext());content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(16),dp(15),dp(16),dp(15));TextView title=new TextView(requireContext());title.setText(note.title);title.setTextColor(getResources().getColor(R.color.dayora_ink,requireContext().getTheme()));title.setTextSize(17);title.setTypeface(null,android.graphics.Typeface.BOLD);content.addView(title);TextView body=new TextView(requireContext());body.setText(note.content);body.setTextColor(getResources().getColor(R.color.dayora_muted,requireContext().getTheme()));body.setTextSize(14);body.setMaxLines(5);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.topMargin=dp(7);content.addView(body,bp);android.widget.Button share=new android.widget.Button(requireContext());share.setText("Share note");share.setAllCaps(false);LinearLayout.LayoutParams shareParams=new LinearLayout.LayoutParams(-2,-2);shareParams.topMargin=dp(8);content.addView(share,shareParams);share.setOnClickListener(x->{android.content.Intent intent=new android.content.Intent(android.content.Intent.ACTION_SEND);intent.setType("text/plain");intent.putExtra(android.content.Intent.EXTRA_TEXT,note.title+"\n\n"+note.content);startActivity(android.content.Intent.createChooser(intent,"Share note"));});card.addView(content);card.setOnClickListener(x->edit(note));card.setOnLongClickListener(x->{new AlertDialog.Builder(requireContext()).setTitle("Delete note?").setMessage("This note will be permanently removed.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{host.database().deleteNote(note.id);render();}).show();return true;});list.addView(card);}}
    private void edit(@Nullable DayoraDatabase.Note note){LinearLayout form=new LinearLayout(requireContext());form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(20),dp(8),dp(20),0);EditText title=new EditText(requireContext());title.setHint("Title");title.setSingleLine(true);title.setText(note==null?"":note.title);form.addView(title);EditText body=new EditText(requireContext());body.setHint("Write your note...");body.setGravity(android.view.Gravity.TOP);body.setMinLines(5);body.setText(note==null?"":note.content);form.addView(body);AlertDialog dialog=new AlertDialog.Builder(requireContext()).setTitle(note==null?"New note":"Edit note").setView(form).setNegativeButton("Cancel",null).setPositiveButton(note==null?"Save":"Update",null).create();dialog.setOnShowListener(x->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b->{String t=title.getText().toString().trim();if(t.isEmpty()){title.setError("Add a title");return;}long saved=host.database().saveNote(note==null?0:note.id,t,body.getText().toString());if(saved<0){Toast.makeText(requireContext(),"Could not save note.",Toast.LENGTH_SHORT).show();return;}dialog.dismiss();render();}));dialog.show();}
    private int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
    @Override public void onResume(){super.onResume();render();}
}
