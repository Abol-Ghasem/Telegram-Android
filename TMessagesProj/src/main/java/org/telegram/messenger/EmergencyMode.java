package org.telegram.messenger;

/**
 * Ultra Emergency Mode — user-controlled kill-switches for expensive data paths.
 * Follows the same static-flag + lazy preference pattern as {@link LiteMode}.
 */
public class EmergencyMode {

    /**
     * When set, the client must not request or display profile photos (avatars)
     * from the network or local storage; letter avatars are shown instead.
     */
    public static final int FLAG_DISABLE_PROFILE_PHOTOS = 1;

    private static int flags;
    private static boolean loaded;

    private static void loadPreference() {
        if (loaded) {
            return;
        }
        loaded = true;
        flags = MessagesController.getGlobalMainSettings().getInt("emergencyMode", 0);
    }

    public static boolean isEnabled(int flag) {
        if (!loaded) {
            loadPreference();
        }
        return (flags & flag) != 0;
    }

    public static void setEnabled(int flag, boolean value) {
        if (!loaded) {
            loadPreference();
        }
        if (value) {
            flags |= flag;
        } else {
            flags &= ~flag;
        }
        MessagesController.getGlobalMainSettings().edit().putInt("emergencyMode", flags).apply();
    }
}
