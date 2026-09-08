package com.idrsys.ailis.datacoll.domain.enums

enum class RoutingKey(val code: String) {
    LOGIN_ADMIN_SUCCEEDED("login.admin.succeeded"),
    LOGIN_ADMIN_FAILED("login.admin.failedpwd"),
    ACTIVE_LOG_API_CALLED("active-log.api-called"),
    RUN_BATCHJOB_REQED("batch-job.run-requested"),
    BATCHJOB_SCHEDULE_REQED("batch-job.schedule-requested"),
    BATCHJOB_CANCEL_REQED("batch-job.cancel-requested"),
    ALARM_QNA_REGISTERED("alarm.qna.registered"),
}
