package com.example.violationquery.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.User;
import com.example.violationquery.util.AppPrefs;

import java.util.regex.Pattern;

/** 注册页：账号、昵称、密码本地校验，注册成功即自动登录 */
public class RegisterActivity extends AppCompatActivity {

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,16}$");

    private EditText etUsername;
    private EditText etNickname;
    private EditText etPassword;
    private EditText etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        getWindow().setStatusBarColor(getColor(R.color.splashBackgroundTop));

        etUsername = findViewById(R.id.et_username);
        etNickname = findViewById(R.id.et_nickname);
        etPassword = findViewById(R.id.et_password);
        etConfirm = findViewById(R.id.et_confirm);

        Button btnRegister = findViewById(R.id.btn_register);
        btnRegister.setOnClickListener(v -> doRegister());

        Button btnToLogin = findViewById(R.id.btn_to_login);
        btnToLogin.setOnClickListener(v -> finish());
    }

    private void doRegister() {
        String username = etUsername.getText().toString().trim();
        String nickname = etNickname.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (!USERNAME.matcher(username).matches()) {
            toast(getString(R.string.login_err_user_len));
            return;
        }
        if (TextUtils.isEmpty(nickname)) {
            toast(getString(R.string.register_hint_nickname));
            return;
        }
        if (password.length() < 6) {
            toast(getString(R.string.login_err_short_pwd));
            return;
        }
        if (!password.equals(confirm)) {
            toast(getString(R.string.login_err_pwd_diff));
            return;
        }

        DBManager db = DBManager.get(this);
        String error = db.register(username, password, nickname, null);
        if (error != null) {
            toast(error);
            return;
        }

        User user = db.login(username, password);
        if (user != null) {
            AppPrefs.setLoggedIn(this, user.getId(), user.getUsername(), user.getNickname());
        }
        toast(getString(R.string.register_success));
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
