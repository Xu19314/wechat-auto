package com.vision.overlay;

import android.accessibilityservice.AccessibilityService;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;

public class AutoWeChatService extends AccessibilityService {
    private Handler handler = new Handler(Looper.getMainLooper());
    private boolean isRunning = false;
    private int sendCount = 0;
    
    private final int MAX_COUNT = 5; 
    private final String TARGET_NAME = "文件传输助手"; 
    private final String MSG_TEXT = "测试一下自动发送"; 
    private final int DELAY_TIME = 3000; 

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (!isRunning) {
            isRunning = true;
            startAutoSend();
        }
    }

    @Override
    public void onInterrupt() {}

    private void startAutoSend() {
        if (sendCount >= MAX_COUNT) {
            isRunning = false;
            sendCount = 0;
            return;
        }

        performGlobalAction(GLOBAL_ACTION_HOME);
        
        handler.postDelayed(() -> {
            openApp("com.tencent.mm");
            handler.postDelayed(() -> {
                clickNodeByText("搜索");
                handler.postDelayed(() -> {
                    inputTextToEdit(TARGET_NAME);
                    handler.postDelayed(() -> {
                        clickNodeByText(TARGET_NAME);
                        handler.postDelayed(() -> {
                            inputTextToEdit(MSG_TEXT);
                            handler.postDelayed(() -> {
                                clickNodeByText("发送");
                                sendCount++;
                                handler.postDelayed(() -> {
                                    performGlobalAction(GLOBAL_ACTION_BACK);
                                    handler.postDelayed(this::startAutoSend, DELAY_TIME);
                                }, 1000);
                            }, 1000);
                        }, 1500);
                    }, 1500);
                }, 1000);
            }, 1000);
        }, 2000);
    }

    private void openApp(String packageName) {
        android.content.Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
        if (intent != null) {
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        }
    }

    private void clickNodeByText(String text) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText(text);
        for (AccessibilityNodeInfo node : nodes) {
            if (node.isClickable()) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return;
            } else {
                AccessibilityNodeInfo parent = node.getParent();
                if (parent != null && parent.isClickable()) {
                    parent.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    return;
                }
            }
        }
    }

    private void inputTextToEdit(String text) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByViewId("android.widget.EditText");
        if (nodes.isEmpty()) {
            nodes = root.findAccessibilityNodeInfosByClassName("android.widget.EditText");
        }
        if (!nodes.isEmpty()) {
            AccessibilityNodeInfo inputNode = nodes.get(0);
            inputNode.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
            inputNode.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            Bundle arguments = new Bundle();
            arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text);
            inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
        }
    }
}
