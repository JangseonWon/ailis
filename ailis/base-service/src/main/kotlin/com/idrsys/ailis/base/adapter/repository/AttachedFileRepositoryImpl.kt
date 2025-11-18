package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.adapter.persistence.mapper.toAttachedFile
import com.idrsys.ailis.base.application.required.repository.AttachedFileCustomRepository
import com.idrsys.ailis.base.domain.model.AttachedFile
import com.idrsys.ailis.base.generated.jooq.tables.CsyAtchFile.CSY_ATCH_FILE
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository


@Repository
interface AttachedFileDataRepository : CoroutineCrudRepository<AttachedFile, String> {
    suspend fun findByAttachedFileGroupId(attachedGroupId: String): List<AttachedFile>

}

@Repository
class AttachedFileRepositoryImpl(
    private val attachedFileDataRepository: AttachedFileDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : AttachedFileCustomRepository {
    override suspend fun save(attachedFile: AttachedFile): AttachedFile {
        return attachedFileDataRepository.save(attachedFile)
    }

    override suspend fun findById(id: String): AttachedFile? {
        return attachedFileDataRepository.findById(id)
    }

    override suspend fun deleteById(id: String) {
        attachedFileDataRepository.deleteById(id)
    }

    override suspend fun findByIds(ids: List<String>): List<AttachedFile> {
        val query = dslContext.selectFrom(CSY_ATCH_FILE)
            .where(CSY_ATCH_FILE.ATCH_FILE_ID.`in`(ids))

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toAttachedFile() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findByAttachedGroupId(attachedGroupId: String): List<AttachedFile> =
        attachedFileDataRepository.findByAttachedFileGroupId(attachedGroupId)
}
