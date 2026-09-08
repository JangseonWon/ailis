package com.idrsys.ailis.req.support

import java.lang.reflect.Proxy

/**
 * 테스트용: 인터페이스의 모든 메서드가 UnsupportedOperationException 을 던지는 기본 구현을 만든다.
 *
 * `object : SomeRepository by unsupported<SomeRepository>() { override suspend fun onlyThis() = ... }` 처럼
 * 필요한 메서드만 override 해서 쓴다. 메서드가 수십 개인 저장소 인터페이스를 테스트마다 전부 구현하지 않기 위한 장치다.
 * 스텁하지 않은 메서드가 호출되면 즉시 실패하므로, 서비스가 의도치 않은 저장소 메서드를 부르는지도 함께 드러난다.
 */
inline fun <reified T : Any> unsupported(): T =
    Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, _ ->
        throw UnsupportedOperationException("stub 되지 않은 메서드 호출: ${T::class.simpleName}.${method.name}")
    } as T
