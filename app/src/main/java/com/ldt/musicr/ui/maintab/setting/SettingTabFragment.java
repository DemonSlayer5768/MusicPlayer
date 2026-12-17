package com.ldt.musicr.ui.maintab.setting;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.appcompat.widget.SwitchCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.ldt.musicr.App;
import com.ldt.musicr.R;
import com.ldt.musicr.common.AppConfig;
import com.ldt.musicr.common.MediaManager;
import com.ldt.musicr.helper.LocaleHelper;
import com.ldt.musicr.helper.extension.GeneralsKt;
import com.ldt.musicr.interactors.AppExecutors;
import com.ldt.musicr.notification.EventKey;
import com.ldt.musicr.service.MusicService;
import com.ldt.musicr.ui.AppActivity;
import com.ldt.musicr.ui.maintab.MusicServiceNavigationFragment;
import com.ldt.musicr.ui.maintab.subpages.MoreOptionFragment;
import com.ldt.musicr.ui.widget.rangeseekbar.OnRangeChangedListener;
import com.ldt.musicr.ui.widget.rangeseekbar.RangeSeekBar;
import com.ldt.musicr.util.PreferenceUtil;
import com.ldt.musicr.util.Tool;
import com.zalo.gitlabmobile.notification.MessageEvent;
import org.greenrobot.eventbus.EventBus;

import java.io.File;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnCheckedChanged;
import butterknife.OnClick;

/**
 * Muestra los ajustes generales y coordina su persistencia con las preferencias de la app.
 */
public class SettingTabFragment extends MusicServiceNavigationFragment implements OnRangeChangedListener {
    private static final String EN = "en";
    private static final String ES = "es";
    private static final int REQUEST_MUSIC_FOLDER = 8102;

    @BindView(R.id.status_bar)
    View mStatusBar;

    @BindView(R.id.switch_to_es)
    TextView mSwitchToEs;

    @BindView(R.id.switch_to_en)
    TextView mSwitchToEn;

    @BindView(R.id.in_app_volume_seek_bar)
    RangeSeekBar mAppVolumeSeekBar;

    @BindView(R.id.left_right_balance_seek_bar)
    RangeSeekBar mBalanceSeekBar;

    @BindView(R.id.hide_switch)
    SwitchCompat mUseArtistImgAsBg;

    @BindView(R.id.create_now) View mCreateNowView;
    @BindView(R.id.more_setting) View mMoreSettingView;
    @BindView(R.id.more_setting_icon) View mMoreSettingIcon;

    @BindView(R.id.selected_music_folder)
    TextView mSelectedMusicFolder;

    @BindView(R.id.clear_music_folder)
    TextView mClearMusicFolder;

    @OnCheckedChanged(R.id.hide_switch)
    void onChangedUseArtistImgAsBg(boolean value) {
        App.getInstance().getPreferencesUtility().setIsUsingArtistImageAsBackground(value);
        // La capa principal escucha este evento para actualizar su imagen de fondo.
        EventBus.getDefault().post(new MessageEvent(EventKey.SettingKey.ChangedSetArtistArtworkAsBackground.INSTANCE, null, null, null));
    }

    @Nullable
    @Override
    protected View onCreateView(LayoutInflater inflater, ViewGroup container) {
        return inflater.inflate(R.layout.screen_setting_tab,container,false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this,view);
        if(AppConfig.hideIncompleteFeature) {
            mMoreSettingView.setVisibility(View.GONE);
            mMoreSettingIcon.setVisibility(View.GONE);
        }
        mAppVolumeSeekBar.setOnRangeChangedListener(this);
        mBalanceSeekBar.setOnRangeChangedListener(this);
        refreshData();
        onPaletteChanged();

    }

    private boolean mIsSpanish;
    private float mCurrentInAppVolume = 1.0f;
    private float mCurrentBalanceValue = 0.5f;

    private void refreshInAppVolume() {
        mCurrentInAppVolume = App.getInstance().getPreferencesUtility().getInAppVolume();
        if(mCurrentInAppVolume>=0) {
            mAppVolumeSeekBar.setValue(100*mCurrentInAppVolume);
        } else {

        }
    }

    private void refreshBalanceValue() {
        mCurrentBalanceValue = App.getInstance().getPreferencesUtility().getBalanceValue();
        if(mCurrentBalanceValue<0) mCurrentBalanceValue =0;
        else if(mCurrentBalanceValue>1) mCurrentBalanceValue = 1;
        mBalanceSeekBar.setValue(100*mCurrentBalanceValue);
    }

