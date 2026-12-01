# VCraft Classic (Forge 1.8.9)

Mod client-side untuk Minecraft 1.8.9, ditulis ulang dari nol (tanpa kode/asset asli) dengan fitur terinspirasi VCraft Reborn.

## Cara build
Butuh JDK 8 dan Gradle 2.14 (ForgeGradle 2.1).
1. Download Forge MDK 1.8.9 (11.15.1.2318) dari files.minecraftforge.net.
2. Salin `gradlew`, `gradlew.bat`, folder `gradle/` dari MDK ke folder ini.
3. `gradlew setupDecompWorkspace` lalu `gradlew build`
4. Jar ada di `build/libs/VCraftClassic-1.8.9-1.0.0.jar` -> taruh di folder `mods`.
(Alternatif: salin folder `src/` ke proyek MDK kosong.)

## Pemakaian
- Right Shift: menu. Dari menu: toggle semua widget/efek + "Edit HUD Layout".
- Editor layout: seret = pindah, scroll = ukuran, klik kanan = on/off, R = reset ukuran.
- K: toggle Auto Sprint. Config: `config/vcraftclassic.json` (warna, background per widget).

## Fitur
Widget HUD (26): FPS, Ping, CPS, Coords, Clock, Game Time, Day, Uptime, Biome, Server, Combo, Kills,
Sprint status, Held Item, Action Bar, Beds Broken, Bed Toast, Event Timer, Team Beds, Block Break,
Keystrokes, Armor, Effects, Resources, Target HUD, Item Pickup.
Efek pukulan (menu: Hit FX / Hit Style): Anime, Pixel, Cartoon.
Tema HUD (menu): Default / Liquid Glass.
Target HUD: darah merah + foto target (wajah skin untuk pemain, model 3D untuk mob).
Efek lain: Auto Sprint, No Fire overlay, Damage Vignette, Camera Shake saat ledakan, Hit particles.
Bedwars (Bed*/Event Timer) membaca chat/scoreboard gaya Hypixel secara heuristik.

## Tidak ada di 1.8.9
Off-hand item info (tidak ada off-hand), efek khusus 1.21 (Iris/Sodium, trident, brush, honey, dll),
animasi GUI berbasis mixin, advancements reloaded, Discord RPC, lisensi/security milik mod asli.
