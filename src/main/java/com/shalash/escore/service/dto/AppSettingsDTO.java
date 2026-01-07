package com.shalash.escore.service.dto;

import com.shalash.escore.domain.enumeration.LanguageType;
import com.shalash.escore.domain.enumeration.ThemeType;
import jakarta.persistence.Lob;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.shalash.escore.domain.AppSettings} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AppSettingsDTO implements Serializable {

    private Long id;

    private ThemeType theme;

    private LanguageType language;

    private String twitterUrl;

    private String instagramUrl;

    @Lob
    private String privacyPolicy;

    @Lob
    private String aboutUs;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ThemeType getTheme() {
        return theme;
    }

    public void setTheme(ThemeType theme) {
        this.theme = theme;
    }

    public LanguageType getLanguage() {
        return language;
    }

    public void setLanguage(LanguageType language) {
        this.language = language;
    }

    public String getTwitterUrl() {
        return twitterUrl;
    }

    public void setTwitterUrl(String twitterUrl) {
        this.twitterUrl = twitterUrl;
    }

    public String getInstagramUrl() {
        return instagramUrl;
    }

    public void setInstagramUrl(String instagramUrl) {
        this.instagramUrl = instagramUrl;
    }

    public String getPrivacyPolicy() {
        return privacyPolicy;
    }

    public void setPrivacyPolicy(String privacyPolicy) {
        this.privacyPolicy = privacyPolicy;
    }

    public String getAboutUs() {
        return aboutUs;
    }

    public void setAboutUs(String aboutUs) {
        this.aboutUs = aboutUs;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AppSettingsDTO)) {
            return false;
        }

        AppSettingsDTO appSettingsDTO = (AppSettingsDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, appSettingsDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AppSettingsDTO{" +
            "id=" + getId() +
            ", theme='" + getTheme() + "'" +
            ", language='" + getLanguage() + "'" +
            ", twitterUrl='" + getTwitterUrl() + "'" +
            ", instagramUrl='" + getInstagramUrl() + "'" +
            ", privacyPolicy='" + getPrivacyPolicy() + "'" +
            ", aboutUs='" + getAboutUs() + "'" +
            "}";
    }
}
