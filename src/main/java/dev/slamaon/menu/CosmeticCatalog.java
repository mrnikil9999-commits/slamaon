package dev.slamaon.menu;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CosmeticCatalog {
    public enum Slot {
        HAT("Шапки"), WINGS("Крылья"), CAPE("Плащи"), SWORD("Мечи"),
        TOOL("Кирки"), AXE("Топоры"), SHOVEL("Лопаты"), HOE("Мотыги"), MACE("Булавы"), PET("Питомцы"),
        SPEAR("Копья"), TRIDENT("Трезубцы"), BOW("Луки"), CROSSBOW("Арбалеты"),
        ROD("Удочки"), CARROT("Морковь"), FUNGUS("Гриб");

        public boolean held() {
            return switch (this) {
                case HAT, WINGS, CAPE, PET -> false;
                default -> true;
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
    public record Cosmetic(Slot slot, String id, String label, int style, List<Box> boxes) {
        public boolean imported() { return boxes.isEmpty(); }
        public String collection() {
            if (id.startsWith("majestica_")) return "Majestica";
            if (id.startsWith("vuzj_")) return "Vuzj";
            if (id.startsWith("ciso_")) return "Ciso";
            return "Зима";
        }
    }

    private static final Map<Slot, List<Cosmetic>> ITEMS = new LinkedHashMap<>();
    private static final Map<String, Cosmetic> BY_ID = new LinkedHashMap<>();

    static {
        add(Slot.HAT, "yule:Колпак Мороза", "diadem:Корона льда", "antlers:Рога оленя", "fir:Ёлочка");
        add(Slot.WINGS, "finch:Снегирь", "blizzard:Метель", "northern:Полярная ночь",
            "pine:Хвоя", "comet:Комета", "borealis:Аврора");
        add(Slot.CAPE, "stocking:Праздник", "flake:Снежинка", "noel:Звездопад", "grove:Зимний лес");
        add(Slot.SWORD, "candy:Карамель", "glacier:Ледокол", "twilight:Сумерки", "evergreen:Хвойный шип");
        add(Slot.TOOL, "pepper:Леденец", "rime:Изморозь", "quartz:Аметист");
        add(Slot.AXE, "hearth:Очаг", "husk:Наст", "lilac:Сирень");
        add(Slot.SHOVEL, "sled:Санки", "drift:Сугроб", "plum:Слива");
        add(Slot.HOE, "ginger:Пряник", "tundra:Тундра", "midnight:Полночь");
        add(Slot.MACE, "bell:Куранты", "iceberg:Айсберг", "nova:Сверхновая");
        add(Slot.PET, "frosty:Снеговик", "pingu:Пингвин", "hare:Беляк", "parcel:Подарок");
        for (Slot slot : Slot.values()) ITEMS.putIfAbsent(slot,List.of());
        readCollection();
    }

    private static void readCollection() {
        try (var stream = CosmeticCatalog.class.getResourceAsStream("/slamaon-collection.tsv")) {
            if (stream == null) return;
            var reader = new java.io.BufferedReader(new java.io.InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8));
            var groups = new java.util.EnumMap<Slot, List<Cosmetic>>(Slot.class);
            for (String line; (line=reader.readLine())!=null;) {
                String[] row = line.split("\t");
                if (row.length!=4 || !row[1].matches("[a-z0-9_]+") || row[2].isBlank()) continue;
                Slot slot = Slot.valueOf(row[0]);
                if (!slot.held() || BY_ID.containsKey(row[1])) continue;
                var entry = new Cosmetic(slot,row[1],row[2],0,List.of());
                groups.computeIfAbsent(slot,key -> new ArrayList<>(ITEMS.get(key))).add(entry);
                BY_ID.put(entry.id(),entry);
            }
            groups.forEach((key,group)->ITEMS.put(key,List.copyOf(group)));
        } catch (java.io.IOException | IllegalArgumentException error) {
            System.getLogger("slamaon").log(System.Logger.Level.WARNING,"Invalid optional wardrobe collection",error);
        }
    }

    public static Slot[] tabs() {
        return java.util.Arrays.stream(Slot.values()).filter(slot -> !ITEMS.get(slot).isEmpty()).toArray(Slot[]::new);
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
                case HAT -> hat(i);
                case WINGS -> wings(i);
                case CAPE -> cape(i);
                case PET -> pet(i);
                default -> weapon(slot, i);
            };
            Cosmetic cosmetic = new Cosmetic(slot, entry[0], entry[1], i, List.copyOf(boxes));
            items.add(cosmetic);
            BY_ID.put(cosmetic.id(), cosmetic);
        }
        ITEMS.put(slot, List.copyOf(items));
    }

    private static final class Parts extends ArrayList<Box> {
        final Joint joint;
        Motion motion = Motion.STILL;
        Parts(Joint joint) { this.joint = joint; }
        void put(int m, float x, float y, float z, float w, float h, float d) {
            add(new Box(joint, motion, m, x, y, z, w, h, d));
        }
        void pair(int m, float x, float y, float z, float w, float h, float d) {
            put(m,x,y,z,w,h,d);
            put(m,-x-w,y,z,w,h,d);
        }
    }

    private static List<Box> hat(int i) {
        var p = new Parts(Joint.HEAD);
        p.put(1,-5,-9,-5,10,2,10);
        switch (i) {
            case 0 -> {
                p.put(0,-4,-12,-4,8,3,8);
                p.put(0,-2,-14,-3,6,2,6);
                p.put(0,1,-15,-2,5,2,4);
                p.motion = Motion.ORNAMENT;
                p.put(1,5,-14,-1.5f,3,3,3);
            }
            case 1 -> {
                for (int j=0;j<3;j++) p.pair(0,.1f+j*1.7f,-13+j,-5,1.45f,4-j,1.5f);
                p.motion = Motion.ORNAMENT;
                p.put(2,-1,-12,-5.7f,2,2,1);
            }
            case 2 -> {
                p.pair(0,3,-11,-2,3,2,3);
                p.pair(3,4,-15,0,1.5f,5,1.5f);
                p.pair(3,5,-13,0,3,1.4f,1.5f);
                p.pair(3,7,-15,0,1,2,1.5f);
                p.motion = Motion.ORNAMENT;
                p.pair(2,6,-12,-.2f,1.4f,1.4f,1.8f);
            }
            default -> {
                for (int j=0;j<3;j++) {
                    int r=4-j;
                    p.put(0,-r,-11-2*j,-r,r*2,2,r*2);
                    p.put(2,j%2==0?-r+1:r-2,-10.7f-2*j,-r-.5f,1,1,1);
                }
                p.motion = Motion.ORNAMENT;
                p.put(2,-1,-17,-1,2,2,2);
            }
        }
        return p;
    }

    private static List<Box> wings(int i) {
        var p = new Parts(Joint.BODY);
        p.put(3,-3,1,3,6,6,2);
        int n = 4+i;
        for (int sign : new int[]{-1,1}) {
            p.motion = sign < 0 ? Motion.LEFT_WING : Motion.RIGHT_WING;
            // Each successive feather overlaps its neighbour in depth.
            for (int j=0;j<n;j++) {
                float x=2+j*1.8f, y=2-j*(i%2==0?1.05f:1.55f);
                float z=5.1f+j*.32f;
                float length=4+n*.7f+(float)Math.sin(Math.PI*j/(n-1))*4;
                if (i==2 || i==5) length-=j%2*2;
                float edge=sign<0?-x-2.2f:x;
                p.put(0,edge,y,z,2.2f,length,1.6f);
                p.put(1,edge,y-.5f,z-.36f,2.2f,2.8f,2.32f);
                p.put(j%3==0?2:1,edge+.3f,y+length,z+.15f,1.6f,1+j%2,1.3f);
                if (j%2==1) p.put(2,edge+.5f,y+.5f,z-.65f,1,1,3);
            }
        }
        p.motion=Motion.SPARK;
        p.pair(2,2+n*1.8f,2-n*(i%2==0?1.05f:1.55f),6+n*.32f,.8f,.8f,.8f);
        return p;
    }

    private static List<Box> cape(int i) {
        var p = new Parts(Joint.BODY);
        p.put(1,-5,0,2.5f,10,2,1.5f);
        p.motion=Motion.CAPE;
        p.put(0,-5,2,3.55f,10,14,1);
        p.put(1,-5,15,4.55f,10,1,.4f);
        p.pair(1,4,2,4.55f,1,13,.4f);
        String[] pattern = switch(i) {
            case 0 -> new String[]{"10101","01110","11111","00100","11111","00100"};
            case 1 -> new String[]{"10101","01110","11111","01110","10101"};
            case 2 -> new String[]{"00100","00100","11111","01110","01010","10001"};
            default -> new String[]{"00100","01110","00100","01110","11111","00100"};
        };
        for(int y=0;y<pattern.length;y++) for(int x=0;x<5;x++)
            if(pattern[y].charAt(x)=='1') p.put(2,x-2.5f,y+5,4.55f,1,1,.35f);
        return p;
    }

    private static List<Box> weapon(Slot slot, int i) {
        var p = new Parts(slot==Slot.SWORD ? Joint.RIGHT_HAND : Joint.LEFT_HAND);
        int base=slot==Slot.SWORD ? -3 : -10;
        p.put(3,-.75f,base,-.75f,1.5f,4-base,1.5f);
        for(int j=base+1;j<4;j+=3) p.put(1,-.82f,j,-.82f,1.64f,.65f,1.64f);
        p.put(2,-1,3,-1,2,1.4f,2);
        int y=base-i;
        if(i>0) p.put(2,-.7f,y,-.7f,1.4f,i,1.4f);
        switch(slot) {
            case SWORD -> {
                p.put(2,-3.5f,y-1,-1,7,1.5f,2);
                p.pair(1,2.5f,y-2,-1,1,1,2);
                for(int j=0;j<6;j++) {
                    float r=(j==5?.65f:1.3f+i*.12f);
                    p.put(i==0 && j%2==1?1:0,-r,y-3-j*2,-.7f,2*r,2,1.4f);
                }
                p.put(2,-.28f,y-11,-.8f,.56f,9,1.6f);
            }
            case TOOL -> {
                p.put(0,-4,y-2,-1,8,2,2);
                p.pair(1,3,y-1,-1.1f,2,2,2.2f);
                p.pair(2,4.2f,y+1,-.75f,1,2+i*.5f,1.5f);
            }
            case AXE -> {
                p.put(0,-2,y-2,-1.2f,6,4,2.4f);
                p.put(1,3,y-3,-1,2,6,2);
                p.put(2,5,y-3,-.5f,1,6+i,1);
            }
            case SHOVEL -> {
                p.put(0,-2.5f,y-5,-.7f,5,5,1.4f);
                p.put(1,-1.5f,y-6,-.6f,3,1,1.2f);
                p.put(2,-.5f,y-4,-.9f,1,4,1.8f);
            }
            case HOE -> {
                p.put(0,-2,y-2,-1,7,2,2);
                p.put(1,4,y-1,-1.1f,2,3,2.2f);
                p.put(2,4.5f,y+2,-.6f,1,1+i,1.2f);
            }
            case MACE -> {
                p.put(0,-3,y-4,-3,6,6,6);
                p.put(1,-3.5f,y-2,-3.5f,7,2,7);
                p.pair(2,3,y-1.7f,-1,1.5f,1.4f,2);
                p.put(2,-1,y-5,-1,2,1,2);
            }
            default -> throw new IllegalArgumentException(slot.name());
        }
        p.motion=Motion.CHARM;
        p.put(2,-.45f,4.4f,-.45f,.9f,1.5f,.9f);
        p.motion=Motion.SPARK;
        p.put(1,1,y-(slot==Slot.SWORD?14:4),-1,.65f,.65f,.65f);
        return p;
    }

    private static List<Box> pet(int i) {
        var p = new Parts(Joint.SHOULDER);
        p.motion=Motion.FLOAT;
        p.put(i==1?3:i==3?0:1,-2,-4,-2,4,4,4);
        if(i==3) {
            p.put(2,-.45f,-4.1f,-2.1f,.9f,4.2f,4.2f);
            p.put(2,-2.1f,-3,-2.1f,4.2f,1,4.2f);
            p.pair(1,.15f,-5,-.65f,1.4f,1,1.3f);
        } else {
            if(i==1) {
                p.put(1,-1.65f,-3,-2.1f,3.3f,3,.2f);
                p.pair(3,2,-3,-1,1,2,2);
            }
            if(i==0) {
                p.put(0,-2.3f,-1,-2.3f,4.6f,.85f,4.6f);
                p.put(3,-2.3f,-4.5f,-2.3f,4.6f,.5f,4.6f);
                p.put(3,-1.5f,-6,-1.5f,3,1.5f,3);
            }
            if(i==2) {
                p.pair(1,.5f,-7,-1,1.1f,3,1.3f);
                p.pair(2,.75f,-6.5f,-1.1f,.6f,2,.2f);
            }
            p.pair(3,.6f,-2.8f,-2.3f,.6f,.7f,.3f);
            p.put(2,-.4f,-2,-2.85f,.8f,.6f,.9f);
        }
        p.motion=Motion.SPARK;
        p.put(2,2.7f,-4,0,.65f,.65f,.65f);
        return p;
    }
}
