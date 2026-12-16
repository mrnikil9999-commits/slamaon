# Cosmetics migration architecture

The current 2.2.0 implementation uses CosmeticCatalog for identifiers and geometry, WardrobeOutfit for persisted selection, CosmeticModel for prepared preview and world models, WardrobePreviewRenderer for GUI composition, LocalAppearanceLayer for the local avatar, and FirstPersonCosmeticMixin for held item rendering.

AccountSkinWidget, LocalSkin, SkinLookup, MenuArt, MenuSounds, SakuraTitleScreen and VideoBackground also serve non-cosmetic features. Retain these shared components during migration.

The supplied Zenith source contains a registry with 680 model references and 14 sets. Its BuiltinCosmeticsPath resolves assets/zenith/cosmetics through FabricLoader. CosmeticFileLoader reads ZIP containers containing Wavefront OBJ/MTL, Bedrock geometry JSON, Techne JSON, PNG textures and animation JSON.

The migration cannot establish rendering correctness until the referenced model containers are supplied. The inventory workflow enumerates the supplied ZIP and nested archives without executing bundled code. See cosmetics-migration-manifest.md for observed paths and coverage limits.

The existing cosmetic catalog remains active pending replacement. No Zenith cosmetic has been imported. Third-person cosmetic item replacement, inventory icons, item-frame rendering and multiplayer synchronization remain pending.
