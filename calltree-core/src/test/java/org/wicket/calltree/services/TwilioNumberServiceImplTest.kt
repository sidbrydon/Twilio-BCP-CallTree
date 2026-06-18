package org.wicket.calltree.services

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.wicket.calltree.dto.TwilioNumberDto
import org.wicket.calltree.mappers.TwilioNumberMapper
import org.wicket.calltree.models.TwilioNumber
import org.wicket.calltree.repository.TwilioNumberRepository
import java.util.*
import kotlin.test.assertEquals

@ExtendWith(SpringExtension::class)
class TwilioNumberServiceImplTest {

    @Mock
    private lateinit var numberRepository: TwilioNumberRepository

    @Mock
    private lateinit var twilioNumberMapper: TwilioNumberMapper

    @InjectMocks
    private lateinit var numberService: TwilioNumberServiceImpl

    private lateinit var twilioNumber: TwilioNumber
    private lateinit var twilioNumberDto: TwilioNumberDto

    @BeforeEach
    fun setUp() {
        twilioNumber = TwilioNumber()
        twilioNumber.id = 1L
        twilioNumber.twilioNumber = "+441234567890"
        twilioNumber.isAvailable = true

        twilioNumberDto = TwilioNumberDto()
        twilioNumberDto.id = 1L
        twilioNumberDto.twilioNumber = "+441234567890"
        twilioNumberDto.isAvailable = true
    }

    @Test
    fun getAllNumbers_returnsPageOfNumbers() {
        val page = PageImpl(listOf(twilioNumber))
        `when`(numberRepository.findAll(PageRequest.of(0, 10))).thenReturn(page)

        val result = numberService.getAllNumbers(0, 10)

        assertEquals(1, result.totalElements)
        assertEquals(twilioNumber, result.content[0])
    }

    @Test
    fun saveNumber_returnsSavedDto() {
        `when`(twilioNumberMapper.dtoToEntity(twilioNumberDto)).thenReturn(twilioNumber)
        `when`(numberRepository.save(twilioNumber)).thenReturn(twilioNumber)
        `when`(twilioNumberMapper.entityToDto(twilioNumber)).thenReturn(twilioNumberDto)

        val result = numberService.saveNumber(twilioNumberDto)

        assertEquals(twilioNumberDto, result)
        verify(numberRepository).save(twilioNumber)
    }

    @Test
    fun deleteNumber_existingId_deletesNumber() {
        `when`(numberRepository.findById(1L)).thenReturn(Optional.of(twilioNumber))

        numberService.deleteNumber(1L)

        verify(numberRepository).delete(twilioNumber)
    }

    @Test
    fun deleteNumber_nonExistingId_doesNotDelete() {
        `when`(numberRepository.findById(99L)).thenReturn(Optional.empty())

        numberService.deleteNumber(99L)

        verify(numberRepository, never()).delete(any())
    }

    @Test
    fun getAvailableNumbers_returnsOnlyAvailableNumbers() {
        `when`(numberRepository.findAllByIsAvailable(true)).thenReturn(listOf(twilioNumber))
        `when`(twilioNumberMapper.entityToDto(twilioNumber)).thenReturn(twilioNumberDto)

        val result = numberService.getAvailableNumbers()

        assertEquals(1, result.size)
        assertEquals(twilioNumberDto, result[0])
    }

    @Test
    fun getAvailableNumbers_noAvailable_returnsEmptyList() {
        `when`(numberRepository.findAllByIsAvailable(true)).thenReturn(emptyList())

        val result = numberService.getAvailableNumbers()

        assertEquals(0, result.size)
    }

    @Test
    fun getNumberById_existingId_returnsDto() {
        `when`(numberRepository.findById(1L)).thenReturn(Optional.of(twilioNumber))
        `when`(twilioNumberMapper.entityToDto(twilioNumber)).thenReturn(twilioNumberDto)

        val result = numberService.getNumberById(1L)

        assertEquals(twilioNumberDto, result)
    }

    @Test
    fun getManyNumbers_returnsMatchingNumbers() {
        val number2 = TwilioNumber()
        number2.id = 2L
        number2.twilioNumber = "+449876543210"
        number2.isAvailable = false

        val dto2 = TwilioNumberDto()
        dto2.id = 2L
        dto2.twilioNumber = "+449876543210"

        `when`(numberRepository.findAll()).thenReturn(listOf(twilioNumber, number2))
        `when`(twilioNumberMapper.entityToDto(twilioNumber)).thenReturn(twilioNumberDto)

        val result = numberService.getManyNumbers(true, 1L)

        assertEquals(1, result.size)
        assertEquals(twilioNumberDto, result[0])
    }
}
