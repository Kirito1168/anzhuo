package com.example.violationquery.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.User;
import com.example.violationquery.util.AppPrefs;

/** 登录页：本地账号校验，成功后写入登录态并进入首页 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private CheckBox cbRemember;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        getWindow().setStatusBarColor(getColor(R.color.splashBackgroundTop));

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        cbRemember = findViewById(R.id.cb_remember);
        cbRemember.setChecked(AppPrefs.rememberLogin(this));

        Button btnLogin = findViewById(R.id.btn_login);
        btnLogin.setOnClickListener(v -> doLogin());

        Button btnToRegister = findViewById(R.id.btn_to_register);
        btnToRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void doLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            toast(getString(R.string.login_err_empty));
            return;
        }
        if (password.length() < 6) {
            toast(getString(R.string.login_err_short_pwd));
            return;
        }

        User user = DBManager.get(this).login(username, password);
        if (user == null) {
            toast(getString(R.string.login_err_wrong));
            return;
        }

        AppPrefs.setRememberLogin(this, cbRemember.isChecked());
        AppPrefs.setLoggedIn(this, user.getId(), user.getUsername(), user.getNickname());
        toast(getString(R.string.login_success));
        goHome();
    }

    private void goHome() {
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
