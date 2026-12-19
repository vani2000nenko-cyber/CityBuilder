package ru.example.citybuilder;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CityBuilderMod.MOD_ID)
public final class CityBuilderMod {
    public static final String MOD_ID = "citybuilder";

    public CityBuilderMod(FMLJavaModLoadingContext context) {
        // Регистры блоков, предметов и сущностей намеренно не создаются.
    }
}
