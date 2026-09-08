package com.gcgenome.alis.service.cassandra

import com.gcgenome.alis.entity.cassandra.CassandraReport
import com.gcgenome.alis.errors.CassandraNotResponsiveException
import com.gcgenome.alis.errors.FileNotFoundException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.springframework.data.cassandra.CassandraConnectionFailureException
import org.springframework.data.cassandra.CassandraUncategorizedException
import org.springframework.stereotype.Service
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
@Service
class CassandraFileService(private val cassandraRepository : CassandraReportRepository){
    suspend fun getFile(uuid : UUID) : ByteArray{
        return withContext(Dispatchers.IO.limitedParallelism(5)){
            var retries = 10
            var report : Optional<CassandraReport>? = null
            while (retries > 0){
                try {
                    report = cassandraRepository.findById(uuid)
                }catch (e : CassandraConnectionFailureException){
                    retries--
                    delay(1000)
                }catch (e : CassandraUncategorizedException){
                    retries--
                    delay(1000)
                }
                if(report != null) break
            }
            if (report == null) throw CassandraNotResponsiveException("Cassandra가 정상적으로 응답하지 않습니다. 일시적인 현상일 수 있습니다.")
            if (report.isEmpty) throw FileNotFoundException("Cassandra에 해당 파일 존재하지 않음. UUID : $uuid")
            report.get().data!!.array()
        }
    }
}