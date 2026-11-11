package ir.divarfiling.mobile.feature.contracts

import org.junit.Assert.assertEquals
import org.junit.Test

class ContractDisplayLabelsTest {
    @Test
    fun wizardBackendKeysAreLocalized() {
        assertEquals("مشخصات طرفین قرارداد", localizedContractStep("parties"))
        assertEquals("اطلاعات ملک", localizedContractStep("property"))
        assertEquals("مبالغ و شرایط پرداخت", localizedContractStep("financial"))
        assertEquals("بازبینی و تأیید نهایی", localizedContractStep("review"))
        assertEquals("شروع تکمیل قرارداد", localizedContractStep(""))
    }

    @Test
    fun generatedTitlesDoNotRepeatContractType() {
        assertEquals(
            "رهن و اجاره",
            contractListTitle("رهن و اجاره", "قرارداد رهن و اجاره", ""),
        )
        assertEquals(
            "فروش / مبایعه‌نامه",
            contractListTitle("فروش / مبایعه‌نامه", "قرارداد فروش / مبایعه‌نامه", ""),
        )
    }

    @Test
    fun uniqueUserTitlesAndPropertyNamesArePreserved() {
        assertEquals(
            "مبایعه‌نامه آپارتمان سعادت‌آباد",
            contractListTitle("فروش", "مبایعه‌نامه آپارتمان سعادت‌آباد", ""),
        )
        assertEquals(
            "آپارتمان یوسف‌آباد",
            contractListTitle("فروش", "قرارداد فروش", "آپارتمان یوسف‌آباد"),
        )
    }
}
