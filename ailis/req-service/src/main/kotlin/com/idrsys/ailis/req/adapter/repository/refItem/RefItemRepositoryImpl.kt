package com.idrsys.ailis.req.adapter.repository.refItem

import com.idrsys.ailis.req.application.required.repository.refItem.RefItemRepository
import com.idrsys.ailis.req.domain.model.RefItem
import com.idrsys.ailis.req.generated.jooq.tables.RbsRefItem.RBS_REF_ITEM
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface RefItemDataRepository : CoroutineCrudRepository<RefItem, String>

@Repository
class RefItemRepositoryImpl(
    private val refItemDataRepository: RefItemDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : RefItemRepository {
    override suspend fun save(refItem: RefItem): RefItem {
        return refItemDataRepository.save(refItem)
    }

    override suspend fun saveAll(refItems: List<RefItem>): List<RefItem> {
        return refItemDataRepository.saveAll(refItems).toList()
    }
}
