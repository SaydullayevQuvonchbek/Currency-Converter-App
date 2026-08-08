package uz.cbu.converter.data.model

import com.google.gson.annotations.SerializedName

data class Currency(
    @SerializedName("id") val id: Int,
    @SerializedName("Code") val Code: String,
    @SerializedName("Ccy") val Ccy: String,
    @SerializedName("CcyNm_RU") val CcyNm_RU: String,
    @SerializedName("CcyNm_UZ") val CcyNm_UZ: String,
    @SerializedName("CcyNm_UZC") val CcyNm_UZC: String,
    @SerializedName("CcyNm_EN") val CcyNm_EN: String,
    @SerializedName("Nominal") val Nominal: String,
    @SerializedName("Rate") val Rate: String,
    @SerializedName("Diff") val Diff: String,
    @SerializedName("Date") val Date: String
)
