package org.wicket.calltree.controllers.v1

import org.springframework.data.domain.Page
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

object PagedResponseBuilder {

    fun <T> fromPage(page: Page<T>): ResponseEntity<List<T>> {
        val headers = HttpHeaders()
        headers["X-Total-Count"] = page.totalElements.toString()
        return ResponseEntity(page.content, headers, HttpStatus.OK)
    }

    fun <T> fromList(content: List<T>, totalCount: Long): ResponseEntity<List<T>> {
        val headers = HttpHeaders()
        headers["X-Total-Count"] = totalCount.toString()
        return ResponseEntity(content, headers, HttpStatus.OK)
    }
}
