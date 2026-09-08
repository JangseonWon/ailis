package com.idrsys.ailis.exgateway.infrastructure.sftp

import com.idrsys.ailis.exgateway.infrastructure.config.SftpProperties
import com.jcraft.jsch.ChannelSftp
import com.jcraft.jsch.JSch
import com.jcraft.jsch.Session
import com.jcraft.jsch.SftpException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Service

private val logger = KotlinLogging.logger {}

@Service
class SftpService(private val props: SftpProperties) {

    private fun openSession(): Session {
        val jsch = JSch()
        return jsch.getSession(props.username, props.host, props.port).apply {
            setPassword(props.password)
            setConfig("StrictHostKeyChecking", "no")
            connect()
        }
    }

    /** 파일이 존재하면 size 반환, 없으면 null */
    suspend fun stat(remotePath: String): Long? {
        return withContext(Dispatchers.IO) {
            val session = openSession()
            val channel = session.openChannel("sftp") as ChannelSftp
            channel.connect()
            try {
                channel.lstat(remotePath).size.also {
                    logger.debug { "SFTP stat: $remotePath ($it bytes)" }
                }
            } catch (e: SftpException) {
                if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                    logger.debug { "SFTP 파일 없음: $remotePath" }
                    null
                } else {
                    throw e
                }
            } finally {
                channel.disconnect()
                session.disconnect()
            }
        }
    }

    suspend fun download(remotePath: String): ByteArray? {
        return withContext(Dispatchers.IO) {
            val session = openSession()
            val channel = session.openChannel("sftp") as ChannelSftp
            channel.connect()
            try {
                channel.get(remotePath).readBytes().also {
                    logger.debug { "SFTP 다운로드 완료: $remotePath (${it.size} bytes)" }
                }
            } catch (e: SftpException) {
                if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                    logger.debug { "SFTP 파일 없음: $remotePath" }
                    null
                } else {
                    throw e
                }
            } finally {
                channel.disconnect()
                session.disconnect()
            }
        }
    }
}
