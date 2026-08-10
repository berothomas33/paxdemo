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
import com.google.android.material.snackbar.Snackbar;
import com.pax.bizentity.db.helper.EmvAidDbHelper;
import com.pax.emvdemo.R;
import com.pax.emvdemo.config.datastore.EmvAidDataStore;
import com.pax.emvdemo.consts.EmvRouterConst;
import com.pax.preflib.builder.AmountEditTextPrefBuilder;
import com.pax.preflib.builder.StringEditTextPrefBuilder;
import com.sankuai.waimai.router.annotation.RouterService;

/**
 * Contact AID content page
 *
 * Settings -> Param -> EMV Application -> AID
 */
@RouterService(interfaces = EmvParamBaseFragment.class, key = EmvRouterConst.CONFIG_PARAM_CONTACT_AID)
public class EmvContactAidContentFragment extends EmvParamBaseFragment {
    private String aid;

    @Override
    public void setParam(String param) {
        aid = param;
    }

    @NonNull
    @Override
    public String getFragmentTitle() {
        return aid;
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        PreferenceManager manager = getPreferenceManager();
        if (manager != null) {
            manager.setPreferenceDataStore(new EmvAidDataStore(EmvAidDbHelper.getInstance().findAID(aid))
                    .setRefreshCachedParamCallback(() -> Snackbar
                            .make(getListView(), "Need Refresh Cached EMV Param", Snackbar.LENGTH_LONG)
                            .setAction("REFRESH", v -> refreshCachedParam())
                            .show()));
            Context context = manager.getContext();
            PreferenceScreen screen = manager.createPreferenceScreen(context);

            // APP Name
            screen.addPreference(StringEditTextPrefBuilder
                    .newInstance(context, EmvAidDataStore.APP_NAME, R.string.config_param_app_name)
                    .buildAndApply(source -> source.setSelectable(false)));

            // Floor limit
            screen.addPreference(AmountEditTextPrefBuilder
                    .newInstance(context, EmvAidDataStore.FLOOR_LIMIT, R.string.config_param_floor_limit)
                    .build());

            // TAC Default
            screen.addPreference(StringEditTextPrefBuilder
                    .newInstance(context, EmvAidDataStore.TAC_DEFAULT, R.string.config_param_tac_default)
                    .addPrefChangedCallback((preference, newValue) ->
                            verifyHexString(newValue, 10))
                    .build());

            // TAC Denial
            screen.addPreference(StringEditTextPrefBuilder
                    .newInstance(context, EmvAidDataStore.TAC_DENIAL, R.string.config_param_tac_denial)
                    .addPrefChangedCallback((preference, newValue) ->
                            verifyHexString(newValue, 10))
                    .build());

            // TAC Online
            screen.addPreference(StringEditTextPrefBuilder
                    .newInstance(context, EmvAidDataStore.TAC_ONLINE, R.string.config_param_tac_online)
                    .addPrefChangedCallback((preference, newValue) ->
                            verifyHexString(newValue, 10))
                    .build());

            // DDOL
            screen.addPreference(StringEditTextPrefBuilder
                    .newInstance(context, EmvAidDataStore.DDOL, R.string.config_param_ddol)
                    .addPrefChangedCallback((preference, newValue) ->
                            verifyHexString(newValue))
                    .build());

            // TDOL
            screen.addPreference(StringEditTextPrefBuilder
                    .newInstance(context, EmvAidDataStore.TDOL, R.string.config_param_tdol)
                    .addPrefChangedCallback((preference, newValue) ->
                            verifyHexString(newValue))
                    .build());

            // Terminal Capability
            screen.addPreference(StringEditTextPrefBuilder
                    .newInstance(context, EmvAidDataStore.TERM_CAP, R.string.config_param_term_cap)
                    .addPrefChangedCallback((preference, newValue) ->
                            verifyHexString(newValue, 6))
                    .build());

            // Terminal Additional Capability
            screen.addPreference(StringEditTextPrefBuilder
                    .newInstance(context, EmvAidDataStore.ADD_TERM_CAP, R.string.config_param_term_add_cap)
                    .addPrefChangedCallback((preference, newValue) ->
                            verifyHexString(newValue, 10))
                    .build());

            // Risk management data
            screen.addPreference(StringEditTextPrefBuilder
                    .newInstance(context, EmvAidDataStore.RISK_MANAGE, R.string.config_param_risk_manage)
                    .addPrefChangedCallback((preference, newValue) ->
                            verifyHexString(true, newValue))
                    .build());

            setPreferenceScreen(screen);
        }
    }
}
