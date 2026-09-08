package com.idrsys.ailis.datacoll.adapter.repository.sales

// ========================================
// HospitalMst SQL Queries
// ========================================

val SEL_CUST_WITH_HOSPITAL_MST = """
    SELECT cm.cust_mst_id,
           cm.care_inst_id,
           hm.care_inst_id AS hm_care_inst_id,
           hm.encp_care_inst_no,
           hm.care_inst_no,
           hm.care_inst_nm,
           hm.asrt_cd,
           hm.estb_div_nm,
           hm.sido_cd,
           hm.sido_nm,
           hm.sggu_cd,
           hm.sggu_nm,
           hm.emd,
           hm.zipcd,
           hm.addr,
           hm.telno,
           hm.hp_url,
           hm.open_dt,
           hm.close_dt,
           hm.dr_cnt,
           hm.sickbed_cnt,
           hm.map_codn_x,
           hm.map_codn_y,
           hm.use_yn,
           hm.creator,
           hm.create_dtime,
           hm.updater,
           hm.update_dtime
      FROM sales_scm.scs_cust_mst cm
      LEFT JOIN sales_scm.scs_hosp_mst hm on cm.care_inst_id = hm.care_inst_id
     WHERE cm.care_inst_id IS NOT NULL
       AND hm.use_yn = true
""".trimIndent()

val SEL_HOSPITAL_MST_BY_ENCP_CARE_INST_NO = """
    SELECT care_inst_id, encp_care_inst_no, care_inst_no, care_inst_nm,
           asrt_cd, estb_div_nm, sido_cd, sido_nm, sggu_cd, sggu_nm,
           emd, zipcd, addr, telno, hp_url, open_dt, close_dt,
           dr_cnt, sickbed_cnt, map_codn_x, map_codn_y,
           use_yn, creator, create_dtime, updater, update_dtime
      FROM sales_scm.scs_hosp_mst
     WHERE encp_care_inst_no = :encpCareInstNo
""".trimIndent()

val UPD_HOSPITAL_MST = """
    UPDATE sales_scm.scs_hosp_mst SET
        asrt_cd = :asrtCd,
        encp_care_inst_no = :encpCareInstNo,
        care_inst_nm = :careInstNm,
        addr = :addr,
        sido_cd = :sidoCd,
        sido_nm = :sidoNm,
        sggu_cd = :sgguCd,
        sggu_nm = :sgguNm,
        emd = :emd,
        zipcd = :zipcd,
        telno = :telno,
        hp_url = :hpUrl,
        open_dt = :openDt,
        dr_cnt = :drCnt,
        map_codn_x = :mapCodnX,
        map_codn_y = :mapCodnY,
        updater = :updater,
        update_dtime = :updateDtime
    WHERE care_inst_id = :careInstId
""".trimIndent()

val INS_HOSPITAL_MST = """
    INSERT INTO sales_scm.scs_hosp_mst (
        care_inst_id, care_inst_nm, encp_care_inst_no, addr, telno, hp_url,
        sido_cd, sido_nm, sggu_cd, sggu_nm, zipcd, open_dt, dr_cnt,
        map_codn_x, map_codn_y, use_yn, creator, create_dtime, updater, update_dtime,
        emd, asrt_cd, close_dt, estb_div_nm, sickbed_cnt, care_inst_no
    ) VALUES (
        :careInstId, :careInstNm, :encpCareInstNo, :addr, :telno, :hpUrl,
        :sidoCd, :sidoNm, :sgguCd, :sgguNm, :zipcd, :openDt, :drCnt,
        :mapCodnX, :mapCodnY, :useYn, :creator, :createDtime, :updater, :updateDtime,
        :emd, :asrtCd, :closeDt, :estbDivNm, :sickbedCnt, :careInstNo
    )
""".trimIndent()

// ========================================
// HospitalMediSbjt SQL Queries
// ========================================

