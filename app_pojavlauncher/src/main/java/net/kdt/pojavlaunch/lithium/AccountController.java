package net.kdt.pojavlaunch.lithium;

import android.app.Activity;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.PojavProfile;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.authenticator.listener.DoneListener;
import net.kdt.pojavlaunch.authenticator.listener.ErrorListener;
import net.kdt.pojavlaunch.authenticator.microsoft.MicrosoftBackgroundLogin;
import net.kdt.pojavlaunch.authenticator.microsoft.PresentedException;
import net.kdt.pojavlaunch.extra.ExtraConstants;
import net.kdt.pojavlaunch.extra.ExtraCore;
import net.kdt.pojavlaunch.extra.ExtraListener;
import net.kdt.pojavlaunch.value.MinecraftAccount;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;

/** Handles sign in, token refresh and account switching for the launcher activity. */
public final class AccountController {
    public static final String ELY_LOGIN_DONE = "lithium_ely_login_done";
    private static final CopyOnWriteArrayList<Runnable> sObservers = new CopyOnWriteArrayList<>();

    private final Activity mActivity;

    private final DoneListener mDoneListener = account -> {
        Toast.makeText(activity(), R.string.main_login_done, Toast.LENGTH_SHORT).show();
        notifyChanged();
    };

    private final ErrorListener mErrorListener = error -> {
        if (error instanceof PresentedException) {
            PresentedException exception = (PresentedException) error;
            Throwable cause = exception.getCause();
            if (cause == null) Tools.dialog(activity(), activity().getString(R.string.global_error), exception.toString(activity()));
            else Tools.showError(activity(), exception.toString(activity()), cause);
        } else {
            Tools.showError(activity(), error);
        }
    };

    // ExtraCore keeps weak references, so the listeners must stay in fields.
    private final ExtraListener<Uri> mMicrosoftListener = (key, value) -> {
        new MicrosoftBackgroundLogin(false, value.getQueryParameter("code")).performLogin(null, account -> {
            PojavProfile.setCurrentProfile(activity(), account.username);
            mDoneListener.onLoginDone(account);
        }, mErrorListener);
        return false;
    };

    private final ExtraListener<String[]> mOfflineListener = (key, value) -> {
        MinecraftAccount account = new MinecraftAccount();
        account.username = value[0];
        try {
            account.save();
            PojavProfile.setCurrentProfile(activity(), account.username);
            mDoneListener.onLoginDone(account);
        } catch (IOException e) {
            Tools.showError(activity(), e);
        }
        return false;
    };

    private final ExtraListener<String> mElyListener = (key, value) -> {
        PojavProfile.setCurrentProfile(activity(), value);
        Toast.makeText(activity(), R.string.main_login_done, Toast.LENGTH_SHORT).show();
        notifyChanged();
        return false;
    };

    public AccountController(Activity activity) {
        mActivity = activity;
        ExtraCore.addExtraListener(ExtraConstants.MICROSOFT_LOGIN_TODO, mMicrosoftListener);
        ExtraCore.addExtraListener(ExtraConstants.MOJANG_LOGIN_TODO, mOfflineListener);
        ExtraCore.addExtraListener(ELY_LOGIN_DONE, mElyListener);
        refresh(Accounts.current(activity));
    }

    private Activity activity() {
        return mActivity;
    }

    public void destroy() {
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.MICROSOFT_LOGIN_TODO, mMicrosoftListener);
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.MOJANG_LOGIN_TODO, mOfflineListener);
        ExtraCore.removeExtraListenerFromValue(ELY_LOGIN_DONE, mElyListener);
    }

    void select(MinecraftAccount account) {
        PojavProfile.setCurrentProfile(activity(), account.username);
        refresh(account);
        notifyChanged();
    }

    /** Refreshes expired online sessions in the background. */
    private void refresh(MinecraftAccount account) {
        if (account == null) return;
        if (account.isElyBy) {
            PojavApplication.sExecutorService.execute(() -> {
                try {
                    ElyByAuth.ensureValid(account);
                    ElyByAuth.updateFace(account);
                    Tools.runOnUiThread(AccountController::notifyChanged);
                } catch (Exception e) {
                    Log.w("AccountController", "Ely.by refresh failed", e);
                    Tools.runOnUiThread(() -> Toast.makeText(activity(), R.string.lithium_ely_refresh_failed, Toast.LENGTH_LONG).show());
                }
            });
        } else if (account.isMicrosoft && !account.isLocal() && System.currentTimeMillis() > account.expiresAt) {
            new MicrosoftBackgroundLogin(true, account.msaRefreshToken).performLogin(null, mDoneListener, mErrorListener);
        }
    }

    public static void observe(Runnable observer) {
        sObservers.addIfAbsent(observer);
    }

    public static void stopObserving(Runnable observer) {
        sObservers.remove(observer);
    }

    static void notifyChanged() {
        for (Runnable observer : sObservers) observer.run();
    }

    public interface Host {
        AccountController accountController();
    }
}
