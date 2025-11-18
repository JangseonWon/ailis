package com.idrsys.security.exception

import com.idrsys.security.domain.LoginErrCode
import java.lang.RuntimeException

class AuthException(val errInfo: LoginErrCode) : RuntimeException()