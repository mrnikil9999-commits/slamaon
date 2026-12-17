package dev.slamaon.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import dev.slamaon.gametest.mixin.TitleScreenCleanup;
import dev.slamaon.menu.CosmeticCatalog;
import dev.slamaon.menu.CosmeticModel;
import dev.slamaon.menu.HeldAppearance;
import dev.slamaon.menu.CosmeticCatalog.Slot;
import dev.slamaon.menu.LocalSkin;
import dev.slamaon.menu.LocalSkinScreen;
import dev.slamaon.menu.MenuArt;
import dev.slamaon.menu.SakuraTitleScreen;
import dev.slamaon.menu.WardrobeOutfit;
import dev.slamaon.menu.WardrobeScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.item.Items;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;

public final class WardrobeGameTest implements FabricClientGameTest {
    private static final EnumSet<Slot> rendered = EnumSet.noneOf(Slot.class);
    public static void recordRendered(Slot slot) { rendered.add(slot); }

    @Override public void runTest(ClientGameTestContext context) {
        var origin = FabricLoader.getInstance().getModContainer("slamaon").orElseThrow().getOrigin();
        require(FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT &&
            origin.getPaths().stream().anyMatch(path -> path.getFileName().toString().matches("MenuSalamoN-.+\\.jar")),
            "The tested mod must originate from the packaged JAR: " + origin.getPaths());
        context.waitForScreen(SakuraTitleScreen.class);
        context.runOnClient(client -> {
            for (Slot slot : CosmeticCatalog.tabs()) for (var item : CosmeticCatalog.forSlot(slot)) {
                if (item.imported()) continue;
                var preview = CosmeticModel.preview(item, 0, 0, 0);
                preview.setupAnim(net.minecraft.util.Unit.INSTANCE);
                require(client.getResourceManager().getResource(preview.texture()).isPresent(), item.id());
                require(client.getResourceManager().getResource(CosmeticModel.icon(item)).isPresent(), item.id());
            }
        });
        for (int i=0;i<8;i++) context.waitTick();
        context.waitFor(client -> dev.slamaon.menu.VideoBackground.playing(), 300);
        context.takeScreenshot("winter-title");
        checkResourceReload(context);
        press(context, "ГАРДЕРОБ");
        context.waitForScreen(WardrobeScreen.class);
        for (Slot slot : CosmeticCatalog.tabs()) {
            var item = CosmeticCatalog.forSlot(slot).getFirst();
            press(context, slot.label);
            press(context, item.label());
            if (slot==Slot.WINGS) {
                for (int i=0;i<6;i++) context.waitTick();
                context.takeScreenshot("wing-selection");
            }
            require(context.computeOnClient(client -> WardrobeOutfit.get(slot) == item),
                "Selecting a card did not equip " + item.id());
        }
        context.takeScreenshot("wardrobe-outfit");
        press(context,"Мечи");
        press(context,"Ледяной жезл");
        for (int i=0;i<10;i++) context.waitTick();
        context.takeScreenshot("native-card");
        press(context,"Карамель");
        context.getInput().resizeWindow(540, 360);
        context.waitTick();
        press(context, "Скин");
        press(context, "Загрузить PNG");
        context.waitForScreen(dev.slamaon.menu.SkinFiles.class);
        context.runOnClient(client -> client.gui.screen().onClose());
        context.waitForScreen(LocalSkinScreen.class);
        Path file = writeSkin();
        context.runOnClient(client -> ((LocalSkinScreen) client.gui.screen()).onFilesDrop(List.of(file)));
        context.waitForScreen(WardrobeScreen.class);
        require(context.computeOnClient(client -> LocalSkin.current() != null),
            "PNG import did not set a local skin");
        context.takeScreenshot("wardrobe-local-skin");
        press(context, "Готово");

        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            require(context.computeOnClient(client -> client.player.getSkin().body().texturePath()
                .equals(LocalSkin.current().body().texturePath())), "The local skin was not used in the world");

            context.runOnClient(client -> {
                WardrobeOutfit.equip(Slot.AXE, null);
                require(HeldAppearance.resolve(Items.IRON_AXE.getDefaultInstance()) == null,
                    "Pickaxe skin leaked onto an axe");
                WardrobeOutfit.equip(Slot.AXE, CosmeticCatalog.forSlot(Slot.AXE).getFirst());
                rendered.clear();
                client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            });
            context.waitFor(client -> rendered.containsAll(EnumSet.of(Slot.HAT, Slot.WINGS, Slot.CAPE, Slot.PET)));
            context.runOnClient(client -> require(rendered.stream().noneMatch(Slot::held), "Phantom held item"));
            world.getServer().runCommand("item replace entity @a weapon.offhand with minecraft:iron_pickaxe");
            world.getServer().runCommand("item replace entity @a weapon.mainhand with minecraft:iron_axe");
            context.waitFor(client -> rendered.contains(Slot.AXE) && rendered.contains(Slot.TOOL));
            context.takeScreenshot("outfit-third-person");
            world.getServer().runCommand("item replace entity @a weapon.offhand with minecraft:air");
            context.waitFor(client -> client.player.getOffhandItem().isEmpty());

            world.getServer().runCommand("item replace entity @a weapon.mainhand with minecraft:iron_sword");
            context.waitFor(client -> client.player.getMainHandItem().is(Items.IRON_SWORD));
            context.runOnClient(client -> {
                rendered.clear();
                client.options.setCameraType(CameraType.FIRST_PERSON);
            });
            context.waitFor(client -> rendered.contains(Slot.SWORD));
            for (int i=0;i<15;i++) context.waitTick();
            context.takeScreenshot("sword-first-person");
            context.runOnClient(client -> {
                require(client.getResourceManager().getResource(net.minecraft.resources.Identifier.withDefaultNamespace(
                    "items/iron_sword.json")).orElseThrow().sourcePackId().equals("file/slamaon-reload-test"),
                    "Competing sword pack inactive");
                var fixture = CosmeticCatalog.find(Slot.SWORD, "fixture_wand");
                require(fixture != null && fixture.imported(), "Missing model fixture");
                WardrobeOutfit.equip(Slot.SWORD,fixture);
            });
            for (int i=0;i<8;i++) context.waitTick();
            context.takeScreenshot("native-model-first");
            context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            for (int i=0;i<8;i++) context.waitTick();
            context.takeScreenshot("native-model-third");
            context.runOnClient(client -> {
                WardrobeOutfit.equip(Slot.SWORD, null);
                client.options.setCameraType(CameraType.FIRST_PERSON);
            });
            for(int i=0;i<10;i++) context.waitTick();
            context.takeScreenshot("resource-pack-restored");
            context.runOnClient(client -> {
                require(client.player.getMainHandItem().is(Items.IRON_SWORD), "Changed inventory");
                client.options.setCameraType(CameraType.FIRST_PERSON);
                rendered.clear();
            });
            for (int i=0;i<5;i++) context.waitTick();
            context.runOnClient(client -> require(!rendered.contains(Slot.HAT) && !rendered.contains(Slot.WINGS),
                "Head and back accessories were rendered in first person"));

            world.getServer().runCommand("item replace entity @a weapon.mainhand with minecraft:iron_pickaxe");
            context.waitFor(client -> client.player.getMainHandItem().is(Items.IRON_PICKAXE));
            context.runOnClient(client -> rendered.clear());
            context.waitFor(client -> rendered.contains(Slot.TOOL));
            for (int i=0;i<15;i++) context.waitTick();
            context.takeScreenshot("tool-first-person");
            for (Slot slot : List.of(Slot.SHOVEL, Slot.HOE, Slot.MACE)) {
                String type = switch (slot) {
                    case SHOVEL -> "iron_shovel";
                    case HOE -> "iron_hoe";
                    default -> "mace";
                };
                context.runOnClient(client -> rendered.clear());
                world.getServer().runCommand("item replace entity @a weapon.mainhand with minecraft:" + type);
                context.waitFor(client -> rendered.contains(slot));
            }
            world.getServer().runCommand("item replace entity @a weapon.mainhand with minecraft:stick");
            context.waitFor(client -> client.player.getMainHandItem().is(Items.STICK));
            for (int i=0;i<12;i++) context.waitTick();
            context.runOnClient(client -> rendered.clear());
            for (int i=0;i<5;i++) context.waitTick();
            context.runOnClient(client -> require(rendered.stream().noneMatch(Slot::held), "Stick was reskinned"));
        }

