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
 * 2022/04/07                     YeHongbo                    Create
 * ===========================================================================================
 */

package com.pax.emvdemo.config.fragment;

import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;
import com.pax.bizentity.db.helper.EmvAidDbHelper;
import com.pax.bizentity.entity.EmvAid;
import com.pax.commonlib.utils.ResourceUtil;
import com.pax.emvdemo.R;
import com.pax.emvdemo.app.App;
import com.pax.emvdemo.config.datastore.PrefDataStore;
import com.pax.emvdemo.consts.BundleFieldConst;
import com.pax.emvdemo.consts.EmvRouterConst;
import com.pax.preflib.builder.RouterPrefBuilder;
import com.sankuai.waimai.router.annotation.RouterService;
import com.sankuai.waimai.router.common.DefaultUriRequest;
import java.util.List;

/**
 * Contact AID list page
 *
 * Settings -> Param -> EMV Application
 */
@RouterService(interfaces = EmvConfigBaseFragment.class, key = EmvRouterConst.CONFIG_PARAM_CONTACT)
public class EmvContactAidListFragment extends EmvConfigBaseFragment {
    @NonNull
    @Override
    public String getFragmentTitle() {
        return ResourceUtil.getString(R.string.config_param_contact_emv);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        PreferenceManager manager = getPreferenceManager();
        if (manager != null) {
            manager.setPreferenceDataStore(new PrefDataStore());
            Context context = manager.getContext();
            PreferenceScreen screen = manager.createPreferenceScreen(context);

            App.getApp().runInBackground(() -> {
                List<EmvAid> list = EmvAidDbHelper.getInstance().loadAll();
                if (list != null && !list.isEmpty()) {
                    for (EmvAid aid : list) {
                        screen.addPreference(RouterPrefBuilder
                                .newInstance(context, aid.getAid(), aid.getAid())
                                .setRequest(new DefaultUriRequest(context, EmvRouterConst.CONFIG_PARAM_CONTACT_AID)
                                        .putExtra(BundleFieldConst.EMV_PARAM, aid.getAid()))
                                .setSummary(aid.getAppName())
                                .build());
                    }
                }

                App.getApp().runOnUiThread(() -> setPreferenceScreen(screen));
            });
        }
    }
}
