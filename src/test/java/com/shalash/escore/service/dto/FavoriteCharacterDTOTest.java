package com.shalash.escore.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class FavoriteCharacterDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(FavoriteCharacterDTO.class);
        FavoriteCharacterDTO favoriteCharacterDTO1 = new FavoriteCharacterDTO();
        favoriteCharacterDTO1.setId(1L);
        FavoriteCharacterDTO favoriteCharacterDTO2 = new FavoriteCharacterDTO();
        assertThat(favoriteCharacterDTO1).isNotEqualTo(favoriteCharacterDTO2);
        favoriteCharacterDTO2.setId(favoriteCharacterDTO1.getId());
        assertThat(favoriteCharacterDTO1).isEqualTo(favoriteCharacterDTO2);
        favoriteCharacterDTO2.setId(2L);
        assertThat(favoriteCharacterDTO1).isNotEqualTo(favoriteCharacterDTO2);
        favoriteCharacterDTO1.setId(null);
        assertThat(favoriteCharacterDTO1).isNotEqualTo(favoriteCharacterDTO2);
    }
}
