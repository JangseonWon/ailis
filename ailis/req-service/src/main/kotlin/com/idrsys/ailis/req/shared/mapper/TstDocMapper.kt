package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.TstDocInfo
import com.idrsys.ailis.req.application.dto.response.TstDocResponse
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings

/**
 * 검사의뢰 제출서류 객체 변환.
 *
 * `docDivNm`(서류구분명)과 `orgFileName`(표시용 파일명)은 [TstDocInfo] 에 그대로 있는 값이 아니라
 * 각각 시스템코드 대응 enum 조회와 "없으면 S3 키의 마지막 세그먼트" 폴백이 필요하다.
 * 그래서 이 둘만 서비스에서 계산해 파라미터로 넘기고, 나머지는 이름 기준으로 매핑한다.
 */
@Mapper(componentModel = "spring")
abstract class TstDocMapper {

    @Mappings(
        Mapping(target = "docDivNm", source = "docDivNm"),
        Mapping(target = "orgFileName", source = "orgFileName")
    )
    abstract fun toResponse(
        info: TstDocInfo,
        docDivNm: String?,
        orgFileName: String?
    ): TstDocResponse
}
