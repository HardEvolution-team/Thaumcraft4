"""conv_gear_models.py: TC4 client/renderers/models/gear armor models -> client/model/gear (1.12 ModelBiped)."""
import re, os
SRC = '../_decomp/thaumcraft4/src/thaumcraft/client/renderers/models/gear/'
DST = 'src/main/java/com/electrifiedded/thaumcraft4/client/model/gear/'
for n in ['ModelFortressArmor', 'ModelKnightArmor', 'ModelLeaderArmor', 'ModelRobe']:
    s = open(SRC + n + '.java', encoding='utf8').read()
    s = s.replace('package thaumcraft.client.renderers.models.gear;', 'package com.electrifiedded.thaumcraft4.client.model.gear;')
    s = s.replace('import net.minecraft.entity.monster.EntitySkeleton;', 'import net.minecraft.entity.monster.AbstractSkeleton;')
    s = s.replace('import net.minecraft.util.MathHelper;', 'import net.minecraft.util.math.MathHelper;')
    s = s.replace('import thaumcraft.common.items.armor.ItemFortressArmor;', 'import com.electrifiedded.thaumcraft4.items.armor.ItemFortressArmor;\nimport com.electrifiedded.archaiclib.legacy.item.LegacyArmor;')
    s = s.replace('instanceof EntitySkeleton', 'instanceof AbstractSkeleton')
    s = re.sub(r'\(\(EntityLivingBase\)entity\)\.getEquipmentInSlot\(([^)]*)\)',
               r'((EntityLivingBase)entity).getItemStackFromSlot(LegacyArmor.slotOf(4 - (\1)))', s)
    s = s.replace('.stackTagCompound.', '.getTagCompound().')
    s = s.replace('/** TC4 */', '')
    s = s.replace('public class ' + n, '/** TC4 ' + n + ' (converted by tools/conv_gear_models.py). */\npublic class ' + n, 1)
    open(DST + n + '.java', 'w', encoding='utf8').write(s)
    print(n, 'ok')
