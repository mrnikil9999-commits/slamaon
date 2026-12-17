# Third-party assets and reference implementations

The MIT license in LICENSE applies to this project's own Java code. It does not relicense the following Mojang/Microsoft assets. Minecraft and these original assets belong to Mojang/Microsoft.

## Bedrock UI sprites and cherry particles

Source: https://github.com/Mojang/bedrock-samples
Pinned revision: `8f675ac1018d3c170a8cc1027421275c7867ad2b`.
Original paths: `resource_pack/textures/ui/*.png`, `resource_pack/textures/particle/cherry_petal_atlas.png`.
Local paths: `src/main/resources/assets/slamaon/textures/gui/bedrock/*.png`.
Original PNG pixels are preserved. Filenames are lowercase for Java Edition identifiers. The mod icon uses the original Add-Ons navigation sprite.

Source license: https://github.com/Mojang/bedrock-samples/blob/8f675ac1018d3c170a8cc1027421275c7867ad2b/LICENSE.md

> (c) Mojang AB. All rights reserved.
> By downloading the files in this repository, you agree to the Minecraft End User License Agreement and that these files are subject to its terms.

EULA: https://www.minecraft.net/en-us/eula

Reference UI: `resource_pack/ui/start_screen.json` (0.2 s linear alpha transitions), `resource_pack/ui/ui_common.json` (button states and nine-slice controls).
Reference animation: `resource_pack/animations/player.animation.json`, `animation.player.bob.stationary`; its arm rotation expression is ported to Java and radians.
Reference particles: `resource_pack/particles/cherry_leaves_particle.json`, 12×9 atlas of twelve 3×3 sprites, drifting and spinning leaves. The menu adapts this to a 2D scene with three depth layers.

## Minecraft Ten font

Original Mojang Bedrock font, obtained from the public vanilla resource pack mirror:
https://github.com/YozakuraStudios/MCBVanillaResourcePack/blob/d3107c994d7acb0a26d32f09d163356ae7fe3a45/font/minecraft-ten.ttf

Original Git blob SHA: `a81102232e6fdcafaed8404cb2f44d1e976b9e16`.
Local path: `src/main/resources/assets/slamaon/font/minecraft-ten.ttf`.
The original TTF is unchanged. Ownership and Minecraft EULA remain with Mojang/Microsoft. Cyrillic is included in this font.

## Fabric

Fabric API Base and Fabric Resource Loader v1 are bundled using Loom's include mechanism so that the font loads without a separate Fabric API installation. They retain their original Apache-2.0 licenses and metadata inside their JAR files. Source: https://github.com/FabricMC/fabric

## Designer reference and decorative artwork

The menu layout follows images supplied by the user as their designer's work. The green/gold developer frame, foliage play panel, illustrated bottom panels and side cards are a custom generated adaptation of those references (`designer_atlas.png`), not original Bedrock UI files. Original Bedrock sprites listed above are layered on these cards. The play icon is an independently modelled extruded voxel triangle.

## User-provided video background

Source supplied by the user: https://videovssylku.ru/v/Base-Profile-2026.12.15-16.58.40.01.3o4t3
Filename: `Base Profile 2026.12.15 - 16.58.40.01.mp4`.
The linked MP4 was obtained from the page's public video URL on fs.oblakoteka.ru. Winter Minecraft footage, 1920×1200, 30 fps. Prepared into 1600×1000 JPEG frames with mild sharpening and a 0.8 s end/start crossfade. Audio is not distributed. The user requested its inclusion; this project does not claim ownership of the footage or relicense it as MIT.

`textures/gui/sakura.png` retains its legacy resource path but is now a poster from this video. The previous generated sakura scene is no longer the active background. Its procedural fallback code and Bedrock particle sprites remain available if video metadata is absent.

Minecraft's title logo and account skin are loaded at runtime from the game and SkinManager; neither is bundled as a copied player skin or game logo. Public skin lookup additionally uses Mojang profile/session services and textures.minecraft.net. Official name changes use the authenticated Minecraft Services API only after explicit in-game confirmation.

## Wardrobe texture palette and rendering references

The wardrobe textures and icons use RGB colors sampled from `models/Textures/colormap.png` in
[Kenney's Starter Kit 3D Platformer](https://github.com/KenneyNL/Starter-Kit-3D-Platformer/tree/3fa8a04b1c01ab23db43123d4ce814a34c3fc7f0)
(MIT, © 2023 Kenney). The license is included in `assets/slamaon/licenses/kenney-platformer.txt`.
The voxel geometry, texture patterns, thumbnails, winter decorations, and UI sounds are original.

[Cosmetica](https://github.com/Cosmetica-cc/Cosmetica/tree/f45bb35d015487909808d62ed9e8ddedde26873f)
was consulted for its client-side attachment approach.
[Fabric's 26.3 rendering examples](https://github.com/FabricMC/fabric/tree/798eca0911b31e1a79f21b42d83a1b8ad78f30d9/fabric-rendering-v1)
were consulted for the avatar layer and render state APIs.
