package com.fontconverterpro.typing.phonetic

import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneticEngineTest {
    private fun check(vararg cases: Pair<String, String>) =
        cases.forEach { (roman, bangla) -> assertEquals(roman, bangla, PhoneticEngine.convert(roman)) }

    @Test fun words() = check(
        "ami" to "আমি", "amar" to "আমার", "tumi" to "তুমি", "bangla" to "বাংলা",
        "bangladesh" to "বাংলাদেশ", "bhalObasi" to "ভালোবাসি", "kIbhabe" to "কীভাবে",
        "prrithibI" to "পৃথিবী", "swadhInota" to "স্বাধীনতা", "bishwobidyaloy" to "বিশ্ববিদ্যালয়",
    )

    @Test fun conjuncts() = check(
        "kkh" to "ক্ষ", "gg" to "জ্ঞ", "tr" to "ত্র", "shr" to "শ্র", "kr" to "ক্র", "gr" to "গ্র",
        "pr" to "প্র", "st" to "স্ত", "nd" to "ন্দ", "rrk" to "র্ক", "stree" to "স্ত্রী",
    )

    @Test fun unrelatedConsonantsStaySeparate() = check("amra" to "আমরা", "korte" to "করতে")

    @Test fun punctuationAndDigits() = check(
        "ami." to "আমি।", "12.5" to "১২.৫", "ami, tumi?" to "আমি, তুমি?", "" to "",
    )
}
