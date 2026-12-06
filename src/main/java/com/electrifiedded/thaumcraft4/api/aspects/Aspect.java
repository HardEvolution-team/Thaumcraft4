package com.electrifiedded.thaumcraft4.api.aspects;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * One of the 48 Thaumcraft 4 aspects: 6 primals plus compounds made of exactly two components.
 * Tags, colours, chat colours and blend modes are those of TC4 4.2.3.5 (save/research compatible names).
 * Icons: thaumcraft4:textures/aspects/&lt;tag&gt;.png, served from the original jar.
 */
public class Aspect {
    private static final Map<String, Aspect> ASPECTS = new LinkedHashMap<>();
    /** all aspects in registration order (primals first) */
    public static final Map<String, Aspect> aspects = Collections.unmodifiableMap(ASPECTS);

    public static final Aspect AIR = new Aspect("aer", 0xFFFF7E, "e", 1);
    public static final Aspect EARTH = new Aspect("terra", 0x56C000, "2", 1);
    public static final Aspect FIRE = new Aspect("ignis", 0xFF5A01, "c", 1);
    public static final Aspect WATER = new Aspect("aqua", 0x3CD4FC, "3", 1);
    public static final Aspect ORDER = new Aspect("ordo", 0xD5D4EC, "7", 1);
    public static final Aspect ENTROPY = new Aspect("perditio", 0x404040, "8", 771);
    public static final Aspect VOID = new Aspect("vacuos", 0x888888, 771, AIR, ENTROPY);
    public static final Aspect LIGHT = new Aspect("lux", 0xFFF663, AIR, FIRE);
    public static final Aspect WEATHER = new Aspect("tempestas", 0xFFFFFF, AIR, WATER);
    public static final Aspect MOTION = new Aspect("motus", 0xCDCCF4, AIR, ORDER);
    public static final Aspect COLD = new Aspect("gelum", 0xE1FFFF, FIRE, ENTROPY);
    public static final Aspect CRYSTAL = new Aspect("vitreus", 0x80FFFF, EARTH, ORDER);
    public static final Aspect LIFE = new Aspect("victus", 0xDE0005, WATER, EARTH);
    public static final Aspect POISON = new Aspect("venenum", 0x89F000, WATER, ENTROPY);
    public static final Aspect ENERGY = new Aspect("potentia", 0xC0FFFF, ORDER, FIRE);
    public static final Aspect EXCHANGE = new Aspect("permutatio", 0x578357, ENTROPY, ORDER);
    public static final Aspect METAL = new Aspect("metallum", 0xB5B5CD, EARTH, CRYSTAL);
    public static final Aspect DEATH = new Aspect("mortuus", 0x887788, LIFE, ENTROPY);
    public static final Aspect FLIGHT = new Aspect("volatus", 0xE7E7D7, AIR, MOTION);
    public static final Aspect DARKNESS = new Aspect("tenebrae", 0x222222, VOID, LIGHT);
    public static final Aspect SOUL = new Aspect("spiritus", 0xEBEBFB, LIFE, DEATH);
    public static final Aspect HEAL = new Aspect("sano", 0xFF2F34, LIFE, ORDER);
    public static final Aspect TRAVEL = new Aspect("iter", 0xE0585B, MOTION, EARTH);
    public static final Aspect ELDRITCH = new Aspect("alienis", 0x805080, VOID, DARKNESS);
    public static final Aspect MAGIC = new Aspect("praecantatio", 0x9700C0, VOID, ENERGY);
    public static final Aspect AURA = new Aspect("auram", 0xFFC0FF, MAGIC, AIR);
    public static final Aspect TAINT = new Aspect("vitium", 0x800080, MAGIC, ENTROPY);
    public static final Aspect SLIME = new Aspect("limus", 0x01F800, LIFE, WATER);
    public static final Aspect PLANT = new Aspect("herba", 0x01AC00, LIFE, EARTH);
    public static final Aspect TREE = new Aspect("arbor", 0x876531, AIR, PLANT);
    public static final Aspect BEAST = new Aspect("bestia", 0x9F6409, MOTION, LIFE);
    public static final Aspect FLESH = new Aspect("corpus", 0xEE478D, DEATH, BEAST);
    public static final Aspect UNDEAD = new Aspect("exanimis", 0x3A4000, MOTION, DEATH);
    public static final Aspect MIND = new Aspect("cognitio", 0xFFC2B3, FIRE, SOUL);
    public static final Aspect SENSES = new Aspect("sensus", 0x0FD9FF, AIR, SOUL);
    public static final Aspect MAN = new Aspect("humanus", 0xFFD7C0, BEAST, MIND);
    public static final Aspect CROP = new Aspect("messis", 0xE1B371, PLANT, MAN);
    public static final Aspect MINE = new Aspect("perfodio", 0xDCD2D8, MAN, EARTH);
    public static final Aspect TOOL = new Aspect("instrumentum", 0x4040EE, MAN, ORDER);
    public static final Aspect HARVEST = new Aspect("meto", 0xEEAD82, CROP, TOOL);
    public static final Aspect WEAPON = new Aspect("telum", 0xC05050, TOOL, FIRE);
    public static final Aspect ARMOR = new Aspect("tutamen", 0x00C0C0, TOOL, EARTH);
    public static final Aspect HUNGER = new Aspect("fames", 0x9A0305, LIFE, VOID);
    public static final Aspect GREED = new Aspect("lucrum", 0xE6BE44, MAN, HUNGER);
    public static final Aspect CRAFT = new Aspect("fabrico", 0x809D80, MAN, TOOL);
    public static final Aspect CLOTH = new Aspect("pannus", 0xEAEAC2, TOOL, BEAST);
    public static final Aspect MECHANISM = new Aspect("machina", 0x8080A0, MOTION, TOOL);
    public static final Aspect TRAP = new Aspect("vinculum", 0x9A8080, MOTION, ENTROPY);

