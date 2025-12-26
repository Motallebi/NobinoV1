package com.smcdeveloper.nobinoapp.data.model.home

sealed interface HomeScreenSection {
    val id: String

    // Type 1: The main banner slider at the top.
    data class MainBanner(
        override val id: String = "main_banner_slider"
    ) : HomeScreenSection

    // Type 2: A standard, dynamically loaded movie row with a shimmer effect.
    data class MovieRow(
        override val id: String, // e.g., the section ID like "3"
        val tagId: Int
    ) : HomeScreenSection

    // Type 3: A special, static image banner that appears between rows.
    data class StaticBanner(
        override val id: String, // e.g., "delimiter_1"
        val delimiterId: Int
    ) : HomeScreenSection

    data class SpecialSeriesSection(
        override val id: String,
        val seriesId: Int

    ): HomeScreenSection



}