val SEL_MEDI_SBJT_BY_CARE_INST_ID_AND_CODE = """
    SELECT hosp_medi_sbjt_id, care_inst_id, medi_sbjt_cd, medi_sbjt_nm,
           medi_sbjt_mdsp_cnt, selcare_dr_cnt, use_yn,
           creator, create_dtime, updater, update_dtime
      FROM sales_scm.scs_hosp_medi_sbjt
     WHERE care_inst_id = :careInstId AND medi_sbjt_cd = :mediSbjtCd
""".trimIndent()

val SEL_ALL_MEDI_SBJT_CODES_BY_CARE_INST_ID = """
    SELECT medi_sbjt_cd
      FROM sales_scm.scs_hosp_medi_sbjt
     WHERE care_inst_id = :careInstId
""".trimIndent()

val UPD_HOSPITAL_MEDI_SBJT = """
    UPDATE sales_scm.scs_hosp_medi_sbjt SET
        medi_sbjt_cd = :mediSbjtCd,
        medi_sbjt_nm = :mediSbjtNm,
        medi_sbjt_mdsp_cnt = :mediSbjtMdspCnt,
        updater = :updater,
        update_dtime = :updateDtime
    WHERE hosp_medi_sbjt_id = :hospMediSbjtId
""".trimIndent()

val INS_HOSPITAL_MEDI_SBJT = """
    INSERT INTO sales_scm.scs_hosp_medi_sbjt (
        care_inst_id, medi_sbjt_cd, medi_sbjt_nm, medi_sbjt_mdsp_cnt,
        use_yn, creator, create_dtime, updater, update_dtime, selcare_dr_cnt
    ) VALUES (
        :careInstId, :mediSbjtCd, :mediSbjtNm, :mediSbjtMdspCnt,
        :useYn, :creator, :createDtime, :updater, :updateDtime, :selcareDrCnt
    )
    RETURNING hosp_medi_sbjt_id
""".trimIndent()

val DEL_MEDI_SBJT_NOT_IN_CODES = """
    DELETE FROM sales_scm.scs_hosp_medi_sbjt
     WHERE care_inst_id = :careInstId
       !!NOT_IN_CONDITION!!
""".trimIndent()

// ========================================
// HospitalDevice SQL Queries
// ========================================

val SEL_DEVICE_BY_CARE_INST_ID_AND_CODE = """
    SELECT hosp_device_id, care_inst_id, device_cd, device_nm, device_cnt,
           use_yn, creator, create_dtime, updater, update_dtime
      FROM sales_scm.scs_hosp_device
     WHERE care_inst_id = :careInstId AND device_cd = :deviceCd
""".trimIndent()

val SEL_ALL_DEVICE_CODES_BY_CARE_INST_ID = """
    SELECT device_cd
      FROM sales_scm.scs_hosp_device
     WHERE care_inst_id = :careInstId
""".trimIndent()

val UPD_HOSPITAL_DEVICE = """
    UPDATE sales_scm.scs_hosp_device SET
        device_cd = :deviceCd,
        device_nm = :deviceNm,
        device_cnt = :deviceCnt,
        updater = :updater,
        update_dtime = :updateDtime
    WHERE hosp_device_id = :hospDeviceId
""".trimIndent()

val INS_HOSPITAL_DEVICE = """
    INSERT INTO sales_scm.scs_hosp_device (
        care_inst_id, device_cd, device_nm, device_cnt,
        use_yn, creator, create_dtime, updater, update_dtime
    ) VALUES (
        :careInstId, :deviceCd, :deviceNm, :deviceCnt,
        :useYn, :creator, :createDtime, :updater, :updateDtime
    )
    RETURNING hosp_device_id
""".trimIndent()

val DEL_DEVICE_NOT_IN_CODES = """
    DELETE FROM sales_scm.scs_hosp_device
     WHERE care_inst_id = :careInstId
       !!NOT_IN_CONDITION!!
""".trimIndent()
