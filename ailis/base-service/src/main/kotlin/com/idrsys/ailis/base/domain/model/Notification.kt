package com.idrsys.ailis.base.domain.model

import com.idrsys.ailis.base.application.dto.request.notification.NotificationUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("base_scm.cco_noti")
class Notification(
    notiId: Long? = null,
    notiTypeCd: String,
    notiTitle: String,
    notiCont: String,
    putupYn: Boolean = false,
    popNotiYn: Boolean = false,
    topPutupStartDt: LocalDate? = null,
    topPutupEndDt: LocalDate? = null,
    readCnt: Int? = 0,
    rprsImgFileGrupNo: Int? = null,
    notiAtchFileGrupNo: Int? = null,
    useYn: Boolean = true,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<Long> {

    @Id
    @Column("noti_id")
    val notiId: Long? = notiId

    @Column("noti_type_cd")
    var notiTypeCd: String = notiTypeCd
        private set

    @Column("noti_title")
    var notiTitle: String = notiTitle
        private set

    @Column("noti_cont")
    var notiCont: String = notiCont
        private set

    @Column("putup_yn")
    var putupYn: Boolean = putupYn
        private set

    @Column("pop_noti_yn")
    var popNotiYn: Boolean = popNotiYn
        private set

    @Column("top_putup_start_dt")
    var topPutupStartDt: LocalDate? = topPutupStartDt
        private set

    @Column("top_putup_end_dt")
    var topPutupEndDt: LocalDate? = topPutupEndDt
        private set

    @Column("read_cnt")
    var readCnt: Int? = readCnt
        private set

    @Column("rprs_img_file_grup_no")
    var rprsImgFileGrupNo: Int? = rprsImgFileGrupNo
        private set

    @Column("noti_atch_file_grup_no")
    var notiAtchFileGrupNo: Int? = notiAtchFileGrupNo
        private set

    @Column("use_yn")
    var useYn: Boolean = useYn
        private set

    @Column("creator")
    var creator: String = creator
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set

    @Column("updater")
    var updater: String = updater
        private set

    @Column("update_dtime")
    var updateDtime: LocalDateTime = updateDtime
        private set


    @Transient
    private var _isNew: Boolean = (notiId == null)

    /** 신규 저장 강제 필요 시 호출 (테스트/특수 케이스) */
    fun setAsNew() { _isNew = true }

    override fun getId(): Long? = notiId
    override fun isNew(): Boolean = _isNew || notiId == null

    /** 수정(전체 갱신용) */
    fun update(cmd: NotificationUpdateCommand, actor: String) {
        this.notiTypeCd = cmd.notiTypeCd
        this.notiTitle = cmd.notiTitle
        this.notiCont = cmd.notiCont
        this.putupYn = cmd.putupYn
        this.popNotiYn = cmd.popNotiYn
        this.topPutupStartDt = cmd.topPutupStartDt
        this.topPutupEndDt = cmd.topPutupEndDt
        this.rprsImgFileGrupNo = cmd.rprsImgFileGrupNo
        this.notiAtchFileGrupNo = cmd.notiAtchFileGrupNo
        this.useYn = cmd.useYn
        this.updater = actor
        this.updateDtime = LocalDateTime.now()
    }

    fun delete(actor: String) {
        this.useYn = false
        this.updater = actor
        this.updateDtime = LocalDateTime.now()
    }

    /** 조회수 증가 */
    fun increaseReadCount() {
        this.readCnt = (this.readCnt ?: 0) + 1
        this.updateDtime = LocalDateTime.now()
    }

    /** 게시/비게시 토글 */
    fun togglePutup(putup: Boolean, actor: String) {
        this.putupYn = putup
        this.updater = actor
        this.updateDtime = LocalDateTime.now()
    }
}
