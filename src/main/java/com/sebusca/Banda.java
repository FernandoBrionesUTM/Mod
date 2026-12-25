package com.sebusca;

import net.minecraft.ChatFormatting;

public enum Banda {
    COYOTES("Los Coyotes", ChatFormatting.GOLD),
    CUERVOS("Los Cuervos", ChatFormatting.DARK_GRAY),
    SERPIENTES("Las Serpientes", ChatFormatting.DARK_GREEN),
    DIABLOS("Los Diablos Rojos", ChatFormatting.RED);

    public final String nombre;
    public final ChatFormatting color;

    Banda(String nombre, ChatFormatting color) {
        this.nombre = nombre;
        this.color = color;
    }

    public static Banda de(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
