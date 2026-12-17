package dev.slamaon.menu;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CosmeticCatalog {
    public enum Slot {
        HAT("Шапки"), WINGS("Крылья"), CAPE("Плащи"), SWORD("Мечи"),
        TOOL("Кирки"), AXE("Топоры"), SHOVEL("Лопаты"), HOE("Мотыги"), MACE("Булавы"), PET("Питомцы");

        public boolean held() {
            return switch (this) {
                case SWORD, TOOL, AXE, SHOVEL, HOE, MACE -> true;
                default -> false;
            };
        }

        public final String label;
        private final String key;
        Slot(String label) {
            this.label = label;
            key = name().toLowerCase(java.util.Locale.ROOT);
        }
        public String key() { return key; }
    }

    public enum Joint { HEAD, BODY, RIGHT_HAND, LEFT_HAND, SHOULDER }
    public enum Motion { STILL, LEFT_WING, RIGHT_WING, FLOAT, SPARK, CAPE, CHARM, ORNAMENT }

    public record Box(Joint joint, Motion motion, int material, float x, float y, float z,
                      float width, float height, float depth) {}
    public record Cosmetic(Slot slot, String id, String label, int style, List<Box> boxes) {}

    private static final Map<Slot, List<Cosmetic>> ITEMS = new LinkedHashMap<>();
    private static final Map<String, Cosmetic> BY_ID = new LinkedHashMap<>();

    static {
        add(Slot.HAT, "frost-crown:Ледяная корона", "spruce-cap:Хвойная шапка",
            "ember-horns:Угольные рога", "moon-hood:Лунный капюшон",
            "brass-goggles:Очки механика", "mushroom-cap:Грибная шляпа",
            "sailor-cap:Шапка капитана", "flower-wreath:Цветочный венок",
            "crystal-helm:Гранёный шлем", "fox-ears:Лисьи уши");
        add(Slot.WINGS, "snow-owl:Полярная сова", "rose-moth:Розовая моль",
            "aurora:Северное сияние", "copper-glider:Медный планёр",
            "starlight:Звёздные перья", "drake:Угольный дракон",
            "leafwing:Кленовые листья", "glass-butterfly:Ледяная бабочка",
            "raven:Ворон", "solar:Солнечные крылья");
        add(Slot.CAPE, "winter-cloak:Снежный плащ", "copper-banner:Дорожный плащ",
            "night-weave:Звёздный плащ");
        add(Slot.SWORD, "icicle:Ледяной клинок", "sunblade:Солнечный меч",
            "foxblade:Лисий палаш", "moon-sabre:Лунная сабля",
            "brass-rapier:Латунная рапира", "thorn:Шиповка",
            "tideblade:Прилив", "bloom-edge:Розовый шип",
            "prism-sword:Призма", "coal-cleaver:Угольный тесак");
        add(Slot.TOOL, "frost-pick:Морозная кирка");
        add(Slot.AXE, "brass-axe:Латунный топор");
        add(Slot.SHOVEL, "tide-spade:Лопата прилива");
        add(Slot.HOE, "moon-sickle:Лунный серп");
        add(Slot.MACE, "ember-hammer:Угольный молот");
        add(Slot.PET, "snow-bun:Снежный кролик", "leaf-owl:Лесная сова",
            "ember-fox:Огненный лис", "moon-bat:Лунный нетопырь",
            "brass-bee:Латунный шмель", "green-frog:Мшистая лягушка",
            "tide-jelly:Морская медуза", "pink-axolotl:Розовый аксолотль",
            "prism-cube:Кристальный куб", "coal-dragon:Угольный дракончик");
    }

    private CosmeticCatalog() {}

    public static List<Cosmetic> forSlot(Slot slot) { return ITEMS.get(slot); }
    public static Cosmetic find(Slot slot, String id) {
        Cosmetic cosmetic = id == null ? null : BY_ID.get(id);
        return cosmetic != null && cosmetic.slot() == slot ? cosmetic : null;
    }

    private static void add(Slot slot, String... entries) {
        List<Cosmetic> items = new ArrayList<>();
        for (int i = 0; i < entries.length; i++) {
            String[] entry = entries[i].split(":", 2);
            List<Box> boxes = switch (slot) {
                case HAT -> animatedHat(i);
                case WINGS -> wings(i);
                case CAPE -> cape(i);
                case SWORD -> sword(i);
                case TOOL -> tool(0);
                case AXE -> tool(1);
                case SHOVEL -> tool(6);
                case HOE -> tool(3);
                case MACE -> tool(2);
                case PET -> pet(i);
            };
            Cosmetic cosmetic = new Cosmetic(slot, entry[0], entry[1], i, List.copyOf(boxes));
            items.add(cosmetic);
            BY_ID.put(cosmetic.id(), cosmetic);
        }
        ITEMS.put(slot, List.copyOf(items));
    }

    private static Box box(Joint joint, int material, float x, float y, float z,
                           float width, float height, float depth) {
        return new Box(joint, Motion.STILL, material, x, y, z, width, height, depth);
    }

    private static List<Box> animatedHat(int style) {
        var boxes = new ArrayList<>(hat(style));
        int last = boxes.size() - 1;
        Box trim = boxes.get(last);
        boxes.set(last, new Box(trim.joint(), Motion.ORNAMENT, trim.material(), trim.x(), trim.y(),
            trim.z(), trim.width(), trim.height(), trim.depth()));
        return boxes;
    }

    private static List<Box> hat(int style) {
        Joint h = Joint.HEAD;
        return switch (style) {
            case 0 -> List.of(box(h, 0, -5,-9,-5,10,2,10), box(h,1,-1,-13,-5,2,4,2),
                box(h,2,-5,-11,-5,2,2,2),box(h,2,3,-11,-5,2,2,2),box(h,1,-1,-11,3,2,2,2));
            case 1 -> List.of(box(h,1,-5,-9,-5,10,2,10),box(h,0,-4,-12,-4,8,3,8),
                box(h,0,-3,-14,-3,6,2,6),box(h,2,-1,-16,-1,2,2,2));
            case 2 -> List.of(box(h,3,-5,-10,-4,10,2,8),box(h,0,-6,-13,-3,3,3,3),
                box(h,0,3,-13,-3,3,3,3),box(h,1,-7,-15,-2,2,2,2),box(h,1,5,-15,-2,2,2,2));
            case 3 -> List.of(box(h,0,-5,-10,-5,10,3,10),box(h,0,-5,-7,-1,2,6,6),
                box(h,0,3,-7,-1,2,6,6),box(h,1,-3,-11,-5,6,2,1),box(h,2,-1,-12,-5,2,2,1));
            case 4 -> List.of(box(h,3,-5,-8,-5,10,2,10),box(h,0,-5,-8,-6,4,4,2),
                box(h,0,1,-8,-6,4,4,2),box(h,2,-4,-7,-7,2,2,1),box(h,2,2,-7,-7,2,2,1));
            case 5 -> List.of(box(h,1,-6,-10,-6,12,2,12),box(h,0,-5,-13,-5,10,3,10),
                box(h,0,-3,-14,-3,6,1,6),box(h,2,-4,-12,-6,2,2,1),box(h,2,2,-13,1,2,1,2));
            case 6 -> List.of(box(h,0,-5,-10,-5,10,3,10),box(h,1,-4,-8,-8,8,1,4),
                box(h,3,-5,-8,-5,10,1,10),box(h,2,-1,-10,-6,2,2,1));
            case 7 -> List.of(box(h,3,-5,-9,-5,10,2,10),box(h,0,-5,-10,-5,3,3,2),
                box(h,0,1,-11,-5,3,3,2),box(h,1,-1,-10,3,3,3,2),box(h,2,2,-10,-6,1,1,1));
            case 8 -> List.of(box(h,0,-5,-10,-5,10,3,10),box(h,0,-5,-8,-3,2,7,6),
                box(h,0,3,-8,-3,2,7,6),box(h,1,-2,-13,-3,4,3,6),box(h,2,-1,-10,-6,2,2,1));
            default -> List.of(box(h,3,-5,-9,-4,10,2,8),box(h,0,-5,-13,-3,3,4,3),
                box(h,0,2,-13,-3,3,4,3),box(h,1,-4,-13,-4,1,3,1),box(h,1,3,-13,-4,1,3,1));
        };
    }

    private static List<Box> wings(int style) {
        // Span, shoulder height, feather count, sweep, scallop depth and tip height.
        int[][] shapes = {
            {10,4,5,1,2,3}, {9,6,4,2,2,1}, {11,3,4,1,1,5}, {11,3,3,2,1,1},
            {9,4,5,1,1,5}, {10,6,4,2,3,4}, {8,5,5,1,3,2}, {9,7,4,2,2,4},
            {10,4,5,2,2,2}, {11,5,4,1,2,5}
        };
        int[] form = shapes[style];
        List<Box> pieces = new ArrayList<>();
        pieces.add(box(Joint.BODY,3,-3,2,2.5f,6,6,2));
        for (int side : new int[]{-1, 1}) {
            Motion motion = side < 0 ? Motion.LEFT_WING : Motion.RIGHT_WING;
            pieces.add(wing(side,motion,1,0,0,0,form[0],2,2));
            for (int i = 0; i < form[2]; i++) {
                int reach = form[0] - i * form[3];
                int level = (i - 1) * 2;
                pieces.add(wing(side,motion,0,0,level,.35f,reach,2,1.5f));
                pieces.add(wing(side,motion,i % 2 + 1,reach - 2,level + 1,0,2,form[4],1.3f));
            }
            pieces.add(wing(side,motion,2,form[0]-2,-form[5],.15f,2,form[5]+2,1.6f));
            pieces.add(wing(side, Motion.SPARK, 2, form[0] + 1, -form[5], .5f, .8f,.8f,.8f));
        }
        return pieces;
    }

    private static Box wing(int side, Motion motion, int material, float x, float y, float z,
                            float width, float height, float depth) {
        return new Box(Joint.BODY, motion, material, side < 0 ? -x - width - 2 : x + 2,
            y + 3, z + 4, width, height, depth);
    }

    private static List<Box> cape(int style) {
        List<Box> boxes = new ArrayList<>();
        boxes.add(box(Joint.BODY,1,-5,1,2.4f,10,2,1.8f));
        boxes.add(new Box(Joint.BODY,Motion.CAPE,0,-5,2,3.8f,10,style == 1 ? 12 : 14,1));
        boxes.add(new Box(Joint.BODY,Motion.CAPE,1,-5,style == 1 ? 13 : 15,3.8f,10,1,1.15f));
        boxes.add(new Box(Joint.BODY,Motion.CAPE,2,-1.5f,6,4.7f,3,4,0.2f));
        return boxes;
    }

    private static List<Box> sword(int style) {
        Joint hand = Joint.RIGHT_HAND;
        int length = new int[]{13,14,12,14,15,12,15,13,14,11}[style];
        float width = new float[]{2,3,3,2,1.4f,2.3f,3,2,2.7f,4}[style];
        float sweep = new float[]{0,0,.4f,2,0,-1.5f,.5f,-.2f,0,1}[style];
        ArrayList<Box> boxes = new ArrayList<>();
        boxes.add(box(hand,3,-.8f,-2,-.8f,1.6f,5,1.6f));
        boxes.add(box(hand,1,-3,-3,-1,6,1.3f,2));
        boxes.add(box(hand,2,-1,3,-1,2,1.5f,2));
        for (int i = 0; i < 4; i++) {
            float taper = i == 3 ? (style == 9 ? width : width * .55f) : width;
            boxes.add(box(hand,0,-taper/2 + sweep*i/3,-3-(i+1)*length/4f,-.65f,
                taper,length/4f,1.3f));
            boxes.add(box(hand,2,-.3f + sweep*i/3,-3-(i+1)*length/4f,-.8f,.6f,length/4f,.22f));
        }
        boxes.add(new Box(hand,Motion.SPARK,2,sweep-.35f,-length-4,-.4f,.7f,.7f,.7f));
        return boxes;
    }

    private static List<Box> tool(int style) {
        Joint h = Joint.LEFT_HAND;
        ArrayList<Box> boxes = new ArrayList<>();
        boxes.add(box(h,3,-.75f,-9,-.75f,1.5f,13,1.5f));
        boxes.add(box(h,1,-1,2,-1,2,2,2));
        List<Box> head = switch (style) {
            case 0 -> List.of(box(h,0,-4,-11,-1,8,2,2),box(h,1,-5,-9,-.8f,2,2,1.6f),box(h,2,3,-9,-.8f,2,2,1.6f));
            case 1 -> List.of(box(h,0,-.8f,-12,-1,6,4,2),box(h,2,4,-12,-1.15f,1.3f,5,2.3f));
            case 2 -> List.of(box(h,0,-4,-12,-2,8,4,4),box(h,1,-5,-12,-2.5f,1.5f,4,5),box(h,1,3.5f,-12,-2.5f,1.5f,4,5));
            case 3 -> List.of(box(h,0,-2,-12,-1,7,1.5f,2),box(h,2,4,-12,-1,2,4,2),box(h,1,3.5f,-9,-.8f,1.5f,2,1.6f));
            case 4 -> List.of(box(h,0,-2.5f,-12,-2.5f,5,5,5),box(h,1,-1.5f,-15,-1.5f,3,3,3),box(h,2,-.75f,-17,-.75f,1.5f,2,1.5f));
            case 5 -> List.of(box(h,1,-2.5f,-12,-1,1.2f,5,2),box(h,1,1.3f,-13,-1,1.2f,6,2),box(h,2,-1.5f,-9,-1.2f,3,1.5f,2.4f));
            case 6 -> List.of(box(h,0,-2.5f,-14,-.65f,5,5,1.3f),box(h,2,-1.5f,-15,-.65f,3,1,1.3f));
            case 7 -> List.of(box(h,0,-4,-11,-1,8,1.5f,2),box(h,1,-4,-13,-1,1,2,2),box(h,1,-.5f,-13,-1,1,2,2),box(h,1,3,-13,-1,1,2,2));
            case 8 -> List.of(box(h,0,-2.5f,-13,-2,5,5,4),box(h,2,-.5f,-12,-2.3f,1,3,0.4f),box(h,1,-1.5f,-11,-2.3f,3,1,0.4f));
            default -> List.of(box(h,0,-2.5f,-13,-2.5f,5,5,5),box(h,2,-2,-12,-2.6f,4,3,5.2f),box(h,1,-1,-15,-1,2,2,2));
        };
        boxes.addAll(head);
        boxes.add(new Box(h,Motion.CHARM,2,-.5f,4,-.5f,1,1.5f,1));
        return boxes;
    }

    private static List<Box> pet(int style) {
        Joint p = Joint.SHOULDER;
        float[] size = switch (style) {
            case 1, 4, 6 -> new float[]{3.5f,3,3.5f};
            case 5, 7 -> new float[]{4.5f,2.5f,4};
            case 8 -> new float[]{3.8f,3.8f,3.8f};
            default -> new float[]{4,3.5f,3};
        };
        ArrayList<Box> boxes = new ArrayList<>();
        boxes.add(petBox(0,-size[0]/2,-size[1],-size[2]/2,size[0],size[1],size[2]));
        boxes.add(petBox(3,-1.25f,-2,-size[2]/2-.2f,.75f,.8f,.25f));
        boxes.add(petBox(3,.5f,-2,-size[2]/2-.2f,.75f,.8f,.25f));
        switch (style) {
            case 0 -> { boxes.add(petBox(1,-1.7f,-6,-.6f,1,2.8f,1.3f)); boxes.add(petBox(1,.7f,-6.5f,-.6f,1,3.3f,1.3f)); }
            case 1 -> { boxes.add(petBox(1,-2.7f,-2.8f,-.5f,1,2.4f,2)); boxes.add(petBox(1,1.7f,-2.8f,-.5f,1,2.4f,2)); boxes.add(petBox(2,-.45f,-1.5f,-2.4f,.9f,.8f,.9f)); }
            case 2 -> { boxes.add(petBox(1,-1.9f,-5,-1,1,1.5f,1.1f)); boxes.add(petBox(1,.9f,-5,-1,1,1.5f,1.1f)); boxes.add(petBox(2,1.5f,-2.2f,1.1f,2,1.7f,2.3f)); }
            case 3 -> { boxes.add(petBox(1,-4.2f,-3.3f,0,2.4f,1.5f,1.4f)); boxes.add(petBox(1,1.8f,-3.3f,0,2.4f,1.5f,1.4f)); boxes.add(petBox(2,-1.5f,-4.5f,0,1,1.1f,1)); }
            case 4 -> { boxes.add(petBox(2,-3.2f,-4,0,2.5f,1,1.6f)); boxes.add(petBox(2,.7f,-4,0,2.5f,1,1.6f)); boxes.add(petBox(3,-1.75f,-2,.6f,3.5f,1.8f,1.2f)); }
            case 5 -> { boxes.add(petBox(1,-2.3f,-3.4f,-1.8f,1.4f,1.1f,1.4f)); boxes.add(petBox(1,.9f,-3.4f,-1.8f,1.4f,1.1f,1.4f)); boxes.add(petBox(2,-1.5f,-.9f,-2.1f,3,.6f,.2f)); }
            case 6 -> { for(int i=0;i<4;i++) boxes.add(petBox(2,-1.55f+i*.85f,-.15f,-.6f,.55f,1.7f+(i%2)*.7f,.55f)); }
            case 7 -> { for(int side:new int[]{-1,1}) for(int i=0;i<3;i++) boxes.add(petBox(1,side<0?-3.15f:2.1f,-3.4f+i*.8f,-1+i*.7f,1.1f,.45f,.85f)); }
            case 8 -> { boxes.add(petBox(2,-.8f,-5,-.8f,1.6f,1.2f,1.6f)); boxes.add(petBox(1,-2.35f,-2.6f,-.8f,.5f,1.6f,1.6f)); }
            case 9 -> { boxes.add(petBox(1,-3.2f,-3,0,1.5f,1.1f,2)); boxes.add(petBox(1,1.7f,-3,0,1.5f,1.1f,2)); boxes.add(petBox(2,-.6f,-4.8f,.3f,1.2f,1.3f,1)); boxes.add(petBox(0,-.8f,-1.1f,1.3f,1.6f,1.1f,2.6f)); }
        }
        boxes.add(new Box(p,Motion.SPARK,2,2.6f,-3,0,.7f,.7f,.7f));
        return boxes;
    }

    private static Box petBox(int material, float x, float y, float z, float w, float h, float d) {
        return new Box(Joint.SHOULDER,Motion.FLOAT,material,x,y,z,w,h,d);
    }
}
