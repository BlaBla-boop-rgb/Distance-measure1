package de.streckenmesser;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

/**
 * Markiert Start, Ende und die Strecke dazwischen mit Partikeln.
 * Nur bei dir sichtbar (Client-Partikel), andere Spieler sehen nichts.
 */
public final class Markierung {

    private static int tick = 0;
    /** Partikel nur in dieser Entfernung zum Spieler zeigen (spart Leistung) */
    private static final double SICHTWEITE = 64.0;

    private Markierung() {}

    public static void tick(Minecraft client) {
        if (!Messung.anzeigen || client.level == null || client.player == null) return;
        tick++;
        if (tick % 5 != 0) return; // 4x pro Sekunde

        ClientLevel level = client.level;
        Vec3 spieler = client.player.position();

        // Startpunkt: grüne Säule
        if (Messung.start != null) {
            saeule(level, Messung.start, ParticleTypes.HAPPY_VILLAGER, spieler);
        }
        // Endpunkt: Flammen-Säule
        if (Messung.ende != null) {
            saeule(level, Messung.ende, ParticleTypes.FLAME, spieler);
        }

        // Strecke dazwischen
        if (Messung.fertig()) {
            Vec3 a = Vec3.atCenterOf(Messung.start);
            Vec3 b = Vec3.atCenterOf(Messung.ende);
            double laenge = a.distanceTo(b);
            if (laenge < 0.01) return;

            int schritte = (int) Math.ceil(laenge * 2); // alle halben Blöcke ein Partikel
            for (int i = 0; i <= schritte; i++) {
                double t = (double) i / schritte;
                Vec3 p = a.lerp(b, t);
                if (p.distanceTo(spieler) > SICHTWEITE) continue;
                level.addParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 0, 0, 0);
            }

            // Alle 10 Blöcke eine leuchtende Markierung (zum Mitzählen)
            int bloecke = Messung.laenge();
            for (int n = 10; n < bloecke; n += 10) {
                double t = (double) n / (bloecke - 1);
                Vec3 p = a.lerp(b, t);
                if (p.distanceTo(spieler) > SICHTWEITE) continue;
                for (int k = 0; k < 3; k++) {
                    level.addParticle(ParticleTypes.GLOW, p.x, p.y + 0.4 - k * 0.4, p.z, 0, 0, 0);
                }
            }
        }
    }

    private static void saeule(ClientLevel level, BlockPos pos, ParticleOptions typ, Vec3 spieler) {
        Vec3 m = Vec3.atCenterOf(pos);
        if (m.distanceTo(spieler) > SICHTWEITE * 2) return;
        for (int i = 0; i < 8; i++) {
            level.addParticle(typ, m.x, m.y - 0.5 + i * 0.5, m.z, 0, 0, 0);
        }
    }
}
