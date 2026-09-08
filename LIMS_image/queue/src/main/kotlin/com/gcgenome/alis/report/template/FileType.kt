package com.gcgenome.alis.report.template

import java.util.*

enum class FileType {
    GENERAL, PDF, JPG, JPG_PER_PAGE, ETC, TEXT_SHORTER, TEXT, JSON, CSV;

    fun fileName(fileName : String) : String{
        return when(this){
            GENERAL, PDF, JPG, JPG_PER_PAGE, ETC, CSV -> fileName
            else -> ""
        }
    }

    fun fileData(fileData : ByteArray?) : String{
        if(fileData == null) return ""
        return when(this){
            GENERAL, PDF, JPG, JPG_PER_PAGE, ETC, CSV -> Base64.getEncoder().encodeToString(fileData)
            else -> ""
        }
    }

    fun extension() : String{
        return when(this){
            PDF -> "pdf"
            GENERAL, JPG, JPG_PER_PAGE, ETC -> "jpg"
            CSV -> "csv"
            else -> ""
        }
    }

    fun fileSize(fileData : ByteArray?) : String {
        if(fileData == null) return "50"
        return when(this){
            GENERAL, PDF, JPG, JPG_PER_PAGE, CSV, ETC -> fileData.size.toLong().toString()
            else -> ""
        }
    }


}
