package com.electrifiedded.thaumcraft4.api.research;

import net.minecraft.entity.Entity;

/** TC4 ScanResult: type 1 item/block (id = item id, meta), 2 entity, 3 phenomena (e.g. "NODE&lt;id&gt;"). */
public class ScanResult {
    public byte type = 0;
    public int id;
    public int meta;
    public Entity entity;
    public String phenomena;

    public ScanResult(byte type, int blockId, int blockMeta, Entity entity, String phenomena) {
        this.type = type;
        this.id = blockId;
        this.meta = blockMeta;
        this.entity = entity;
        this.phenomena = phenomena;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ScanResult sr) {
            if (type != sr.type) return false;
            if (type == 1 && (id != sr.id || meta != sr.meta)) return false;
            if (type == 2 && entity.getEntityId() != sr.entity.getEntityId()) return false;
            if (type == 3 && !phenomena.equals(sr.phenomena)) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        return type;
    }
}
