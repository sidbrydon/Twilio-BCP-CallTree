package org.wicket.calltree.services

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.wicket.calltree.dto.BcpEventDto
import org.wicket.calltree.dto.TwilioNumberDto
import org.wicket.calltree.exceptions.BcpEventException
import org.wicket.calltree.mappers.BcpEventMapper
import org.wicket.calltree.models.BcpEvent
import org.wicket.calltree.repository.BcpEventRepository
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@ExtendWith(SpringExtension::class)
class BcpEventServiceImplTest {

    @Mock
    private lateinit var bcpEventRepo: BcpEventRepository

    @Mock
    private lateinit var bcpEventMapper: BcpEventMapper

    @InjectMocks
    private lateinit var bcpEventService: BcpEventServiceImpl

    private lateinit var bcpEvent: BcpEvent
    private lateinit var bcpEventDto: BcpEventDto

    @BeforeEach
    fun setUp() {
        bcpEvent = BcpEvent()
        bcpEvent.id = 1L

        val twilioNumberDto = TwilioNumberDto()
        twilioNumberDto.id = 1L
        twilioNumberDto.twilioNumber = "+441234567890"

        bcpEventDto = BcpEventDto()
        bcpEventDto.id = 1L
        bcpEventDto.eventName = "Test Event"
        bcpEventDto.twilioNumber = twilioNumberDto
    }

    @Test
    fun getAllEvents_returnsListOfEventDtos() {
        `when`(bcpEventRepo.findAll()).thenReturn(listOf(bcpEvent))
        `when`(bcpEventMapper.entityToDto(bcpEvent)).thenReturn(bcpEventDto)

        val result = bcpEventService.getAllEvents()

        assertEquals(1, result.size)
        assertEquals(bcpEventDto, result[0])
        verify(bcpEventRepo).findAll()
    }

    @Test
    fun getAllEvents_emptyList_returnsEmpty() {
        `when`(bcpEventRepo.findAll()).thenReturn(emptyList())

        val result = bcpEventService.getAllEvents()

        assertEquals(0, result.size)
    }

    @Test
    fun getEventById_existingId_returnsEventDto() {
        `when`(bcpEventRepo.findById(1L)).thenReturn(Optional.of(bcpEvent))
        `when`(bcpEventMapper.entityToDto(bcpEvent)).thenReturn(bcpEventDto)

        val result = bcpEventService.getEventById(1L)

        assertEquals(bcpEventDto, result)
    }

    @Test
    fun getEventById_nonExistingId_throwsBcpEventException() {
        `when`(bcpEventRepo.findById(99L)).thenReturn(Optional.empty())

        assertFailsWith<BcpEventException> {
            bcpEventService.getEventById(99L)
        }
    }

    @Test
    fun saveEvent_returnsPersistedEventDto() {
        `when`(bcpEventMapper.dtoToEntity(bcpEventDto)).thenReturn(bcpEvent)
        `when`(bcpEventRepo.save(bcpEvent)).thenReturn(bcpEvent)
        `when`(bcpEventMapper.entityToDto(bcpEvent)).thenReturn(bcpEventDto)

        val result = bcpEventService.saveEvent(bcpEventDto)

        assertEquals(bcpEventDto, result)
        verify(bcpEventRepo).save(bcpEvent)
    }

    @Test
    fun deleteEventByTwilioNumber_existingNumber_deletesEvent() {
        `when`(bcpEventRepo.findByTwilioNumber_Id(1L)).thenReturn(Optional.of(bcpEvent))

        bcpEventService.deleteEventByTwilioNumber(1L)

        verify(bcpEventRepo).delete(bcpEvent)
    }

    @Test
    fun deleteEventByTwilioNumber_nonExistingNumber_doesNotDelete() {
        `when`(bcpEventRepo.findByTwilioNumber_Id(99L)).thenReturn(Optional.empty())

        bcpEventService.deleteEventByTwilioNumber(99L)

        verify(bcpEventRepo, never()).delete(any())
    }

    @Test
    fun getEventByNumber_existingNumber_returnsEventDto() {
        `when`(bcpEventRepo.findByTwilioNumber_Id(1L)).thenReturn(Optional.of(bcpEvent))
        `when`(bcpEventMapper.entityToDto(bcpEvent)).thenReturn(bcpEventDto)

        val result = bcpEventService.getEventByNumber(1L)

        assertEquals(bcpEventDto, result)
    }

    @Test
    fun getEventByNumber_nonExistingNumber_throwsBcpEventException() {
        `when`(bcpEventRepo.findByTwilioNumber_Id(99L)).thenReturn(Optional.empty())

        assertFailsWith<BcpEventException> {
            bcpEventService.getEventByNumber(99L)
        }
    }
}
