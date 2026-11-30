package net.kdt.pojavlaunch.lithium;

import android.app.Activity;

import androidx.fragment.app.Fragment;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.Tools;

final class Ui {
    interface Job<T> { T run() throws Exception; }
    interface Result<T> { void done(T value, Exception error); }

    /** Runs the job off the main thread and delivers the result only while the view still exists. */
    static <T> void async(Fragment fragment, Job<T> job, Result<T> result) {
        PojavApplication.sExecutorService.execute(() -> {
            T value = null;
            Exception error = null;
            try {
                value = job.run();
            } catch (Exception e) {
                error = e;
            }
            T finalValue = value;
            Exception finalError = error;
            Tools.runOnUiThread(() -> {
                Activity activity = fragment.getActivity();
                if (activity != null && fragment.getView() != null) result.done(finalValue, finalError);
            });
        });
    }

    static String message(Exception e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }
}
