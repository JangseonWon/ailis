package com.idrsys.ailis.sales.adapter.persistence.mapper

import com.idrsys.ailis.sales.domain.model.CollectionBill
import io.r2dbc.spi.Row
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toCollectionBill(): CollectionBill {
    return CollectionBill(
        colbillId = this.get("colbill_id", String::class.java),
        custCd = this.get("cust_cd", String::class.java)!!,
        colbillDt = this.get("colbill_dt", LocalDate::class.java)!!,
        payMethodCd = this.get("pay_method_cd", String::class.java)!!,
        payAmt = this.get("pay_amt", BigDecimal::class.java)!!,
        cardPayId = this.get("card_pay_id", String::class.java),
        bankDepositId = this.get("bank_deposit_id", String::class.java),
        cardCompCd = this.get("card_comp_cd", String::class.java),
        cardCompNm = this.get("card_comp_nm", String::class.java),
        cardApprNo = this.get("card_appr_no", String::class.java),
        cardNo = this.get("card_no", String::class.java),
        cardBillNo = this.get("card_bill_no", String::class.java),
        instlMonth = this.get("instl_month", String::class.java),
        accountYear = this.get("account_year", String::class.java),
        surecpSlstmtNo = this.get("surecp_slstmt_no", String::class.java),
        salesSlstmtNo = this.get("sales_slstmt_no", String::class.java),
        advreceYn = (this.get("advrece_yn") as? Boolean) ?: false,
        closingCd = this.get("closing_cd", String::class.java),
        colledgerId = this.get("colledger_id", String::class.java),
        sendYn = (this.get("send_yn") as? Boolean) ?: false,
        remark = this.get("remark", String::class.java),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!,
    )
}
