package com.electrifiedded.thaumcraft4.api.aspects;

/** Something that stores aspects (jars, alembics, crucible...). */
public interface IAspectContainer {
    AspectList getAspects();

    void setAspects(AspectList aspects);

    boolean doesContainerAccept(Aspect tag);

    /** @return the amount that did NOT fit */
    int addToContainer(Aspect tag, int amount);

    boolean takeFromContainer(Aspect tag, int amount);

    @Deprecated
    boolean takeFromContainer(AspectList ot);

    boolean doesContainerContainAmount(Aspect tag, int amount);

    @Deprecated
    boolean doesContainerContain(AspectList ot);

    int containerContains(Aspect tag);
}
