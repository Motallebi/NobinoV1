package com.smcdeveloper.nobinoapp.data.model.prducts


import com.google.gson.annotations.SerializedName

data class UserViokationResponse(
    @SerializedName("data")
    val violatedata: Data?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("status")
    val status: Int?,
    @SerializedName("success")
    val success: Boolean?,
    @SerializedName("timestamp")
    val timestamp: Long?
) {
    data class Data(
        @SerializedName("contentId")
        val contentId: String?,
        @SerializedName("createdAt")
        val createdAt: Long?,
        @SerializedName("id")
        val id: Int?,
        @SerializedName("reason")
        val reason: String?,
        @SerializedName("type")
        val type: String?,
        @SerializedName("user")
        val user: User?
    ) {
        data class User(
            @SerializedName("email")
            val email: String?,
            @SerializedName("firstName")
            val firstName: String?,
            @SerializedName("id")
            val id: Int?,
            @SerializedName("lastName")
            val lastName: String?,
            @SerializedName("mobile")
            val mobile: String?,
            @SerializedName("username")
            val username: String?
        )
    }
}