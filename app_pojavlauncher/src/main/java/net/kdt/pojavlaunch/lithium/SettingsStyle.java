package net.kdt.pojavlaunch.lithium;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;
import androidx.recyclerview.widget.RecyclerView;

import net.kdt.pojavlaunch.R;

/** Draws every setting as a card and tints the icons with the accent colour. */
public final class SettingsStyle {
    public static void apply(PreferenceFragmentCompat fragment) {
        RecyclerView list = fragment.getListView();
        float density = fragment.getResources().getDisplayMetrics().density;
        int side = (int) (12 * density);
        int gap = (int) (4 * density);
        fragment.setDivider(null);
        list.setPadding(0, side, 0, side);
        list.setClipToPadding(false);
        list.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect out, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                out.set(side, gap, side, gap);
            }

            @Override
            public void onDraw(@NonNull Canvas canvas, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                Drawable card = ContextCompat.getDrawable(parent.getContext(), R.drawable.lithium_card);
                if (card == null) return;
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    // category headers are not clickable and stay without a card
                    if (!child.isClickable() && !child.isFocusable()) continue;
                    card.setBounds(child.getLeft(), child.getTop(), child.getRight(), child.getBottom());
                    card.draw(canvas);
                }
            }
        });
        tint(fragment.getPreferenceScreen(), ContextCompat.getColor(fragment.requireContext(), R.color.lithium_accent));
    }

    private static void tint(PreferenceGroup group, int color) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            Drawable icon = preference.getIcon();
            if (icon != null) {
                Drawable wrapped = DrawableCompat.wrap(icon.mutate());
                DrawableCompat.setTint(wrapped, color);
                preference.setIcon(wrapped);
            }
            if (preference instanceof PreferenceCategory) tint((PreferenceCategory) preference, color);
        }
    }
}
