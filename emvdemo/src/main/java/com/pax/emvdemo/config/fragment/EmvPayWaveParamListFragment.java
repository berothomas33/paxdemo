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
 * 2022/04/13                     YeHongbo                    Create
 * ===========================================================================================
 */

package com.pax.emvdemo.config.fragment;

import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;
import com.pax.bizentity.db.helper.PaywaveAidDbHelper;
import com.pax.bizentity.db.helper.PaywaveDrlDbHelper;
import com.pax.bizentity.entity.clss.paywave.PaywaveAidBean;
import com.pax.bizentity.entity.clss.paywave.PaywaveDrlBean;
import com.pax.commonlib.utils.ResourceUtil;
import com.pax.emvdemo.R;
import com.pax.emvdemo.config.datastore.PrefDataStore;
import com.pax.emvdemo.consts.BundleFieldConst;
import com.pax.emvdemo.consts.ConfigUIKeyConst;
import com.pax.emvdemo.consts.EmvRouterConst;
import com.pax.preflib.builder.PrefCategoryBuilder;
import com.pax.preflib.builder.RouterPrefBuilder;
import com.sankuai.waimai.router.annotation.RouterService;
import com.sankuai.waimai.router.common.DefaultUriRequest;
import java.util.List;

/**
 * PayWave contactless param list page, including AID list and DRL list
 *
 * Settings -> Param -> PayWave Kernel Param
 */
@RouterService(interfaces = EmvConfigBaseFragment.class, key = EmvRouterConst.CONFIG_PARAM_CLSS_PAYWAVE)
public class EmvPayWaveParamListFragment extends EmvConfigBaseFragment {
    @NonNull
    @Override
    public String getFragmentTitle() {
        return ResourceUtil.getString(R.string.config_param_contactless_paywave);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        PreferenceManager manager = getPreferenceManager();
        if (manager != null) {
            manager.setPreferenceDataStore(new PrefDataStore());
            Context context = manager.getContext();
            PreferenceScreen screen = manager.createPreferenceScreen(context);

            // AID
            List<PaywaveAidBean> aidBeanList = PaywaveAidDbHelper.getInstance().loadAll();
            screen.addPreference(PrefCategoryBuilder
                    .newInstance(context, ConfigUIKeyConst.EMV_CONTACTLESS_PAYWAVE_AID_CATEGORY, R.string.config_param_aid)
                    .addPreferences(aidBeanList, source -> RouterPrefBuilder
                            .newInstance(context, source.getAid(), source.getAid())
                            .setRequest(new DefaultUriRequest(context, EmvRouterConst.CONFIG_PARAM_CLSS_PAYWAVE_AID)
                                    .putExtra(BundleFieldConst.EMV_PARAM, source.getAid()))
                            .setSummary(source.getAppName())
                            .build())
                    .setIconSpaceReserved(false)
                    .build());

            // Program ID
            List<PaywaveDrlBean> drlBeanList = PaywaveDrlDbHelper.getInstance().loadAll();
            screen.addPreference(PrefCategoryBuilder
                    .newInstance(context, ConfigUIKeyConst.EMV_CONTACTLESS_PAYWAVE_PROGRAM_ID_CATEGORY,
                            R.string.config_param_program_id)
                    .addPreferences(drlBeanList, source -> RouterPrefBuilder
                            .newInstance(context, source.getProgramId(), source.getProgramId())
                            .setRequest(new DefaultUriRequest(context, EmvRouterConst.CONFIG_PARAM_CLSS_PAYWAVE_PROGRAM_ID)
                                    .putExtra(BundleFieldConst.EMV_PARAM, source.getProgramId()))
                            .build())
                    .setIconSpaceReserved(false)
                    .build());

            setPreferenceScreen(screen);
        }
    }
}
