package com.electrifiedded.thaumcraft4.api.wands;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;
import org.apache.logging.log4j.LogManager;

/** TC4 FocusUpgradeType (ids 0-8 built in). */
@SuppressWarnings("deprecation")
public class FocusUpgradeType {
    public static FocusUpgradeType[] types = new FocusUpgradeType[20];
    public short id;
    public ResourceLocation icon;
    public String name;
    public String text;
    public AspectList aspects;

    public static FocusUpgradeType potency = make(0, "potency", new AspectList().add(Aspect.WEAPON, 1));
    public static FocusUpgradeType frugal = make(1, "frugal", new AspectList().add(Aspect.HUNGER, 1));
    public static FocusUpgradeType treasure = make(2, "treasure", new AspectList().add(Aspect.GREED, 1));
    public static FocusUpgradeType enlarge = make(3, "enlarge", new AspectList().add(Aspect.TRAVEL, 1));
    public static FocusUpgradeType alchemistsfire = make(4, "alchemistsfire", new AspectList().add(Aspect.ENERGY, 1).add(Aspect.SLIME, 1));
    public static FocusUpgradeType alchemistsfrost = make(5, "alchemistsfrost", new AspectList().add(Aspect.COLD, 1).add(Aspect.TRAP, 1));
    public static FocusUpgradeType architect = make(6, "architect", new AspectList().add(Aspect.CRAFT, 1));
    public static FocusUpgradeType extend = make(7, "extend", new AspectList().add(Aspect.EXCHANGE, 1));
    public static FocusUpgradeType silktouch = make(8, "silktouch", new AspectList().add(Aspect.GREED, 1));

    private static FocusUpgradeType make(int id, String n, AspectList al) {
        return new FocusUpgradeType(id, new ResourceLocation("thaumcraft4", "textures/foci/" + n + ".png"),
                "focus.upgrade." + n + ".name", "focus.upgrade." + n + ".text", al);
    }

    public FocusUpgradeType(int id, ResourceLocation icon, String name, String text, AspectList aspects) {
        this.id = (short) id;
        this.icon = icon;
        this.name = name;
        this.text = text;
        this.aspects = aspects;
        if (id < types.length && types[id] != null) {
            LogManager.getLogger("THAUMCRAFT4").fatal("Focus Upgrade id " + id + " already occupied. Ignoring.");
        } else {
            if (id >= types.length) {
                FocusUpgradeType[] temp = new FocusUpgradeType[id + 1];
                System.arraycopy(types, 0, temp, 0, types.length);
                types = temp;
            }
            types[id] = this;
        }
    }

    public String getLocalizedName() { return I18n.translateToLocal(name); }
    public String getLocalizedText() { return I18n.translateToLocal(text); }

    @Override
    public boolean equals(Object obj) { return obj instanceof FocusUpgradeType f && id == f.id; }

    @Override
    public int hashCode() { return id; }
}
