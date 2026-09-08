package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoCreateCommand
import com.idrsys.ailis.base.application.dto.response.BatchJobInfoResponse
import com.idrsys.ailis.base.application.dto.response.ScheduledBatchJobResponse
import com.idrsys.ailis.base.domain.model.BatchJobInfo
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.time.LocalDateTime

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
interface BatchJobInfoMapper {

    @Mappings(
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "crDtime"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "crDtime"),
        Mapping(target = "useYn", constant = "true")
    )
    fun toDomain(command: BatchJobInfoCreateCommand, creator: String, crDtime: LocalDateTime): BatchJobInfo

    @Mapping(target = "batchTypeCdNm", ignore = true)
    fun toResponse(batchJobInfo: BatchJobInfo): BatchJobInfoResponse

    /**
     * 스케줄링용 경량 응답으로 변환
     * Inner API 전용: 배치 작업 스케줄링에 필요한 최소 정보만 매핑
     */
    fun toScheduledResponse(batchJobInfo: BatchJobInfo): ScheduledBatchJobResponse
}
