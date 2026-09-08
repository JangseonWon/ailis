package com.gcgenome.alis

import com.gcgenome.alis.models.*
import com.gcgenome.alis.models.OperationWithPageEnum.CREATE_IMG_DIV
import com.gcgenome.alis.models.OperationWithPageEnum.SEND_GENERAL
import com.gcgenome.alis.models.OperationWithoutPageEnum.*
import com.gcgenome.alis.models.PseudoOperation.GENERAL_FILE
import java.time.LocalDate
import java.util.*

val panelUUID = UUID.randomUUID().toString()
val cmaUUID = UUID.randomUUID().toString()
val cmaImg = listOf(
    UUID.randomUUID().toString(),
    UUID.randomUUID().toString(),
    UUID.randomUUID().toString(),
    UUID.randomUUID().toString(),
    UUID.randomUUID().toString(),
    UUID.randomUUID().toString(),
    UUID.randomUUID().toString(),
    UUID.randomUUID().toString()
)
val panelPdf = RequestBundle::class.java.classLoader.getResourceAsStream("테스트용도.pdf").readAllBytes()
val cmaPdf = RequestBundle::class.java.classLoader.getResourceAsStream("20210510-171-5025.pdf").readAllBytes()
val cmaIgmFiles = listOf(
    RequestBundle::class.java.classLoader.getResourceAsStream("img0.jpg").readAllBytes(),
    RequestBundle::class.java.classLoader.getResourceAsStream("img1.jpg").readAllBytes(),
    RequestBundle::class.java.classLoader.getResourceAsStream("img2.jpg").readAllBytes(),
    RequestBundle::class.java.classLoader.getResourceAsStream("img3.jpg").readAllBytes(),
    RequestBundle::class.java.classLoader.getResourceAsStream("img4.jpg").readAllBytes(),
    RequestBundle::class.java.classLoader.getResourceAsStream("img5.jpg").readAllBytes(),
    RequestBundle::class.java.classLoader.getResourceAsStream("img6.jpg").readAllBytes(),
    RequestBundle::class.java.classLoader.getResourceAsStream("img7.jpg").readAllBytes()
)
val fileMap = mapOf(
    panelUUID to panelPdf,
    cmaUUID to cmaPdf,
    cmaImg[0] to cmaIgmFiles[0],
    cmaImg[1] to cmaIgmFiles[1],
    cmaImg[2] to cmaIgmFiles[2],
    cmaImg[3] to cmaIgmFiles[3],
    cmaImg[4] to cmaIgmFiles[4],
    cmaImg[5] to cmaIgmFiles[5],
    cmaImg[6] to cmaIgmFiles[6],
    cmaImg[7] to cmaIgmFiles[7]
)
fun uuidToFile(uuid: String): ByteArray? {
    return fileMap[uuid]
}

