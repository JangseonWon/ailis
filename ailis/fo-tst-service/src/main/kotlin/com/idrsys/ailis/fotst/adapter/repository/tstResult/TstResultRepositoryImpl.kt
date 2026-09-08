package com.idrsys.ailis.fotst.adapter.repository.tstResult

import com.idrsys.ailis.fotst.application.required.repository.tstResult.TstResultRepository
import com.idrsys.ailis.fotst.domain.model.TstReport
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface TstReportDataRepository : CoroutineCrudRepository<TstReport, String>

@Repository
class TstResultRepositoryImpl(
    private val repo: TstReportDataRepository,
) : TstResultRepository {

    override suspend fun findById(id: String): TstReport? {
        return repo.findById(id)
    }
}
