package xyz.nucleoid.fantasy.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.HolderGetter;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.nucleoid.fantasy.util.ChunkGeneratorSettingsProvider;

@Mixin(ChunkMap.class)
public class ChunkMapMixin {

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/RandomState;createForGenerator(Lnet/minecraft/core/HolderGetter;JLnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/LevelHeightAccessor;)Lnet/minecraft/world/level/levelgen/RandomState;"))
    private RandomState fantasy$useProvidedChunkGeneratorSettings(HolderGetter<NormalNoise> noises, long seed, ChunkGenerator chunkGenerator, LevelHeightAccessor heightAccessor, Operation<RandomState> original) {
    	if (chunkGenerator instanceof ChunkGeneratorSettingsProvider provider) {
            NoiseGeneratorSettings settings = provider.getSettings();
            if (settings != null) {
                // Mirrors RandomState.createForGenerator for noise based chunk generators
                VerticalAnchor.Context verticalAnchors = new VerticalAnchor.Context(
                        Math.max(heightAccessor.getMinY(), settings.noiseSettings().minY()),
                        Math.min(heightAccessor.getHeight(), settings.noiseSettings().height()),
                        settings.seaLevel()
                );
                return new RandomState(noises, seed, settings.useLegacyRandomSource(), settings.noiseRouter(), verticalAnchors);
            }
        }

        return original.call(noises, seed, chunkGenerator, heightAccessor);
    }
}