    void refreshData() {
        refreshInAppVolume();
        refreshBalanceValue();
        mUseArtistImgAsBg.setChecked(App.getInstance().getPreferencesUtility().isUsingArtistImageAsBackground());

        Context context = getContext();
        if(context!=null) {
            refreshMusicFolder(context);
            String lang = LocaleHelper.getLanguage(context);
            mIsSpanish = lang.equals(ES);

            if(mIsSpanish) {
                mSwitchToEn.setBackgroundResource(R.drawable.ripple_16dp_border_left);
                mSwitchToEs.setBackgroundResource(R.drawable.ripple_16dp_solid_right);
                mSwitchToEn.setTextColor(getResources().getColor(R.color.FlatWhite));
                mSwitchToEs.setTextColor(getResources().getColor(R.color.flatOrange));
            } else {
                mSwitchToEn.setBackgroundResource(R.drawable.ripple_16dp_solid_left);
                mSwitchToEs.setBackgroundResource(R.drawable.ripple_16dp_border_right);
                mSwitchToEn.setTextColor(getResources().getColor(R.color.flatOrange));
                mSwitchToEs.setTextColor(getResources().getColor(R.color.FlatWhite));
            }
        }
    }

    private void refreshMusicFolder(Context context) {
        String path = PreferenceUtil.getInstance(context).getMusicFolderPath();
        if (path.isEmpty()) {
            mSelectedMusicFolder.setText(R.string.no_music_folder_selected);
            mClearMusicFolder.setVisibility(View.GONE);
        } else {
            mSelectedMusicFolder.setText(getString(R.string.selected_music_folder, path));
            mClearMusicFolder.setVisibility(View.VISIBLE);
        }
    }

