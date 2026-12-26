package com.tdth.spectrum

import com.google.gson.annotations.SerializedName

data class SpectrumResponse(
    val parameters: SeismicParameters,
    val spectrum: List<SpectrumPoint>
)

data class SeismicParameters(
    @SerializedName("Ss") val ss: Double,
    @SerializedName("S1") val s1: Double,
    @SerializedName("PGA") val pga: Double,
    @SerializedName("PGV") val pgv: Double,
    @SerializedName("Fs") val fs: Double,
    @SerializedName("F1") val f1: Double,
    @SerializedName("SDs") val sds: Double,
    @SerializedName("SD1") val sd1: Double,
    @SerializedName("TA") val ta: Double,
    @SerializedName("TB") val tb: Double,
    @SerializedName("TL") val tl: Double
)

data class SpectrumPoint(
    @SerializedName("T") val t: Double,
    @SerializedName("Sa") val sa: Double
)
