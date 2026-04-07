package com.icatchinc.dvr.playback;

import com.icatchinc.dvr.SiteManager;

import java.util.List;

/**
 * Pure helper for the device-row label rendering. Returns either
 * "name" or "name  [siteName]" based on the device's site assignment,
 * matching DvrAdapter's contract.
 */
public final class SiteLabel {

    private SiteLabel() {}

    public static String format(String userName, int siteId, List<SiteManager.Site> sites) {
        if (siteId == SiteManager.UNASSIGNED || sites == null) {
            return userName;
        }
        for (SiteManager.Site s : sites) {
            if (s.id == siteId) {
                return userName + "  [" + s.name + "]";
            }
        }
        // siteId references a deleted/unknown site → fall back to plain name
        return userName;
    }
}
