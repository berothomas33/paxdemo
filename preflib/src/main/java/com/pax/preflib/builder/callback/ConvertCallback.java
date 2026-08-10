package com.pax.preflib.builder.callback;

import androidx.annotation.NonNull;

/**
 * File description
 *
 * @author yehongbo
 * @date 2022/2/22
 */
public interface ConvertCallback<I, O> {
    @NonNull
    O onConvert(@NonNull I source);
}
