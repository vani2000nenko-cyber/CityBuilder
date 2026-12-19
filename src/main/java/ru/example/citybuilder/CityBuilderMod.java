package ru.example.citybuilder;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ru.example.citybuilder.network.CityNetwork;

@Mod(CityBuilderMod.MOD_ID)
public final class CityBuilderMod {
    public static final String MOD_ID = "citybuilder";

    public CityBuilderMod(FMLJavaModLoadingContext context) {
        // Канал нужен на обеих сторонах Forge-соединения, включая встроенный сервер одиночного мира.
        CityNetwork.initialize();
        // Регистры блоков, предметов и сущностей намеренно не создаются.
    }
}
