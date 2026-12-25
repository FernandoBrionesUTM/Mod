package com.sebusca;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import javax.annotation.Nullable;

/** Tienda que usa la pantalla de comercio de los aldeanos. La reputacion desbloquea articulos. */
public class Tienda implements Merchant {
    private Player cliente;
    private final MerchantOffers ofertas = new MerchantOffers();

    public Tienda(Player jugador) {
        this.cliente = jugador;
        int rep = Contratos.reputacion(jugador);
        moneda(2, new ItemStack(Items.BREAD, 3));
        moneda(5, new ItemStack(Items.COOKED_BEEF, 4));
        moneda(5, Armas.municion("357mag", 12));
        billete(1, new ItemStack(Items.LEAD, 2));
        billete(2, new ItemStack(Items.SADDLE));
        billete(4, Armas.arma("rhino357"));
        billete(8, new ItemStack(Items.HORSE_SPAWN_EGG));
        // Cambio de moneda
        oferta(new ItemStack(SeBusca.BILLETE.get()), new ItemStack(SeBusca.MONEDA.get(), 10));
        oferta(new ItemStack(SeBusca.MONEDA.get(), 10), new ItemStack(SeBusca.BILLETE.get()));
        if (rep >= 3) {
            billete(3, new ItemStack(Items.GOLDEN_APPLE));
            billete(6, new ItemStack(Items.IRON_HORSE_ARMOR));
            billete(12, Armas.arma("springfield1873"));
            moneda(8, Armas.municion("45_70", 10));
        }
        if (rep >= 8) {
            billete(20, Armas.arma("db_long"));
            moneda(8, Armas.municion("12g", 8));
            billete(25, new ItemStack(Items.DIAMOND_HORSE_ARMOR));
        }
        if (rep >= 15) {
            billete(64, new ItemStack(Items.TOTEM_OF_UNDYING));
        }
    }

    private void moneda(int precio, ItemStack articulo) {
        oferta(new ItemStack(SeBusca.MONEDA.get(), precio), articulo);
    }

    private void billete(int precio, ItemStack articulo) {
        oferta(new ItemStack(SeBusca.BILLETE.get(), precio), articulo);
    }

    private void oferta(ItemStack precio, ItemStack articulo) {
        // Los articulos de TaCZ quedan vacios si TaCZ no esta instalado
        if (!articulo.isEmpty()) ofertas.add(new MerchantOffer(precio, articulo, 9999, 0, 0.0F));
    }

    @Override public void setTradingPlayer(@Nullable Player player) { this.cliente = player; }
    @Override @Nullable public Player getTradingPlayer() { return cliente; }
    @Override public MerchantOffers getOffers() { return ofertas; }
    @Override public void overrideOffers(MerchantOffers nuevas) {}
    @Override public void notifyTrade(MerchantOffer oferta) { oferta.increaseUses(); }
    @Override public void notifyTradeUpdated(ItemStack stack) {}
    @Override public int getVillagerXp() { return 0; }
    @Override public void overrideXp(int xp) {}
    @Override public boolean showProgressBar() { return false; }
    @Override public SoundEvent getNotifyTradeSound() { return SoundEvents.VILLAGER_YES; }
    @Override public boolean isClientSide() { return false; }
}
