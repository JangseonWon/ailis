package com.gcgenome.alis.service.http

import org.jsoup.Connection
import org.jsoup.nodes.Document

interface RequestWorker {
    suspend fun start()
    fun handleConnection(connection: Connection) : Document
}
