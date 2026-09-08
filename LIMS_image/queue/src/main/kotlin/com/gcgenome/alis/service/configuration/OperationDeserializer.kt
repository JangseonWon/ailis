package com.gcgenome.alis.service.configuration

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.deser.std.StdDeserializer
import com.gcgenome.alis.models.Operation
import com.gcgenome.alis.models.OperationWithPageEnum
import com.gcgenome.alis.models.OperationWithoutPageEnum
import com.gcgenome.alis.models.PseudoOperation

class OperationDeserializer : StdDeserializer<Operation>(Operation::class.java) {
    private val pseudoOperationNames = PseudoOperation.values().map(PseudoOperation::name).toSet()
    private val operationWithoutPageEnumNames = OperationWithoutPageEnum.values().map(OperationWithoutPageEnum::name).toSet()
    private val operationWithPageEnumNames = OperationWithPageEnum.values().map(OperationWithPageEnum::name).toSet()
    override fun deserialize(p: JsonParser?, ctxt: DeserializationContext?): Operation {
        val mapper = p!!.codec as ObjectMapper
        val enum = mapper.readValue(p, String::class.java)
        return when {
            pseudoOperationNames.contains(enum) -> PseudoOperation.valueOf(enum)
            operationWithPageEnumNames.contains(enum) -> OperationWithPageEnum.valueOf(enum)
            operationWithoutPageEnumNames.contains(enum) -> OperationWithoutPageEnum.valueOf(enum)
            else -> throw IllegalArgumentException("유효하지 않은 Operation!")
        }

    }
}