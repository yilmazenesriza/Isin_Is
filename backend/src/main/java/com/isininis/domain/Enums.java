package com.isininis.domain;

public final class Enums {
    private Enums() {}

    public enum Gender {
        BELIRTILMEDI, KADIN, ERKEK
    }

    public enum EducationLevel {
        LISE, ONLISANS, LISANS, YUKSEK_LISANS, DOKTORA
    }

    public enum Target {
        KAMU, OZEL, HER_IKISI
    }

    public enum Sector {
        KAMU, OZEL
    }

    public enum JobSource {
        KAMUILAN, KARIYER_KAPISI, ILAN_GOV, ISKUR, LINKEDIN, KARIYER_NET,
        RESMI_GAZETE, CSB_YEREL, TUBITAK
    }

    public enum QueryStatus {
        RUNNING, DONE, FAILED
    }
}
