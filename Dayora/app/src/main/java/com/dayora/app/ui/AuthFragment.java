package com.dayora.app.ui;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dayora.app.MainActivity;
import com.dayora.app.R;
import com.dayora.app.data.DayoraDatabase;
import java.util.regex.Pattern;

public final class AuthFragment extends Fragment {
    private boolean registering=true; private EditText name,email,username,password,confirm; private Button submit,toggle;
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater,@Nullable ViewGroup container,@Nullable Bundle state){return inflater.inflate(R.layout.fragment_auth,container,false);}
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle state){
        name=view.findViewById(R.id.auth_name);email=view.findViewById(R.id.auth_email);username=view.findViewById(R.id.auth_username);password=view.findViewById(R.id.auth_password);confirm=view.findViewById(R.id.auth_confirm);submit=view.findViewById(R.id.auth_submit);toggle=view.findViewById(R.id.auth_toggle);
        CheckBox show=view.findViewById(R.id.auth_show_password);show.setOnCheckedChangeListener((button,checked)->{int type=checked?InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD;password.setInputType(type);confirm.setInputType(type);});
        submit.setOnClickListener(v->submit());toggle.setOnClickListener(v->{registering=!registering;updateMode();});updateMode();
    }
    private void updateMode(){name.setVisibility(registering?View.VISIBLE:View.GONE);email.setVisibility(registering?View.VISIBLE:View.GONE);username.setHint(registering?"Username":"Email or username");confirm.setVisibility(registering?View.VISIBLE:View.GONE);submit.setText(registering?"Create account":"Log in");toggle.setText(registering?"Already have an account? Log in":"New to Dayora? Create an account");}
    private void submit(){String pass=password.getText().toString();DayoraDatabase db=((MainActivity)requireActivity()).database();DayoraDatabase.User user;
        if(registering){String n=name.getText().toString().trim(),em=email.getText().toString().trim(),u=username.getText().toString().trim();if(n.length()<2){name.setError("Enter your name");return;}if(!Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matcher(em).matches()){email.setError("Enter a valid email");return;}if(!u.matches("[A-Za-z0-9_.-]{3,24}")){username.setError("Use 3–24 letters, numbers, dots, _ or -");return;}if(pass.length()<8){password.setError("Use at least 8 characters");return;}if(!pass.equals(confirm.getText().toString())){confirm.setError("Passwords do not match");return;}long id=db.createUser(n,em,u,pass);if(id<1){Toast.makeText(requireContext(),"That email or username is already registered.",Toast.LENGTH_LONG).show();return;}user=new DayoraDatabase.User(id,n,em,u);
        }else{if(pass.isEmpty()){password.setError("Enter your password");return;}user=db.authenticate(username.getText().toString(),pass);if(user==null){password.setError("Email/username or password is incorrect");return;}}
        ((MainActivity)requireActivity()).onAuthenticated(user);
    }
}
