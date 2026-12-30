package br.nivelzero;

import net.minecraft.world.biome.Biome;

public class BiomaNivelZero extends Biome {
    public BiomaNivelZero() {
        super(new Biome.BiomeProperties("Nivel Zero").setRainDisabled());
        spawnableMonsterList.clear();
        spawnableCreatureList.clear();
        spawnableWaterCreatureList.clear();
        spawnableCaveCreatureList.clear();
        spawnableMonsterList.add(new Biome.SpawnListEntry(EntidadeVermezinho.class, 10, 1, 1));
    }
}
