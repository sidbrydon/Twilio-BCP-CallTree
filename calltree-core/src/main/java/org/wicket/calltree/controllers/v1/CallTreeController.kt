package org.wicket.calltree.controllers.v1

import com.twilio.security.RequestValidator
import io.swagger.v3.oas.annotations.Operation
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wicket.calltree.dto.BcpEventDto
import org.wicket.calltree.model.BcpStartRequest
import org.wicket.calltree.models.BcpEvent
import org.wicket.calltree.services.CallTreeService
import javax.servlet.http.HttpServletRequest
import javax.validation.Valid

@RestController
@RequestMapping("/api/v1/events")
class CallTreeController(private val service: CallTreeService) {

  @Value("\${auth.token}")
  private lateinit var authToken: String

  @Value("\${twilio.webhook.validation.enabled:true}")
  private var twilioValidationEnabled: Boolean = true

  @PostMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
  @ResponseStatus(HttpStatus.OK)
  @Operation(summary = "Create and Initiate BCP event")
  fun startCalls(@RequestBody @Valid bcpStartRequest: BcpStartRequest) : Long {
    return service.initiateCalls(bcpStartRequest)
  }

  @PostMapping("/twilio", produces = [MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE])
  @Operation(summary = "Reply to incoming SMS (Twilio specific only)")
  fun replyToIncomingSms(@RequestBody body: String, request: HttpServletRequest): String {
    if (twilioValidationEnabled) {
      val validator = RequestValidator(authToken)
      val signature = request.getHeader("X-Twilio-Signature") ?: ""
      val url = request.requestURL.toString()
      val params = request.parameterMap.mapValues { it.value.firstOrNull() ?: "" }
      if (!validator.validate(url, params, signature)) {
        throw SecurityException("Invalid Twilio request signature")
      }
    }
    return service.replyToSms(body)
  }

  @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
  @Operation(summary = "Get all events")
  fun checkActiveEvents(@RequestParam _start: Int,
                        @RequestParam _end: Int): ResponseEntity<List<BcpEvent>> {
    val totalEvents = service.pagedEvents(_start, _end)
    val map = HttpHeaders()
    map["X-Total-Count"] = totalEvents.totalElements.toString()

    return ResponseEntity<List<BcpEvent>>(totalEvents.content, map, HttpStatus.OK);
  }

  @GetMapping("/terminate/{twilioNumber}", produces = [MediaType.APPLICATION_JSON_VALUE])
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Terminate a BCP event")
  fun terminateCallTree(@PathVariable bcpEventDto: BcpEventDto) {
    service.endEvent(bcpEventDto)
  }

  @GetMapping("/many", produces = [MediaType.APPLICATION_JSON_VALUE])
  @Operation(summary = "Get many events by ID")
  fun getMany(@RequestParam vararg id: Long): ResponseEntity<List<BcpEvent>> {
    val totalEvents = service.pagedEvents(0, 20)
    val map = HttpHeaders()
    map["X-Total-Count"] = totalEvents.totalElements.toString()

    return ResponseEntity<List<BcpEvent>>(totalEvents.content, map, HttpStatus.OK);
  }
}