val cmaRequest = RequestBundle(
    identifier = UUID.randomUUID(),
    requests = listOf(
        AlisRequest(
            fileId = cmaUUID,
            operation = CREATE_IMG_TOTAL
        ),
        AlisRequest(
            fileId = cmaUUID,
            operation = SEND_PDF
        ),
        AlisRequest(
            fileId = cmaUUID,
            operation = CREATE_IMG_DIV
        ),
        AlisRequest(
            operation = CREATE_IMG_DIV,
            fileId = cmaUUID,
        ),
        AlisRequest(
            operation = SEND_VARIANTS,
            variantResults = listOf(
                AlisVariantResult(0, "Gene", "RAD50"),
                AlisVariantResult(0, "DNA Change", "c.353T>C"),
                AlisVariantResult(0, "Class", "VUS"),
                AlisVariantResult(1, "Gene", "MLH1"),
                AlisVariantResult(1, "DNA Change", "c.2264G>C"),
                AlisVariantResult(1, "Class", "VUS")
            )
        ),
        AlisRequest(
            operation = SEND_GENERAL,
            fileId = cmaImg[0]
            ),
        AlisRequest(
            operation = GENERAL_FILE,
            fileId = cmaImg[1]
        ),
        AlisRequest(
            operation = GENERAL_FILE,
            fileId = cmaImg[2]
        ),
        AlisRequest(
            operation = GENERAL_FILE,
            fileId = cmaImg[3]
        ),
        AlisRequest(
            operation = GENERAL_FILE,
            fileId = cmaImg[4]
        ),
        AlisRequest(
            operation = GENERAL_FILE,
            fileId = cmaImg[5]
        ),
        AlisRequest(
            operation = GENERAL_FILE,
            fileId = cmaImg[6]
        ),
        AlisRequest(
            operation = GENERAL_FILE,
            fileId = cmaImg[7]
        ),
        AlisRequest(
            operation = SEND_RESULT,
            results = listOf(
                AlisResult("M003", text = ""),
                AlisResult("M003010", text = "Positive"),
                AlisResult(
                    "M003020",
                    text = "PIWIL2, SLC39A14, PPP3CC, SORBS3, PDLIM2, CCAR2, BIN3, EGR3, PEBP4, RHOBTB2, TNFRSF10B, TNFRSF10C, TNFRSF10D, TNFRSF10A, CHMP7, LOXL2, ENTPD4, SLC25A37, NKX3-1, NKX2-6, STC1, ADAM28, ADAMDEC1, ADAM7, NEFM, NEFL (8p21.3p21.2); CLVS1, ASPH, NKAIN3, GGH, TTPA, BHLHE22, CYP7B1, PDE7A, DNAJC5B, TRIM55, CRH, ADHFE1, MYBL1, VCPIP1, SGK3, SNHG6, SNORD87, COPS5, CSPP1, ARFGEF1, CPA6, PREX2 (8q12.3q13.2);"
                ),
                AlisResult(
                    "M003030",
                    text = "PIWIL2, SLC39A14, PPP3CC, SORBS3, PDLIM2, CCAR2, BIN3, EGR3, PEBP4, RHOBTB2, TNFRSF10B, TNFRSF10C, TNFRSF10D, TNFRSF10A, CHMP7, LOXL2, ENTPD4, SLC25A37, NKX3-1, NKX2-6, STC1, ADAM28, ADAMDEC1, ADAM7, NEFM, NEFL (8p21.3p21.2); CLVS1, ASPH, NKAIN3, GGH, TTPA, BHLHE22, CYP7B1, PDE7A, DNAJC5B, TRIM55, CRH, ADHFE1, MYBL1, VCPIP1, SGK3, SNHG6, SNORD87, COPS5, CSPP1, ARFGEF1, CPA6, PREX2 (8q12.3q13.2);"
                ),
                AlisResult(
                    "M003040",
                    text = "PIWIL2, SLC39A14, PPP3CC, SORBS3, PDLIM2, CCAR2, BIN3, EGR3, PEBP4, RHOBTB2, TNFRSF10B, TNFRSF10C, TNFRSF10D, TNFRSF10A, CHMP7, LOXL2, ENTPD4, SLC25A37, NKX3-1, NKX2-6, STC1, ADAM28, ADAMDEC1, ADAM7, NEFM, NEFL (8p21.3p21.2); CLVS1, ASPH, NKAIN3, GGH, TTPA, BHLHE22, CYP7B1, PDE7A, DNAJC5B, TRIM55, CRH, ADHFE1, MYBL1, VCPIP1, SGK3, SNHG6, SNORD87, COPS5, CSPP1, ARFGEF1, CPA6, PREX2 (8q12.3q13.2);"
                ),
                AlisResult(
                    "M003050",
                    text = "본 환자의 Microarray 검사결과 6p25.3p25.2 부위에 약 3.4 Mb의 결실, 8p11.21p11.1 부위에 약 2.7 Mb의 중복, 8q24.3 부위에 약 4.4 Mb의 중복 또는 삼중복이 관찰됩니다."
                )
            )
        ),
        AlisRequest(
            operation = SEND_INTERPRETATION,
            text = "pathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenic",
            textShort = "pathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenicpathogenic"
        )
    ),
    publishBy = "221943",
    publishModule = "test",
    publishRequest = PublishRequest(LocalDate.of(2021, 5, 10), 1715025, "M003"),
    machineId = "LIMS"
)
val panelRequest = RequestBundle(
    identifier = UUID.randomUUID(),
    requests = listOf(
        AlisRequest(
            fileId = panelUUID,
            operation = CREATE_IMG_TOTAL
        ),
        AlisRequest(
            fileId = panelUUID,
            operation = SEND_PDF
        ),
        AlisRequest(
            fileId = panelUUID,
            operation = CREATE_IMG_DIV
        ),
        AlisRequest(
            operation = SEND_VARIANTS,
            variantResults = listOf(
                AlisVariantResult(0, "Gene", "RAD50"),
                AlisVariantResult(0, "DNA Change", "c.353T>C"),
                AlisVariantResult(0, "Class", "VUS"),
                AlisVariantResult(1, "Gene", "MLH1"),
                AlisVariantResult(1, "DNA Change", "c.2264G>C"),
                AlisVariantResult(1, "Class", "VUS")
            )
        ),
        AlisRequest(
            operation = SEND_RESULT,
            results = listOf(
                AlisResult("N040", text = ""),
                AlisResult("N040010", text = "R/O 유전성 암"),
                AlisResult("N040020", text = "INCONCLUSIVE"),
                AlisResult("N040021", text = "MLH1, RAD50 유전자에서 Variant of Uncertain Significance (VUS)가 발견되었습니다."),
                AlisResult("N040030", text = "NM_005732.4(RAD50); NM_000249.4(MLH1)"),
                AlisResult(
                    "N040031",
                    text = "BCs, Susceptibility to breast cancer; HNPCC, Hereditary nonpolyposis colorectal cancer"
                ),
                AlisResult(
                    "N040032",
                    text = "AD, Autosomal dominant; Het, Heterozygous; VUS, Variant of Uncertain Significance"
                ),
                AlisResult(
                    "N040040",
                    text = "RAD50에서 353번째 위치한 염기서열 T가 C로 치환되어 118번째 아미노산인 Isoleucine이 Threonine으로 치환될 것으로 예상되는 Variant of Uncertain Significance인 c.353T>C가 발견되었습니다. 이 변이는 전체 인구집단(gnomAD)에서의 minor allele frequency (MAF)는 0.0068%이며 한국인 인구집단(KRGDB)에서는 0.8636%인 변이로 Clinvar에서 Submitter마다 서로 다르게 분류한 바 있습니다[Uncertain significance(3)&Likely benign(1)]. In-silico prediction(SIFT, PolyPhen-2, MutationTaster)에서는 Deleterious로 예측되었습니다."
                ),
                AlisResult("N040050"),
                AlisResult(
                    "N040051",
                    text = "MLH1에서 2264번째 위치한 염기서열 G가 C로 치환되어 755번째 아미노산인 Arginine이 Threonine으로 치환될 것으로 예상되는 Variant of Uncertain Significance인 c.2264G>C가 발견되었습니다. 이 변이는 일반 인구집단(gnomAD, KRGDB)에서 보고된 바 없는 매우 드문 변이로 Clinvar에서 Uncertain significance로 분류되어 있습니다(ID: 1788685). In-silico prediction(SIFT, PolyPhen-2, MutationTaster)에서는 Deleterious로 예측되었습니다."
                ),
                AlisResult("N040060"),
                AlisResult("N040061"),
                AlisResult("N040062"),
                AlisResult("N040070"),
                AlisResult("N040090"),
                AlisResult("N040091")
            )
        ),
        AlisRequest(operation = SEND_URL),
        AlisRequest(
            operation = SEND_INTERPRETATION,
            text = "RAD50에서 353번째 위치한 염기서열 T가 C로 치환되어 118번째 아미노산인 Isoleucine이 Threonine으로 치환될 것으로 예상되는 Variant of\n" +
                    "Uncertain Significance인 c.353T>C가 발견되었습니다. 이 변이는 전체 인구집단(gnomAD)에서의 minor allele frequency (MAF)는\n" +
                    "0.0068%이며 한국인 인구집단(KRGDB)에서는 0.8636%인 변이로 Clinvar에서 Submitter마다 서로 다르게 분류한 바 있습니다[Uncertain\n" +
                    "significance(3)&Likely benign(1)]. In-silico prediction(SIFT, PolyPhen-2, MutationTaster)에서는 Deleterious로 예측되었습니다.\n" +
                    "MLH1에서 2264번째 위치한 염기서열 G가 C로 치환되어 755번째 아미노산인 Arginine이 Threonine으로 치환될 것으로 예상되는 Variant of\n" +
                    "Uncertain Significance인 c.2264G>C가 발견되었습니다. 이 변이는 일반 인구집단(gnomAD, KRGDB)에서 보고된 바 없는 매우 드문 변이로\n" +
                    "Clinvar에서 Uncertain significance로 분류되어 있습니다(ID: 1788685). In-silico prediction(SIFT, PolyPhen-2, MutationTaster)에서는\n" +
                    "Deleterious로 예측되었습니다.",
            textShort = "RAD50에서 353번째 위치한 염기서열 T가 C로 치환되어 118번째 아미노산인 Isoleucine이 Threonine으로 치환될 것으로 예상되는 Varian"
        )
    ),
    publishBy = "221943",
    publishModule = "test",
    publishRequest = PublishRequest(LocalDate.of(2022, 12, 7), 1715008, "N040"),
    machineId = "LIMS"
)

val longText = "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers.\n" +
        "Calculate the length of your string of text or numbers to check the number of characters it contains! Using our online character counting tool is quick and easy! This tool is great for computer programmers, web developers, writers, and other programmers."

val shortText = "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article"
val tooLongShortText = "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia articleFor a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia articleFor a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article\n" +
        "For a comparison of string function notation in different programming languages such as Pascal, VB.NET, Perl, Java, C, C++, Ruby and many more, see the Wikipedia article"