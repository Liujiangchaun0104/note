# Auto Accounting Troubleshooting

## Summary
The auto-accounting feature relies on Android Notification Listener. In this case, the listener was authorized but not in the live-bound list on HyperOS, so the service never received notifications and no auto entries were created.

## Symptoms
- Auto accounting never creates records.
- No NotificationService logs even after a payment notification.
- Notification access screen keeps popping even though access is granted (fixed separately).

## Root Cause
Notification listener was enabled in settings but not live-bound. HyperOS can drop or defer binding in the background, so NotificationService does not receive notifications.

## Checks
1. Verify the listener is enabled:
   - Settings -> Apps -> Special App Access -> Notification Access
   - Ensure the app is enabled

2. Verify listener binding (ADB):
   - Command:
     adb shell settings get secure enabled_notification_listeners
   - Expected: contains
     com.example.myaccountapp.android.dev/com.example.myaccountapp.android.NotificationService

3. Verify live binding status (ADB):
   - Command:
     adb shell dumpsys notification --noredact
   - Check that the component appears under:
     Live notification listeners

4. Verify NotificationService logs (ADB):
   - Command:
     adb logcat -v brief -s NotificationService
   - Expected to see logs when a payment notification arrives

## Quick Fixes (No Code)
1. Toggle notification access off and on for the app.
2. Ensure app is not force-stopped.
3. Allow auto-start / background running in HyperOS.
4. Set battery optimization to Unrestricted.

## Code Fix Applied
Added a rebind request when notification access is enabled.
- Location: MainActivity.checkAndEnableNotificationListener
- Action: NotificationListenerService.requestRebind(ComponentName)

## Validation Steps
1. Open the app.
2. Trigger an Alipay payment notification.
3. Verify NotificationService logs show the notification content.
4. Confirm a new expense record is inserted.

## Notes
- Auto accounting only processes notifications from whitelisted package names.
- It also requires keywords like "payment" or equivalents in the message before parsing amount.
- If the notification text format changes, parsing can still fail even when the listener is live.
