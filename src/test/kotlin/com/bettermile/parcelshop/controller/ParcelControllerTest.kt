package com.bettermile.parcelshop.controller

import com.bettermile.parcelshop.dto.PagedResponse
import com.bettermile.parcelshop.dto.ParcelResponse
import com.bettermile.parcelshop.model.Address
import com.bettermile.parcelshop.model.DeliveryState
import com.bettermile.parcelshop.model.Parcel
import com.bettermile.parcelshop.repository.ParcelRepository
import com.bettermile.parcelshop.service.ParcelService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.junit.jupiter.SpringExtension

@ExtendWith(SpringExtension::class)
@SpringBootTest
class ParcelControllerTest {

    @Autowired
    private lateinit var parcelService: ParcelService

    @Autowired
    private lateinit var parcelRepository: ParcelRepository

    @BeforeEach
    fun setUp() {
        parcelRepository.deleteAll()
    }

    @Test
    fun `service returns matching parcels for valid date`() {
        val deliveryDate = "20260114"
        parcelRepository.save(createParcel("1001", deliveryDate, DeliveryState.OUT_FOR_DELIVERY))
        parcelRepository.save(createParcel("1002", deliveryDate, DeliveryState.OUT_FOR_DELIVERY))
        parcelRepository.save(createParcel("1003", deliveryDate, DeliveryState.DELIVERED))

        val result = parcelService.findParcelsOutForDeliveryByDate(deliveryDate, 0, 20)

        assertEquals(2, result.content.size)
        assertTrue(result.content.all { it.deliveryState == DeliveryState.OUT_FOR_DELIVERY })
        assertEquals(2, result.totalElements)
        assertEquals(0, result.page)
    }

    @Test
    fun `service returns empty list when no matching parcels`() {
        val deliveryDate = "20260114"
        parcelRepository.save(createParcel("1001", deliveryDate, DeliveryState.DELIVERED))

        val result = parcelService.findParcelsOutForDeliveryByDate(deliveryDate, 0, 20)

        assertTrue(result.content.isEmpty())
        assertEquals(0, result.totalElements)
    }

    @Test
    fun `service filters by date correctly`() {
        parcelRepository.save(createParcel("1001", "20260114", DeliveryState.OUT_FOR_DELIVERY))
        parcelRepository.save(createParcel("1002", "20260115", DeliveryState.OUT_FOR_DELIVERY))

        val result = parcelService.findParcelsOutForDeliveryByDate("20260114", 0, 20)

        assertEquals(1, result.content.size)
        assertEquals("1001", result.content[0].parcelNumber)
    }

    @Test
    fun `service returns paginated response with correct structure`() {
        val deliveryDate = "20260114"
        repeat(5) { index ->
            parcelRepository.save(createParcel("100$index", deliveryDate, DeliveryState.OUT_FOR_DELIVERY))
        }

        val result = parcelService.findParcelsOutForDeliveryByDate(deliveryDate, 0, 2)

        assertEquals(2, result.content.size)
        assertEquals(0, result.page)
        assertEquals(2, result.size)
        assertEquals(5, result.totalElements)
        assertEquals(3, result.totalPages)
    }

    @Test
    fun `service pagination works for second page`() {
        val deliveryDate = "20260114"
        repeat(5) { index ->
            parcelRepository.save(createParcel("100$index", deliveryDate, DeliveryState.OUT_FOR_DELIVERY))
        }

        val result = parcelService.findParcelsOutForDeliveryByDate(deliveryDate, 1, 2)

        assertEquals(2, result.content.size)
        assertEquals(1, result.page)
    }

    @Test
    fun `service uses default pagination values`() {
        val deliveryDate = "20260114"
        parcelRepository.save(createParcel("1001", deliveryDate, DeliveryState.OUT_FOR_DELIVERY))

        val result = parcelService.findParcelsOutForDeliveryByDate(deliveryDate, 0, 20)

        assertEquals(0, result.page)
        assertEquals(20, result.size)
    }

    @Test
    fun `service returns parcel with address details`() {
        val deliveryDate = "20260114"
        parcelRepository.save(createParcel("1001", deliveryDate, DeliveryState.OUT_FOR_DELIVERY))

        val result = parcelService.findParcelsOutForDeliveryByDate(deliveryDate, 0, 20)

        assertEquals(1, result.content.size)
        val address = result.content[0].address
        assertEquals("Test Street", address.street)
        assertEquals("12345", address.zip)
        assertEquals("42", address.number)
        assertEquals("Test Consignee", address.consignee)
    }

    private fun createParcel(
        parcelNumber: String,
        deliveryDate: String,
        deliveryState: DeliveryState
    ): Parcel {
        return Parcel(
            parcelNumber = parcelNumber,
            deliveryDate = deliveryDate,
            deliveryState = deliveryState,
            address = Address(
                consignee = "Test Consignee",
                street = "Test Street",
                number = "42",
                zip = "12345"
            )
        )
    }
}
