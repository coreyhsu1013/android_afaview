package com.icatchinc.dvr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.Set;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SiteManagerTest {

    private SiteManager sm;

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        // Clear the prefs so each test starts fresh
        ctx.getSharedPreferences("site_manager", Context.MODE_PRIVATE).edit().clear().commit();
        sm = new SiteManager(ctx);
    }

    // ---- Site CRUD ----

    @Test
    public void getSites_empty_initially() {
        assertTrue(sm.getSites().isEmpty());
    }

    @Test
    public void addSite_assignsIncrementingIds() {
        SiteManager.Site a = sm.addSite("總店");
        SiteManager.Site b = sm.addSite("分店A");
        SiteManager.Site c = sm.addSite("分店B");

        assertEquals(1, a.id);
        assertEquals(2, b.id);
        assertEquals(3, c.id);
        assertEquals("總店", a.name);
    }

    @Test
    public void addSite_persistsAcrossInstances() {
        sm.addSite("總店");
        sm.addSite("分店A");

        SiteManager sm2 = new SiteManager(ApplicationProvider.getApplicationContext());
        List<SiteManager.Site> sites = sm2.getSites();
        assertEquals(2, sites.size());
        assertEquals("總店", sites.get(0).name);
        assertEquals("分店A", sites.get(1).name);
    }

    @Test
    public void addSite_keepsIdsUniqueAfterDelete() {
        SiteManager.Site a = sm.addSite("A");   // id 1
        SiteManager.Site b = sm.addSite("B");   // id 2
        sm.deleteSite(a.id);
        SiteManager.Site c = sm.addSite("C");   // should be 3, not 2

        assertEquals(3, c.id);
        assertNotEquals(b.id, c.id);
    }

    @Test
    public void renameSite_updatesNameKeepsId() {
        SiteManager.Site a = sm.addSite("old");
        sm.renameSite(a.id, "new");

        List<SiteManager.Site> sites = sm.getSites();
        assertEquals(1, sites.size());
        assertEquals(a.id, sites.get(0).id);
        assertEquals("new", sites.get(0).name);
    }

    @Test
    public void renameSite_unknownId_noop() {
        sm.addSite("keep");
        sm.renameSite(999, "changed");
        assertEquals("keep", sm.getSites().get(0).name);
    }

    @Test
    public void deleteSite_removesFromList() {
        SiteManager.Site a = sm.addSite("A");
        SiteManager.Site b = sm.addSite("B");
        sm.deleteSite(a.id);

        List<SiteManager.Site> sites = sm.getSites();
        assertEquals(1, sites.size());
        assertEquals(b.id, sites.get(0).id);
    }

    // ---- Device-Site assignment ----

    @Test
    public void getDeviceSiteId_unassignedByDefault() {
        assertEquals(SiteManager.UNASSIGNED, sm.getDeviceSiteId(42L));
    }

    @Test
    public void assignDeviceToSite_readBack() {
        SiteManager.Site a = sm.addSite("總店");
        sm.assignDeviceToSite(42L, a.id);
        assertEquals(a.id, sm.getDeviceSiteId(42L));
    }

    @Test
    public void assignDeviceToSite_overwrite() {
        SiteManager.Site a = sm.addSite("A");
        SiteManager.Site b = sm.addSite("B");
        sm.assignDeviceToSite(42L, a.id);
        sm.assignDeviceToSite(42L, b.id);
        assertEquals(b.id, sm.getDeviceSiteId(42L));
    }

    @Test
    public void assignDeviceToSite_unassignedValue() {
        SiteManager.Site a = sm.addSite("A");
        sm.assignDeviceToSite(42L, a.id);
        sm.assignDeviceToSite(42L, SiteManager.UNASSIGNED);
        assertEquals(SiteManager.UNASSIGNED, sm.getDeviceSiteId(42L));
    }

    @Test
    public void getDeviceIdsForSite_returnsOnlyMatching() {
        SiteManager.Site a = sm.addSite("A");
        SiteManager.Site b = sm.addSite("B");
        sm.assignDeviceToSite(1L, a.id);
        sm.assignDeviceToSite(2L, a.id);
        sm.assignDeviceToSite(3L, b.id);

        Set<Long> inA = sm.getDeviceIdsForSite(a.id);
        Set<Long> inB = sm.getDeviceIdsForSite(b.id);

        assertEquals(2, inA.size());
        assertTrue(inA.contains(1L));
        assertTrue(inA.contains(2L));
        assertEquals(1, inB.size());
        assertTrue(inB.contains(3L));
    }

    @Test
    public void deleteSite_unassignsItsDevices() {
        SiteManager.Site a = sm.addSite("A");
        SiteManager.Site b = sm.addSite("B");
        sm.assignDeviceToSite(1L, a.id);
        sm.assignDeviceToSite(2L, a.id);
        sm.assignDeviceToSite(3L, b.id);

        sm.deleteSite(a.id);

        assertEquals(SiteManager.UNASSIGNED, sm.getDeviceSiteId(1L));
        assertEquals(SiteManager.UNASSIGNED, sm.getDeviceSiteId(2L));
        // Devices in other sites preserved
        assertEquals(b.id, sm.getDeviceSiteId(3L));
    }

    // ---- Last site memory ----

    @Test
    public void lastSiteId_defaultsToAll() {
        assertEquals(SiteManager.ALL_SITES, sm.getLastSiteId());
    }

    @Test
    public void lastSiteId_roundTrip() {
        sm.setLastSiteId(7);
        assertEquals(7, sm.getLastSiteId());
    }

    @Test
    public void constants_distinct() {
        assertNotEquals(SiteManager.ALL_SITES, SiteManager.UNASSIGNED);
    }

    // ---- shouldShowDevice (Phase 3 filter predicate) ----

    @Test
    public void shouldShowDevice_allSites_alwaysVisible() {
        assertTrue(sm.shouldShowDevice(1L, SiteManager.ALL_SITES));
        assertTrue(sm.shouldShowDevice(999L, SiteManager.ALL_SITES));
    }

    @Test
    public void shouldShowDevice_unassignedFilter_showsOnlyUnassigned() {
        SiteManager.Site a = sm.addSite("A");
        sm.assignDeviceToSite(1L, a.id);
        // Device 2 has no assignment

        assertFalse(sm.shouldShowDevice(1L, SiteManager.UNASSIGNED));
        assertTrue(sm.shouldShowDevice(2L, SiteManager.UNASSIGNED));
    }

    @Test
    public void shouldShowDevice_specificSite_showsOnlyThatSite() {
        SiteManager.Site a = sm.addSite("A");
        SiteManager.Site b = sm.addSite("B");
        sm.assignDeviceToSite(1L, a.id);
        sm.assignDeviceToSite(2L, b.id);
        // Device 3 unassigned

        assertTrue(sm.shouldShowDevice(1L, a.id));
        assertFalse(sm.shouldShowDevice(2L, a.id));
        assertFalse(sm.shouldShowDevice(3L, a.id));

        assertFalse(sm.shouldShowDevice(1L, b.id));
        assertTrue(sm.shouldShowDevice(2L, b.id));
    }

    @Test
    public void addSite_emptyNameAllowed() {
        // Current contract: no validation in model layer, UI is responsible
        SiteManager.Site s = sm.addSite("");
        assertEquals("", s.name);
        assertFalse(sm.getSites().isEmpty());
    }

    // ---- deleteSite + lastSiteId interaction ----

    @Test
    public void deleteSite_resetsLastSiteIfItPointedAtDeleted() {
        SiteManager.Site a = sm.addSite("A");
        sm.setLastSiteId(a.id);
        assertEquals(a.id, sm.getLastSiteId());

        sm.deleteSite(a.id);

        // Otherwise the user would be filtering by a non-existent site → empty list
        assertEquals(SiteManager.ALL_SITES, sm.getLastSiteId());
    }

    @Test
    public void deleteSite_doesNotTouchLastSiteForOtherSite() {
        SiteManager.Site a = sm.addSite("A");
        SiteManager.Site b = sm.addSite("B");
        sm.setLastSiteId(b.id);

        sm.deleteSite(a.id);

        assertEquals(b.id, sm.getLastSiteId());
    }

    @Test
    public void deleteSite_whileFilteringAllSites_keepsAllSites() {
        SiteManager.Site a = sm.addSite("A");
        sm.setLastSiteId(SiteManager.ALL_SITES);
        sm.deleteSite(a.id);
        assertEquals(SiteManager.ALL_SITES, sm.getLastSiteId());
    }

    // ---- defensive parsing ----

    @Test
    public void getSites_corruptJson_returnsEmpty() {
        ApplicationProvider.getApplicationContext()
                .getSharedPreferences("site_manager", Context.MODE_PRIVATE)
                .edit().putString("sites_json", "not json [[}").commit();
        SiteManager fresh = new SiteManager(ApplicationProvider.getApplicationContext());
        assertTrue(fresh.getSites().isEmpty());
    }

    @Test
    public void getDeviceSiteId_corruptMapping_treatedAsUnassigned() {
        ApplicationProvider.getApplicationContext()
                .getSharedPreferences("site_manager", Context.MODE_PRIVATE)
                .edit().putString("device_sites_json", "garbage").commit();
        SiteManager fresh = new SiteManager(ApplicationProvider.getApplicationContext());
        assertEquals(SiteManager.UNASSIGNED, fresh.getDeviceSiteId(42L));
    }

    // ---- assignDeviceToSite to non-existent siteId ----

    @Test
    public void assignDeviceToSite_nonExistentSite_pinsCurrentBehaviour() {
        // No validation: a bad caller can write a dangling assignment.
        // The UI layer is responsible for only feeding valid site ids.
        sm.assignDeviceToSite(42L, 999);
        assertEquals(999, sm.getDeviceSiteId(42L));
        // shouldShowDevice still honours the (broken) mapping
        assertTrue(sm.shouldShowDevice(42L, 999));
    }

    @Test
    public void getDeviceIdsForSite_unknownSite_returnsEmpty() {
        sm.assignDeviceToSite(1L, 1);
        assertTrue(sm.getDeviceIdsForSite(999).isEmpty());
    }
}
