package com.idrsys.ailis.req.adapter.repository.refItemHst

import com.idrsys.ailis.req.application.required.repository.refItem.RefItemHstRepository
import com.idrsys.ailis.req.domain.model.RefItemHst
import kotlinx.coroutines.flow.collect
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface RefItemHstDataRepository : CoroutineCrudRepository<RefItemHst, String>

@Repository
class RefItemHstRepositoryImpl(
    private val refItemHstDataRepository: RefItemHstDataRepository
) : RefItemHstRepository {
    override suspend fun save(refItemHst: RefItemHst): RefItemHst {
        return refItemHstDataRepository.save(refItemHst)
    }

    override suspend fun saveAll(refItemHsts: List<RefItemHst>) {
        refItemHstDataRepository.saveAll(refItemHsts).collect()
    }
}
