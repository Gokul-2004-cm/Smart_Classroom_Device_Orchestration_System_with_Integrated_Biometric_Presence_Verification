package com.activeclassroom.app.utils;

import android.content.Context;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.util.Log;

public class WiFiHelper {

    private static final String TAG = "WiFiHelper";
    private final WifiManager wifiManager;

    public WiFiHelper(Context context) {
        wifiManager = (WifiManager) context
                .getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);
    }

    // ── Get current WiFi SSID ─────────────────────────────────
    public String getSSID() {
        try {
            if (wifiManager == null) return null;
            WifiInfo info = wifiManager.getConnectionInfo();
            if (info == null) return null;
            String ssid = info.getSSID();
            if (ssid == null) return null;
            ssid = ssid.replace("\"", "").trim();
            if (ssid.equals("<unknown ssid>")
                    || ssid.isEmpty()) return null;
            return ssid;
        } catch (Exception e) {
            Log.e(TAG, "getSSID error: " + e.getMessage());
            return null;
        }
    }

    // ── Get current WiFi BSSID (hardware MAC address) ─────────
    public String getBSSID() {
        try {
            if (wifiManager == null) return null;
            WifiInfo info = wifiManager.getConnectionInfo();
            if (info == null) return null;
            String bssid = info.getBSSID();
            if (bssid == null
                    || bssid.equals("02:00:00:00:00:00")) return null;
            return bssid.toLowerCase().trim();
        } catch (Exception e) {
            Log.e(TAG, "getBSSID error: " + e.getMessage());
            return null;
        }
    }

    // ── Get signal strength ───────────────────────────────────
    public int getRssi() {
        try {
            if (wifiManager == null) return -100;
            WifiInfo info = wifiManager.getConnectionInfo();
            if (info == null) return -100;
            return info.getRssi();
        } catch (Exception e) {
            return -100;
        }
    }

    // ── Validate student WiFi against professor WiFi ──────────
    // Both SSID AND BSSID must match
    public boolean validateWithProfessor(
            String profSSID, String profBSSID) {
        String mySSID  = getSSID();
        String myBSSID = getBSSID();

        Log.d(TAG, "My SSID: " + mySSID + " | Prof SSID: " + profSSID);
        Log.d(TAG, "My BSSID: " + myBSSID + " | Prof BSSID: " + profBSSID);

        if (mySSID == null || myBSSID == null) {
            Log.d(TAG, "❌ Cannot read WiFi info");
            return false;
        }
        if (profSSID == null || profBSSID == null) {
            Log.d(TAG, "❌ Professor WiFi info missing");
            return false;
        }

        boolean ssidMatch  = mySSID.equalsIgnoreCase(profSSID.trim());
        boolean bssidMatch = myBSSID.equalsIgnoreCase(
                profBSSID.trim().toLowerCase());

        Log.d(TAG, "SSID match: " + ssidMatch
                + " | BSSID match: " + bssidMatch);
        return ssidMatch && bssidMatch;
    }

    // ── DEMO MODE — always returns true for emulator testing ──
    public boolean isConnectedToProfessorHotspotDEMO() {
        Log.d(TAG, "⚠️ DEMO MODE — WiFi check bypassed");
        return true;
    }

    // ── Full status string for debugging ──────────────────────
    public String getWiFiStatus() {
        return "SSID: " + getSSID()
                + " | BSSID: " + getBSSID()
                + " | RSSI: " + getRssi() + "dBm";
    }
}