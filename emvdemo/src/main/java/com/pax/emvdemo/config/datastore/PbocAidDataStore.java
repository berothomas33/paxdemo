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

package com.pax.emvdemo.config.datastore;

import androidx.annotation.Nullable;
import com.pax.bizentity.db.helper.PBOCAidDbHelper;
import com.pax.bizentity.entity.clss.pboc.PBOCAidBean;

/**
 * Contactless PBOC AID DataStore.
 */
public class PbocAidDataStore extends BaseEmvParamDataStore<PbocAidDataStore> {
    public static final String APP_NAME = "APP_NAME";
    public static final String TRANS_LIMIT = "TRANS_LIMIT";
    public static final String FLOOR_LIMIT = "FLOOR_LIMIT";
    public static final String CVM_LIMIT = "CVM_LIMIT";
    public static final String QPS_LIMIT = "QPS_LIMIT";
    public static final String TERM_CAP = "TERM_CAP";
    public static final String ADD_TERM_CAP = "ADD_TERM_CAP";
    public static final String TTQ = "TTQ";

    @Nullable
    private final PBOCAidBean aid;

    public PbocAidDataStore(@Nullable PBOCAidBean aid) {
        this.aid = aid;
    }

    @Override
    public void putString(String key, @Nullable String value) {
        if (aid != null) {
            switch (key) {
                case TERM_CAP:
                    aid.setTerminalCapability(value);
                    break;
                case ADD_TERM_CAP:
                    aid.setTerminalAdditionalCapability(value);
                    break;
                case TTQ:
                    aid.setTtq(value);
                    break;
                default: return;
            }
            PBOCAidDbHelper.getInstance().update(aid);
            if (refreshCachedCallback != null) {
                refreshCachedCallback.needRefresh();
            }
        }
    }

    @Override
    public void putLong(String key, long value) {
        if (aid != null) {
            switch (key) {
                case TRANS_LIMIT:
                    aid.setTransLimit(value);
                    break;
                case FLOOR_LIMIT:
                    aid.setFloorLimit(value);
                    break;
                case CVM_LIMIT:
                    aid.setCvmLimit(value);
                    break;
                case QPS_LIMIT:
                    aid.setQpsLimit(value);
                    break;
                default: return;
            }
            PBOCAidDbHelper.getInstance().update(aid);
            if (refreshCachedCallback != null) {
                refreshCachedCallback.needRefresh();
            }
        }
    }

    @Nullable
    @Override
    public String getString(String key, @Nullable String defValue) {
        if (aid != null) {
            switch (key) {
                case APP_NAME: return aid.getAppName();
                case TERM_CAP: return aid.getTerminalCapability();
                case ADD_TERM_CAP: return aid.getTerminalAdditionalCapability();
                case TTQ: return aid.getTtq();
                default: return defValue;
            }
        }
        return defValue;
    }

    @Override
    public long getLong(String key, long defValue) {
        if (aid != null) {
            switch (key) {
                case TRANS_LIMIT: return aid.getTransLimit();
                case FLOOR_LIMIT: return aid.getFloorLimit();
                case CVM_LIMIT: return aid.getCvmLimit();
                case QPS_LIMIT: return aid.getQpsLimit();
                default: return defValue;
            }
        }
        return defValue;
    }
}