    @OnClick(R.id.select_music_folder)
    void selectMusicFolder() {
        Context context = getContext();
        if (context == null) {
            return;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            Toast.makeText(context, R.string.folder_selection_requires_android_5, Toast.LENGTH_LONG).show();
            return;
        }

        // El selector del sistema devuelve una URI del árbol elegido por la persona usuaria.
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQUEST_MUSIC_FOLDER);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.unable_to_select_music_folder, Toast.LENGTH_LONG).show();
        }
    }

    @OnClick(R.id.clear_music_folder)
    void clearMusicFolder() {
        Context context = getContext();
        if (context != null) {
            updateMusicFolder(context, "");
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_MUSIC_FOLDER || resultCode != Activity.RESULT_OK || data == null) {
            return;
        }

        Context context = getContext();
        if (context == null) {
            return;
        }
        Uri uri = data.getData();
        if (uri == null || !"com.android.externalstorage.documents".equals(uri.getAuthority())) {
            Toast.makeText(context, R.string.choose_folder_from_device_storage, Toast.LENGTH_LONG).show();
            return;
        }

        final String path;
        try {
            path = resolveMusicFolderPath(uri);
        } catch (IllegalArgumentException e) {
            Toast.makeText(context, R.string.unable_to_select_music_folder, Toast.LENGTH_LONG).show();
            return;
        }

        if (path == null) {
            Toast.makeText(context, R.string.choose_folder_from_device_storage, Toast.LENGTH_LONG).show();
            return;
        }
        updateMusicFolder(context, path);
    }

    private String resolveMusicFolderPath(Uri uri) {
        String documentId = DocumentsContract.getTreeDocumentId(uri);
        int separator = documentId.indexOf(':');
        if (separator <= 0) {
            throw new IllegalArgumentException("Invalid external storage folder URI");
        }

        String volumeId = documentId.substring(0, separator);
        File volumeRoot = "primary".equalsIgnoreCase(volumeId)
                ? Environment.getExternalStorageDirectory()
                : new File("/storage", volumeId);
        String relativePath = documentId.substring(separator + 1);
        // Rechaza segmentos que podrían sacar la ruta del volumen seleccionado.
        for (String segment : relativePath.split("/")) {
            if ("..".equals(segment)) {
                throw new IllegalArgumentException("Folder path escapes the selected storage volume");
            }
        }

        String rootPath = volumeRoot.getAbsolutePath();
        File folder = new File(volumeRoot, relativePath).getAbsoluteFile();
        if (!folder.equals(volumeRoot.getAbsoluteFile())
                && !folder.getPath().startsWith(rootPath + File.separator)) {
            throw new IllegalArgumentException("Folder is outside the selected storage volume");
        }
        return folder.getPath();
    }

    private void updateMusicFolder(Context context, String path) {
        PreferenceUtil.getInstance(context).setMusicFolderPath(path);
        refreshMusicFolder(context);

        // La consulta de MediaStore se ejecuta en segundo plano y luego se avisa al servicio.
        Context appContext = context.getApplicationContext();
        AppExecutors.io().execute(() -> {
            MediaManager.clearMedia();
            MediaManager.loadMediaIfNeeded();
            Intent refreshIntent = new Intent(MusicService.MEDIA_STORE_CHANGED)
                    .setPackage(appContext.getPackageName());
            appContext.sendBroadcast(refreshIntent);
        });
    }

    @OnClick(R.id.switch_to_en)
    void switchToEN() {
        if(!mIsSpanish) return;
        Activity activity = getActivity();
        if(activity!=null) {
            LocaleHelper.setLocale(activity, EN);
           activity.recreate();
        }
    }

    @Override
    public void onSetStatusBarMargin(int value) {
        mStatusBar.getLayoutParams().height = value;
    }

    @OnClick(R.id.switch_to_es)
    void switchToES() {
        if(!mIsSpanish) {
            Activity activity = getActivity();
            if (activity != null) {
                LocaleHelper.setLocale(activity, ES);
                activity.recreate();
            }
        }

    }

    @Override
    public void onPaletteChanged() {
        super.onPaletteChanged();

        int color = Tool.getBaseColor();
        int alpha_color = Color.argb(0x22,Color.red(color),Color.green(color),Color.blue(color));
        int[][] states = new int[][] {
                new int[] {-android.R.attr.state_checked},
                new int[] {android.R.attr.state_checked},
        };

        int[] thumbColors = new int[] {
                0xFF888888,
                color,
        };

        int[] trackColors = new int[] {
                0x22000000,
                alpha_color,
        };

        DrawableCompat.setTintList(DrawableCompat.wrap(mUseArtistImgAsBg.getThumbDrawable()), new ColorStateList(states, thumbColors));
        DrawableCompat.setTintList(DrawableCompat.wrap(mUseArtistImgAsBg.getTrackDrawable()), new ColorStateList(states, trackColors));


        mAppVolumeSeekBar.setProgressColor(color);
        mAppVolumeSeekBar.requestLayout();

        mBalanceSeekBar.setProgressColor(color);
        mBalanceSeekBar.requestLayout();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {

                ((RippleDrawable) mSwitchToEn.getBackground()).setColor(ColorStateList.valueOf(color));
            ((RippleDrawable) mSwitchToEs.getBackground()).setColor(ColorStateList.valueOf(color));
            ((RippleDrawable) mCreateNowView.getBackground()).setColor(ColorStateList.valueOf(color));
            ((RippleDrawable) mMoreSettingView.getBackground()).setColor(ColorStateList.valueOf(color));

        }

        if(mIsSpanish) {
            mSwitchToEs.setTextColor(color);
        } else {
            mSwitchToEn.setTextColor(color);
        }

    }
    public void setCurrentInAppVolume(float volume) {
        float vol = volume;
        if(vol<0) vol = 0;
        else if(vol>1) vol = 1;
        mCurrentInAppVolume = vol;
        App.getInstance().getPreferencesUtility().setInAppVolume(vol);
    }

    private void setCurrentBalanceValue(float value) {
        float vol = value;
        if(vol<0) vol = 0;
        else if(vol>1) vol = 1;
        mCurrentBalanceValue = vol;
        App.getInstance().getPreferencesUtility().setBalanceValue(vol);
    }


    @Override
    public void onRangeChanged(RangeSeekBar view, float leftValue, float rightValue, boolean isFromUser) {
        if(isFromUser) {
            // Los controles muestran valores de 0 a 100; las preferencias guardan valores de 0 a 1.
            switch (view.getId()) {
                case R.id.in_app_volume_seek_bar:
                        setCurrentInAppVolume(leftValue / 100);
                    break;
                case R.id.left_right_balance_seek_bar:
                    setCurrentBalanceValue(leftValue/100);
                    break;
            }
        }
    }


    @Override
    public void onStartTrackingTouch(RangeSeekBar view, boolean isLeft) {

    }

    @Override
    public void onStopTrackingTouch(RangeSeekBar view, boolean isLeft) {

    }

    @OnClick(R.id.more_setting)
    void goToMoreSetting() {
        getNavigationController().presentFragment(MoreOptionFragment.newInstance());
    }
}
