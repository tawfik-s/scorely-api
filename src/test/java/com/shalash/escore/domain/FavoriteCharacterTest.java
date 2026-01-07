package com.shalash.escore.domain;

import static com.shalash.escore.domain.FavoriteCharacterTestSamples.*;
import static com.shalash.escore.domain.PlayerTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class FavoriteCharacterTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(FavoriteCharacter.class);
        FavoriteCharacter favoriteCharacter1 = getFavoriteCharacterSample1();
        FavoriteCharacter favoriteCharacter2 = new FavoriteCharacter();
        assertThat(favoriteCharacter1).isNotEqualTo(favoriteCharacter2);

        favoriteCharacter2.setId(favoriteCharacter1.getId());
        assertThat(favoriteCharacter1).isEqualTo(favoriteCharacter2);

        favoriteCharacter2 = getFavoriteCharacterSample2();
        assertThat(favoriteCharacter1).isNotEqualTo(favoriteCharacter2);
    }

    @Test
    void playerTest() {
        FavoriteCharacter favoriteCharacter = getFavoriteCharacterRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        favoriteCharacter.setPlayer(playerBack);
        assertThat(favoriteCharacter.getPlayer()).isEqualTo(playerBack);

        favoriteCharacter.player(null);
        assertThat(favoriteCharacter.getPlayer()).isNull();
    }
}
