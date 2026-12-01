package net.kdt.pojavlaunch.lithium;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.value.MinecraftAccount;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class SkinsFragment extends Fragment {
    public static final String TAG = "LITHIUM_SKINS";

    private final ActivityResultLauncher<String> mImport =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::importSkin);
    private final Runnable mObserver = this::onAccountChanged;

    private MinecraftAccount mAccount;
    private File mSelected;
    private Bitmap mCurrentSkin;
    private boolean mCurrentSlim;
    private ImageView mPreview;
    private TextView mStatus;
    private RadioGroup mModel;
    private int mRequest;

    public SkinsFragment() {
        super(R.layout.fragment_skins);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        mPreview = view.findViewById(R.id.skin_preview);
        mStatus = view.findViewById(R.id.skin_status);
        mModel = view.findViewById(R.id.skin_model);
        mModel.setOnCheckedChangeListener((group, id) -> {
            if (mSelected != null) SkinLibrary.setSlim(requireContext(), mSelected, slim());
            else mCurrentSlim = slim();
            showPreview();
        });
        view.findViewById(R.id.skin_import).setOnClickListener(v -> mImport.launch("image/png"));
        AccountController.observe(mObserver);
        fillLibrary();
        reloadAccount();
    }

    @Override
    public void onDestroyView() {
        AccountController.stopObserving(mObserver);
        mRequest++;
        super.onDestroyView();
    }

    private boolean slim() {
        return mModel.getCheckedRadioButtonId() == R.id.skin_model_slim;
    }

    /** Redraw only when a different account is selected, so that status messages stay visible. */
    private void onAccountChanged() {
        if (getView() == null) return;
        MinecraftAccount current = Accounts.current(requireContext());
        if (current != null && mAccount != null && current.username.equals(mAccount.username)
                && current.isElyBy == mAccount.isElyBy && current.isMicrosoft == mAccount.isMicrosoft) {
            mAccount = current;
            return;
        }
        reloadAccount();
    }

    private void reloadAccount() {
        View view = getView();
        if (view == null) return;
        mAccount = Accounts.current(requireContext());
        mCurrentSkin = null;
        mSelected = null;
        int request = ++mRequest;

        TextView title = view.findViewById(R.id.skin_account);
        TextView note = view.findViewById(R.id.skin_note);
        Button apply = view.findViewById(R.id.skin_apply);
        Button reset = view.findViewById(R.id.skin_reset);
        reset.setVisibility(View.GONE);
        LinearLayout capes = view.findViewById(R.id.cape_list);
        capes.removeAllViews();
        TextView capeNote = view.findViewById(R.id.cape_note);
        view.findViewById(R.id.cape_hide).setVisibility(View.GONE);
        mStatus.setText("");
        showPreview();

        if (mAccount == null) {
            title.setText(R.string.lithium_no_account);
            note.setText(R.string.lithium_skin_no_account);
            apply.setVisibility(View.GONE);
            capeNote.setText(R.string.lithium_cape_unsupported);
            return;
        }
        title.setText(getString(R.string.lithium_account_line, mAccount.username, getString(Accounts.typeName(mAccount))));
        apply.setVisibility(View.VISIBLE);

        if (mAccount.isMicrosoft && !mAccount.isDemo()) {
            note.setText(R.string.lithium_skin_note_microsoft);
            apply.setText(R.string.lithium_skin_upload);
            apply.setOnClickListener(v -> upload());
            reset.setVisibility(View.VISIBLE);
            reset.setOnClickListener(v -> runOnline(() -> MojangProfileApi.resetSkin(mAccount.accessToken), R.string.lithium_skin_reset_done));
            capeNote.setText(R.string.lithium_loading);
            loadMicrosoftProfile(request);
        } else if (mAccount.isElyBy) {
            note.setText(R.string.lithium_skin_note_ely);
            apply.setText(R.string.lithium_skin_open_ely);
            apply.setOnClickListener(v -> Tools.openURL(requireActivity(), "https://ely.by/skins"));
            capeNote.setText(R.string.lithium_cape_unsupported);
            String url = ElyByAuth.skinUrl(mAccount.username);
            Ui.<Bitmap>async(this, () -> SkinImages.decode(Net.download(url)), (skin, error) -> {
                if (request != mRequest) return;
                if (SkinImages.isSkinSize(skin)) {
                    mCurrentSkin = skin;
                    showPreview();
                }
            });
        } else {
            note.setText(R.string.lithium_skin_note_offline);
            apply.setText(R.string.lithium_skin_use_avatar);
            apply.setOnClickListener(v -> {
                if (mSelected == null) {
                    mStatus.setText(R.string.lithium_skin_pick_first);
                    return;
                }
                SkinLibrary.setAvatar(requireContext(), mAccount.username, mSelected);
                mStatus.setText(R.string.lithium_skin_avatar_done);
                AccountController.notifyChanged();
            });
            capeNote.setText(R.string.lithium_cape_unsupported);
            File avatar = SkinLibrary.avatar(requireContext(), mAccount.username);
            if (avatar != null) select(avatar);
        }
    }

    private void loadMicrosoftProfile(int request) {
        String token = mAccount.accessToken;
        Ui.<Object[]>async(this, () -> {
            MojangProfileApi.Profile profile = MojangProfileApi.load(token);
            Bitmap skin = profile.skinUrl == null ? null : SkinImages.decode(Net.download(profile.skinUrl));
            Bitmap[] capes = new Bitmap[profile.capes.size()];
            for (int i = 0; i < capes.length; i++) {
                Bitmap texture = SkinImages.decode(Net.download(profile.capes.get(i).url));
                if (texture != null) capes[i] = SkinImages.renderCape(texture);
            }
            return new Object[]{profile, skin, capes};
        }, (value, error) -> {
            if (request != mRequest) return;
            TextView capeNote = requireView().findViewById(R.id.cape_note);
            if (error != null) {
                capeNote.setText(Ui.message(error));
                return;
            }
            MojangProfileApi.Profile profile = (MojangProfileApi.Profile) value[0];
            Bitmap skin = (Bitmap) value[1];
            Bitmap[] images = (Bitmap[]) value[2];
            if (SkinImages.isSkinSize(skin)) {
                mCurrentSkin = skin;
                mCurrentSlim = profile.slim;
                if (mSelected == null) {
                    mModel.check(profile.slim ? R.id.skin_model_slim : R.id.skin_model_classic);
                    showPreview();
                }
            }
            capeNote.setText(profile.capes.isEmpty() ? R.string.lithium_cape_none : R.string.lithium_cape_pick);
            LinearLayout list = requireView().findViewById(R.id.cape_list);
            list.removeAllViews();
            boolean anyActive = false;
            for (int i = 0; i < profile.capes.size(); i++) {
                MojangProfileApi.Cape cape = profile.capes.get(i);
                View tile = tile(list, images[i], cape.name, cape.active);
                tile.setOnClickListener(v -> runOnline(() -> MojangProfileApi.showCape(mAccount.accessToken, cape.id), R.string.lithium_cape_changed));
                list.addView(tile);
                anyActive |= cape.active;
            }
            Button hide = requireView().findViewById(R.id.cape_hide);
            hide.setVisibility(anyActive ? View.VISIBLE : View.GONE);
            hide.setOnClickListener(v -> runOnline(() -> MojangProfileApi.hideCape(mAccount.accessToken), R.string.lithium_cape_changed));
        });
    }

    private interface Call { void run() throws Exception; }

    private void runOnline(Call call, int success) {
        mStatus.setText(R.string.lithium_loading);
        Ui.<Boolean>async(this, () -> {
            call.run();
            return true;
        }, (done, error) -> {
            if (error != null) {
                mStatus.setText(Ui.message(error));
                return;
            }
            Toast.makeText(requireContext(), success, Toast.LENGTH_SHORT).show();
            MinecraftAccount account = mAccount;
            reloadAccount();
            mStatus.setText(success);
            Ui.<Boolean>async(this, () -> {
                account.updateSkinFace();
                return true;
            }, (ignored, e) -> AccountController.notifyChanged());
        });
    }

    private void upload() {
        if (mSelected == null) {
            mStatus.setText(R.string.lithium_skin_pick_first);
            return;
        }
        File file = mSelected;
        boolean slim = slim();
        String token = mAccount.accessToken;
        runOnline(() -> MojangProfileApi.uploadSkin(token, SkinLibrary.read(file), slim), R.string.lithium_skin_uploaded);
    }

    private void importSkin(Uri uri) {
        if (uri == null || getContext() == null) return;
        try (InputStream in = requireContext().getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("Cannot open file");
            byte[] png = SkinLibrary.readAll(in, 1024 * 1024);
            if (!SkinImages.isSkinSize(SkinImages.decode(png))) {
                mStatus.setText(R.string.lithium_skin_invalid);
                return;
            }
            File file = SkinLibrary.add(png);
            fillLibrary();
            select(file);
            mStatus.setText(R.string.lithium_skin_imported);
        } catch (IOException e) {
            mStatus.setText(Ui.message(e));
        }
    }

    private void select(File file) {
        mSelected = file;
        mModel.check(SkinLibrary.isSlim(requireContext(), file) ? R.id.skin_model_slim : R.id.skin_model_classic);
        showPreview();
    }

    private void showPreview() {
        Bitmap skin = mCurrentSkin;
        boolean slim = mSelected != null ? slim() : mCurrentSlim;
        if (mSelected != null) {
            try {
                skin = SkinImages.decode(SkinLibrary.read(mSelected));
            } catch (IOException e) {
                skin = null;
            }
        }
        if (SkinImages.isSkinSize(skin)) mPreview.setImageBitmap(SkinImages.renderBody(skin, slim));
        else mPreview.setImageResource(R.drawable.lithium_silhouette);
    }

    private View tile(LinearLayout list, Bitmap image, String label, boolean active) {
        View tile = LayoutInflater.from(requireContext()).inflate(R.layout.lithium_skin_tile, list, false);
        ((ImageView) tile.findViewById(R.id.tile_image)).setImageBitmap(image);
        ((TextView) tile.findViewById(R.id.tile_label)).setText(label);
        tile.setSelected(active);
        return tile;
    }

    private void fillLibrary() {
        LinearLayout list = requireView().findViewById(R.id.skin_library);
        list.removeAllViews();
        int index = 1;
        for (File file : SkinLibrary.list()) {
            Bitmap skin = null;
            try {
                skin = SkinImages.decode(SkinLibrary.read(file));
            } catch (IOException ignored) {}
            if (!SkinImages.isSkinSize(skin)) continue;
            View tile = tile(list, SkinImages.renderHead(skin), getString(R.string.lithium_skin_number, index++), false);
            tile.setOnClickListener(v -> select(file));
            tile.setOnLongClickListener(v -> {
                new AlertDialog.Builder(requireContext())
                        .setMessage(R.string.lithium_skin_delete)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.global_delete, (d, w) -> {
                            SkinLibrary.delete(requireContext(), file);
                            if (file.equals(mSelected)) mSelected = null;
                            fillLibrary();
                            showPreview();
                        }).show();
                return true;
            });
            list.addView(tile);
        }
        requireView().findViewById(R.id.skin_library_empty).setVisibility(list.getChildCount() == 0 ? View.VISIBLE : View.GONE);
    }
}
