/*
 * ===========================================================================================
 * = COPYRIGHT
 *          PAX Computer Technology(Shenzhen) CO., LTD PROPRIETARY INFORMATION
 *   This software is supplied under the terms of a license agreement or nondisclosure
 *   agreement with PAX Computer Technology(Shenzhen) CO., LTD and may not be copied or
 *   disclosed except in accordance with the terms in that agreement.
 *     Copyright (C) 2021-? PAX Computer Technology(Shenzhen) CO., LTD All rights reserved.
 * Description: // Detail description about the function of this module,
 *             // interfaces with the other modules, and dependencies.
 * Revision History:
 * Date                           Author                      Action
 * 2021/09/16                     YeHongbo                    Create
 * ===========================================================================================
 */

package com.pax.preflib.builder;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.preference.SwitchPreference;
import com.pax.preflib.builder.callback.PrefChangedCallback;
import com.pax.preflib.builder.factory.PrefFactory;
import java.util.LinkedList;
import java.util.List;

/**
 * Create SwitchPreference builder.
 */
public class SwitchPrefBuilder extends BasePrefBuilder<SwitchPreference, SwitchPrefBuilder> {
    private final List<PrefChangedCallback<SwitchPreference, Boolean>> prefChangedCallbackList =
            new LinkedList<>();

    private SwitchPrefBuilder(@NonNull Context context, @NonNull String key, @NonNull String title) {
        super(context, key, title);
    }

    /**
     * Create new instance.
     *
     * @param context Context
     * @param key Configuration key
     * @param titleId Title string resource id
     * @return New instance
     */
    public static SwitchPrefBuilder newInstance(@NonNull Context context, @NonNull String key,
            @StringRes int titleId) {
        return new SwitchPrefBuilder(context, key, context.getString(titleId));
    }

    /**
     * Create new instance.
     *
     * @param context Context
     * @param key Configuration key
     * @param title Title
     * @return New instance
     */
    public static SwitchPrefBuilder newInstance(@NonNull Context context, @NonNull String key,
            @NonNull String title) {
        return new SwitchPrefBuilder(context, key, title);
    }

    /**
     * Add a callback to check whether the new value is legal before storing.
     * <br>
     * In fact, this callback is not much different from the {@code OnPreferenceChangeListener}
     * provided by the Preference library. But this callback passed the type conversion during
     * execution, so the value passed in this callback is a certain {@code Boolean} type instead
     * of {@code Object}. Using this callback, you don't need to perform type judgment and
     * conversion yourself.
     * <br>
     * Please do not execute the {@code setOnPreferenceChangeListener()} method after executing
     * this method. The {@code setOnPreferenceChangeListener()} method overrides the inspection
     * rules set by this method.
     * <br><br>
     * 添加用于在存储前检查新的值是否合法的回调。
     * <br>
     * 实际上，这个回调和 Preference 库提供的 {@code OnPreferenceChangeListener} 没有太大的区别。但是这个
     * 回调在执行时通过了类型转换，因此，这个回调传入的值是确定的 {@code Boolean} 类型，而不是 {@code Object}。
     * 使用这个回调，你就不需要自己再进行类型判断和转换了。
     * <br>
     * 请您不要在执行了该方法以后再执行 {@code setOnPreferenceChangeListener()} 方法。{@code
     * setOnPreferenceChangeListener()} 方法会覆盖该方法设定的检查规则。
     *
     * @param callback A callback to check whether the new value is legal before storing. The
     * callback will put in a Boolean value, which is the value the user wants to save. If this
     * value is legal, then please return {@code true} so that this value will be stored. If it
     * is not legal, please return {@code false} and this value will be discarded.
     * <br>
     * 用于在存储前检查新的值是否合法的回调。该回调会传入一个 Boolean 值，这个值就是用户想要保存的值。
     * 如果这个值是合法的，那么请返回 {@code true}，这样就会将这个值存储。如果不合法，请返回 {@code false}，
     * 这个值就会被丢弃。
     * @return This builder
     */
    public SwitchPrefBuilder addPrefChangedCallback(@NonNull PrefChangedCallback<SwitchPreference, Boolean> callback) {
        prefChangedCallbackList.add(callback);
        return this;
    }

    private boolean verifyNewValue(SwitchPreference preference, Boolean newValue) {
        for (PrefChangedCallback<SwitchPreference, Boolean> callback : prefChangedCallbackList) {
            if (!callback.onChanged(preference, newValue)) {
                return false;
            }
        }
        return true;
    }

    @NonNull
    @Override
    public SwitchPreference build() {
        SwitchPreference preference = PrefFactory.getInstance().createSwitchPreference(context);
        preference.setKey(key);
        preference.setTitle(title);
        preference.setIconSpaceReserved(false);
        if (!prefChangedCallbackList.isEmpty()) {
            preference.setOnPreferenceChangeListener((pref, newValue) -> {
                if (newValue instanceof Boolean) {
                    return verifyNewValue(preference, (Boolean) newValue);
                } else if (newValue instanceof String) {
                    return verifyNewValue(preference, Boolean.getBoolean((String) newValue));
                } else {
                    return verifyNewValue(preference, null);
                }
            });
        }
        if (onPreferenceClickListener != null) {
            preference.setOnPreferenceClickListener(onPreferenceClickListener);
        }
        return preference;
    }
}
