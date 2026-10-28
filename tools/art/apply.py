import sys, os, shutil
sys.path.insert(0, os.path.dirname(__file__))
import items, blocks
for root in sys.argv[1:]:
    is26 = 'hb26' in root
    T = root + '/src/main/resources/assets/herobrine_visszateres/textures/'
    items.build(T + 'item')
    blocks.build(T + 'block')
    if is26:
        items.armor_layer(items.SH, T + 'entity/equipment/humanoid/shadowite.png')
        items.armor_layer(items.SH, T + 'entity/equipment/humanoid_leggings/shadowite.png', True)
    else:
        items.armor_layer(items.SH, T + 'models/armor/shadowite_layer_1.png')
        items.armor_layer(items.SH, T + 'models/armor/shadowite_layer_2.png', True)
print('ok')
