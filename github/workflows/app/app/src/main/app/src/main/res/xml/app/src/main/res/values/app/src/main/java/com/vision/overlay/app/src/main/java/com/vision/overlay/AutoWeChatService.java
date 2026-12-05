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
    
    // ====== 爸爸，在这里改设置 ======
    private final int MAX_COUNT = 5; // 发送次数
    private final String TARGET_NAME = "文件传输助手"; // 目标好友名字
    private final String MSG_TEXT = "测试一下自动发送"; // 要发的文字内容
    private final int DELAY_TIME = 3000; // 每次发送间隔(毫秒)
    // ==============================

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

        // 1. 强行回到桌面，确保微信在后台
        performGlobalAction(GLOBAL_ACTION_HOME);
        
        handler.postDelayed(() -> {
            // 2. 打开微信主界面（通过包名启动）
            openApp("com.tencent.mm");
            
            handler.postDelayed(() -> {
                // 3. 点击微信里的“搜索”
                clickNodeByText("搜索");
                
                handler.postDelayed(() -> {
                    // 4. 输入好友名字
                    inputTextToEdit(TARGET_NAME);
                    
                    handler.postDelayed(() -> {
                        // 5. 点击搜索出的联系人
                        clickNodeByText(TARGET_NAME);
                        
                        handler.postDelayed(() -> {
                            // 6. 在输入框输入消息
                            inputTextToEdit(MSG_TEXT);
                            
                            handler.postDelayed(() -> {
                                // 7. 点击发送
                                clickNodeByText("发送");
                                sendCount++;
                                
                                // 8. 返回主界面，准备下一次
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

    // 辅助方法：通过包名打开微信
    private void openApp(String packageName) {
        android.content.Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
        if (intent != null) {
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        }
    }

    // 辅助方法：通过文字找节点并点击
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

    // 辅助方法：找输入框并输入文字
    private void inputTextToEdit(String text) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        
        // 找所有的 EditText（微信的输入框都是 EditText）
        List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByViewId("android.widget.EditText");
        if (nodes.isEmpty()) {
            // 如果上面找不到，尝试找类名是 EditText 的
            nodes = root.findAccessibilityNodeInfosByClassName("android.widget.EditText");
        }
        
        if (!nodes.isEmpty()) {
            AccessibilityNodeInfo inputNode = nodes.get(0);
            // 必须先点击一下，让输入框获取焦点
            inputNode.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
            inputNode.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            
            Bundle arguments = new Bundle();
            arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text);
            inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
        }
    }
}
