package com.icatchinc.dvr.playback;

import static org.junit.Assert.assertEquals;

import com.icatchinc.dvr.SiteManager;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SiteLabelTest {

    private static List<SiteManager.Site> sites(SiteManager.Site... s) {
        return new ArrayList<>(Arrays.asList(s));
    }

    @Test
    public void unassigned_returnsPlainName() {
        assertEquals("Cam1", SiteLabel.format("Cam1", SiteManager.UNASSIGNED,
                sites(new SiteManager.Site(1, "Store"))));
    }

    @Test
    public void assigned_appendsBracketedSiteName() {
        assertEquals("Cam1  [Store]", SiteLabel.format("Cam1", 1,
                sites(new SiteManager.Site(1, "Store"))));
    }

    @Test
    public void picksMatchingSiteAmongMany() {
        assertEquals("Cam1  [Branch B]", SiteLabel.format("Cam1", 2,
                sites(new SiteManager.Site(1, "Branch A"),
                        new SiteManager.Site(2, "Branch B"),
                        new SiteManager.Site(3, "Branch C"))));
    }

    @Test
    public void unknownSiteId_fallsBackToPlainName() {
        assertEquals("Cam1", SiteLabel.format("Cam1", 999,
                sites(new SiteManager.Site(1, "Store"))));
    }

    @Test
    public void emptySitesList_fallsBackToPlainName() {
        assertEquals("Cam1", SiteLabel.format("Cam1", 5, Collections.emptyList()));
    }

    @Test
    public void nullSitesList_fallsBackToPlainName() {
        assertEquals("Cam1", SiteLabel.format("Cam1", 5, null));
    }

    @Test
    public void chineseSiteName() {
        assertEquals("Cam1  [總店]", SiteLabel.format("Cam1", 1,
                sites(new SiteManager.Site(1, "總店"))));
    }
}
