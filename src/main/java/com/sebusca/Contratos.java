package com.sebusca;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

/** Contratos de "Se Busca". Se guardan en el jugador y sobreviven a la muerte. */
@Mod.EventBusSubscriber(modid = SeBusca.ID)
public final class Contratos {
    private Contratos() {}

    private static final String[] NOMBRES = {"Jack", "Billy", "Wade", "Clint", "Rosa", "Silas", "Ezra", "Lupe", "Boone", "Dolores"};
    private static final String[] APODOS = {"el Tuerto", "Manos Rapidas", "el Carnicero", "Sin Nombre", "la Vibora",
            "Diente de Oro", "el Sepulturero", "Tres Dedos", "la Sombra", "el Loco"};

    private static CompoundTag datos(Player jugador) {
        CompoundTag raiz = jugador.getPersistentData();
        CompoundTag fijos = raiz.getCompound(Player.PERSISTED_NBT_TAG);
        raiz.put(Player.PERSISTED_NBT_TAG, fijos);
        CompoundTag propios = fijos.getCompound(SeBusca.ID);
        fijos.put(SeBusca.ID, propios);
        return propios;
    }

    public static int reputacion(Player jugador) {
        return datos(jugador).getInt("reputacion");
    }

    public static void usarTablon(ServerPlayer jugador) {
        CompoundTag d = datos(jugador);
        if (jugador.isShiftKeyDown()) {
            if (d.contains("contrato")) {
                d.remove("contrato");
                jugador.sendSystemMessage(Component.literal("Abandonaste el contrato."));
            }
            return;
        }
        if (jugador.level().dimension() != Level.OVERWORLD) {
            jugador.sendSystemMessage(Component.literal("Aqui no hay ley. Vuelve al mundo normal."));
            return;
        }
        if (!d.contains("contrato")) d.put("contrato", nuevo(jugador));
        mostrar(jugador, d.getCompound("contrato"));
    }

    private static CompoundTag nuevo(ServerPlayer jugador) {
        RandomSource azar = jugador.getRandom();
        int nivel = Math.min(5, 1 + reputacion(jugador) / 3);
        double angulo = azar.nextDouble() * Math.PI * 2;
        int distancia = 200 + azar.nextInt(200) + nivel * 40;
        CompoundTag c = new CompoundTag();
        c.putString("nombre", NOMBRES[azar.nextInt(NOMBRES.length)] + " " + APODOS[azar.nextInt(APODOS.length)]);
        c.putInt("banda", azar.nextInt(Banda.values().length));
        c.putInt("nivel", nivel);
        c.putInt("paga", 15 * nivel + azar.nextInt(10));
        c.putInt("x", jugador.getBlockX() + (int) (Math.cos(angulo) * distancia));
        c.putInt("z", jugador.getBlockZ() + (int) (Math.sin(angulo) * distancia));
        c.putLong("id", azar.nextLong());
        return c;
    }