        // Fabric's test runner requires the vanilla screen during its final cleanup.
        context.runOnClient(client -> ((TitleScreenCleanup) (Object) client.gui).setVanillaScreenForGameTest(new TitleScreen()));
        System.out.println("SLAMAON_GAME_TEST_PASSED");
    }

    private static void press(ClientGameTestContext context, String label) {
        context.runOnClient(client -> {
            var button = client.gui.screen().children().stream()
                .filter(child -> child instanceof AbstractButton candidate && candidate.active &&
                    candidate.getMessage().getString().equals(label))
                .map(AbstractButton.class::cast)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing or inactive button: " + label));
            button.playDownSound(client.getSoundManager());
            button.onPress(new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
        });
        context.waitTick();
    }

    private static void checkResourceReload(ClientGameTestContext context) {
        String packId = "file/slamaon-reload-test";
        try {
            Path pack = Path.of("resourcepacks", "slamaon-reload-test");
            Path replacement = pack.resolve("assets/minecraft/items/iron_sword.json");
            Files.createDirectories(replacement.getParent());
            Files.writeString(replacement, """
                {"model":{"type":"minecraft:model","model":"minecraft:item/stick"}}
                """);
            Path logo = pack.resolve("assets/minecraft/textures/gui/title/minecraft.png");
            Files.createDirectories(logo.getParent());
            Files.writeString(pack.resolve("pack.mcmeta"),
                """
                {"pack":{"description":"Slamaon logo reload test","min_format":71,"max_format":2048}}
                """);
            var image = new BufferedImage(256, 64, BufferedImage.TYPE_INT_ARGB);
            var graphics = image.createGraphics();
            try {
                graphics.setColor(new java.awt.Color(0x24b8e3));
                graphics.fillRect(0, 0, 256, 64);
            } finally {
                graphics.dispose();
            }
            require(ImageIO.write(image, "PNG", logo.toFile()), "PNG encoder was unavailable");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        var originalPacks = context.computeOnClient(client -> List.copyOf(client.getResourcePackRepository().getSelectedIds()));
        var reload = context.computeOnClient(client -> {
            var packs = client.getResourcePackRepository();
            packs.reload();
            var selected = new java.util.ArrayList<>(originalPacks);
            selected.add(packId);
            packs.setSelected(selected);
            require(packs.getSelectedIds().contains(packId), "The test resource pack was not selected");
            return client.reloadResourcePacks();
        });
        context.waitFor(client -> reload.isDone(), 800);
        reload.join();
        context.waitFor(client -> client.gui.overlay() == null, 800);
        require(context.computeOnClient(client -> MenuArt.textureReady(MenuArt.LOGO) &&
            client.getResourceManager().getResource(MenuArt.LOGO).orElseThrow().sourcePackId().equals(packId)),
            "The replacement logo was not ready after reload");
        context.takeScreenshot("winter-logo-with-resource-pack");

        var reset = context.computeOnClient(client -> {
            try {
                Files.delete(Path.of("resourcepacks/slamaon-reload-test/assets/minecraft/textures/gui/title/minecraft.png"));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            return client.reloadResourcePacks();
        });
        context.waitFor(client -> reset.isDone(), 800);
        reset.join();
        context.waitFor(client -> client.gui.overlay() == null && MenuArt.textureReady(MenuArt.LOGO), 800);
    }

    private static Path writeSkin() {
        try {
            var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 64; y++) {
                for (int x = 0; x < 64; x++) {
                    image.setRGB(x, y, ((x / 8 + y / 8) % 2 == 0) ? 0xff29dbe6 : 0xff9842c7);
                }
            }
            Path file = Files.createTempFile("wardrobe-test-", ".png");
            file.toFile().deleteOnExit();
            require(ImageIO.write(image, "PNG", file.toFile()), "PNG encoder was unavailable");
            return file;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void require(boolean passed, String message) {
        if (!passed) throw new AssertionError(message);
    }
}
