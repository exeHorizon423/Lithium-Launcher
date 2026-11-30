package net.kdt.pojavlaunch.lithium;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.extra.ExtraCore;
import net.kdt.pojavlaunch.value.MinecraftAccount;

public class ElyByLoginFragment extends Fragment {
    public static final String TAG = "ELY_LOGIN_FRAGMENT";

    public ElyByLoginFragment() {
        super(R.layout.fragment_elyby_login);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        EditText user = view.findViewById(R.id.ely_user);
        EditText password = view.findViewById(R.id.ely_password);
        EditText totp = view.findViewById(R.id.ely_totp);
        TextView status = view.findViewById(R.id.ely_status);
        Button login = view.findViewById(R.id.ely_login_button);
        view.findViewById(R.id.ely_register).setOnClickListener(v ->
                Tools.openURL(requireActivity(), "https://account.ely.by/register"));

        login.setOnClickListener(v -> {
            String name = user.getText().toString().trim();
            String pass = password.getText().toString();
            String code = totp.getText().toString().trim();
            if (name.isEmpty() || pass.isEmpty()) {
                status.setText(R.string.lithium_ely_missing);
                return;
            }
            login.setEnabled(false);
            status.setText(R.string.lithium_signing_in);
            Ui.<MinecraftAccount>async(this, () -> ElyByAuth.login(name, pass, code), (account, error) -> {
                login.setEnabled(true);
                if (error instanceof ElyByAuth.TwoFactorRequired) {
                    totp.setVisibility(View.VISIBLE);
                    totp.requestFocus();
                    status.setText(R.string.lithium_ely_need_code);
                } else if (error != null) {
                    status.setText(Ui.message(error));
                } else {
                    password.setText("");
                    ExtraCore.setValue(AccountController.ELY_LOGIN_DONE, account.username);
                    Tools.backToMainMenu(requireActivity());
                }
            });
        });
    }
}
