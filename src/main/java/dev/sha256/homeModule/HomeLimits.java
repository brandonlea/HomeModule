package dev.sha256.homeModule;

import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

public final class HomeLimits {

    public static final int UNLIMITED = Integer.MAX_VALUE;
    private static final String PREFIX = "homes.limit.";

    private HomeLimits() {
    }

    public static int of(Player player, int defaultLimit) {
        if (player.hasPermission(PREFIX + "unlimited")) {
            return UNLIMITED;
        }
        List<String> granted = player.getEffectivePermissions().stream()
                .filter(PermissionAttachmentInfo::getValue)
                .map(PermissionAttachmentInfo::getPermission)
                .toList();
        return highest(granted, defaultLimit);
    }

    static int highest(Collection<String> permissions, int defaultLimit) {
        int best = -1;
        for (String permission : permissions) {
            String lower = permission.toLowerCase(Locale.ROOT);
            if (!lower.startsWith(PREFIX)) {
                continue;
            }
            try {
                best = Math.max(best, Integer.parseInt(lower.substring(PREFIX.length())));
            } catch (NumberFormatException ignored) {
            }
        }
        return best >= 0 ? best : defaultLimit;
    }
}
