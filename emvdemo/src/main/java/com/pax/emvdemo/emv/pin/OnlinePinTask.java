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
 * 2022/03/25                     YeHongbo                    Create
 * ===========================================================================================
 */

package com.pax.emvdemo.emv.pin;

import android.app.Activity;
import android.os.ConditionVariable;
import android.widget.EditText;
import androidx.annotation.WorkerThread;
import androidx.fragment.app.FragmentActivity;
import com.pax.bizlib.ped.PedHelper;
import com.pax.commonlib.application.ActivityStack;
import com.pax.commonlib.utils.LogUtils;
import com.pax.dal.IPed;
import com.pax.dal.exceptions.PedDevException;
import com.pax.emvbase.constant.EmvConstant;
import com.pax.emvdemo.app.App;
import com.pax.emvdemo.emv.IEmvService;
import com.pax.emvdemo.utils.DialogUtils;
import com.pax.emvdemo.utils.OrientationUtils;
import com.pax.emvservice.export.exceptions.PinException;
import com.pax.poslib.gl.convert.ConvertHelper;

/**
 * Online PIN Task
 */
@WorkerThread
public class OnlinePinTask extends BasePinTask {
    private static final String TAG = "OnlinePinTask";

    private final ConditionVariable cv = new ConditionVariable();
    private final PinImpl callback = new PinImpl();
    private final IEmvService.ErrorCallback errorCallback;
    private EditText pinEditText;

    public OnlinePinTask(IEmvService.ErrorCallback errorCallback) {
        this.errorCallback = errorCallback;
    }

    @Override
    public int start(String panBlock, boolean isSupportPinByPass) {
        cv.close();
        DialogUtils.dismiss();

        // Create Dialog
        App.getApp().runOnUiThread(() -> {
            Activity activity = ActivityStack.getInstance().top();
            if (activity instanceof FragmentActivity) {
                DialogUtils.createEnterPinDialog((FragmentActivity) activity,
                        "Enter Online PIN", editText -> {
                            pinEditText = editText;
                        });
            }
            cv.open();
        });

        // Set PED
        IPed ped = PedHelper.getPed();
        pinService.setInputPinListener(new PinServiceInputListener(callback));

        byte[] result;

        try {
            ped.setIntervalTime(1, 1);
            cv.block();
            // Get PIN Block
            result = pinService.getEncryptedPinData(panBlock, isSupportPinByPass,
                    OrientationUtils.isLandScape());
        } catch (PinException e) {
            LogUtils.e(TAG, "PinException", e);
            pinService.setInputPinListener(null);
            return handleException(e, callback);
        } catch (PedDevException e) {
            LogUtils.e(TAG, "PedDevException", e);
            pinService.setInputPinListener(null);
            return handleException(new PinException(String.valueOf(e.getErrCode()),e.getErrMsg()),
                    callback);
        }

        // Set Data
        if (result != null) {
            String data = ConvertHelper.getConvert().bcdToStr(result);
            if (data != null && !data.isEmpty()) {
                clear();
                pinService.setInputPinListener(null);
                return EmvConstant.ContactCallbackStatus.CONTACT_OK;
            }
        }
        clear();
        pinService.setInputPinListener(null);
        return EmvConstant.ContactCallbackStatus.NO_PASSWORD;
    }

    private void clear() {
        DialogUtils.dismiss();
        pinEditText = null;
    }

    private class PinImpl implements PinCallback {
        @Override
        public void onInput(int inputLen) {
            if (pinEditText != null) {
                StringBuilder builder = new StringBuilder();
                if (inputLen > 0) {
                    for (int i = 0; i < inputLen; i++) {
                        builder.append("●");
                    }
                }
                pinEditText.setText(builder.toString());
            }
        }

        @Override
        public void onFinish() {
            clear();
        }

        @Override
        public void onCancel() {
            clear();
            if (errorCallback != null) {
                errorCallback.onError("PIN Input Cancel", "User cancel PIN Input.");
            }
        }

        @Override
        public void onNoPinPad() {
            clear();
            if (errorCallback != null) {
                errorCallback.onError("No PIN Pad", "Cannot find PIN Pad. Please check the "
                        + "connection between POS and PIN Pad");
            }
        }

        @Override
        public void onTimeout() {
            clear();
            if (errorCallback != null) {
                errorCallback.onError("Timeout", "User input PIN timeout.");
            }
        }

        @Override
        public void onError(String reason) {
            clear();
            if (errorCallback != null) {
                errorCallback.onError("PED Unknown Error", "PED throw an exception: " + reason);
            }
        }
    }
}
