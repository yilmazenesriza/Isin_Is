package com.isininis.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "profiles")
public class Profile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private UserAccount user;

    @Column(length = 64, unique = true)
    private String guestToken;

    private String fullName;
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    private Enums.Gender gender = Enums.Gender.BELIRTILMEDI;

    private String city;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> preferredCities = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Enums.EducationLevel educationLevel = Enums.EducationLevel.LISANS;

    private String department;
    private String university;
    private Integer graduationYear;
    private Double kpssP1;
    private Double kpssP2;
    private Double kpssP3;
    private Double kpssOnlisans;
    private Double kpssOrtaogretim;
    private Integer experienceYears;

    @Column(length = 2000)
    private String experienceSummary;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> occupations = new ArrayList<>();

    /** ÖSYM merkezi atama nitelik kodları. Boşsa bölüm/program ile eşleşir. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> osymNitelikCodes = new ArrayList<>();

    private Double ydsScore;
    private Double alesScore;

    /** Sürücü belgesi sınıfları (A, B, C…). null = bilinmiyor; boş liste = ehliyet yok. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> licenses;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> skills = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> programmingLanguages = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> keywords = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Enums.Target target = Enums.Target.HER_IKISI;

    /** İsteğe bağlı. true ise engelli kadro ilanları da eşleşir. Rapor belgesi istenmez. */
    private Boolean disabilityReport = false;

    private Instant updatedAt = Instant.now();

    public Long getId() { return id; }
    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user = user; }
    public String getGuestToken() { return guestToken; }
    public void setGuestToken(String guestToken) { this.guestToken = guestToken; }
    public boolean guest() { return user == null; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public Enums.Gender getGender() { return gender; }
    public void setGender(Enums.Gender gender) { this.gender = gender; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public List<String> getPreferredCities() { return preferredCities; }
    public void setPreferredCities(List<String> preferredCities) { this.preferredCities = preferredCities; }
    public Enums.EducationLevel getEducationLevel() { return educationLevel; }
    public void setEducationLevel(Enums.EducationLevel educationLevel) { this.educationLevel = educationLevel; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }
    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }
    public Double getKpssP1() { return kpssP1; }
    public void setKpssP1(Double kpssP1) { this.kpssP1 = kpssP1; }
    public Double getKpssP2() { return kpssP2; }
    public void setKpssP2(Double kpssP2) { this.kpssP2 = kpssP2; }
    public Double getKpssP3() { return kpssP3; }
    public void setKpssP3(Double kpssP3) { this.kpssP3 = kpssP3; }
    public Double getKpssOnlisans() { return kpssOnlisans; }
    public void setKpssOnlisans(Double kpssOnlisans) { this.kpssOnlisans = kpssOnlisans; }
    public Double getKpssOrtaogretim() { return kpssOrtaogretim; }
    public void setKpssOrtaogretim(Double kpssOrtaogretim) { this.kpssOrtaogretim = kpssOrtaogretim; }
    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }
    public String getExperienceSummary() { return experienceSummary; }
    public void setExperienceSummary(String experienceSummary) { this.experienceSummary = experienceSummary; }
    public List<String> getOccupations() { return occupations; }
    public void setOccupations(List<String> occupations) { this.occupations = occupations; }
    public List<String> getOsymNitelikCodes() { return osymNitelikCodes; }
    public void setOsymNitelikCodes(List<String> osymNitelikCodes) { this.osymNitelikCodes = osymNitelikCodes; }
    public Double getYdsScore() { return ydsScore; }
    public void setYdsScore(Double ydsScore) { this.ydsScore = ydsScore; }
    public Double getAlesScore() { return alesScore; }
    public void setAlesScore(Double alesScore) { this.alesScore = alesScore; }
    public List<String> getLicenses() { return licenses; }
    public void setLicenses(List<String> licenses) { this.licenses = licenses; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public List<String> getProgrammingLanguages() { return programmingLanguages; }
    public void setProgrammingLanguages(List<String> programmingLanguages) { this.programmingLanguages = programmingLanguages; }

    public List<String> skillSignals() {
        java.util.LinkedHashSet<String> merged = new java.util.LinkedHashSet<>();
        if (skills != null) {
            merged.addAll(skills);
        }
        if (programmingLanguages != null) {
            merged.addAll(programmingLanguages);
        }
        return new java.util.ArrayList<>(merged);
    }

    /** KPSS isteğe bağlıdır. Özel sektör için şehir, bölüm, meslek, yetenek veya anahtar kelime yeter. */
    public boolean readyToQuery() {
        return notBlank(city)
                || hasItems(preferredCities)
                || notBlank(department)
                || hasItems(occupations)
                || hasItems(osymNitelikCodes)
                || !skillSignals().isEmpty()
                || hasItems(keywords)
                || kpssP1 != null || kpssP2 != null || kpssP3 != null
                || kpssOnlisans != null || kpssOrtaogretim != null;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    private static boolean hasItems(List<String> values) {
        return values != null && !values.isEmpty();
    }
    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }
    public Enums.Target getTarget() { return target; }
    public void setTarget(Enums.Target target) { this.target = target; }
    public Boolean getDisabilityReport() { return disabilityReport; }
    public void setDisabilityReport(Boolean disabilityReport) { this.disabilityReport = disabilityReport; }
    public boolean hasDisabilityReport() { return Boolean.TRUE.equals(disabilityReport); }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
