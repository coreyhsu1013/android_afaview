package com.icatchinc.dvr;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Phase 3: Multi-site (location) management.
 * Stores site definitions and device-to-site assignments in SharedPreferences as JSON.
 * No database schema changes needed.
 */
public class SiteManager {
    private static final String PREFS_NAME = "site_manager";
    private static final String KEY_SITES = "sites_json";
    private static final String KEY_DEVICE_SITES = "device_sites_json";
    private static final String KEY_LAST_SITE = "last_site_id";

    public static final int ALL_SITES = -1;
    public static final int UNASSIGNED = 0;

    private final SharedPreferences prefs;

    public SiteManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // ---- Site CRUD ----

    public List<Site> getSites() {
        List<Site> sites = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_SITES, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                sites.add(new Site(obj.getInt("id"), obj.getString("name")));
            }
        } catch (JSONException ignored) {}
        return sites;
    }

    public Site addSite(String name) {
        List<Site> sites = getSites();
        int maxId = 0;
        for (Site s : sites) {
            if (s.id > maxId) maxId = s.id;
        }
        Site newSite = new Site(maxId + 1, name);
        sites.add(newSite);
        saveSites(sites);
        return newSite;
    }

    public void renameSite(int siteId, String newName) {
        List<Site> sites = getSites();
        for (Site s : sites) {
            if (s.id == siteId) {
                s.name = newName;
                break;
            }
        }
        saveSites(sites);
    }

    public void deleteSite(int siteId) {
        List<Site> sites = getSites();
        sites.removeIf(s -> s.id == siteId);
        saveSites(sites);

        // Unassign all devices from this site
        JSONObject mapping = getDeviceSiteMapping();
        JSONObject newMapping = new JSONObject();
        try {
            java.util.Iterator<String> keys = mapping.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                if (mapping.getInt(key) != siteId) {
                    newMapping.put(key, mapping.getInt(key));
                }
            }
        } catch (JSONException ignored) {}
        prefs.edit().putString(KEY_DEVICE_SITES, newMapping.toString()).apply();

        // If the deleted site was the active filter, fall back to ALL_SITES
        // so the user doesn't end up staring at an empty list.
        if (prefs.getInt(KEY_LAST_SITE, ALL_SITES) == siteId) {
            prefs.edit().putInt(KEY_LAST_SITE, ALL_SITES).apply();
        }
    }

    private void saveSites(List<Site> sites) {
        JSONArray arr = new JSONArray();
        for (Site s : sites) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("id", s.id);
                obj.put("name", s.name);
                arr.put(obj);
            } catch (JSONException ignored) {}
        }
        prefs.edit().putString(KEY_SITES, arr.toString()).apply();
    }

    // ---- Device-Site Assignment ----

    public void assignDeviceToSite(long dvrId, int siteId) {
        JSONObject mapping = getDeviceSiteMapping();
        try {
            mapping.put(String.valueOf(dvrId), siteId);
        } catch (JSONException ignored) {}
        prefs.edit().putString(KEY_DEVICE_SITES, mapping.toString()).apply();
    }

    public int getDeviceSiteId(long dvrId) {
        JSONObject mapping = getDeviceSiteMapping();
        return mapping.optInt(String.valueOf(dvrId), UNASSIGNED);
    }

    public Set<Long> getDeviceIdsForSite(int siteId) {
        Set<Long> ids = new HashSet<>();
        JSONObject mapping = getDeviceSiteMapping();
        java.util.Iterator<String> keys = mapping.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            try {
                if (mapping.getInt(key) == siteId) {
                    ids.add(Long.parseLong(key));
                }
            } catch (JSONException | NumberFormatException ignored) {}
        }
        return ids;
    }

    /**
     * Returns true if the device should be visible given the current site filter.
     * - ALL_SITES: always visible
     * - UNASSIGNED: visible only when device has no assigned site
     * - specific site id: visible only when device is in that site
     */
    public boolean shouldShowDevice(long dvrId, int siteFilter) {
        if (siteFilter == ALL_SITES) return true;
        int deviceSiteId = getDeviceSiteId(dvrId);
        if (siteFilter == UNASSIGNED) return deviceSiteId == UNASSIGNED;
        return deviceSiteId == siteFilter;
    }

    private JSONObject getDeviceSiteMapping() {
        try {
            return new JSONObject(prefs.getString(KEY_DEVICE_SITES, "{}"));
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    // ---- Last Site Memory ----

    public void setLastSiteId(int siteId) {
        prefs.edit().putInt(KEY_LAST_SITE, siteId).apply();
    }

    public int getLastSiteId() {
        return prefs.getInt(KEY_LAST_SITE, ALL_SITES);
    }

    // ---- Model ----

    public static class Site {
        public int id;
        public String name;

        public Site(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
