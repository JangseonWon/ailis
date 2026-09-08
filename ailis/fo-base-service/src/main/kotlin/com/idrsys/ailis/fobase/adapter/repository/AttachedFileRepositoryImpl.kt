package com.idrsys.ailis.fobase.adapter.repository

import com.idrsys.ailis.fobase.adapter.persistence.mapper.toAttachedFile
import com.idrsys.ailis.fobase.application.required.repository.AttachedFileCustomRepository
import com.idrsys.ailis.fobase.domain.model.AttachedFile
import com.idrsys.ailis.fobase.generated.jooq.tables.CsyAtchFile.CSY_ATCH_FILE
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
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

    override suspend fun findByAttachedGroupId(attachedGroupId: String): List<AttachedFile> {
        val query = dslContext.selectFrom(CSY_ATCH_FILE)
            .where(CSY_ATCH_FILE.ATCH_GRUP_ID.eq(attachedGroupId))
            .and(CSY_ATCH_FILE.USE_YN.isTrue)

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        return statement
            .map { row, _ -> row.toAttachedFile() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findByAttachedGroupList(attachedGroupIdList: List<String>): List<AttachedFile> {
        if (attachedGroupIdList.isEmpty()) return emptyList()

        val query = dslContext.selectFrom(CSY_ATCH_FILE)
            .where(CSY_ATCH_FILE.ATCH_GRUP_ID.`in`(attachedGroupIdList))
            .and(CSY_ATCH_FILE.ADD_INFO_CD.contains("TST_REQ_DOC"))
            .and(CSY_ATCH_FILE.USE_YN.isTrue)

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        return statement
            .map { row, _ -> row.toAttachedFile() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findTopByAttachedGroupId(attachedGroupId: String): AttachedFile? {
        val query = dslContext.selectFrom(CSY_ATCH_FILE)
            .where(CSY_ATCH_FILE.ATCH_GRUP_ID.eq(attachedGroupId))
            .and(CSY_ATCH_FILE.USE_YN.isTrue)
            .orderBy(CSY_ATCH_FILE.CREATE_DTIME.desc())
            .limit(1)

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        return statement
            .map { row, _ -> row.toAttachedFile() }
            .one()
            .asFlow()
            .toList()
            .firstOrNull()
    }

    override suspend fun updateUseYnByAttachedGroupId(groupId: String, useYn: Boolean): Int {
        val query = dslContext.update(CSY_ATCH_FILE)
            .set(CSY_ATCH_FILE.USE_YN, useYn)
            .where(CSY_ATCH_FILE.ATCH_GRUP_ID.eq(groupId))
        
        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }
        return statement.fetch().rowsUpdated().awaitSingle().toInt()
    }
}
