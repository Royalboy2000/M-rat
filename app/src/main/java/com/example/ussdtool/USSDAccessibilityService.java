package com.example.ussdtool;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.os.Bundle;
import android.util.Log;
import java.util.List;

public class USSDAccessibilityService extends AccessibilityService {

    private static final String TAG = "USSDAccessibility";
    private static final String TARGET_TEXT = "Send Money";
    private static final String INPUT_VALUE = "100"; // Example value to input

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        Log.d(TAG, "onAccessibilityEvent: " + event.toString());

        AccessibilityNodeInfo rootNode = getRootInActiveWindow();
        if (rootNode == null) {
            return;
        }

        // Check if the target text exists in the current window
        List<AccessibilityNodeInfo> list = rootNode.findAccessibilityNodeInfosByText(TARGET_TEXT);
        if (list != null && !list.isEmpty()) {
            Log.d(TAG, "Target text found: " + TARGET_TEXT);
            performUSSDAutomation(rootNode);
        }
    }

    private void performUSSDAutomation(AccessibilityNodeInfo rootNode) {
        if (rootNode == null) return;

        // Find EditText and input value
        AccessibilityNodeInfo inputNode = findNodeByClassName(rootNode, "android.widget.EditText");
        if (inputNode != null) {
            Log.d(TAG, "Found EditText, setting text: " + INPUT_VALUE);
            Bundle arguments = new Bundle();
            arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, INPUT_VALUE);
            inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            // It might be necessary to recycle inputNode if we were strict, but for now we rely on GC or system handling.
        } else {
             Log.d(TAG, "EditText not found.");
        }

        // Find Button 'Send' or 'OK' and click
        // Note: USSD dialog buttons might have text "Send", "OK", or "Reply".
        // The prompt says "click 'Send'".
        AccessibilityNodeInfo sendButton = findNodeByText(rootNode, "Send");
        if (sendButton == null) {
            sendButton = findNodeByText(rootNode, "OK");
        }

        if (sendButton != null) {
             Log.d(TAG, "Found Send button, clicking...");
             sendButton.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        } else {
             Log.d(TAG, "Send/OK button not found.");
        }
    }

    private AccessibilityNodeInfo findNodeByClassName(AccessibilityNodeInfo root, String className) {
        if (root == null) return null;
        CharSequence rootClassName = root.getClassName();
        if (rootClassName != null && rootClassName.toString().contentEquals(className)) {
            return root;
        }
        for (int i = 0; i < root.getChildCount(); i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null) {
                AccessibilityNodeInfo result = findNodeByClassName(child, className);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private AccessibilityNodeInfo findNodeByText(AccessibilityNodeInfo root, String text) {
        if (root == null) return null;
        List<AccessibilityNodeInfo> list = root.findAccessibilityNodeInfosByText(text);
        if (list != null && !list.isEmpty()) {
            for (AccessibilityNodeInfo node : list) {
                if (node.isClickable()) {
                    return node;
                }
                 // sometimes the clickable parent holds the text
                AccessibilityNodeInfo parent = node.getParent();
                if (parent != null && parent.isClickable()) {
                    return parent;
                }
            }
            // fallback to first found if none are clickable (might be just a label)
            return list.get(0);
        }
        return null;
    }

    @Override
    public void onInterrupt() {
        Log.d(TAG, "onInterrupt");
    }
}
