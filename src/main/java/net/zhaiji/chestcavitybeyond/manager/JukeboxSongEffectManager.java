package net.zhaiji.chestcavitybeyond.manager;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.JukeboxSong;
import net.neoforged.neoforge.network.PacketDistributor;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyondServerConfig;
import net.zhaiji.chestcavitybeyond.api.JukeboxEffectFilterMode;
import net.zhaiji.chestcavitybeyond.api.JukeboxSongEffectMapping;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncWorldSeedPacket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 管理音乐唱片到药水效果的确定性映射。
 */
public class JukeboxSongEffectManager {
    private static volatile JukeboxSongEffectMapping mapping;

    private static volatile long seed;

    private static volatile boolean seedInitialized;

    /**
     * 写入混淆后的世界种子并使已有映射失效。
     */
    public static void setSeed(long seed) {
        JukeboxSongEffectManager.seed = seed;
        seedInitialized = true;
        invalidate();
    }

    public static void sendPlayerSeed(Entity entity) {
        if (entity instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(
                player,
                new SyncWorldSeedPacket(seed)
            );
        }
    }

    /**
     * 使已构建的映射失效。
     */
    public static synchronized void invalidate() {
        mapping = null;
    }

    public static boolean isSeedInitialized() {
        return seedInitialized;
    }

    /**
     * 重置管理器状态，退出世界时调用
     */
    public static void clear() {
        seed = 0;
        seedInitialized = false;
        invalidate();
    }

    /**
     * 获取指定音乐在当前世界对应的效果。
     */
    public static Optional<Holder<MobEffect>> getEffect(HolderLookup.Provider registries, ResourceKey<JukeboxSong> songKey) {
        if (!seedInitialized) return Optional.empty();
        return Optional.ofNullable(build(registries).songEffects().get(songKey));
    }

    /**
     * 返回当前输入对应的映射快照，指纹变化时重建。
     */
    private static synchronized JukeboxSongEffectMapping build(HolderLookup.Provider registries) {
        List<ResourceKey<JukeboxSong>> songs = collectSongs(registries);
        List<Holder.Reference<MobEffect>> effects = collectEffects(registries);
        int fingerprint = fingerprint(songs, effects);
        JukeboxSongEffectMapping current = mapping;
        if (current != null && current.fingerprint() == fingerprint) return current;

        Map<ResourceKey<JukeboxSong>, Holder<MobEffect>> songEffects = new HashMap<>();
        if (!songs.isEmpty() && !effects.isEmpty()) {
            shuffle(effects, RandomSource.create(seed));
            for (int i = 0; i < songs.size(); i++) {
                // 效果不足时循环使用。
                songEffects.put(songs.get(i), effects.get(i % effects.size()));
            }
        }
        // 一次性发布快照，避免并发读取中间态。
        JukeboxSongEffectMapping built = new JukeboxSongEffectMapping(fingerprint, songEffects);
        mapping = built;
        return built;
    }

    /**
     * 按注册表 id 升序收集所有音乐，保证双端顺序一致
     */
    private static List<ResourceKey<JukeboxSong>> collectSongs(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(Registries.JUKEBOX_SONG)
            .listElementIds()
            .sorted(Comparator.comparing(ResourceKey::location))
            .toList();
    }

    /**
     * 按稳定顺序收集通过过滤的非瞬时效果。
     */
    private static List<Holder.Reference<MobEffect>> collectEffects(HolderLookup.Provider registries) {
        Set<ResourceLocation> filter = collectFilter();
        boolean whitelist = ChestCavityBeyondServerConfig.portableJukeboxEffectFilterMode == JukeboxEffectFilterMode.WHITELIST;

        List<Holder.Reference<MobEffect>> effects = new ArrayList<>();
        registries.lookupOrThrow(Registries.MOB_EFFECT)
            .listElements()
            .filter(holder -> !holder.value().isInstantenous())
            // 白名单保留命中项，黑名单排除命中项。
            .filter(holder -> filter.contains(holder.key().location()) == whitelist)
            .sorted(Comparator.comparing(holder -> holder.key().location()))
            .forEach(effects::add);
        return effects;
    }

    /**
     * 解析配置中的效果 ID，忽略非法条目。
     */
    private static Set<ResourceLocation> collectFilter() {
        List<String> configured = ChestCavityBeyondServerConfig.portableJukeboxEffectFilter;
        if (configured == null) return Set.of();
        Set<ResourceLocation> filter = new HashSet<>();
        for (String entry : configured) {
            ResourceLocation location = ResourceLocation.tryParse(entry);
            if (location != null) {
                filter.add(location);
            }
        }
        return filter;
    }

    /**
     * 根据完整的歌曲和效果键序列计算输入指纹。
     */
    private static int fingerprint(List<ResourceKey<JukeboxSong>> songs, List<Holder.Reference<MobEffect>> effects) {
        int result = 1;
        for (ResourceKey<JukeboxSong> song : songs) {
            result = result * 31 + song.location().hashCode();
        }
        for (Holder.Reference<MobEffect> effect : effects) {
            result = result * 31 + effect.key().location().hashCode();
        }
        return result;
    }

    /**
     * 确定性 Fisher-Yates 洗牌，同一种子在双端得到相同顺序
     */
    private static void shuffle(List<Holder.Reference<MobEffect>> effects, RandomSource random) {
        for (int i = effects.size() - 1; i > 0; i--) {
            int target = random.nextInt(i + 1);
            Holder.Reference<MobEffect> temp = effects.get(i);
            effects.set(i, effects.get(target));
            effects.set(target, temp);
        }
    }
}
