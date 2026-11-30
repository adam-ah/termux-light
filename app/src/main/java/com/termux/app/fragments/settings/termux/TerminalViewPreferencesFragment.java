package com.termux.app.fragments.settings.termux;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Keep;
import androidx.annotation.Nullable;
import androidx.preference.ListPreference;
import androidx.preference.PreferenceDataStore;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.termux.R;
import com.termux.shared.termux.TermuxConstants;
import com.termux.shared.termux.settings.preferences.TermuxAppSharedPreferences;
import com.termux.shared.termux.settings.preferences.TermuxPreferenceConstants.TERMUX_APP;
import com.termux.shared.termux.theme.TermuxThemeUtils;

@Keep
public class TerminalViewPreferencesFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Context context = getContext();
        if (context == null) return;

        PreferenceManager preferenceManager = getPreferenceManager();
        preferenceManager.setPreferenceDataStore(TerminalViewPreferencesDataStore.getInstance(context));

        setPreferencesFromResource(R.xml.termux_terminal_view_preferences, rootKey);

        ListPreference terminalThemePreference = findPreference(TERMUX_APP.KEY_TERMINAL_THEME);
        if (terminalThemePreference != null) {
            terminalThemePreference.setEntryValues(new CharSequence[]{TERMUX_APP.VALUE_TERMINAL_THEME_AUTO,
                TERMUX_APP.VALUE_TERMINAL_THEME_DARK, TERMUX_APP.VALUE_TERMINAL_THEME_LIGHT});
            terminalThemePreference.setSummaryProvider(preference -> {
                CharSequence entry = ((ListPreference) preference).getEntry();
                if (!TermuxThemeUtils.hasCustomTerminalColors()) return entry;
                return getString(R.string.termux_terminal_view_terminal_theme_overridden, entry,
                    TermuxConstants.TERMUX_COLOR_PROPERTIES_FILE_PATH);
            });
        }
    }

}

class TerminalViewPreferencesDataStore extends PreferenceDataStore {

    private final Context mContext;
    private final TermuxAppSharedPreferences mPreferences;

    private static TerminalViewPreferencesDataStore mInstance;

    private TerminalViewPreferencesDataStore(Context context) {
        mContext = context;
        mPreferences = TermuxAppSharedPreferences.build(context, true);
    }

    public static synchronized TerminalViewPreferencesDataStore getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new TerminalViewPreferencesDataStore(context);
        }
        return mInstance;
    }



    @Override
    public void putBoolean(String key, boolean value) {
        if (mPreferences == null) return;
        if (key == null) return;

        switch (key) {
            case "terminal_margin_adjustment":
                    mPreferences.setTerminalMarginAdjustment(value);
                break;
            default:
                break;
        }
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        if (mPreferences == null) return false;

        switch (key) {
            case "terminal_margin_adjustment":
                return mPreferences.isTerminalMarginAdjustmentEnabled();
            default:
                return false;
        }
    }

    @Override
    public void putString(String key, @Nullable String value) {
        if (mPreferences == null) return;
        if (TERMUX_APP.KEY_TERMINAL_THEME.equals(key))
            mPreferences.setTerminalTheme(value);
    }

    @Nullable
    @Override
    public String getString(String key, @Nullable String defValue) {
        if (mPreferences == null) return defValue;
        if (TERMUX_APP.KEY_TERMINAL_THEME.equals(key))
            return mPreferences.getTerminalTheme();
        return defValue;
    }

}
