package net.kdt.pojavlaunch.lithium;

import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.value.MinecraftAccount;

/** Fills the greeting and news areas of the home screen. */
public final class Home {
    public static void bindNews(Fragment fragment, View view) {
        NewsFeed.bind(fragment, (LinearLayout) view.findViewById(R.id.news_list), (TextView) view.findViewById(R.id.news_status));
    }

    public static void bindGreeting(Fragment fragment, View view) {
        TextView greeting = view.findViewById(R.id.home_greeting);
        MinecraftAccount account = Accounts.current(fragment.requireContext());
        greeting.setText(account == null ? fragment.getString(R.string.lithium_greeting_none)
                : fragment.getString(R.string.lithium_greeting, account.username));
    }

    /** Account button in the top bar. */
    public static void bindChip(View chip) {
        MinecraftAccount account = Accounts.current(chip.getContext());
        ImageView head = chip.findViewById(R.id.chip_head);
        TextView name = chip.findViewById(R.id.chip_name);
        TextView type = chip.findViewById(R.id.chip_type);
        if (account == null) {
            head.setImageResource(R.drawable.ic_add);
            name.setText(R.string.lithium_no_account);
            type.setText(R.string.lithium_tap_to_add);
        } else {
            head.setImageBitmap(Accounts.avatar(chip.getContext(), account));
            name.setText(account.username);
            type.setText(Accounts.typeName(account));
        }
    }
}
