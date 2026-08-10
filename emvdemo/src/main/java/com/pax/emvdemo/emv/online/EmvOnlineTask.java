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
 * 2022/04/01                     YeHongbo                    Create
 * ===========================================================================================
 */

package com.pax.emvdemo.emv.online;

import android.app.Activity;
import android.os.ConditionVariable;
import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import com.pax.commonlib.application.ActivityStack;
import com.pax.commonlib.utils.ConvertUtils;
import com.pax.commonlib.utils.LogUtils;
import com.pax.emvbase.process.entity.EOnlineResult;
import com.pax.emvbase.process.entity.IssuerRspData;
import com.pax.emvbase.process.entity.OnlineResultWrapper;
import com.pax.emvbase.process.enums.TransResultEnum;
import com.pax.emvdemo.R;
import com.pax.emvdemo.app.App;
import com.pax.emvdemo.dialog.ContentInputDialog;
import com.pax.emvdemo.dialog.SingleSelectionDialog;
import com.pax.emvdemo.utils.DialogUtils;
import com.pax.emvdemo.utils.EmvTagUtils;
import com.pax.emvservice.export.IEmvBase;
import com.pax.gl.pack.ITlv;
import com.pax.poslib.gl.impl.GL;

/**
 * EMV Online Task
 */
public class EmvOnlineTask implements IOnlineTask<IEmvBase> {
    private static final String TAG = "EmvOnlineTask";

    private final ConditionVariable cv = new ConditionVariable();

    @Override
    public OnlineResultWrapper start(@NonNull IEmvBase emv) {
        LogUtils.d(TAG, "============ Emv Online Start ============");
        cv.close();
        OnlineResultWrapper result = new OnlineResultWrapper();
        IssuerRspData rspData = new IssuerRspData();
        result.setIssuerRspData(rspData);

        // Show Dialog
        App.getApp().runOnUiThread(() -> {
            new SingleSelectionDialog()
                    .setTitle(R.string.online_result)
                    .addChoice(R.string.online_approved)
                    .addChoice(R.string.online_denied)
                    .addChoice(R.string.online_failed)
                    .setOnItemClickListener((dialog, which) -> {
                        if (which == 0) {
                            // Approved
                            result.setResultCode(EOnlineResult.APPROVE.getResultCode());
                            result.setTransResultEnum(TransResultEnum.RESULT_ONLINE_APPROVED);
                            rspData.setOnlineResult(EOnlineResult.APPROVE.getEmvOnlineResult());
                            rspData.setRespCode("00".getBytes());
                            emv.setTlv(0x8A, "00".getBytes());
                            dialog.dismiss();
                            setRspIccDataDialog(cv, emv, rspData);
                        } else if (which == 1) {
                            // Denied
                            result.setResultCode(EOnlineResult.DENIAL.getResultCode());
                            result.setTransResultEnum(TransResultEnum.RESULT_ONLINE_DENIED);
                            rspData.setOnlineResult(EOnlineResult.DENIAL.getEmvOnlineResult());
                            dialog.dismiss();
                            setRspCodeDialog(cv, emv, rspData);
                        } else if (which == 2) {
                            // Failed
                            result.setResultCode(EOnlineResult.FAILED.getResultCode());
                            result.setTransResultEnum(TransResultEnum.RESULT_ONLINE_FAILED);
                            rspData.setOnlineResult(EOnlineResult.FAILED.getEmvOnlineResult());
                            dialog.dismiss();
                            cv.open();
                        }
                    }).show();
        });
        cv.block();
        cv.close();

        Activity activity = ActivityStack.getInstance().top();
        if (activity instanceof FragmentActivity) {
            DialogUtils.createProcessingDialog((FragmentActivity) activity, "EMV Processing",
                    "Process online result, please wait...");
        }

        LogUtils.d(TAG, "============ Emv Online End ============");
        return result;
    }

    @MainThread
    private void setRspCodeDialog(
            @NonNull ConditionVariable cv,
            @NonNull IEmvBase emv,
            @NonNull IssuerRspData rspData) {
        new ContentInputDialog()
                .setTitle(R.string.online_rsp_code)
                .setDialogCancelable(false)
                .setTouchOutsideCancelable(false)
                .setPositiveButton(R.string.dialog_next, null, (dialog, button, editText, input) -> {
                    if (input != null) {
                        String content = input.toString();
                        if (!content.isEmpty()) {
                            LogUtils.d(TAG, "Response Code: " + content);
                            rspData.setRespCode(content.getBytes());
                            emv.setTlv(0x8A, content.getBytes());
                        }
                    }
                    dialog.dismissAllowingStateLoss();
                    setRspIccDataDialog(cv, emv, rspData);
                })
                .show(ActivityStack.getInstance().top(), "Response Code Dialog");
    }

    @MainThread
    private void setRspIccDataDialog(
            @NonNull ConditionVariable cv,
            @NonNull IEmvBase emv,
            @NonNull IssuerRspData rspData) {
        new ContentInputDialog()
                .setTitle(R.string.online_rsp_icc_data)
                .setNegativeButton(R.string.dialog_clear, null, (dialog, button, editText, input) -> {
                    if (editText != null) {
                        editText.setText("");
                    }
                })
                .setPositiveButton(R.string.dialog_done, null, (dialog, button, editText, input) -> {
                    if (input != null) {
                        String content = input.toString();
                        if (!content.isEmpty()) {
                            unpackRspContent(cv, emv, content, rspData);
                        }
                    }
                    dialog.dismissAllowingStateLoss();
                    cv.open();
                })
                .show(ActivityStack.getInstance().top(), "Response ICC Data Dialog");
    }

    private void unpackRspContent(
            @NonNull ConditionVariable cv,
            @NonNull IEmvBase emv,
            @NonNull String content,
            @NonNull IssuerRspData rspData) {
        LogUtils.d(TAG, "Unpack Rsp Content");
        byte[] rsp = ConvertUtils.strToBcdPaddingLeft(content);
        try {
            ITlv tlv = GL.getGL().getPacker().getTlv();
            ITlv.ITlvDataObjList list = tlv.unpack(rsp);
            // Auth Data
            byte[] value91 = list.getValueByTag(0x91);
            if (value91 != null && value91.length > 0) {
                emv.setTlv(0x91, value91);
                rspData.setAuthData(value91);
            }
            // Script
            byte[] value71 = list.getValueByTag(0x71);
            if (value71 != null && value71.length > 0) {
                emv.setTlv(0x71, value71);
            }
            byte[] value72 = list.getValueByTag(0x72);
            if (value72 != null && value72.length > 0) {
                emv.setTlv(0x72, value72);
            }
            byte[] script = EmvTagUtils.combine7172(value71, value72);
            if (script != null && script.length > 0) {
                rspData.setScript(script);
            }
        } catch (Exception e) {
            LogUtils.e(TAG, "unpack error", e);
        } finally {
            cv.open();
        }
    }
}
