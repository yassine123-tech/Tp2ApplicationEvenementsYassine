package com.example.tp2applicationevenementsyassine.data

import com.google.gson.annotations.SerializedName

data class ReponseTicketMaster(
    @SerializedName("_embedded")
    val embedded: EvenementsEmbedded?,

    val page: PageInformation?
)

data class EvenementsEmbedded(
    val events: List<EvenementApi>?
)

data class PageInformation(
    val size: Int?,
    val totalElements: Int?,
    val totalPages: Int?,
    val number: Int?
)

data class EvenementApi(
    val id: String?,
    val name: String?,
    val url: String?,
    val dates: DatesApi?,
    val images: List<ImageApi>?,
    val classifications: List<ClassificationApi>?,
    val priceRanges: List<PriceRangeApi>?,
    val info: String?,
    val pleaseNote: String?,
    val sales: SalesApi?,

    @SerializedName("_embedded")
    val embedded: LieuxEmbedded?
)

data class DatesApi(
    val start: DateStartApi?,
    val status: StatusApi?
)

data class DateStartApi(
    val localDate: String?,
    val localTime: String?,
    val dateTime: String?
)

data class StatusApi(
    val code: String?
)

data class ImageApi(
    val url: String?,
    val width: Int?,
    val height: Int?
)

data class ClassificationApi(
    val segment: SegmentApi?,
    val genre: GenreApi?,
    val family: FamilyApi?
)

data class SegmentApi(val name: String?)
data class GenreApi(val name: String?)
data class FamilyApi(val name: String?)

data class PriceRangeApi(
    val type: String?,
    val currency: String?,
    val min: Double?,
    val max: Double?
)

data class LieuxEmbedded(
    val venues: List<VenueApi>?
)

data class VenueApi(
    val name: String?,
    val address: AddressApi?,
    val city: CityApi?,
    val country: CountryApi?
)

data class AddressApi(val line1: String?)
data class CityApi(val name: String?)

data class CountryApi(
    val name: String?,
    val countryCode: String?
)

data class SalesApi(
    val public: PublicSalesApi?
)

data class PublicSalesApi(
    val startDateTime: String?,
    val endDateTime: String?
)