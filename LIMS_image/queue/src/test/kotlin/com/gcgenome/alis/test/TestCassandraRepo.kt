package com.gcgenome.alis.test

import com.gcgenome.alis.entity.cassandra.CassandraReport
import com.gcgenome.alis.service.cassandra.CassandraReportRepository
import com.gcgenome.alis.uuidToFile
import io.mockk.every
import io.mockk.mockk
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Slice
import java.nio.ByteBuffer
import java.util.*

class TestCassandraRepo : CassandraReportRepository {
    override fun <S : CassandraReport?> save(entity: S): S {
        TODO("Not yet implemented")
    }

    override fun <S : CassandraReport?> saveAll(entities: MutableIterable<S>): MutableList<S> {
        TODO("Not yet implemented")
    }

    override fun findById(id: UUID): Optional<CassandraReport> {
        return Optional.of(mockk{
            every { data } returns ByteBuffer.wrap(uuidToFile(id.toString()))
        })
    }

    override fun existsById(id: UUID): Boolean {
        TODO("Not yet implemented")
    }

    override fun findAll(pageable: Pageable): Slice<CassandraReport> {
        TODO("Not yet implemented")
    }

    override fun findAll(): MutableList<CassandraReport> {
        TODO("Not yet implemented")
    }

    override fun findAllById(ids: MutableIterable<UUID>): MutableList<CassandraReport> {
        TODO("Not yet implemented")
    }

    override fun count(): Long {
        TODO("Not yet implemented")
    }

    override fun deleteById(id: UUID) {
        TODO("Not yet implemented")
    }

    override fun delete(entity: CassandraReport) {
        TODO("Not yet implemented")
    }

    override fun deleteAllById(ids: MutableIterable<UUID>) {
        TODO("Not yet implemented")
    }

    override fun deleteAll(entities: MutableIterable<CassandraReport>) {
        TODO("Not yet implemented")
    }

    override fun deleteAll() {
        TODO("Not yet implemented")
    }

    override fun <S : CassandraReport?> insert(entity: S): S {
        TODO("Not yet implemented")
    }

    override fun <S : CassandraReport?> insert(entities: MutableIterable<S>): MutableList<S> {
        TODO("Not yet implemented")
    }
}