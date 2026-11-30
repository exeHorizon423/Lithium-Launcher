package net.kdt.pojavlaunch.lithium;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.format.Formatter;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.fragments.ProfileTypeSelectFragment;
import net.kdt.pojavlaunch.progresskeeper.ProgressKeeper;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public class VersionsFragment extends Fragment {
    public static final String TAG = "LITHIUM_VERSIONS";

    public VersionsFragment() {
        super(R.layout.fragment_versions);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        view.findViewById(R.id.versions_new).setOnClickListener(v ->
                Tools.swapFragment(requireActivity(), ProfileTypeSelectFragment.class, ProfileTypeSelectFragment.TAG, null));
        view.findViewById(R.id.versions_folder).setOnClickListener(v -> {
            if (Tools.isDemoProfile(requireContext())) {
                Toast.makeText(requireContext(), R.string.toast_not_available_demo, Toast.LENGTH_LONG).show();
                return;
            }
            Tools.openPath(requireContext(), new File(Tools.DIR_GAME_NEW), false);
        });
        fill();
    }

    private void fill() {
        LinearLayout list = requireView().findViewById(R.id.versions_list);
        list.removeAllViews();
        File[] versions = new File(Tools.DIR_HOME_VERSION).listFiles(File::isDirectory);
        if (versions != null) Arrays.sort(versions);
        requireView().findViewById(R.id.versions_empty)
                .setVisibility(versions == null || versions.length == 0 ? View.VISIBLE : View.GONE);
        if (versions == null) return;
        for (File version : versions) {
            View row = LayoutInflater.from(requireContext()).inflate(R.layout.lithium_account_row, list, false);
            ((ImageView) row.findViewById(R.id.row_head)).setImageResource(R.drawable.lithium_block);
            ((TextView) row.findViewById(R.id.row_title)).setText(version.getName());
            TextView size = row.findViewById(R.id.row_subtitle);
            size.setText(R.string.lithium_loading);
            Ui.<Long>async(this, () -> FileUtils.sizeOfDirectory(version), (bytes, error) -> {
                if (error == null) size.setText(Formatter.formatShortFileSize(requireContext(), bytes));
            });
            row.findViewById(R.id.row_badge).setVisibility(View.GONE);
            row.findViewById(R.id.row_remove).setOnClickListener(v -> delete(version));
            list.addView(row);
        }
    }

    private void delete(File version) {
        if (ProgressKeeper.getTaskCount() != 0) {
            Toast.makeText(requireContext(), R.string.tasks_ongoing, Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(version.getName())
                .setMessage(R.string.lithium_version_delete)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.global_delete, (d, w) -> {
                    try {
                        org.apache.commons.io.FileUtils.deleteDirectory(version);
                    } catch (IOException e) {
                        Tools.showError(requireContext(), e);
                    }
                    fill();
                }).show();
    }
}
