package com.example.seichilogapp.ui.common

import androidx.annotation.DrawableRes
import com.example.seichilogapp.R

object RegionBannerHelper {

    data class RegionStyle(
        @DrawableRes val bannerRes: Int,
        val code: String,
        val subtitle: String
    )

    fun styleFor(region: String): RegionStyle = when (region) {
        "도쿄" -> RegionStyle(
            bannerRes = R.drawable.bg_banner_tokyo,
            code = "TOKYO",
            subtitle = "도쿄 지역 성지"
        )
        "간사이" -> RegionStyle(
            bannerRes = R.drawable.bg_banner_kansai,
            code = "KANSAI",
            subtitle = "교토 · 오사카 권역"
        )
        else -> RegionStyle(
            bannerRes = R.drawable.bg_banner_etc,
            code = "REGIONAL",
            subtitle = "기타 지역 성지"
        )
    }
}