package com.sebusca;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

/** Usa objetos de TaCZ si esta instalado, sin depender de su codigo. */
public final class Armas {
    private Armas() {}

    private static ItemStack tacz(String item, String clave, String valor) {
        var objeto = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tacz", item));
        if (objeto == null || objeto == Items.AIR) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(objeto);
        stack.getOrCreateTag().putString(clave, valor);
        return stack;
    }

    public static ItemStack arma(String id) {
        return tacz("modern_kinetic_gun", "GunId", "tacz:" + id);
    }

    public static ItemStack municion(String id, int cantidad) {
        ItemStack stack = tacz("ammo", "AmmoId", "tacz:" + id);
        if (!stack.isEmpty()) stack.setCount(cantidad);
        return stack;
    }
}
