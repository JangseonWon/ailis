package com.idrsys.ailis.req.domain.model

import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime
import java.util.*

@Table("tst_scm.rup_api_req_ref_stg")
class ExternalReferenceInfo(
    apiReqRefStgId: String? = null,
    custCd: String,
    custTstReqNo: String,
    refCd: String,
    refCont: String,
    createDtime: LocalDateTime
): Persistable<String> {
    @Id
    @UuidGeneratedId(idFieldName = "apiReqRefStgId")
    @Column("api_req_ref_stg_id")
    val apiReqRefStgId: String? = apiReqRefStgId

    @Column("cust_cd")
    var custCd: String = custCd
        private set

    @Column("cust_tst_req_no")
    var custTstReqNo: String = custTstReqNo
        private set

    @Column("ref_cd")
    var refCd: String = refCd
        private set

    @Column("ref_cont")
    var refCont: String = refCont
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set

    @Transient
    private var isNewRecord: Boolean = false

    override fun getId(): String? = apiReqRefStgId
    override fun isNew(): Boolean = isNewRecord || apiReqRefStgId == null

    companion object {
        fun create(
            custCd: String,
            custTstReqNo: String,
            refCd: String,
            refCont: String
        ): ExternalReferenceInfo {
            return ExternalReferenceInfo(
                apiReqRefStgId = UUID.randomUUID().toString(),
                custCd = custCd,
                custTstReqNo = custTstReqNo,
                refCd = refCd,
                refCont = refCont,
                createDtime = LocalDateTime.now()
            ).apply { this.isNewRecord = true }
        }
    }
}