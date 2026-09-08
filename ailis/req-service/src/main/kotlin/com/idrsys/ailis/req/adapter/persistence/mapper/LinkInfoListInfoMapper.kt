package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.LinkInfoListInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Maps a [Row] to a [LinkInfoListInfo] object.
 */
internal fun Row.toLinkInfoListInfo(): LinkInfoListInfo {
    return LinkInfoListInfo(
        barcode = this.get("barcode", String::class.java)!!,
        clogordercode = this.get("clogordercode", String::class.java)!!,
        clogtestname = this.get("clogtestname", String::class.java)!!,
        itemcd = this.get("itemcd", String::class.java)!!,
        reqdte = this.get("reqdte", String::class.java)!!,
        clabregdate = this.get("clabregdate", LocalDate::class.java)!!,
        reqno = this.get("reqno", String::class.java)!!,
        patnm = this.get("patnm", String::class.java)!!,
        hosno = this.get("hosno", String::class.java)!!,
        idno = this.get("idno", String::class.java)!!,
        age = this.get("age", Integer::class.java)!!.toInt(),
        sex = this.get("sex", String::class.java)!![0],  // CHAR type returned as String
        hosplc = this.get("hosplc", String::class.java)!!,
        docnm = this.get("docnm", String::class.java)!!,
        sampcd = this.get("sampcd", String::class.java)!!,
        sampnm = this.get("sampnm", String::class.java)!!,
        hosloc = this.get("hosloc", String::class.java)!!,
        brccd = this.get("brccd", String::class.java)!!,
        brcnm = this.get("brcnm", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        creator = this.get("creator", String::class.java)!!,
        huploadtime = this.get("huploadtime", LocalDateTime::class.java)!!
    )
}
