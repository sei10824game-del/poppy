package com.poppy.mod.entity;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.DustParticleOptionsBase;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import org.joml.Vector3f;

/** Coloured gas: dust's colour and size payload, drawn as soft drifting smoke by client.MistParticle. */
public class Mist extends DustParticleOptions {
    public Mist(Vector3f color, float size) { super(color, size); }

    @Override public ParticleType<DustParticleOptions> getType() { return com.poppy.mod.Poppy.MIST.get(); }

    @SuppressWarnings("deprecation")
    private static final ParticleOptions.Deserializer<DustParticleOptions> READ = new ParticleOptions.Deserializer<>() {
        @Override public DustParticleOptions fromCommand(ParticleType<DustParticleOptions> t, StringReader r) throws CommandSyntaxException { Vector3f c = DustParticleOptionsBase.readVector3f(r); r.expect(' '); return new Mist(c, r.readFloat()); }
        @Override public DustParticleOptions fromNetwork(ParticleType<DustParticleOptions> t, FriendlyByteBuf b) { return new Mist(DustParticleOptionsBase.readVector3f(b), b.readFloat()); }
    };
    private static final Codec<DustParticleOptions> CODEC = RecordCodecBuilder.create(i -> i.group(ExtraCodecs.VECTOR3F.fieldOf("color").forGetter(DustParticleOptions::getColor), Codec.FLOAT.fieldOf("scale").forGetter(DustParticleOptions::getScale)).apply(i, Mist::new));

    public static ParticleType<DustParticleOptions> type() {
        return new ParticleType<>(true, READ) { @Override public Codec<DustParticleOptions> codec() { return CODEC; } };
    }
}