    private final String tag;
    private final Aspect[] components;
    private final int color;
    private String chatcolor;
    private final ResourceLocation image;
    private final int blend;

    public Aspect(String tag, int color, Aspect[] components, ResourceLocation image, int blend) {
        if (ASPECTS.containsKey(tag)) throw new IllegalArgumentException(tag + " already registered!");
        this.tag = tag;
        this.components = components;
        this.color = color;
        this.image = image;
        this.blend = blend;
        ASPECTS.put(tag, this);
    }

    /** compound with the default blend */
    public Aspect(String tag, int color, Aspect... components) {
        this(tag, color, 1, components);
    }

    public Aspect(String tag, int color, int blend, Aspect... components) {
        this(tag, color, components, defaultImage(tag), blend);
    }

    /** primal */
    public Aspect(String tag, int color, String chatcolor, int blend) {
        this(tag, color, null, defaultImage(tag), blend);
        this.chatcolor = chatcolor;
    }

    private static ResourceLocation defaultImage(String tag) {
        return new ResourceLocation("thaumcraft4", "textures/aspects/" + tag.toLowerCase(Locale.ROOT) + ".png");
    }

    public int getColor() { return color; }

    /** "Praecantatio" */
    public String getName() {
        return tag.isEmpty() ? tag : Character.toUpperCase(tag.charAt(0)) + tag.substring(1).toLowerCase(Locale.ROOT);
    }

    /** English meaning ("Magic"), from the original lang key tc.aspect.&lt;tag&gt; */
    @SuppressWarnings("deprecation")
    public String getLocalizedDescription() { return I18n.translateToLocal("tc.aspect." + tag); }

    public String getTag() { return tag; }

    public Aspect[] getComponents() { return components; }

    public ResourceLocation getImage() { return image; }

    public int getBlend() { return blend; }

    public String getChatcolor() { return chatcolor; }

    public void setChatcolor(String chatcolor) { this.chatcolor = chatcolor; }

    public boolean isPrimal() { return components == null || components.length != 2; }

    public static Aspect getAspect(String tag) { return tag == null ? null : ASPECTS.get(tag); }

    public static List<Aspect> getPrimalAspects() {
        List<Aspect> l = new ArrayList<>();
        for (Aspect a : ASPECTS.values()) if (a.isPrimal()) l.add(a);
        return l;
    }

    public static List<Aspect> getCompoundAspects() {
        List<Aspect> l = new ArrayList<>();
        for (Aspect a : ASPECTS.values()) if (!a.isPrimal()) l.add(a);
        return l;
    }

    @Override
    public String toString() { return tag; }
}
