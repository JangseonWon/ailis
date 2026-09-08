package com.idrsys.common.kor2dbc.generator

import kotlinx.coroutines.reactor.mono
import org.reactivestreams.Publisher
import org.springframework.data.r2dbc.mapping.OutboundRow
import org.springframework.data.r2dbc.mapping.event.BeforeSaveCallback
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.sql.SqlIdentifier
import org.springframework.r2dbc.core.Parameter
import com.github.f4b6a3.uuid.UuidCreator
import java.util.*

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FIELD)
annotation class UuidGeneratedId(val idFieldName: String = "id")

/**
 * ID가 없는 엔티티에 대해 UUID를 ID로 생성하여 할당하는 제네릭 콜백
 */
class UuidIdGeneratorCallback<T : Any> : BeforeSaveCallback<T> {
    override fun onBeforeSave(entity: T, row: OutboundRow, table: SqlIdentifier): Publisher<T> = mono {
        try {
            // UuidGeneratedId 어노테이션이 붙은 필드를 찾습니다.
            val annotatedIdField = entity::class.java.declaredFields.firstOrNull { field ->
                field.isAnnotationPresent(UuidGeneratedId::class.java)
            }

            // 어노테이션이 존재하면 idField 속성값을 가져옵니다.
            if (annotatedIdField != null) {
                val uuidAnnotation = annotatedIdField.getAnnotation(UuidGeneratedId::class.java)
                val idFieldName = uuidAnnotation.idFieldName

                // 실제 ID 필드에 접근
                val idField = entity::class.java.getDeclaredField(idFieldName)
                idField.isAccessible = true

                if (idField.get(entity) == null) {
                    val newId = UuidCreator.getTimeOrderedEpoch().toString()
                    idField.set(entity, newId)

                    // @Column 애노테이션에서 실제 DB 컬럼명 추출
                    val dbColumnName = if (idField.isAnnotationPresent(Column::class.java)) {
                        idField.getAnnotation(Column::class.java).value
                    } else {
                        idFieldName
                    }

                    row[SqlIdentifier.unquoted(dbColumnName)] = Parameter.from(newId)
                }
            }
        } catch (e: Exception) {
            // 필드가 없거나 접근 오류 시 예외 처리
            throw IllegalStateException("ID 생성 오류: ${e.message}", e)
        }

        entity
    }

}
