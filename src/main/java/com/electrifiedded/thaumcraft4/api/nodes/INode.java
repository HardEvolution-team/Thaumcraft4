package com.electrifiedded.thaumcraft4.api.nodes;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;

/** TC4 INode: an aura node (aspects = current vis, aspectsBase = what it recharges to). */
public interface INode extends IAspectContainer {
    String getId();

    AspectList getAspectsBase();

    NodeType getNodeType();

    void setNodeType(NodeType type);

    void setNodeModifier(NodeModifier modifier);

    NodeModifier getNodeModifier();

    int getNodeVisBase(Aspect aspect);

    void setNodeVisBase(Aspect aspect, short amount);
}
