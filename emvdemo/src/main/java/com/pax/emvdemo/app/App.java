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
 * 2022/02/22                     YeHongbo                    Create
 * ===========================================================================================
 */

package com.pax.emvdemo.app;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import com.pax.bizentity.db.helper.DaoManager;
import com.pax.commonlib.application.AppActivityLifecycleCallbacks;
import com.pax.commonlib.application.BaseApplication;
import com.pax.commonlib.utils.LogUtils;
import com.pax.commonlib.utils.ThreadPoolManager;
import com.pax.commonui.keyboard.KeyboardViewFactory;
import com.pax.dal.IDAL;
import com.pax.emvdemo.R;
import com.pax.poslib.gl.IGL;
import com.pax.poslib.gl.IPacker;
import com.pax.poslib.gl.convert.ConvertHelper;
import com.pax.poslib.gl.convert.IConvert;
import com.pax.poslib.gl.impl.GL;
import com.pax.poslib.model.ModelInfo;
import com.pax.poslib.neptune.Sdk;
import com.sankuai.waimai.router.service.ServiceLoader;

/**
 * EMV Demo Application.
 */
public class App extends BaseApplication {
    private static final String TAG = "App";

    private static App mApp;

    // Neptune interface
    private static IDAL dal;
    private static IGL gl;
    private static IConvert convert;
    private static IPacker packer;

    // app version
    private static String version;

    @Override
    public void onCreate() {
        super.onCreate();

        mApp = this;

        DaoManager.getInstance().init();
        ServiceLoader.lazyInit();

        ThreadPoolManager.getInstance().execute(() -> {
            ConvertHelper.init(true);
            registerActivityLifecycleCallbacks(new AppActivityLifecycleCallbacks());
            init();
            version = updateVersion();
        });

        customUIInit();
    }

    private void init() {
        dal = Sdk.getInstance().getDal(this);
        GL.init(this);
        gl = GL.getGL();
        convert = getGl().getConvert();
        packer = getGl().getPacker();

        ModelInfo.getInstance().buildCache();
    }

    private void customUIInit() {
        // Custom Amount Keyboard
        KeyboardViewFactory.getInstance().setLayoutId(R.layout.custom_keyboard_view)
                .setOpKeyCallback(codes -> codes == -4);

        // Custom Preference Style
        //PrefFactory.getInstance().setFactory(new EmvPrefFactory());
    }

    /**
     * Gets version.
     *
     * @return the version
     */
    public static String getVersion() {
        return version;
    }

    /**
     * get app version
     */
    private String updateVersion() {
        try {
            PackageManager manager = getPackageManager();
            PackageInfo info = manager.getPackageInfo(getPackageName(), 0);
            return info.versionName;
        } catch (Exception e) {
            LogUtils.w(TAG, e);
            return null;
        }
    }

    public static App getApp() {
        return mApp;
    }

    /**
     * Gets dal.
     *
     * @return the dal
     */
    public static IDAL getDal() {
        return dal;
    }

    /**
     * Gets gl.
     *
     * @return the gl
     */
    public static IGL getGl() {
        return gl;
    }

    /**
     * Gets convert.
     *
     * @return the convert
     */
    public static IConvert getConvert() {
        return convert;
    }

    /**
     * Gets packer.
     *
     * @return the packer
     */
    public static IPacker getPacker() {
        return packer;
    }
}
