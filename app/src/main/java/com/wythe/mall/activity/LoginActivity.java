package com.wythe.mall.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.wythe.mall.R;
import com.wythe.mall.utils.Api;
import com.wythe.mall.utils.GotoActivity;
import com.wythe.mall.utils.SecurityUtils;
import com.wythe.mall.utils.UserManager;
import com.zhy.http.okhttp.OkHttpUtils;
import com.zhy.http.okhttp.callback.StringCallback;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.Call;
import android.util.Log;

/**
 * Created by wythe on 2016/7/8.
 */
public class LoginActivity extends BaseActivity {

    private EditText edUsername;
    private EditText edPassword;
    private CheckBox switchButton;
    private ImageView loginPasswordDelete;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        initView();
        initListener();
    }

    @Override
    protected void initView() {
        super.initView();
        ((TextView)findViewById(R.id.titleText)).setText(R.string.login_yipei);
        edUsername = (EditText) findViewById(R.id.login_username);
        edPassword = (EditText) findViewById(R.id.login_password);
        switchButton = (CheckBox) findViewById(R.id.login_switchBtn);
        switchButton.setOnClickListener(this);
        loginPasswordDelete = (ImageView) findViewById(R.id.login_password_delete);
        loginPasswordDelete.setOnClickListener(this);
        btnLogin = (Button) findViewById(R.id.login_comfirm_button);
        btnLogin.setOnClickListener(this);
        findViewById(R.id.register_link).setOnClickListener(this);
        findViewById(R.id.login_page_find_password).setOnClickListener(this);
        findViewById(R.id.register_link).setOnClickListener(this);
    }

    @Override
    protected void initListener() {
        super.initListener();
        edPassword.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    if (edPassword != null) {
                        String nameText = edPassword.getText().toString().trim();
                        if (TextUtils.isEmpty(nameText)) {
                            loginPasswordDelete.setVisibility(View.INVISIBLE);
                        } else {
                            loginPasswordDelete.setVisibility(View.VISIBLE);
                        }
                    }

                } else {
                    loginPasswordDelete.setVisibility(View.INVISIBLE);

                }

            }
        });

        switchButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {

            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

                Editable pwText = edPassword.getText();
                String pwTextString;
                if (null == pwText) {
                    pwTextString = "";
                } else {
                    pwTextString = pwText.toString();
                }
                if (switchButton.isChecked()) {
                    // 设置EditText的密码为可见的
                    edPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                } else {
                    // 设置密码为隐藏的
                    edPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                }
                if (!TextUtils.isEmpty(pwTextString)) {
                    edPassword.setSelection(pwTextString.length());
                }
            }
        });
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        switch (v.getId()){
        case R.id.login_password_delete:{
            if (edPassword != null) {
                edPassword.setText("");
                edPassword.requestFocus();
            }
            break;
        }
        case R.id.login_comfirm_button:{
            // TODO: 使用新的安全加密体系验证密码
            String username = edUsername.getText().toString().trim();
            String password = edPassword.getText().toString().trim();
            
            // 这里需要调用API验证密码，实际应用中应该将加密后的密码发送到服务器验证
            // 示例：
            /*
            try {
                // 生成SM4密钥（实际应用中应该从服务器获取或本地安全存储）
                String sm4Key = SecurityUtils.generateSM4Key();
                // 双重加密密码
                String encryptedPassword = SecurityUtils.doubleEncrypt(password, sm4Key);
                
                // 发送登录请求到服务器
                OkHttpUtils.post()
                        .url(Api.API_SERVER + Api.LOGIN)
                        .addParams("username", username)
                        .addParams("password", encryptedPassword)
                        .build()
                        .execute(new StringCallback() {
                            @Override
                            public void onError(Call call, Exception e, int id) {
                                Log.e(TAG, e.getMessage());
                                Toast.makeText(LoginActivity.this, "登录失败", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onResponse(String response, int id) {
                                try {
                                    JSONObject json = new JSONObject(response);
                                    int state = json.getInt("state_code");
                                    String msg = json.getString("msg");
                                    if (state == 200) {
                                        Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();
                                        UserManager.getInstance().setLogin(true);
                                        UserManager.getInstance().setUsername(username);
                                        finish();
                                    } else {
                                        Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                                    }
                                } catch (JSONException e) {
                                    Log.e(TAG, e.getMessage());
                                    Toast.makeText(LoginActivity.this, "登录失败", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            } catch (Exception e) {
                Log.e(TAG, "密码加密失败: " + e.getMessage());
                Toast.makeText(LoginActivity.this, "登录失败，请重试", Toast.LENGTH_SHORT).show();
            }
            */
            
            // 暂时使用模拟登录
            Toast.makeText(this, "登录成功", Toast.LENGTH_LONG).show();
            UserManager.getInstance().setLogin(true);
            UserManager.getInstance().setUsername(username);
            finish();
            break;
        }
        case R.id.register_link:{
            GotoActivity.gotoActiviy(LoginActivity.this,RegisterActivity.class);
            break;
        }
        case R.id.login_page_find_password:{
            GotoActivity.gotoActiviy(LoginActivity.this,FindPasswordActivity.class);
            break;
        }
        }
    }
}
