package com.isininis.source;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResmiGazeteSourceTest {
    @Test
    void rejectsTenderBanDecisions() {
        assertFalse(ResmiGazeteSource.personnelNotice(
                "Sağlık Bakanlığı Halk Sağlığı Genel Müdürlüğünden:",
                "Sağlık Bakanlığı Halk Sağlığı Genel Müdürlüğünden: İHALELERE KATILMAKTAN YASAKLAMA KARARI"));
    }

    @Test
    void keepsPersonnelRecruitmentNotices() {
        assertTrue(ResmiGazeteSource.personnelNotice(
                "Sağlık Bakanlığından:",
                "SÜREKLİ İŞÇİ ALIM İLANI 8.939 sürekli işçi alımı yapılacaktır."));
        assertTrue(ResmiGazeteSource.personnelNotice(
                "Ankara Sosyal Bilimler Üniversitesi Rektörlüğünden:",
                "Öğretim Elemanı Alım ilanımızın kadrolar iptal edilmiştir."));
    }
}
