package io.github.sgh1101.wifiscan.wifi

import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.provider.Settings

/** 폰의 와이파이가 켜져 있는지 (모르면 true) */
fun Context.isWifiEnabled(): Boolean =
    getSystemService(WifiManager::class.java)?.isWifiEnabled ?: true

/** 와이파이를 켤 수 있는 시스템 패널 */
fun wifiPanelIntent(): Intent = Intent(Settings.Panel.ACTION_WIFI)
