package com.smcdeveloper.nobinoapp.data.model.payment

import com.google.gson.annotations.SerializedName

data class PaymentRequest(

@SerializedName("discount")
val discount: Discount?=null,
@SerializedName("initiator")
val initiator: String="ANDROID",


@SerializedName("plan")
val plan: Plan?
)

{
    data class Discount(
        @SerializedName("code")
        val code: String?=null
    )

    data class Plan(
        @SerializedName("id")
        val id: Int?
    )
}
data class PaymentRequestWithoutDiscount(


    @SerializedName("initiator")
    val initiator: String="ANDROID",


    @SerializedName("plan")
    val plan: PaymentRequest.Plan?
)

{


}




