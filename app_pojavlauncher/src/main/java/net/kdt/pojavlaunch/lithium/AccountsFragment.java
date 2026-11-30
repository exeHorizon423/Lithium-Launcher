package net.kdt.pojavlaunch.lithium;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.fragments.SelectAuthFragment;
import net.kdt.pojavlaunch.value.MinecraftAccount;

import java.util.List;

public class AccountsFragment extends Fragment {
    public static final String TAG = "LITHIUM_ACCOUNTS";
    private final Runnable mObserver = this::fill;

    public AccountsFragment() {
        super(R.layout.fragment_accounts);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        view.findViewById(R.id.accounts_add).setOnClickListener(v ->
                Tools.swapFragment(requireActivity(), SelectAuthFragment.class, SelectAuthFragment.TAG, null));
        fill();
        AccountController.observe(mObserver);
    }

    @Override
    public void onDestroyView() {
        AccountController.stopObserving(mObserver);
        super.onDestroyView();
    }

    private void fill() {
        View view = getView();
        if (view == null) return;
        LinearLayout list = view.findViewById(R.id.accounts_list);
        list.removeAllViews();
        List<MinecraftAccount> accounts = Accounts.all();
        view.findViewById(R.id.accounts_empty).setVisibility(accounts.isEmpty() ? View.VISIBLE : View.GONE);
        MinecraftAccount current = Accounts.current(requireContext());

        int[] types = {R.string.lithium_type_microsoft, R.string.lithium_type_elyby_section, R.string.lithium_type_offline};
        for (int section = 0; section < types.length; section++) {
            boolean headerAdded = false;
            for (MinecraftAccount account : accounts) {
                int group = account.isElyBy ? 1 : account.isMicrosoft || account.isDemo() ? 0 : 2;
                if (group != section) continue;
                if (!headerAdded) {
                    TextView header = (TextView) LayoutInflater.from(requireContext()).inflate(R.layout.lithium_section, list, false);
                    header.setText(section == 1 ? R.string.lithium_type_ely : types[section]);
                    list.addView(header);
                    headerAdded = true;
                }
                list.addView(row(list, account, current != null && current.username.equals(account.username)));
            }
        }
    }

    private View row(LinearLayout list, MinecraftAccount account, boolean active) {
        View row = LayoutInflater.from(requireContext()).inflate(R.layout.lithium_account_row, list, false);
        ((ImageView) row.findViewById(R.id.row_head)).setImageBitmap(Accounts.avatar(requireContext(), account));
        ((TextView) row.findViewById(R.id.row_title)).setText(account.username);
        ((TextView) row.findViewById(R.id.row_subtitle)).setText(Accounts.typeName(account));
        row.findViewById(R.id.row_badge).setVisibility(active ? View.VISIBLE : View.GONE);
        row.setSelected(active);
        row.setOnClickListener(v -> {
            AccountController.Host host = (AccountController.Host) requireActivity();
            host.accountController().select(account);
        });
        row.findViewById(R.id.row_remove).setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle(account.username)
                .setMessage(R.string.warning_remove_account)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.lithium_sign_out, (d, w) -> {
                    if (account.isElyBy) PojavApplication.sExecutorService.execute(() -> ElyByAuth.invalidate(account));
                    Accounts.remove(requireContext(), account);
                    AccountController.notifyChanged();
                })
                .show());
        return row;
    }
}
