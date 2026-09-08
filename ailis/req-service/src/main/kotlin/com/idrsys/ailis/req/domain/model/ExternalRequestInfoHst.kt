package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.payload.ExternalRequestCommand
import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime
import java.util.*

@Table("tst_scm.rup_api_req_stg_hst")
class ExternalRequestInfoHst(
    apiReqHstId: String? = null,
    apiReqStgId: String? = null,
    custCd: String,
    custTstReqNo: String,
    custTstCd: String,
    reqDtime: LocalDateTime,
    rawReqBody: Any,
    createDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @UuidGeneratedId(idFieldName = "apiReqHstId")
    @Column("api_req_hst_id")
    val apiReqHstId: String? = apiReqHstId

    @Column("api_req_stg_id")
    var apiReqStgId: String? = apiReqStgId
        private set

    @Column("cust_cd")
    var custCd: String = custCd
        private set

    @Column("cust_tst_req_no")
    var custTstReqNo: String = custTstReqNo
        private set

    @Column("cust_tst_cd")
    var custTstCd: String = custTstCd
        private set

    @Column("req_dtime")
    var reqDtime: LocalDateTime = reqDtime
        private set

    @Column("raw_req_body")
    var rawReqBody: Any = rawReqBody
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set

    @Transient
    private var isNewRecord: Boolean = false

    override fun getId(): String? = apiReqHstId
    override fun isNew(): Boolean = isNewRecord || apiReqHstId == null

    companion object {
        fun create(source: ExternalRequestCommand, rawReqBody: Any): ExternalRequestInfoHst {
            return ExternalRequestInfoHst(
                apiReqHstId = UUID.randomUUID().toString(),
                apiReqStgId = source.apiReqStgId,
                custCd = source.custCd,
                custTstReqNo = source.custTstReqNo,
                custTstCd = source.custTstCd,
                reqDtime = source.createDtime!!,
                rawReqBody = rawReqBody,
                createDtime = LocalDateTime.now()
            ).apply { this.isNewRecord = true }
        }
    }
}