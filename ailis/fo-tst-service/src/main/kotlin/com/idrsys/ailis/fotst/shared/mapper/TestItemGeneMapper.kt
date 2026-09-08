package com.idrsys.ailis.fotst.shared.mapper

import com.idrsys.ailis.fotst.application.dto.query.FoGeneSimpleInfo
import com.idrsys.ailis.fotst.application.dto.query.GeneDiseaseInfo
import com.idrsys.ailis.fotst.application.dto.query.TestItemGeneSimpleInfo
import com.idrsys.ailis.fotst.application.dto.response.FoGeneSimpleResponse
import com.idrsys.ailis.fotst.application.dto.response.GeneDiseaseResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemGeneSimpleResponse
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
abstract class TestItemGeneMapper {
    abstract fun toSimpleResponse(info: TestItemGeneSimpleInfo): TestItemGeneSimpleResponse
    abstract fun toFoGeneSimpleResponse(info: FoGeneSimpleInfo): FoGeneSimpleResponse
    abstract fun toGeneDiseaseResponse(info: GeneDiseaseInfo): GeneDiseaseResponse
}
