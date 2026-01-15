package com.bettermile.parcelshop.repository

import com.bettermile.parcelshop.model.Address
import com.bettermile.parcelshop.model.DeliveryState
import com.bettermile.parcelshop.model.Parcel
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.junit.jupiter.SpringExtension

@ExtendWith(SpringExtension::class)
@SpringBootTest
internal class ParcelRepositoryTest(@Autowired private val parcelRepository: ParcelRepository) {
    @BeforeEach
    fun cleanup() {
        parcelRepository.deleteAll()
    }

    @Test
    fun testCreateParcel() {
        parcelRepository.save(
            Parcel(
                address = createDefaultAddress(),
                parcelNumber = "1000",
                deliveryDate = "20200421",
                deliveryState = DeliveryState.OUT_FOR_DELIVERY
            )
        )
        val parcels = parcelRepository.findAll()
        Assertions.assertEquals(1, parcels.size)
    }

    @Test
    fun testFindAllByParcelNumber() {
        parcelRepository.save(
            Parcel(
                address = createDefaultAddress(),
                parcelNumber = "1000",
                deliveryDate = "20250421",
                deliveryState = DeliveryState.OUT_FOR_DELIVERY
            )
        )
        parcelRepository.save(
            Parcel(
                address = createDefaultAddress(),
                parcelNumber = "2000",
                deliveryDate = "20250421",
                deliveryState = DeliveryState.OUT_FOR_DELIVERY
            )
        )
        val parcels = parcelRepository.findAllByParcelNumber("2000")
        Assertions.assertEquals(1, parcels.size)
    }

    @Test
    fun testFindAllByDeliveryStateAndDeliveryDate() {
        val targetDate = "20260114"
        val otherDate = "20260115"

        // Parcel 1: OUT_FOR_DELIVERY on target date (should be returned)
        parcelRepository.save(
            Parcel(
                address = createDefaultAddress(),
                parcelNumber = "1001",
                deliveryDate = targetDate,
                deliveryState = DeliveryState.OUT_FOR_DELIVERY
            )
        )

        // Parcel 2: OUT_FOR_DELIVERY on target date (should be returned)
        parcelRepository.save(
            Parcel(
                address = createDefaultAddress(),
                parcelNumber = "1002",
                deliveryDate = targetDate,
                deliveryState = DeliveryState.OUT_FOR_DELIVERY
            )
        )

        // Parcel 3: DELIVERED on target date (should NOT be returned)
        parcelRepository.save(
            Parcel(
                address = createDefaultAddress(),
                parcelNumber = "1003",
                deliveryDate = targetDate,
                deliveryState = DeliveryState.DELIVERED
            )
        )

        // Parcel 4: OUT_FOR_DELIVERY on different date (should NOT be returned)
        parcelRepository.save(
            Parcel(
                address = createDefaultAddress(),
                parcelNumber = "1004",
                deliveryDate = otherDate,
                deliveryState = DeliveryState.OUT_FOR_DELIVERY
            )
        )

        val pageable = PageRequest.of(0, 10)
        val results = parcelRepository.findAllByDeliveryStateAndDeliveryDate(
            DeliveryState.OUT_FOR_DELIVERY,
            targetDate,
            pageable
        )

        assertEquals(2, results.totalElements)
        assertEquals(2, results.content.size)
        assertTrue(results.content.all { it.deliveryState == DeliveryState.OUT_FOR_DELIVERY })
        assertTrue(results.content.all { it.deliveryDate == targetDate })
        assertTrue(results.content.map { it.parcelNumber }.containsAll(listOf("1001", "1002")))
    }

    @Test
    fun testFindAllByDeliveryStateAndDeliveryDateWithPagination() {
        val targetDate = "20260114"

        // Create 5 parcels for pagination testing
        repeat(5) { index ->
            parcelRepository.save(
                Parcel(
                    address = createDefaultAddress(),
                    parcelNumber = "200$index",
                    deliveryDate = targetDate,
                    deliveryState = DeliveryState.OUT_FOR_DELIVERY
                )
            )
        }

        // Request first page with size 2
        val firstPage = parcelRepository.findAllByDeliveryStateAndDeliveryDate(
            DeliveryState.OUT_FOR_DELIVERY,
            targetDate,
            PageRequest.of(0, 2)
        )

        assertEquals(5, firstPage.totalElements)
        assertEquals(3, firstPage.totalPages)
        assertEquals(2, firstPage.content.size)
        assertEquals(0, firstPage.number)

        // Request second page
        val secondPage = parcelRepository.findAllByDeliveryStateAndDeliveryDate(
            DeliveryState.OUT_FOR_DELIVERY,
            targetDate,
            PageRequest.of(1, 2)
        )

        assertEquals(2, secondPage.content.size)
        assertEquals(1, secondPage.number)

        // Request third page (should have only 1 element)
        val thirdPage = parcelRepository.findAllByDeliveryStateAndDeliveryDate(
            DeliveryState.OUT_FOR_DELIVERY,
            targetDate,
            PageRequest.of(2, 2)
        )

        assertEquals(1, thirdPage.content.size)
        assertEquals(2, thirdPage.number)
    }

    @Test
    fun testFindAllByDeliveryStateAndDeliveryDateReturnsEmptyWhenNoMatch() {
        parcelRepository.save(
            Parcel(
                address = createDefaultAddress(),
                parcelNumber = "1001",
                deliveryDate = "20260114",
                deliveryState = DeliveryState.DELIVERED
            )
        )

        val pageable = PageRequest.of(0, 10)
        val results = parcelRepository.findAllByDeliveryStateAndDeliveryDate(
            DeliveryState.OUT_FOR_DELIVERY,
            "20260114",
            pageable
        )

        assertEquals(0, results.totalElements)
        assertTrue(results.content.isEmpty())
    }

    private fun createDefaultAddress() = Address(consignee = "GLS", street = "Kemperplatz", number = "1", zip = "10785")
}
