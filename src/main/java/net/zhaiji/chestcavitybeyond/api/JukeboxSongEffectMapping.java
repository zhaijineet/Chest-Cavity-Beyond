package net.zhaiji.chestcavitybeyond.api;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.JukeboxSong;

import java.util.Map;

/**
 * 保存一次性发布的音乐唱片效果映射快照。
 */
public record JukeboxSongEffectMapping(int fingerprint, Map<ResourceKey<JukeboxSong>, Holder<MobEffect>> songEffects) {
    public JukeboxSongEffectMapping(int fingerprint, Map<ResourceKey<JukeboxSong>, Holder<MobEffect>> songEffects) {
        this.fingerprint = fingerprint;
        this.songEffects = Map.copyOf(songEffects);
    }
}
