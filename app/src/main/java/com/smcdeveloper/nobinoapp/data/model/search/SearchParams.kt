package com.smcdeveloper.nobinoapp.data.model.search

data class SearchParams(

    val query: String = "",
    val tag: String = "",
    val category: List<String> = emptyList(),
    val countries: String = "",
    val persons:String="",
    val sounds:String="",
    val subtitle:String="",
    val startYear: Int? = null,
    val endYear: Int? = null,







)
