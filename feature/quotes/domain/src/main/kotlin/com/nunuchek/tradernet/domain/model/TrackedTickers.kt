package com.nunuchek.tradernet.domain.model

/**
 * Фиксированный список тикеров из ТЗ. Порядок определяет порядок строк в UI.
 * Последний тикер дан в задании кириллицей ("АI.US") — сохранён дословно;
 * похоже на опечатку авторов ТЗ, сервер может не прислать по нему котировку.
 */
object TrackedTickers {
    val ALL: List<String> =
        listOf(
            "SP500.IDX",
            "AAPL.US",
            "RSTI",
            "GAZP",
            "MRKZ",
            "RUAL",
            "HYDR",
            "MRKS",
            "SBER",
            "FEES",
            "TGKA",
            "VTBR",
            "ANH.US",
            "VICL.US",
            "BURG.US",
            "NBL.US",
            "YETI.US",
            "WSFS.US",
            "NIO.US",
            "DXC.US",
            "MIC.US",
            "HSBC.US",
            "EXPN.EU",
            "GSK.EU",
            "SHP.EU",
            "MAN.EU",
            "DB1.EU",
            "MUV2.EU",
            "TATE.EU",
            "KGF.EU",
            "MGGT.EU",
            "SGGD.EU",
            "АI.US",
        )
}
