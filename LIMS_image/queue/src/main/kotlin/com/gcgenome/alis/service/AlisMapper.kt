package com.gcgenome.alis.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.gcgenome.alis.models.RequestBundle
import org.springframework.stereotype.Component

@Component
class AlisMapper(private val om: ObjectMapper) {
    fun toBundle(str: String) : RequestBundle{
        return om.readValue(str, RequestBundle::class.java)
    }
}