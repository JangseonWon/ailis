package com.idrsys.ailis.datacoll.adapter.repository.sales

import com.idrsys.ailis.datacoll.application.required.repository.HospitalDataRepository
import com.idrsys.ailis.datacoll.domain.model.hospital.*
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.lang.Long

@Repository
class HospitalDataRepositoryImpl(
    @Qualifier("SALES_DB_CLIENT") private val salesDbClient: DatabaseClient
) : HospitalDataRepository {

    private val log = KotlinLogging.logger {}

    // ========================================
    // HospitalMst Queries
    // ========================================

    override fun findAllCustWithHospitalMst(): Flow<CustWithHospitalMst> {
        return salesDbClient.sql(SEL_CUST_WITH_HOSPITAL_MST)
            .map { row, _ -> row.toCustWithHospitalMst() }
            .all()
            .asFlow()
    }

    override suspend fun findHospitalMstByEncpCareInstNo(encpCareInstNo: String): HospitalMst? {
        return salesDbClient.sql(SEL_HOSPITAL_MST_BY_ENCP_CARE_INST_NO)
            .bind("encpCareInstNo", encpCareInstNo)
            .map { row, _ -> row.toHospitalMst("care_inst_id") }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun upsertHospitalMst(hospitalMst: HospitalMst): HospitalMst {
        val existing = findHospitalMstByEncpCareInstNo(hospitalMst.encpCareInstNo)

        return if (existing != null) {
            // Update existing record
            var spec = salesDbClient.sql(UPD_HOSPITAL_MST)
                .bind("careInstId", existing.careInstId)
                .bind("encpCareInstNo", hospitalMst.encpCareInstNo)
                .bind("careInstNm", hospitalMst.careInstNm)
                .bind("updater", hospitalMst.updater)
                .bind("updateDtime", hospitalMst.updateDtime)

            spec = bindNullableString(spec, "asrtCd", hospitalMst.asrtCd)
            spec = bindNullableString(spec, "addr", hospitalMst.addr)
            spec = bindNullableString(spec, "sidoCd", hospitalMst.sidoCd)
            spec = bindNullableString(spec, "sidoNm", hospitalMst.sidoNm)
            spec = bindNullableString(spec, "sgguCd", hospitalMst.sgguCd)
            spec = bindNullableString(spec, "sgguNm", hospitalMst.sgguNm)
            spec = bindNullableString(spec, "emd", hospitalMst.emd)
            spec = bindNullableString(spec, "zipcd", hospitalMst.zipcd)
            spec = bindNullableString(spec, "telno", hospitalMst.telno)
            spec = bindNullableString(spec, "hpUrl", hospitalMst.hpUrl)
            spec = bindNullableString(spec, "openDt", hospitalMst.openDt)
            spec = bindNullableInt(spec, "drCnt", hospitalMst.drCnt)
            spec = bindNullableDouble(spec, "mapCodnX", hospitalMst.mapCodnX)
            spec = bindNullableDouble(spec, "mapCodnY", hospitalMst.mapCodnY)

            spec.fetch()
                .rowsUpdated()
                .awaitSingle()

            hospitalMst.copy(careInstId = existing.careInstId)
        } else {
            // Insert new record
            var spec = salesDbClient.sql(INS_HOSPITAL_MST)
                .bind("careInstId", hospitalMst.careInstId)
                .bind("careInstNm", hospitalMst.careInstNm)
                .bind("encpCareInstNo", hospitalMst.encpCareInstNo)
                .bind("useYn", hospitalMst.useYn)
                .bind("creator", hospitalMst.creator)
                .bind("createDtime", hospitalMst.createDtime)
                .bind("updater", hospitalMst.updater)
                .bind("updateDtime", hospitalMst.updateDtime)

            spec = bindNullableString(spec, "addr", hospitalMst.addr)
            spec = bindNullableString(spec, "telno", hospitalMst.telno)
            spec = bindNullableString(spec, "hpUrl", hospitalMst.hpUrl)
            spec = bindNullableString(spec, "sidoCd", hospitalMst.sidoCd)
            spec = bindNullableString(spec, "sidoNm", hospitalMst.sidoNm)
            spec = bindNullableString(spec, "sgguCd", hospitalMst.sgguCd)
            spec = bindNullableString(spec, "sgguNm", hospitalMst.sgguNm)
            spec = bindNullableString(spec, "zipcd", hospitalMst.zipcd)
            spec = bindNullableString(spec, "openDt", hospitalMst.openDt)
            spec = bindNullableInt(spec, "drCnt", hospitalMst.drCnt)
            spec = bindNullableDouble(spec, "mapCodnX", hospitalMst.mapCodnX)
            spec = bindNullableDouble(spec, "mapCodnY", hospitalMst.mapCodnY)
            spec = bindNullableString(spec, "emd", hospitalMst.emd)
            spec = bindNullableString(spec, "asrtCd", hospitalMst.asrtCd)
            spec = bindNullableString(spec, "closeDt", hospitalMst.closeDt)
            spec = bindNullableString(spec, "estbDivNm", hospitalMst.estbDivNm)
            spec = bindNullableInt(spec, "sickbedCnt", hospitalMst.sickbedCnt)
            spec = bindNullableString(spec, "careInstNo", hospitalMst.careInstNo)

            spec.fetch()
                .rowsUpdated()
                .awaitSingle()

            hospitalMst
        }
    }

    // ========================================
    // HospitalMediSbjt Queries
    // ========================================

    override suspend fun findMediSbjtByCareInstIdAndCode(
        careInstId: String,
        mediSbjtCd: String
    ): HospitalMediSbjt? {
        return salesDbClient.sql(SEL_MEDI_SBJT_BY_CARE_INST_ID_AND_CODE)
            .bind("careInstId", careInstId)
            .bind("mediSbjtCd", mediSbjtCd)
            .map { row, _ -> row.toHospitalMediSbjt() }
            .one()
            .awaitSingleOrNull()
    }

    override fun findAllMediSbjtCodesByCareInstId(careInstId: String): Flow<String> {
        return salesDbClient.sql(SEL_ALL_MEDI_SBJT_CODES_BY_CARE_INST_ID)
            .bind("careInstId", careInstId)
            .map { row, _ -> row.get("medi_sbjt_cd", String::class.java)!! }
            .all()
            .asFlow()
    }

    override suspend fun upsertHospitalMediSbjt(mediSbjt: HospitalMediSbjt): HospitalMediSbjt {
        val existing = mediSbjt.careInstId?.let { careInstId ->
            findMediSbjtByCareInstIdAndCode(careInstId, mediSbjt.mediSbjtCd)
        }

        return if (existing != null) {
            // Update existing record
            var spec = salesDbClient.sql(UPD_HOSPITAL_MEDI_SBJT)
                .bind("hospMediSbjtId", existing.hospMediSbjtId!!)
                .bind("mediSbjtCd", mediSbjt.mediSbjtCd)
                .bind("updater", mediSbjt.updater)
                .bind("updateDtime", mediSbjt.updateDtime)

            spec = bindNullableString(spec, "mediSbjtNm", mediSbjt.mediSbjtNm)
            spec = bindNullableInt(spec, "mediSbjtMdspCnt", mediSbjt.mediSbjtMdspCnt)

            spec.fetch()
                .rowsUpdated()
                .awaitSingle()

            mediSbjt.copy(hospMediSbjtId = existing.hospMediSbjtId)
        } else {
            // Insert new record
            var spec = salesDbClient.sql(INS_HOSPITAL_MEDI_SBJT)
                .bind("mediSbjtCd", mediSbjt.mediSbjtCd)
                .bind("useYn", mediSbjt.useYn)
                .bind("creator", mediSbjt.creator)
                .bind("createDtime", mediSbjt.createDtime)
                .bind("updater", mediSbjt.updater)
                .bind("updateDtime", mediSbjt.updateDtime)

            spec = bindNullableString(spec, "careInstId", mediSbjt.careInstId)
            spec = bindNullableString(spec, "mediSbjtNm", mediSbjt.mediSbjtNm)
            spec = bindNullableInt(spec, "mediSbjtMdspCnt", mediSbjt.mediSbjtMdspCnt)
            spec = bindNullableInt(spec, "selcareDrCnt", mediSbjt.selcareDrCnt)

            val newId = spec
                .map { row, _ -> row.get("hosp_medi_sbjt_id", Long::class.java)!!.toLong() }
                .one()
                .awaitSingle()

            mediSbjt.copy(hospMediSbjtId = newId)
        }
    }

    override suspend fun deleteMediSbjtByCareInstIdAndCodesNotIn(
        careInstId: String,
        codes: List<String>
    ): Int {
        val notInCondition = if (codes.isNotEmpty()) {
            val placeholders = codes.indices.joinToString(",") { ":code$it" }
            "AND medi_sbjt_cd NOT IN ($placeholders)"
        } else {
            ""
        }

        val sql = DEL_MEDI_SBJT_NOT_IN_CODES
            .replace("!!NOT_IN_CONDITION!!", notInCondition)

        var spec = salesDbClient.sql(sql).bind("careInstId", careInstId)
        codes.forEachIndexed { index, code ->
            spec = spec.bind("code$index", code)
        }

        return spec.fetch()
            .rowsUpdated()
            .awaitSingleOrNull()?.toInt() ?: 0
    }

    // ========================================
    // HospitalDevice Queries
    // ========================================

    override suspend fun findDeviceByCareInstIdAndCode(
        careInstId: String,
        deviceCd: String
    ): HospitalDevice? {
        return salesDbClient.sql(SEL_DEVICE_BY_CARE_INST_ID_AND_CODE)
            .bind("careInstId", careInstId)
            .bind("deviceCd", deviceCd)
            .map { row, _ -> row.toHospitalDevice() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun findAllDeviceCodesByCareInstId(careInstId: String): List<String> {
        return salesDbClient.sql(SEL_ALL_DEVICE_CODES_BY_CARE_INST_ID)
            .bind("careInstId", careInstId)
            .map { row, _ -> row.get("device_cd", String::class.java)!! }
            .all()
            .collectList()
            .awaitSingle()
    }

    override suspend fun upsertHospitalDevice(device: HospitalDevice): HospitalDevice {
        val existing = device.careInstId?.let { careInstId ->
            findDeviceByCareInstIdAndCode(careInstId, device.deviceCd)
        }

        return if (existing != null) {
            // Update existing record
            var spec = salesDbClient.sql(UPD_HOSPITAL_DEVICE)
                .bind("hospDeviceId", existing.hospDeviceId!!)
                .bind("deviceCd", device.deviceCd)
                .bind("updater", device.updater)
                .bind("updateDtime", device.updateDtime)

            spec = bindNullableString(spec, "deviceNm", device.deviceNm)
            spec = bindNullableInt(spec, "deviceCnt", device.deviceCnt)

            spec.fetch()
                .rowsUpdated()
                .awaitSingle()

            device.copy(hospDeviceId = existing.hospDeviceId)
        } else {
            // Insert new record
            var spec = salesDbClient.sql(INS_HOSPITAL_DEVICE)
                .bind("deviceCd", device.deviceCd)
                .bind("useYn", device.useYn)
                .bind("creator", device.creator)
                .bind("createDtime", device.createDtime)
                .bind("updater", device.updater)
                .bind("updateDtime", device.updateDtime)

            spec = bindNullableString(spec, "careInstId", device.careInstId)
            spec = bindNullableString(spec, "deviceNm", device.deviceNm)
            spec = bindNullableInt(spec, "deviceCnt", device.deviceCnt)

            val newId = spec
                .map { row, _ -> row.get("hosp_device_id", Long::class.java)!!.toLong() }
                .one()
                .awaitSingle()

            device.copy(hospDeviceId = newId)
        }
    }

    override suspend fun deleteDeviceByCareInstIdAndCodesNotIn(
        careInstId: String,
        codes: List<String>
    ): Int {
        val notInCondition = if (codes.isNotEmpty()) {
            val placeholders = codes.indices.joinToString(",") { ":code$it" }
            "AND device_cd NOT IN ($placeholders)"
        } else {
            ""
        }

        val sql = DEL_DEVICE_NOT_IN_CODES
            .replace("!!NOT_IN_CONDITION!!", notInCondition)

        var spec = salesDbClient.sql(sql).bind("careInstId", careInstId)
        codes.forEachIndexed { index, code ->
            spec = spec.bind("code$index", code)
        }

        return spec.fetch()
            .rowsUpdated()
            .awaitSingleOrNull()?.toInt() ?: 0
    }

    // ========================================
    // Helper methods for nullable binding
    // ========================================

    private fun bindNullableString(
        spec: DatabaseClient.GenericExecuteSpec,
        name: String,
        value: String?
    ): DatabaseClient.GenericExecuteSpec {
        return if (value != null) {
            spec.bind(name, value)
        } else {
            spec.bindNull(name, String::class.java)
        }
    }

    private fun bindNullableInt(
        spec: DatabaseClient.GenericExecuteSpec,
        name: String,
        value: Int?
    ): DatabaseClient.GenericExecuteSpec {
        return if (value != null) {
            spec.bind(name, value)
        } else {
            spec.bindNull(name, Integer::class.java)
        }
    }

    private fun bindNullableDouble(
        spec: DatabaseClient.GenericExecuteSpec,
        name: String,
        value: Double?
    ): DatabaseClient.GenericExecuteSpec {
        return if (value != null) {
            spec.bind(name, value)
        } else {
            spec.bindNull(name, java.lang.Double::class.java)
        }
    }
}
