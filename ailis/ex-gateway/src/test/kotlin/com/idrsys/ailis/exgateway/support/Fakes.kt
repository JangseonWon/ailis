package com.idrsys.ailis.exgateway.support

import java.lang.reflect.Proxy

/**
 * 테스트용: 인터페이스의 모든 메서드가 UnsupportedOperationException 을 던지는 기본 구현을 만든다.
 *
 * `object : ReqServicePort by unsupported<ReqServicePort>() { override suspend fun onlyThis() = ... }` 처럼
 * 필요한 메서드만 override 해서 쓴다. 스텁하지 않은 메서드가 호출되면 즉시 실패하므로,
 * 서비스가 의도치 않은 포트 메서드를 부르는지도 함께 드러난다.
 */
inline fun <reified T : Any> unsupported(): T =
    Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, _ ->
        throw UnsupportedOperationException("stub 되지 않은 메서드 호출: ${T::class.simpleName}.${method.name}")
    } as T
