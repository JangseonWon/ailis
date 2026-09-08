package com.gcgenome.alis.errors

open class BaseException(m : String, c : Throwable? = null) : RuntimeException(m, c) {
}