    private static void mostrar(ServerPlayer jugador, CompoundTag c) {
        Banda banda = Banda.de(c.getInt("banda"));
        jugador.sendSystemMessage(Component.literal("=== SE BUSCA ===").withStyle(ChatFormatting.YELLOW));
        jugador.sendSystemMessage(Component.literal(c.getString("nombre") + " - ")
                .append(Component.literal(banda.nombre).withStyle(banda.color)));
        jugador.sendSystemMessage(Component.literal("Peligro: " + c.getInt("nivel") + "/5  |  Recompensa: $" + c.getInt("paga")));
        jugador.sendSystemMessage(Component.literal("Visto cerca de X " + c.getInt("x") + ", Z " + c.getInt("z")
                + "  |  Tu reputacion: " + reputacion(jugador)));
        jugador.sendSystemMessage(Component.literal("(Agachado + clic en el tablon para abandonar)").withStyle(ChatFormatting.GRAY));
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer jugador)) return;
        if (jugador.tickCount % 20 != 0 || jugador.level().dimension() != Level.OVERWORLD) return;
        CompoundTag d = datos(jugador);
        if (!d.contains("contrato")) return;
        CompoundTag c = d.getCompound("contrato");
        double dx = c.getInt("x") - jugador.getX();
        double dz = c.getInt("z") - jugador.getZ();
        double distancia = Math.sqrt(dx * dx + dz * dz);
        if (c.getBoolean("aparecido")) return;
        if (distancia > 48) {
            jugador.displayClientMessage(Component.literal("Objetivo a " + (int) distancia + " bloques ("
                    + rumbo(dx, dz) + ")"), true);
            return;
        }
        ServerLevel mundo = jugador.serverLevel();
        if (aparecer(mundo, c, c.getInt("x"), c.getInt("z"), true)) {
            for (int i = 0; i < c.getInt("nivel"); i++) {
                aparecer(mundo, c, c.getInt("x") + jugador.getRandom().nextInt(9) - 4,
                        c.getInt("z") + jugador.getRandom().nextInt(9) - 4, false);
            }
            c.putBoolean("aparecido", true);
            jugador.sendSystemMessage(Component.literal(c.getString("nombre") + " esta aqui.").withStyle(ChatFormatting.RED));
        }
    }

    private static String rumbo(double dx, double dz) {
        String ns = dz < -Math.abs(dx) / 2 ? "norte" : dz > Math.abs(dx) / 2 ? "sur" : "";
        String eo = dx > Math.abs(dz) / 2 ? "este" : dx < -Math.abs(dz) / 2 ? "oeste" : "";
        return ns.isEmpty() ? eo : eo.isEmpty() ? ns : ns + "-" + eo;
    }

    private static boolean aparecer(ServerLevel mundo, CompoundTag c, int x, int z, boolean jefe) {
        BlockPos columna = new BlockPos(x, 0, z);
        if (!mundo.hasChunkAt(columna)) return false;
        BlockPos pos = mundo.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, columna);
        ForajidoEntity e = SeBusca.FORAJIDO.get().create(mundo);
        if (e == null) return false;
        e.moveTo(x + 0.5D, pos.getY(), z + 0.5D, 0.0F, 0.0F);
        e.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        e.setBanda(Banda.de(c.getInt("banda")));
        e.setPersistenceRequired();
        if (jefe) {
            int nivel = c.getInt("nivel");
            var vida = e.getAttribute(Attributes.MAX_HEALTH);
            var dano = e.getAttribute(Attributes.ATTACK_DAMAGE);
            if (vida != null) vida.setBaseValue(30.0D + 15.0D * nivel);
            if (dano != null) dano.setBaseValue(3.0D + nivel);
            e.setHealth(e.getMaxHealth());
            e.setCustomName(Component.literal(c.getString("nombre")).withStyle(ChatFormatting.RED));
            e.setCustomNameVisible(true);
            e.armar(nivel >= 4 ? "db_long" : nivel >= 2 ? "springfield1873" : "rhino357");
            e.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            e.getPersistentData().putLong("contrato", c.getLong("id"));
        }
        return mundo.addFreshEntity(e);
    }

    @SubscribeEvent
    public static void muerte(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ForajidoEntity muerto)) return;
        if (!(muerto.level() instanceof ServerLevel mundo)) return;
        boolean porJugador = event.getSource().getEntity() instanceof Player;
        if (!muerto.getPersistentData().contains("contrato")) {
            if (porJugador) muerto.spawnAtLocation(new ItemStack(SeBusca.MONEDA.get(), 1 + muerto.getRandom().nextInt(3)));
            return;
        }
        long id = muerto.getPersistentData().getLong("contrato");
        // Si un amigo lo mata, cobra igual el dueno del contrato
        for (ServerPlayer jugador : mundo.getServer().getPlayerList().getPlayers()) {
            CompoundTag d = datos(jugador);
            if (!d.contains("contrato") || d.getCompound("contrato").getLong("id") != id) continue;
            CompoundTag c = d.getCompound("contrato");
            if (!porJugador) {
                c.putBoolean("aparecido", false);
                return;
            }
            int paga = c.getInt("paga");
            dar(jugador, SeBusca.BILLETE.get(), paga / 10);
            dar(jugador, SeBusca.MONEDA.get(), paga % 10);
            d.putInt("reputacion", d.getInt("reputacion") + 1);
            d.remove("contrato");
            jugador.sendSystemMessage(Component.literal("Recompensa cobrada: $" + paga + ". Reputacion: "
                    + d.getInt("reputacion")).withStyle(ChatFormatting.GREEN));
            return;
        }
    }

    private static void dar(ServerPlayer jugador, Item item, int cantidad) {
        while (cantidad > 0) {
            int n = Math.min(64, cantidad);
            ItemHandlerHelper.giveItemToPlayer(jugador, new ItemStack(item, n));
            cantidad -= n;
        }
    }
}
