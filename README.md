# Audiora 2.0 untuk Minecraft 1.8.9 (Forge)

Pembuatan ulang mod Audiora 1.0.4 (Fabric 26.2) untuk **Forge 1.8.9**. Semua file suara asli dipakai ulang tanpa diubah.

## Cara build

Butuh **JDK 8** (ForgeGradle 2.1 tidak jalan di Java yang lebih baru) dan **Gradle 2.14**.

```
gradle setupDecompWorkspace
gradle build
```

Hasilnya ada di `build/libs/Audiora-1.8.9-2.0.0.jar`. Taruh di folder `mods` Forge 1.8.9 (11.15.1.2318).
Bisa juga dibuka lewat IntelliJ (`gradle genIntellijRuns`) dan dijalankan dengan `runClient`.

> Kode ini ditulis tanpa bisa dikompilasi terhadap Forge 1.8.9 (tidak ada akses jaringan saat dibuat). Cek sintaks sudah lolos,
> tapi kalau ada nama method yang tidak cocok dengan mapping `stable_22`, kompilernya akan langsung menunjuk barisnya.

## Fitur yang dibawa dari mod asli

- Suara swing, hit (weak / strong / knockback / crit), dan select untuk senjata dan alat
- Combo kritikal di HUD
- Info target (nama + darah), toast item yang diambil, dan hitungan ore yang ditambang
- Ambience hutan (burung), malam (jangkrik), dan angin di ketinggian
- Suara inventory, klik item, scroll hotbar, UI, ambil item, XP, level up, panah
- Menu pengaturan: master volume, mute dan volume per kategori, posisi HUD (tombol default **K**)

## Fitur baru

- **Suara per bahan**: pedang, kapak, dan pickaxe memakai suara kayu / batu / besi / emas / berlian otomatis
- **Damage number** melayang di atas mob (emas untuk kritikal)
- **HUD gaya dashboard** (panel gelap transparan bersudut membulat): Info Bar (FPS, timer sesi, jam dan hari dunia, ping, biome), Keystrokes (WASD, LMB, RMB, spasi), durability Armor, Item Card (ikon + nama + durability item di tangan), dan Status (Sprint / Sneak / Flying). Semua digambar sendiri oleh Audiora
- **Setiap HUD bisa diaktifkan / dinonaktifkan, digeser, dan diubah ukurannya**: di tab HUD & Effects pilih elemen (klik kotaknya, atau tombol < >), lalu atur ON/OFF, slider Size (50-250%), slider X / Y, atau drag kotaknya. Ada juga tombol All HUD on / off dan Reset this HUD; posisi disimpan sebagai persen layar sehingga tidak berantakan saat GUI scale berubah
- **Efek hit (particle)** saat memukul, dipilih di menu (tab HUD & Effects): Off, Sparks, Explosive, atau Anime (kilatan bintang berduri + garis kecepatan, merah saat kritikal). Semuanya digambar sendiri oleh Audiora, tanpa tekstur luar
- Ambience dengan **fade in / fade out** halus
- Deteksi swing yang tidak berbunyi saat sedang menambang blok
- Slider volume memutar suara contoh saat dilepas
- Opsi `Replace vanilla` untuk mematikan penggantian suara bawaan

## Perbaikan bug dari versi asli

`birds_forest` dan `crickets_night` di mod asli menunjuk ke file yang tidak ada di jar, jadi tidak pernah berbunyi.
Sekarang diarahkan ke `ambience/birds/forest_*.ogg` dan `ambience/nature/crickets.ogg` yang memang ada.

## Catatan 1.8.9

- Fitur khusus versi baru (mace, trident, wind charge, spear, cooldown serangan, armor netherite) tidak ada di 1.8.9. Suaranya tetap ada di folder aset, hanya tidak dipicu.
- Mod ini hanya sisi client (`clientSideOnly`), jadi aman dipakai di server mana pun.
- Pengaturan tersimpan di `.minecraft/config/audiora.json`.
- Folder `assets/minecraft/sounds` dari jar asli disertakan apa adanya (menimpa file suara bawaan yang namanya sama).
