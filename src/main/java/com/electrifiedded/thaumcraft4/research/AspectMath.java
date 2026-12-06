package com.electrifiedded.thaumcraft4.research;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;

/** TC4 ResearchManager aspect helpers. */
public final class AspectMath {
    private AspectMath() {}

    public static Aspect getCombinationResult(Aspect a1, Aspect a2) {
        for (Aspect a : Aspect.getCompoundAspects()) {
            Aspect[] c = a.getComponents();
            if (c[0] == a1 && c[1] == a2 || c[0] == a2 && c[1] == a1) return a;
        }
        return null;
    }

    public static AspectList reduceToPrimals(AspectList al) { return reduceToPrimals(al, false); }

    public static AspectList reduceToPrimals(AspectList al, boolean merge) {
        AspectList out = new AspectList();
        for (Aspect a : al.getAspects()) {
            if (a.isPrimal()) {
                if (merge) out.merge(a, al.getAmount(a)); else out.add(a, al.getAmount(a));
            } else {
                AspectList send = new AspectList();
                send.add(a.getComponents()[0], al.getAmount(a));
                send.add(a.getComponents()[1], al.getAmount(a));
                send = reduceToPrimals(send, merge);
                for (Aspect s : send.getAspects()) {
                    if (merge) out.merge(s, send.getAmount(s)); else out.add(s, send.getAmount(s));
                }
            }
        }
        return out;
    }
}
