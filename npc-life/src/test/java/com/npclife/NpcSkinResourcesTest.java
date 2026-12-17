package com.npclife;

import com.npclife.core.NpcCharacterId;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Проверяет, что у каждого из 9 персонажей есть свой скин 128x128 по пути
 * assets/npclife/textures/entity/npc/&lt;id&gt;.png. Файлы только читаются, не изменяются.
 */
class NpcSkinResourcesTest {
    private static final String DIR = "assets/npclife/textures/entity/npc/";

    @Test
    void everyCharacterHasItsOwnSkinFile128() throws Exception {
        assertEquals(9, NpcCharacterId.values().length);
        for (NpcCharacterId id : NpcCharacterId.values()) {
            String path = DIR + id.textureId() + ".png";
            try (InputStream in = getClass().getClassLoader().getResourceAsStream(path)) {
                assertNotNull(in, "Нет текстуры для " + id + ": " + path);
                BufferedImage img = ImageIO.read(in);
                assertNotNull(img, "Файл не читается как PNG: " + path);
                assertEquals(128, img.getWidth(), "Ширина " + path);
                assertEquals(128, img.getHeight(), "Высота " + path);
            }
        }
    }

    @Test
    void textureIdsAreLowercaseAndUnique() {
        Set<String> seen = new HashSet<>();
        for (NpcCharacterId id : NpcCharacterId.values()) {
            assertEquals(id.name().toLowerCase(java.util.Locale.ROOT), id.textureId());
            assertTrue(seen.add(id.textureId()), "Повторяющийся textureId: " + id.textureId());
        }
    }
}
