package com.idrsys.ailis.fotst.adapter.repository.refItemHst

import com.idrsys.ailis.fotst.application.required.repository.refItemHst.RefItemHstRepository
import com.idrsys.ailis.fotst.domain.model.RefItemHst
import kotlinx.coroutines.flow.toList
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface RefItemHstDataRepository : CoroutineCrudRepository<RefItemHst, String>

@Repository
class RefItemHstRepositoryImpl(
    private val refItemHstDataRepository: RefItemHstDataRepository
) : RefItemHstRepository {

    override suspend fun saveAll(refItemHsts: List<RefItemHst>): List<RefItemHst> {
        return refItemHstDataRepository.saveAll(refItemHsts).toList()
    }
}
