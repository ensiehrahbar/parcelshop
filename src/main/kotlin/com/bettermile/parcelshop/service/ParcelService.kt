package com.bettermile.parcelshop.service

import com.bettermile.parcelshop.dto.PagedResponse
import com.bettermile.parcelshop.dto.ParcelResponse
import com.bettermile.parcelshop.exception.InvalidDateFormatException
import com.bettermile.parcelshop.model.DeliveryState
import com.bettermile.parcelshop.repository.ParcelRepository
import com.bettermile.parcelshop.util.ApplicationLogger
import com.bettermile.parcelshop.util.DateTimeUtil
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
class ParcelService(
    private val parcelRepository: ParcelRepository
) {

    companion object {
        const val MAX_PAGE_SIZE = 100
        const val DEFAULT_PAGE_SIZE = 20
    }

    fun findParcelsOutForDeliveryByDate(
        deliveryDate: String,
        page: Int,
        size: Int
    ): PagedResponse<ParcelResponse> {
        validateDateFormat(deliveryDate)

        val validatedPage = maxOf(0, page)
        val validatedSize = size.coerceIn(1, MAX_PAGE_SIZE)

        ApplicationLogger.info(
            "Fetching OUT_FOR_DELIVERY parcels",
            mapOf(
                "deliveryDate" to deliveryDate,
                "page" to validatedPage,
                "size" to validatedSize
            )
        )

        val pageable = PageRequest.of(validatedPage, validatedSize)
        val parcelPage = parcelRepository.findAllByDeliveryStateAndDeliveryDate(
            deliveryState = DeliveryState.OUT_FOR_DELIVERY,
            deliveryDate = deliveryDate,
            pageable = pageable
        )

        return PagedResponse(
            content = parcelPage.content.map { ParcelResponse.from(it) },
            page = parcelPage.number,
            size = parcelPage.size,
            totalElements = parcelPage.totalElements,
            totalPages = parcelPage.totalPages
        )
    }

    private fun validateDateFormat(date: String) {
        DateTimeUtil.getFormattedDate(date).getOrElse {
            throw InvalidDateFormatException(
                "Invalid date format: '$date'. Expected format: YYYYMMDD"
            )
        }
    }
}
