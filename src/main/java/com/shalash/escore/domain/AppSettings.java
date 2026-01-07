package com.shalash.escore.domain;

import com.shalash.escore.domain.enumeration.LanguageType;
import com.shalash.escore.domain.enumeration.ThemeType;
import jakarta.persistence.*;
import java.io.Serializable;

/**
 * A AppSettings.
 */
@Entity
@Table(name = "app_settings")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AppSettings implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "theme")
    private ThemeType theme;

    @Enumerated(EnumType.STRING)
    @Column(name = "language")
    private LanguageType language;

    @Column(name = "twitter_url")
    private String twitterUrl;

    @Column(name = "instagram_url")
    private String instagramUrl;

    @Lob
    @Column(name = "privacy_policy")
    private String privacyPolicy;

    @Lob
    @Column(name = "about_us")
    private String aboutUs;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public AppSettings id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ThemeType getTheme() {
        return this.theme;
    }

    public AppSettings theme(ThemeType theme) {
        this.setTheme(theme);
        return this;
    }

    public void setTheme(ThemeType theme) {
        this.theme = theme;
    }

    public LanguageType getLanguage() {
        return this.language;
    }

    public AppSettings language(LanguageType language) {
        this.setLanguage(language);
        return this;
    }

    public void setLanguage(LanguageType language) {
        this.language = language;
    }

    public String getTwitterUrl() {
        return this.twitterUrl;
    }

    public AppSettings twitterUrl(String twitterUrl) {
        this.setTwitterUrl(twitterUrl);
        return this;
    }

    public void setTwitterUrl(String twitterUrl) {
        this.twitterUrl = twitterUrl;
    }

    public String getInstagramUrl() {
        return this.instagramUrl;
    }

    public AppSettings instagramUrl(String instagramUrl) {
        this.setInstagramUrl(instagramUrl);
        return this;
    }

    public void setInstagramUrl(String instagramUrl) {
        this.instagramUrl = instagramUrl;
    }

    public String getPrivacyPolicy() {
        return this.privacyPolicy;
    }

    public AppSettings privacyPolicy(String privacyPolicy) {
        this.setPrivacyPolicy(privacyPolicy);
        return this;
    }

    public void setPrivacyPolicy(String privacyPolicy) {
        this.privacyPolicy = privacyPolicy;
    }

    public String getAboutUs() {
        return this.aboutUs;
    }

    public AppSettings aboutUs(String aboutUs) {
        this.setAboutUs(aboutUs);
        return this;
    }

    public void setAboutUs(String aboutUs) {
        this.aboutUs = aboutUs;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AppSettings)) {
            return false;
        }
        return getId() != null && getId().equals(((AppSettings) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AppSettings{" +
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
