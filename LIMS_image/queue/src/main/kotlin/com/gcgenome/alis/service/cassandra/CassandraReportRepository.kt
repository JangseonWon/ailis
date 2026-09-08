package com.gcgenome.alis.service.cassandra

import com.gcgenome.alis.entity.cassandra.CassandraReport
import org.springframework.data.cassandra.repository.CassandraRepository
import java.util.*

interface CassandraReportRepository : CassandraRepository<CassandraReport, UUID> {
}