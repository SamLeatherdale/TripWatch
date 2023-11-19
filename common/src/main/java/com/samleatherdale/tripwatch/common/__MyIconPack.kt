package com.samleatherdale.tripwatch.common

import androidx.compose.ui.graphics.vector.ImageVector
import com.samleatherdale.tripwatch.common.myiconpack.*
import kotlin.collections.List as ____KtList

public object MyIconPack

private var __AllIcons: ____KtList<ImageVector>? = null

public val MyIconPack.AllIcons: ____KtList<ImageVector>
    get() {
        if (__AllIcons != null) {
            return __AllIcons!!
        }
        __AllIcons = listOf(
            Accessible,
            Alarm,
            AlarmOff,
            ApkInstall,
            AppIcon,
            ArriveLocation,
            ArrowDown,
            Block,
            Browser,
            Change,
            ChevronRight,
            CloudDownload,
            CloudOff,
            Commute,
            CompareArrowsVert,
            CreditCard,
            Directions,
            DirectionsOff,
            Download,
            Error,
            Group,
            GroupOff,
            Groups,
            Help,
            History,
            HourglassEmpty,
            Info,
            LineEnd,
            LineStart,
            ListCheck,
            ListCross,
            ListGo,
            LocationOff,
            NoRealtime,
            NoSignal,
            NotAccessible,
            OutlinedStar,
            Payments,
            Person,
            PinLocation,
            PlatformSign,
            QrCodeScanner,
            Question,
            Route,
            Schedule,
            Shop,
            Timelapse,
            Timer,
            Train,
            Transfer,
            TripTime,
            Visibility,
            VisibilityOff,
            Walk,
            Warning,
            Watch,
            WatchOff
        )
        return __AllIcons!!
    }
