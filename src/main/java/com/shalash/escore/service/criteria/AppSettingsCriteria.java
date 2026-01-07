package com.shalash.escore.service.criteria;

import com.shalash.escore.domain.enumeration.LanguageType;
import com.shalash.escore.domain.enumeration.ThemeType;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.shalash.escore.domain.AppSettings} entity. This class is used
 * in {@link com.shalash.escore.web.rest.AppSettingsResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /app-settings?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AppSettingsCriteria implements Serializable, Criteria {

    /**
     * Class for filtering ThemeType
     */
    public static class ThemeTypeFilter extends Filter<ThemeType> {

        public ThemeTypeFilter() {}

        public ThemeTypeFilter(ThemeTypeFilter filter) {
            super(filter);
        }

        @Override
        public ThemeTypeFilter copy() {
            return new ThemeTypeFilter(this);
        }
    }

    /**
     * Class for filtering LanguageType
     */
    public static class LanguageTypeFilter extends Filter<LanguageType> {

        public LanguageTypeFilter() {}

        public LanguageTypeFilter(LanguageTypeFilter filter) {
            super(filter);
        }

        @Override
        public LanguageTypeFilter copy() {
            return new LanguageTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private ThemeTypeFilter theme;

    private LanguageTypeFilter language;

    private StringFilter twitterUrl;

    private StringFilter instagramUrl;

    private Boolean distinct;

    public AppSettingsCriteria() {}

    public AppSettingsCriteria(AppSettingsCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.theme = other.optionalTheme().map(ThemeTypeFilter::copy).orElse(null);
        this.language = other.optionalLanguage().map(LanguageTypeFilter::copy).orElse(null);
        this.twitterUrl = other.optionalTwitterUrl().map(StringFilter::copy).orElse(null);
        this.instagramUrl = other.optionalInstagramUrl().map(StringFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public AppSettingsCriteria copy() {
        return new AppSettingsCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public ThemeTypeFilter getTheme() {
        return theme;
    }

    public Optional<ThemeTypeFilter> optionalTheme() {
        return Optional.ofNullable(theme);
    }

    public ThemeTypeFilter theme() {
        if (theme == null) {
            setTheme(new ThemeTypeFilter());
        }
        return theme;
    }

    public void setTheme(ThemeTypeFilter theme) {
        this.theme = theme;
    }

    public LanguageTypeFilter getLanguage() {
        return language;
    }

    public Optional<LanguageTypeFilter> optionalLanguage() {
        return Optional.ofNullable(language);
    }

    public LanguageTypeFilter language() {
        if (language == null) {
            setLanguage(new LanguageTypeFilter());
        }
        return language;
    }

    public void setLanguage(LanguageTypeFilter language) {
        this.language = language;
    }

    public StringFilter getTwitterUrl() {
        return twitterUrl;
    }

    public Optional<StringFilter> optionalTwitterUrl() {
        return Optional.ofNullable(twitterUrl);
    }

    public StringFilter twitterUrl() {
        if (twitterUrl == null) {
            setTwitterUrl(new StringFilter());
        }
        return twitterUrl;
    }

    public void setTwitterUrl(StringFilter twitterUrl) {
        this.twitterUrl = twitterUrl;
    }

    public StringFilter getInstagramUrl() {
        return instagramUrl;
    }

    public Optional<StringFilter> optionalInstagramUrl() {
        return Optional.ofNullable(instagramUrl);
    }

    public StringFilter instagramUrl() {
        if (instagramUrl == null) {
            setInstagramUrl(new StringFilter());
        }
        return instagramUrl;
    }

    public void setInstagramUrl(StringFilter instagramUrl) {
        this.instagramUrl = instagramUrl;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final AppSettingsCriteria that = (AppSettingsCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(theme, that.theme) &&
            Objects.equals(language, that.language) &&
            Objects.equals(twitterUrl, that.twitterUrl) &&
            Objects.equals(instagramUrl, that.instagramUrl) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, theme, language, twitterUrl, instagramUrl, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AppSettingsCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTheme().map(f -> "theme=" + f + ", ").orElse("") +
            optionalLanguage().map(f -> "language=" + f + ", ").orElse("") +
            optionalTwitterUrl().map(f -> "twitterUrl=" + f + ", ").orElse("") +
            optionalInstagramUrl().map(f -> "instagramUrl=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
