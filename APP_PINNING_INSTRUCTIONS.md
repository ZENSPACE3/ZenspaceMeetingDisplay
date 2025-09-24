# App Pinning Instructions

## Overview
App pinning is a built-in Android feature that locks the app in place, preventing users from switching to other apps or accessing the home screen. This is a simpler and more reliable approach than complex kiosk mode implementations.

## How It Works

### 1. Automatic Activation
- **App automatically enables pinning** when opened (after 2-second delay)
- **No user interaction required** for basic pinning
- **Permission request** may appear for overlay access

### 2. App Pinning Features
- **Prevents app switching** - Users cannot access recent apps or home screen
- **Blocks navigation** - Back button shows exit dialog instead of closing app
- **Full screen mode** - App runs in immersive full-screen mode
- **Always-on display** - Screen stays on while app is active
- **Password-protected exit** - Multiple password options for exiting

### 3. Settings Access
**Logo Triple-Click** - Access admin settings:
- Triple-click the app logo (ZenSpace logo)
- PIN entry dialog appears with "Admin Settings" title
- Enter 4-digit admin PIN using the numeric keypad
- Choose from available options after successful authentication:
  - **Toggle Kiosk Mode** - Enable/disable app pinning
  - **View Logs** - Display application logs
  - **Cancel** - Close settings dialog

### 4. Exiting Kiosk Mode
There are two ways to exit kiosk mode:

#### Method 1: Back Button
- Press the back button
- A PIN entry dialog will appear with:
  - **4-digit PIN display** - Shows dots for entered digits
  - **Blue numeric keypad** - Touch-friendly number buttons
  - **Clear/Backspace buttons** - Easy PIN correction
  - **Close button (×)** - Dismiss dialog without action
- Enter one of the following 4-digit codes:
  - **Default PIN: 1234**
  - **Any admin code** (sent from server)
- PIN is automatically validated when 4 digits are entered

#### Method 2: Settings Dialog
- Triple-click the logo to open admin PIN dialog
- Enter 4-digit admin PIN using the keypad
- Click "Disable Kiosk Mode" to turn off app pinning

### 5. PIN/Password Options
- **Master password: "0000"** - Always works as fallback (for admin settings)
- **Default PIN: "1234"** - Standard 4-digit PIN (for exit dialog)
- **Admin codes** - Dynamic codes sent from server via EventBus
- Admin codes are stored in preferences and updated automatically
- **PIN Entry Features**:
  - **Clean white background** with dark text for readability
  - **Blue number buttons** with white text for modern appearance
  - **Visual dot display** showing entered digits
  - **Touch-friendly numeric keypad** with blue buttons
  - **Clear and backspace functionality** for easy correction
  - **Close button** (×) in top-right corner to dismiss dialog
  - **Automatic validation** on 4-digit entry
  - **Error messages** for incorrect PINs
  - **Dynamic titles** - "Exit Kiosk Mode" or "Admin Settings"

### 6. Settings Features
- **Admin Authentication** - Password required to access settings
- **Kiosk Mode Toggle** - Easy enable/disable of app pinning
- **Logs Access** - View application logs and data
- **Secure Access** - All settings protected by admin password

## Technical Details

### Permissions Required
- `SYSTEM_ALERT_WINDOW` - For overlay permission (Android 6.0+)

### Android Version Support
- **Minimum**: Android 5.1 (API level 22) - `LOLLIPOP_MR1`
- **Recommended**: Android 6.0+ for full permission support
- **Tested**: Works on modern Android versions

### App Pinning API
- Uses `Activity.startLockTask()` to enable pinning
- Uses `Activity.stopLockTask()` to disable pinning
- Built-in Android security feature

## User Experience

### When Kiosk Mode is Active
- **Cannot switch apps** - Recent apps button is disabled
- **Cannot access home screen** - Home button is disabled
- **Cannot minimize app** - App stays in foreground
- **Back button shows exit dialog** - Password required to exit
- **Full screen experience** - No system UI visible
- **Settings access via logo** - Triple-click logo for admin settings

### Permission Flow
1. App requests overlay permission if needed
2. User grants permission in system settings
3. App automatically enables pinning
4. Toast message confirms pinning is active

### Exit Flow
1. User presses back button or triple-clicks logo
2. Password dialog appears
3. User enters valid password/code
4. App pinning is disabled
5. Normal app behavior resumes

## Security Features

### Password Validation
- **Multiple password options** for different access levels
- **Server-controlled admin codes** via EventBus
- **Automatic code updates** when received from server
- **Secure password input** with hidden characters

### App Protection
- **Prevents unauthorized access** to other apps
- **Blocks system navigation** gestures
- **Maintains app focus** at all times
- **Password-protected exit** only

## Advantages Over Kiosk Mode

### Simplicity
- **Built-in Android feature** - No complex device admin setup
- **Fewer permissions** required
- **More reliable** than custom kiosk implementations
- **Better system integration**

### Security
- **System-level protection** - Harder to bypass
- **No device admin required** - Simpler permission model
- **Built-in security** - Android handles the locking
- **Less attack surface** - Fewer custom components

### Compatibility
- **Wider device support** - Works on more Android versions
- **Better OEM compatibility** - Standard Android feature
- **Less device-specific issues** - Uses official APIs
- **Easier maintenance** - Less custom code

## Troubleshooting

### App Pinning Not Working
1. **Check Android version** - Requires Android 5.1+
2. **Grant overlay permission** - Go to Settings > Apps > Special Access
3. **Restart app** - Try closing and reopening
4. **Check logs** - Look for "App pinning" messages

### Permission Issues
1. **Go to Settings** > Apps > [Your App] > Permissions
2. **Enable "Display over other apps"**
3. **Restart the app** to retry pinning

### Exit Not Working
1. **Try different passwords** - 0000, 1234, or admin codes
2. **Check admin codes** - Verify codes are received from server
3. **Restart app** - If pinning gets stuck

## Support
For issues with app pinning functionality, check the Android logs for "MainActivity" tags and look for "App pinning" messages.
