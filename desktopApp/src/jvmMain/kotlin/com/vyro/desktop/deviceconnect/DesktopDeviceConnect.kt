package com.vyro.desktop.deviceconnect

import com.vyro.shared.deviceconnect.DeviceConnectDeviceType
import com.vyro.shared.deviceconnect.DeviceConnectManager

object DesktopDeviceConnect {
    val manager = DeviceConnectManager(localDeviceType = DeviceConnectDeviceType.DESKTOP)
}
