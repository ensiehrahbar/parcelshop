package com.bettermile.parcelshop.service

import com.bettermile.parcelshop.exception.InvalidDateFormatException
import com.bettermile.parcelshop.model.Address
import com.bettermile.parcelshop.model.DeliveryState
import com.bettermile.parcelshop.model.Parcel
import com.bettermile.parcelshop.repository.ParcelRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

@ExtendWith(MockitoExtension::class)
class ParcelServiceTest {

    @Mock
    private lateinit var parcelRepository: ParcelRepository

    private lateinit var parcelService: ParcelService

    @BeforeEach
    fun setUp() {
        parcelService = ParcelService(parcelRepository)
    }

    @Test
    fun `findParcelsOutForDeliveryByDate returns parcels for valid date`() {
        val deliveryDate = "20260114"
        val expectedParcels = listOf(
            createParcel("1001", deliveryDate, DeliveryState.OUT_FOR_DELIVERY),
            createParcel("1002", deliveryDate, DeliveryState.OUT_FOR_DELIVERY)
        )
        val page = PageImpl(expectedParcels, PageRequest.of(0, 20), 2)

        whenever(
            parcelRepository.findAllByDeliveryStateAndDeliveryDate(
                any(),
                any(),
                any()
            )
        ).thenReturn(page)

        val result = parcelService.findParcelsOutForDeliveryByDate(deliveryDate, 0, 20)

        assertEquals(2, result.content.size)
        assertEquals(0, result.page)
        assertEquals(20, result.size)
        assertEquals(2, result.totalElements)
        assertEquals(1, result.totalPages)
        verify(parcelRepository).findAllByDeliveryStateAndDeliveryDate(
            DeliveryState.OUT_FOR_DELIVERY,
            deliveryDate,
            PageRequest.of(0, 20)
        )
    }

    @Test
    fun `findParcelsOutForDeliveryByDate returns empty list when no parcels found`() {
        val deliveryDate = "20260114"
        val emptyPage = PageImpl<Parcel>(emptyList(), PageRequest.of(0, 20), 0)

        whenever(
            parcelRepository.findAllByDeliveryStateAndDeliveryDate(
                any(),
                any(),
                any()
            )
        ).thenReturn(emptyPage)

        val result = parcelService.findParcelsOutForDeliveryByDate(deliveryDate, 0, 20)

        assertTrue(result.content.isEmpty())
        assertEquals(0, result.totalElements)
    }

    @Test
    fun `findParcelsOutForDeliveryByDate throws InvalidDateFormatException for invalid date format`() {
        val invalidDate = "2026-01-14"

        val exception = assertThrows(InvalidDateFormatException::class.java) {
            parcelService.findParcelsOutForDeliveryByDate(invalidDate, 0, 20)
        }

        assertTrue(exception.message!!.contains("Invalid date format"))
        verify(parcelRepository, never()).findAllByDeliveryStateAndDeliveryDate(any(), any(), any())
    }

    @Test
    fun `findParcelsOutForDeliveryByDate throws InvalidDateFormatException for non-date string`() {
        val invalidDate = "not-a-date"

        assertThrows(InvalidDateFormatException::class.java) {
            parcelService.findParcelsOutForDeliveryByDate(invalidDate, 0, 20)
        }

        verify(parcelRepository, never()).findAllByDeliveryStateAndDeliveryDate(any(), any(), any())
    }

    @Test
    fun `findParcelsOutForDeliveryByDate throws InvalidDateFormatException for empty string`() {
        val emptyDate = ""

        assertThrows(InvalidDateFormatException::class.java) {
            parcelService.findParcelsOutForDeliveryByDate(emptyDate, 0, 20)
        }
    }

    @Test
    fun `findParcelsOutForDeliveryByDate throws InvalidDateFormatException for invalid day`() {
        val invalidDate = "20260132"

        assertThrows(InvalidDateFormatException::class.java) {
            parcelService.findParcelsOutForDeliveryByDate(invalidDate, 0, 20)
        }
    }

    @Test
    fun `findParcelsOutForDeliveryByDate caps page size at MAX_PAGE_SIZE`() {
        val deliveryDate = "20260114"
        val emptyPage = PageImpl<Parcel>(emptyList(), PageRequest.of(0, ParcelService.MAX_PAGE_SIZE), 0)

        whenever(
            parcelRepository.findAllByDeliveryStateAndDeliveryDate(
                any(),
                any(),
                any()
            )
        ).thenReturn(emptyPage)

        parcelService.findParcelsOutForDeliveryByDate(deliveryDate, 0, 500)

        verify(parcelRepository).findAllByDeliveryStateAndDeliveryDate(
            DeliveryState.OUT_FOR_DELIVERY,
            deliveryDate,
            PageRequest.of(0, ParcelService.MAX_PAGE_SIZE)
        )
    }

    @Test
    fun `findParcelsOutForDeliveryByDate handles negative page number`() {
        val deliveryDate = "20260114"
        val emptyPage = PageImpl<Parcel>(emptyList(), PageRequest.of(0, 20), 0)

        whenever(
            parcelRepository.findAllByDeliveryStateAndDeliveryDate(
                any(),
                any(),
                any()
            )
        ).thenReturn(emptyPage)

        parcelService.findParcelsOutForDeliveryByDate(deliveryDate, -5, 20)

        verify(parcelRepository).findAllByDeliveryStateAndDeliveryDate(
            DeliveryState.OUT_FOR_DELIVERY,
            deliveryDate,
            PageRequest.of(0, 20)
        )
    }

    @Test
    fun `findParcelsOutForDeliveryByDate maps Parcel to ParcelResponse correctly`() {
        val deliveryDate = "20260114"
        val parcel = createParcel("1001", deliveryDate, DeliveryState.OUT_FOR_DELIVERY)
        val page = PageImpl(listOf(parcel), PageRequest.of(0, 20), 1)

        whenever(
            parcelRepository.findAllByDeliveryStateAndDeliveryDate(
                any(),
                any(),
                any()
            )
        ).thenReturn(page)

        val result = parcelService.findParcelsOutForDeliveryByDate(deliveryDate, 0, 20)

        assertEquals(1, result.content.size)
        val parcelResponse = result.content[0]
        assertEquals(parcel.id, parcelResponse.id)
        assertEquals(parcel.parcelNumber, parcelResponse.parcelNumber)
        assertEquals(parcel.deliveryDate, parcelResponse.deliveryDate)
        assertEquals(parcel.deliveryState, parcelResponse.deliveryState)
        assertEquals(parcel.address.street, parcelResponse.address.street)
        assertEquals(parcel.address.zip, parcelResponse.address.zip)
        assertEquals(parcel.address.number, parcelResponse.address.number)
        assertEquals(parcel.address.consignee, parcelResponse.address.consignee)
    }

    private fun createParcel(
        parcelNumber: String,
        deliveryDate: String,
        deliveryState: DeliveryState
    ): Parcel {
        return Parcel(
            id = 1L,
            parcelNumber = parcelNumber,
            deliveryDate = deliveryDate,
            deliveryState = deliveryState,
            address = Address(
                id = 1L,
                consignee = "Test Consignee",
                street = "Test Street",
                number = "42",
                zip = "12345"
            )
        )
    }
}
