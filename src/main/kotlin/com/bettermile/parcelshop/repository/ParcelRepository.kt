package com.bettermile.parcelshop.repository

import com.bettermile.parcelshop.model.DeliveryState
import com.bettermile.parcelshop.model.Parcel
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository

@Repository
interface ParcelRepository : CrudRepository<Parcel, Long> {
    override fun findAll(): List<Parcel>
    fun findAllByParcelNumber(parcelNumber: String): List<Parcel>
    fun findAllByDeliveryStateAndDeliveryDate(
        deliveryState: DeliveryState,
        deliveryDate: String,
        pageable: Pageable
    ): Page<Parcel>
}
