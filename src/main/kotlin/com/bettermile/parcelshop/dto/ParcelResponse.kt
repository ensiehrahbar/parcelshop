package com.bettermile.parcelshop.dto

import com.bettermile.parcelshop.model.Address
import com.bettermile.parcelshop.model.DeliveryState
import com.bettermile.parcelshop.model.Parcel

data class ParcelResponse(
    val id: Long,
    val parcelNumber: String,
    val deliveryDate: String,
    val deliveryState: DeliveryState,
    val address: AddressResponse
) {
    companion object {
        fun from(parcel: Parcel): ParcelResponse = ParcelResponse(
            id = parcel.id,
            parcelNumber = parcel.parcelNumber,
            deliveryDate = parcel.deliveryDate,
            deliveryState = parcel.deliveryState,
            address = AddressResponse.from(parcel.address)
        )
    }
}

data class AddressResponse(
    val street: String,
    val zip: String,
    val number: String,
    val consignee: String
) {
    companion object {
        fun from(address: Address): AddressResponse = AddressResponse(
            street = address.street,
            zip = address.zip,
            number = address.number,
            consignee = address.consignee
        )
    }
}

data class PagedResponse<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)
