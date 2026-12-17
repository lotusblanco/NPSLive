package com.npclife;

import com.npclife.social.interaction.HitReactionChoicePayload;
import com.npclife.social.interaction.HitReactionPromptPayload;
import com.npclife.social.interaction.OpenNpcInventoryPayload;
import com.npclife.social.interaction.SocialActionRequestPayload;
import com.npclife.social.interaction.SocialPromptPayload;
import com.npclife.social.interaction.SocialResponsePayload;
import com.npclife.social.interaction.SocialResultPayload;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Проверяет, что каждый пакет социальной системы кодируется и декодируется без потерь. */
class SocialPayloadCodecTest {

    private static <T> T roundTrip(PacketCodec<RegistryByteBuf, T> codec, T value) {
        RegistryByteBuf buf = new RegistryByteBuf(Unpooled.buffer(), null);
        codec.encode(buf, value);
        T decoded = codec.decode(buf);
        assertEquals(0, buf.readableBytes(), "лишние байты после декодирования");
        return decoded;
    }

    @Test
    void allPayloadsRoundTrip() {
        UUID id = UUID.randomUUID();
        SocialActionRequestPayload req = new SocialActionRequestPayload(42, "order_item", "MOD-005");
        assertEquals(req, roundTrip(SocialActionRequestPayload.CODEC, req));

        SocialPromptPayload prompt = new SocialPromptPayload(id, "Steve", "give_item", "Миска");
        assertEquals(prompt, roundTrip(SocialPromptPayload.CODEC, prompt));

        assertEquals(new SocialResponsePayload(id, true), roundTrip(SocialResponsePayload.CODEC, new SocialResponsePayload(id, true)));
        assertEquals(new SocialResponsePayload(id, false), roundTrip(SocialResponsePayload.CODEC, new SocialResponsePayload(id, false)));

        SocialResultPayload result = new SocialResultPayload("Кваме", "offer_kiss", "", false, true);
        assertEquals(result, roundTrip(SocialResultPayload.CODEC, result));

        HitReactionPromptPayload hp = new HitReactionPromptPayload(id, "Кваме");
        assertEquals(hp, roundTrip(HitReactionPromptPayload.CODEC, hp));

        HitReactionChoicePayload hc = new HitReactionChoicePayload(id, true);
        assertEquals(hc, roundTrip(HitReactionChoicePayload.CODEC, hc));

        OpenNpcInventoryPayload inv = new OpenNpcInventoryPayload(7);
        assertEquals(inv, roundTrip(OpenNpcInventoryPayload.CODEC, inv));
    }
}
