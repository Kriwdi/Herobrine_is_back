"""Rig specs: parts (name, parent, pivot, rot_deg, boxes). Box = (x,y,z,w,h,d, mat, feats)."""
def P(name, parent, pivot, rot=(0,0,0), boxes=()):
    return dict(name=name, parent=parent, pivot=pivot, rot=rot, boxes=list(boxes))
def B(x,y,z,w,h,d,mat,*feats):
    return (x,y,z,w,h,d,mat,list(feats))

MATS = {
 # name: (base rgb, variation, style)
 'void':     ((14,10,18), 10, 'void'),
 'void_lite':((30,20,40), 12, 'void'),
 'checker':  ((0,0,0), 0, 'checker'),
 'glitch_core': ((40,0,50), 20, 'void'),
 'walker':   ((22,18,30), 10, 'cloth'),
 'walker_skin': ((34,28,44), 8, 'stone'),
 'halo':     ((170,90,255), 30, 'crystal'),
 'crystal':  ((120,60,170), 30, 'crystal'),
 'core':     ((235,220,255), 15, 'crystal'),
 'monolith': ((26,22,32), 10, 'stone'),
 'purpur':   ((90,60,110), 14, 'stone'),
 'robe':     ((44,38,36), 12, 'cloth'),
 'robe_dark':((26,22,22), 10, 'cloth'),
 'ash_skin': ((70,66,64), 14, 'stone'),
 'ember':    ((255,140,40), 30, 'crystal'),
 'chitin':   ((52,46,46), 12, 'stone'),
 'chitin_lite': ((92,84,80), 14, 'stone'),
 'bone':     ((206,198,176), 16, 'bone'),
 'bone_dark':((150,140,120), 16, 'bone'),
 'blackstone':((36,32,38), 10, 'stone'),
 'cape':     ((70,18,20), 12, 'cloth'),
 'basalt':   ((70,70,76), 14, 'basalt'),
 'basalt_dark': ((46,46,52), 12, 'basalt'),
 'magma':    ((255,110,20), 40, 'crystal'),
 'crow':     ((26,24,32), 8, 'cloth'),
 'crow_wing':((18,16,26), 8, 'cloth'),
 'beak':     ((60,56,52), 8, 'stone'),
 'soul':     ((110,225,235), 18, 'crystal'),
 'soul_dark':((60,150,170), 14, 'crystal'),
 'shade':    ((12,10,16), 8, 'void'),
 'pale':     ((168,160,150), 12, 'stone'),
 'pale_dark':((120,112,104), 10, 'stone'),
 'steel':    ((112,116,124), 12, 'metal'),
 'steel_dark':((70,72,80), 10, 'metal'),
 'tabard':   ((110,20,22), 10, 'cloth'),
 'plume':    ((150,24,24), 14, 'cloth'),
 'leather':  ((92,60,36), 12, 'cloth'),
 'skin':     ((176,128,96), 10, 'stone'),
 'skin_dark':((132,92,68), 10, 'stone'),
 'hood_black':((24,20,20), 8, 'cloth'),
 'helmet_yellow':((200,160,40), 14, 'metal'),
 'miner_shirt':((70,84,110), 12, 'cloth'),
 'miner_pants':((60,48,40), 12, 'cloth'),
 'cult_robe':((40,16,22), 10, 'cloth'),
 'cult_red': ((150,22,26), 12, 'cloth'),
 'suit':     ((22,22,26), 6, 'cloth'),
 'soul_lost':((150,230,240), 16, 'crystal'),
 'iron_chain':((60,62,70), 8, 'metal'),
 'hair':     ((60,40,24), 8, 'cloth'),
}

RIGS = {}

# ---------------- Null: fekete, arctalan, hosszú karok, hátán indák ----------------
RIGS['null'] = dict(tex=(64,64), parts=[
 P('head', None, (0,0,0), boxes=[B(-4,-8,-4,8,8,8,'void')]),
 P('body', None, (0,0,0), boxes=[B(-3.5,0,-1.5,7,12,3,'void')]),
 P('right_arm', None, (-5,1.5,0), boxes=[B(-1.5,-1.5,-1.5,3,15,3,'void')]),
 P('left_arm', None, (5,1.5,0), boxes=[B(-1.5,-1.5,-1.5,3,15,3,'void')]),
 P('right_leg', None, (-1.8,12,0), boxes=[B(-1.5,0,-1.5,3,12,3,'void')]),
 P('left_leg', None, (1.8,12,0), boxes=[B(-1.5,0,-1.5,3,12,3,'void')]),
 P('tendril_0', 'body', (-2,1,1.5), (25,0,-10), boxes=[B(-0.5,0,0,1,8,1,'void_lite',('tip',(150,60,220)))]),
 P('tendril_1', 'body', (2,1,1.5), (25,0,10), boxes=[B(-0.5,0,0,1,8,1,'void_lite',('tip',(150,60,220)))]),
 P('tendril_2', 'body', (0,3,1.5), (15,0,0), boxes=[B(-0.5,0,0,1,10,1,'void_lite',('tip',(150,60,220)))]),
])

# ---------------- Glitch: kockás "hiányzó textúra" kis lény ----------------
RIGS['glitch'] = dict(tex=(64,32), parts=[
 P('body', None, (0,16,0), boxes=[B(-2,-5,-1.5,4,5,3,'checker')]),
 P('head', 'body', (0,-5,0), boxes=[B(-2.5,-5,-2.5,5,5,5,'checker',('eyes',(255,60,255),2,1))]),
 P('right_arm', 'body', (-2.5,-4.5,0), boxes=[B(-1,0,-0.5,1,5,1,'checker')]),
 P('left_arm', 'body', (2.5,-4.5,0), boxes=[B(0,0,-0.5,1,5,1,'checker')]),
 P('right_leg', None, (-1,16,0), boxes=[B(-1,0,-1,2,8,2,'checker')]),
 P('left_leg', None, (1,16,0), boxes=[B(-1,0,-1,2,8,2,'checker')]),
 P('bit_0', None, (0,10,0), boxes=[B(-1,-1,-1,2,2,2,'glitch_core',('glow',(255,60,255)))]),
 P('bit_1', None, (0,10,0), boxes=[B(-0.5,-0.5,-0.5,1,1,1,'glitch_core',('glow',(80,255,255)))]),
 P('bit_2', None, (0,10,0), boxes=[B(-1,-1,-1,2,2,2,'checker')]),
])

# ---------------- Üresség-járó: magas, vékony, glória a feje mögött ----------------
RIGS['void_walker'] = dict(tex=(64,64), parts=[
 P('body', None, (0,-10,0), boxes=[B(-3,0,-1.5,6,12,3,'walker')]),
 P('head', None, (0,-10,0), boxes=[B(-3.5,-7,-3.5,7,7,7,'walker_skin',('slits',(190,110,255)))]),
 P('halo', 'head', (0,-4,4.5), boxes=[B(-5,-5,0,10,1,1,'halo',('glow',(190,110,255))),B(-5,4,0,10,1,1,'halo',('glow',(190,110,255))),
                                     B(-5,-4,0,1,8,1,'halo',('glow',(190,110,255))),B(4,-4,0,1,8,1,'halo',('glow',(190,110,255)))]),
 P('right_arm', None, (-4,-9,0), boxes=[B(-1,-1,-1,2,25,2,'walker_skin')]),
 P('left_arm', None, (4,-9,0), boxes=[B(-1,-1,-1,2,25,2,'walker_skin')]),
 P('right_leg', None, (-1.6,2,0), boxes=[B(-1,0,-1,2,22,2,'walker_skin')]),
 P('left_leg', None, (1.6,2,0), boxes=[B(-1,0,-1,2,22,2,'walker_skin')]),
 P('skirt_front', 'body', (0,12,-1.5), boxes=[B(-3,0,-0.5,6,8,1,'walker',('fade',))]),
 P('skirt_back', 'body', (0,12,1.5), boxes=[B(-3,0,-0.5,6,9,1,'walker',('fade',))]),
])

# ---------------- Töredék: lebegő kristályfürt világító maggal ----------------
RIGS['fragment'] = dict(tex=(64,32), parts=[
 P('core', None, (0,11,0), (45,45,0), boxes=[B(-2,-2,-2,4,4,4,'core',('glow',(230,210,255)))]),
] + [P(f'shard_{i}', None, (0,11,0), boxes=[B(-1,-3,-1,2,6,2,'crystal',('edge_glow',(200,140,255)))]) for i in range(5)] + [
 P('tail_0', None, (0,16,0), (0,0,0), boxes=[B(-1,0,-1,2,5,2,'crystal',('edge_glow',(200,140,255)))]),
 P('tail_1', None, (0,19,0), (0,0,0), boxes=[B(-0.5,0,-0.5,1,3,1,'crystal')]),
])

# ---------------- Null-őrszem: lebegő monolit, levált kezek, egyetlen résszem ----------------
RIGS['null_sentinel'] = dict(tex=(128,64), parts=[
 P('torso', None, (0,-4,0), boxes=[B(-6,0,-3.5,12,16,7,'monolith',('runes',(170,90,255)))]),
 P('head', 'torso', (0,0,0), boxes=[B(-4,-9,-4,8,9,8,'monolith',('slit',(200,120,255)))]),
 P('crown', 'head', (0,-9,0), boxes=[B(-3,-3,-3,6,3,6,'purpur'),B(-1,-6,-1,2,3,2,'purpur',('glow',(190,110,255)))]),
 P('tail_0', 'torso', (0,17,0), boxes=[B(-4,0,-2.5,8,5,5,'monolith')]),
 P('tail_1', 'tail_0', (0,6,0), boxes=[B(-2.5,0,-1.5,5,4,3,'monolith',('runes',(170,90,255)))]),
 P('right_hand', None, (-11,3,-1), boxes=[B(-2,-6,-2,4,6,4,'purpur'),B(-2.5,0,-2.5,5,6,5,'monolith',('runes',(170,90,255)))]),
 P('left_hand', None, (11,3,-1), boxes=[B(-2,-6,-2,4,6,4,'purpur'),B(-2.5,0,-2.5,5,6,5,'monolith',('runes',(170,90,255)))]),
] + [P(f'plate_{i}', None, (0,6,0), boxes=[B(-3,-1,-0.5,6,2,1,'purpur',('edge_glow',(170,90,255)))]) for i in range(4)])

# ---------------- Hamvadt lélek: csuklyás, láb nélküli, parázsló mag ----------------
RIGS['cinder_wraith'] = dict(tex=(64,64), parts=[
 P('body', None, (0,0,0), boxes=[B(-4,0,-2,8,12,4,'robe',('cracks',(255,150,50),3)), B(-1.5,3,-2.6,3,3,1,'ember',('glow',(255,170,60)))]),
 P('head', None, (0,0,0), boxes=[B(-3.5,-7,-3.5,7,7,7,'robe_dark',('eyes',(255,170,40),3,2)), B(-4.5,-8.5,-4.5,9,9,9,'robe',('hollow',))]),
 P('robe_low', 'body', (0,12,0), boxes=[B(-3.5,0,-2,7,6,4,'robe',('cracks',(255,150,50),2))]),
 P('wisp_0', 'robe_low', (0,6,0), boxes=[B(-2.5,0,-1.5,5,5,3,'robe',('fade',))]),
 P('wisp_1', 'wisp_0', (0,5,0), boxes=[B(-1.5,0,-1,3,4,2,'robe_dark',('fade',))]),
 P('right_arm', None, (-5,1.5,0), boxes=[B(-1.5,-1.5,-1.5,3,11,3,'robe')]),
 P('left_arm', None, (5,1.5,0), boxes=[B(-1.5,-1.5,-1.5,3,11,3,'robe')]),
 P('right_claw', 'right_arm', (0,9.5,0), boxes=[B(-1.5,0,-1.5,1,4,1,'ash_skin'),B(0.5,0,-1.5,1,4,1,'ash_skin'),B(-0.5,0,0.5,1,3,1,'ash_skin')]),
 P('left_claw', 'left_arm', (0,9.5,0), boxes=[B(-1.5,0,-1.5,1,4,1,'ash_skin'),B(0.5,0,-1.5,1,4,1,'ash_skin'),B(-0.5,0,0.5,1,3,1,'ash_skin')]),
])

# ---------------- Hamu-mászó: hatlábú, szelvényes, rágókkal ----------------
legs = []
for side, sx in (('l', 1), ('r', -1)):
    for i, z in enumerate((-3, 0, 3)):
        legs.append(P(f'leg_{side}{i}', 'thorax', (3*sx, 0, z), (0, (i-1)*-25*sx, -30*sx),
                      boxes=[B(0 if sx>0 else -6,-0.5,-0.5,6,1,1,'chitin_lite')]))
        legs.append(P(f'shin_{side}{i}', f'leg_{side}{i}', (6*sx, 0, 0), (0, 0, 105*sx),
                      boxes=[B(0 if sx>0 else -9,-0.5,-0.5,9,1,1,'chitin',('tip',(255,130,40)))]))
RIGS['ash_crawler'] = dict(tex=(64,64), parts=[
 P('thorax', None, (0,18,0), boxes=[B(-3,-2,-4,6,4,8,'chitin',('cracks',(255,130,40),2))]),
 P('abdomen', 'thorax', (0,-0.5,4), (12,0,0), boxes=[B(-3.5,-2.5,0,7,5,9,'ash_skin',('cracks',(255,130,40),5))]),
 P('stinger', 'abdomen', (0,-1,9), (30,0,0), boxes=[B(-1,-1,0,2,2,4,'chitin_lite',('tip',(255,150,50)))]),
 P('head', 'thorax', (0,-0.5,-4), boxes=[B(-2.5,-2,-4,5,4,4,'chitin',('eyes4',(255,120,30)))]),
 P('jaw_l', 'head', (1.5,1,-4), (0,-15,0), boxes=[B(-0.5,-0.5,-3,1,1,3,'bone_dark')]),
 P('jaw_r', 'head', (-1.5,1,-4), (0,15,0), boxes=[B(-0.5,-0.5,-3,1,1,3,'bone_dark')]),
] + legs)

# ---------------- Csontlovas: szarvas koponya, bordák, köpeny, vállpáncél ----------------
RIGS['bone_rider'] = dict(tex=(64,64), parts=[
 P('head', None, (0,0,0), boxes=[B(-4,-8,-4,8,8,8,'bone',('sockets',(255,90,40)))]),
 P('horn_l', 'head', (3.5,-7,-1), (0,0,-35), boxes=[B(0,-1,-1,4,2,2,'bone_dark')]),
 P('horn_l2', 'horn_l', (4,0,0), (0,0,-50), boxes=[B(0,-0.5,-0.5,3,1,1,'bone_dark')]),
 P('horn_r', 'head', (-3.5,-7,-1), (0,0,35), boxes=[B(-4,-1,-1,4,2,2,'bone_dark')]),
 P('horn_r2', 'horn_r', (-4,0,0), (0,0,50), boxes=[B(-3,-0.5,-0.5,3,1,1,'bone_dark')]),
 P('body', None, (0,0,0), boxes=[B(-1,0,-1,2,12,2,'bone_dark'), B(-4,1,-2,8,1,4,'bone'), B(-4,3,-2,8,1,4,'bone'), B(-4,5,-2,8,1,4,'bone'), B(-3.5,7,-2,7,1,4,'bone'), B(-3,10,-1.5,6,2,3,'bone_dark')]),
 P('pauldron', 'body', (0,0,0), boxes=[B(-6,-1,-2.5,4,3,5,'blackstone',('cracks',(255,90,40),1)), B(2,-1,-2.5,4,3,5,'blackstone',('cracks',(255,90,40),1))]),
 P('cape', 'body', (0,0,2.2), (8,0,0), boxes=[B(-4,0,0,8,10,1,'cape',('tatter',))]),
 P('cape_low', 'cape', (0,10,0), boxes=[B(-4,0,0,8,7,1,'cape',('tatter',),('fade',))]),
 P('right_arm', None, (-5,2,0), boxes=[B(-1,-1,-1,2,12,2,'bone')]),
 P('left_arm', None, (5,2,0), boxes=[B(-1,-1,-1,2,12,2,'bone')]),
 P('right_leg', None, (-2,12,0), boxes=[B(-1,0,-1,2,12,2,'bone')]),
 P('left_leg', None, (2,12,0), boxes=[B(-1,0,-1,2,12,2,'bone')]),
])

# ---------------- Bazaltgólem: hatalmas, lávaerekkel, oszlopos vállak ----------------
RIGS['basalt_golem'] = dict(tex=(128,128), parts=[
 P('torso', None, (0,10,0), boxes=[B(-9,-20,-5,18,20,10,'basalt',('seams',(255,120,30)))]),
 P('belly', 'torso', (0,0,0), boxes=[B(-6,0,-4,12,4,8,'basalt_dark',('seams',(255,120,30)))]),
 P('head', 'torso', (0,-19,-2), boxes=[B(-4,-7,-4,8,8,8,'basalt_dark',('eyes',(255,150,40),4,2))]),
 P('right_shoulder', 'torso', (-11,-18,0), boxes=[B(-4,-4,-4,8,4,8,'basalt'), B(-3,-8,-3,2,4,2,'basalt_dark'), B(1,-7,0,2,3,2,'basalt_dark')]),
 P('left_shoulder', 'torso', (11,-18,0), boxes=[B(-4,-4,-4,8,4,8,'basalt'), B(1,-8,-3,2,4,2,'basalt_dark'), B(-3,-7,0,2,3,2,'basalt_dark')]),
 P('right_arm', 'torso', (-11,-16,0), boxes=[B(-3,-1,-3,6,20,6,'basalt',('seams',(255,120,30)))]),
 P('left_arm', 'torso', (11,-16,0), boxes=[B(-3,-1,-3,6,20,6,'basalt',('seams',(255,120,30)))]),
 P('right_fist', 'right_arm', (0,19,0), boxes=[B(-3.5,0,-3.5,7,6,7,'basalt_dark',('cracks',(255,120,30),2))]),
 P('left_fist', 'left_arm', (0,19,0), boxes=[B(-3.5,0,-3.5,7,6,7,'basalt_dark',('cracks',(255,120,30),2))]),
 P('right_leg', None, (-4.5,10,0), boxes=[B(-3,0,-3,6,14,6,'basalt',('seams',(255,120,30)))]),
 P('left_leg', None, (4.5,10,0), boxes=[B(-3,0,-3,6,14,6,'basalt',('seams',(255,120,30)))]),
])

# ---------------- Árnyékvarjú ----------------
RIGS['shadow_crow'] = dict(tex=(64,32), parts=[
 P('body', None, (0,20,0), (10,0,0), boxes=[B(-2,-2,-3,4,4,6,'crow')]),
 P('head', 'body', (0,-1.5,-3), boxes=[B(-1.5,-3,-3,3,3,3,'crow',('eyes',(240,240,255),1,0))]),
 P('beak', 'head', (0,-1.5,-3), boxes=[B(-0.5,-0.5,-2,1,1,2,'beak')]),
 P('wing_l', 'body', (2,-1.5,-1.5), (0,0,-8), boxes=[B(0,0,-1,1,4,5,'crow_wing')]),
 P('wingtip_l', 'wing_l', (0,4,0), boxes=[B(0,0,-0.5,1,3,4,'crow_wing',('tatter',))]),
 P('wing_r', 'body', (-2,-1.5,-1.5), (0,0,8), boxes=[B(-1,0,-1,1,4,5,'crow_wing')]),
 P('wingtip_r', 'wing_r', (0,4,0), boxes=[B(-1,0,-0.5,1,3,4,'crow_wing',('tatter',))]),
 P('tail', 'body', (0,-1,3), (-20,0,0), boxes=[B(-1.5,0,0,3,1,4,'crow_wing',('tatter',))]),
 P('leg_l', None, (1,22,0), boxes=[B(-0.5,0,-0.5,1,2,1,'beak')]),
 P('leg_r', None, (-1,22,0), boxes=[B(-0.5,0,-0.5,1,2,1,'beak')]),
])

# ---------------- Lélektárs ----------------
RIGS['soul_companion'] = dict(tex=(64,32), parts=[
 P('head', None, (0,13,0), boxes=[B(-3,-6,-3,6,6,6,'soul',('glow',(150,240,250)),('eyes',(255,255,255),2,1))]),
 P('body', 'head', (0,0,0), boxes=[B(-2,0,-1.5,4,4,3,'soul_dark',('edge_glow',(150,240,250)))]),
 P('tail_0', 'body', (0,4,0), boxes=[B(-1.5,0,-1,3,3,2,'soul_dark',('fade',))]),
 P('tail_1', 'tail_0', (0,3,0), boxes=[B(-1,0,-0.5,2,3,1,'soul',('fade',))]),
 P('arm_l', 'body', (2,0.5,0), boxes=[B(0,0,-0.5,1,3,1,'soul_dark')]),
 P('arm_r', 'body', (-2,0.5,0), boxes=[B(-1,0,-0.5,1,3,1,'soul_dark')]),
] + [P(f'flame_{i}', None, (0,10,0), boxes=[B(-0.5,-0.5,-0.5,1,1,1,'soul',('glow',(180,250,255)))]) for i in range(3)])

# ================= A régi mobok =================
def humanoid_arms(mat, length=12, w=4, hand=None):
    f = [('cuff', hand, 3)] if hand else []
    return [P('right_arm', None, (-5,2,0), boxes=[B(-3,-2,-2,w,length,4,mat,*f)]),
            P('left_arm', None, (5,2,0), boxes=[B(-1,-2,-2,w,length,4,mat,*f)])]

# Árny: kis, görnyedt árnyalak, hosszú karokkal, füstös alsó testtel, nagy fehér szemekkel
RIGS['shade'] = dict(tex=(64,32), parts=[
 P('body', None, (0,10,0), (12,0,0), boxes=[B(-2.5,0,-1.5,5,6,3,'shade')]),
 P('head', 'body', (0,0,-0.5), boxes=[B(-3,-6,-3,6,6,6,'shade',('eyes',(255,255,255),2,1))]),
 P('arm_l', 'body', (2.5,0.5,0), (-10,0,-8), boxes=[B(0,0,-1,2,9,2,'shade',('tip',(90,90,110)))]),
 P('arm_r', 'body', (-2.5,0.5,0), (-10,0,8), boxes=[B(-2,0,-1,2,9,2,'shade',('tip',(90,90,110)))]),
 P('wisp_0', 'body', (0,6,0), boxes=[B(-2,0,-1,4,4,2,'shade',('fade',))]),
 P('wisp_1', 'wisp_0', (0,4,0), boxes=[B(-1,0,-0.5,2,4,1,'shade',('fade',))]),
])

# Mászó: négykézláb kúszó, sovány, sápadt emberalak; leeső állkapocs
RIGS['crawler'] = dict(tex=(64,64), parts=[
 P('torso', None, (0,17,0), boxes=[B(-3,-2,-6,6,4,10,'pale',('ribs',(90,84,78)))]),
 P('head', 'torso', (0,-1,-6), boxes=[B(-3,-4,-5,6,5,5,'pale',('eyes',(255,255,255),2,1),('scars',))]),
 P('jaw', 'head', (0,1,-1), (25,0,0), boxes=[B(-2.5,0,-4,5,1,4,'pale_dark')]),
 P('hair', 'head', (0,-4,-1), boxes=[B(-3,-1,-4,6,1,6,'hair',('tatter',))]),
 P('arm_l', 'torso', (3,0,-4), (-20,0,-35), boxes=[B(-1,0,-1,2,6,2,'pale')]),
 P('forearm_l', 'arm_l', (0,6,0), (30,0,55), boxes=[B(-1,0,-1,2,6,2,'pale_dark',('tip',(60,40,40)))]),
 P('arm_r', 'torso', (-3,0,-4), (-20,0,35), boxes=[B(-1,0,-1,2,6,2,'pale')]),
 P('forearm_r', 'arm_r', (0,6,0), (30,0,-55), boxes=[B(-1,0,-1,2,6,2,'pale_dark',('tip',(60,40,40)))]),
 P('leg_l', 'torso', (2,0,3), (70,0,-25), boxes=[B(-1,0,-1,2,6,2,'pale')]),
 P('shin_l', 'leg_l', (0,6,0), (-72,0,25), boxes=[B(-1,0,-1,2,6,2,'pale_dark')]),
 P('leg_r', 'torso', (-2,0,3), (70,0,25), boxes=[B(-1,0,-1,2,6,2,'pale')]),
 P('shin_r', 'leg_r', (0,6,0), (-72,0,-25), boxes=[B(-1,0,-1,2,6,2,'pale_dark')]),
])

# Kísértet-bányász: áttetsző bányász sisakkal és fejlámpával, kopott ruhában, a lába elhalványul
RIGS['haunted_miner'] = dict(tex=(64,64), parts=[
 P('head', None, (0,0,0), boxes=[B(-4,-8,-4,8,8,8,'pale',('eyes',(255,255,255),4,1),('scars',)), B(-4.5,-9,-4.5,9,4,9,'helmet_yellow',('lamp',(255,255,225)))]),
 P('body', None, (0,0,0), boxes=[B(-4,0,-2,8,12,4,'miner_shirt',('belt',(70,50,30),9),('tatter',))]),
 *humanoid_arms('miner_shirt', hand=(168,160,150)),
 P('right_leg', None, (-1.9,12,0), boxes=[B(-2,0,-2,4,12,4,'miner_pants',('fade',))]),
 P('left_leg', None, (1.9,12,0), boxes=[B(-2,0,-2,4,12,4,'miner_pants',('fade',))]),
])

# Lovag: teljes lemezpáncél, sisakrés mögött fehér szem, vörös tollforgó, címeres köpeny
RIGS['knight'] = dict(tex=(64,64), parts=[
 P('head', None, (0,0,0), boxes=[B(-4,-8,-4,8,8,8,'steel',('visor',(255,255,255)))]),
 P('plume', 'head', (0,-8,1), (-20,0,0), boxes=[B(-0.5,-4,-1,1,4,5,'plume')]),
 P('body', None, (0,0,0), boxes=[B(-4,0,-2,8,12,4,'steel',('belt',(60,40,24),10)), B(-3,1,-2.6,6,11,1,'tabard',('trim',(200,170,60)))]),
 P('cape', 'body', (0,0,2), (6,0,0), boxes=[B(-4,0,0,8,16,1,'tabard',('tatter',))]),
 P('right_arm', None, (-5,2,0), boxes=[B(-3,-2,-2,4,12,4,'steel'), B(-3.5,-3,-2.5,5,4,5,'steel_dark')]),
 P('left_arm', None, (5,2,0), boxes=[B(-1,-2,-2,4,12,4,'steel'), B(-1.5,-3,-2.5,5,4,5,'steel_dark')]),
 P('right_leg', None, (-1.9,12,0), boxes=[B(-2,0,-2,4,12,4,'steel',('belt',(50,50,56),7))]),
 P('left_leg', None, (1.9,12,0), boxes=[B(-2,0,-2,4,12,4,'steel',('belt',(50,50,56),7))]),
])

# Hóhér: hatalmas, csuklyás, csupasz felsőtest sebhelyekkel, láncok, bőrkarvédő
RIGS['executioner'] = dict(tex=(128,64), parts=[
 P('head', None, (0,-1,-1), boxes=[B(-4,-8,-4,8,8,8,'hood_black',('eyes',(255,60,40),4,1)), B(-2,-1,-4.6,4,2,1,'skin_dark'), B(-5,-1,-4,10,3,9,'hood_black',('tatter',))]),
 P('body', None, (0,0,0), boxes=[B(-6,-1,-3.5,12,13,7,'skin',('scars',)), B(-5,6,-4.5,10,6,1,'skin_dark'), B(-6.5,9,-4,13,2,8,'leather',('trim',(90,90,96)))]),
 P('chain', 'body', (0,0,0), (0,0,35), boxes=[B(-0.5,-1,-4.2,1,15,1,'iron_chain')]),
 P('right_arm', None, (-7.5,1,0), boxes=[B(-3.5,-2,-3,6,16,6,'skin',('scars',),('cuff',(132,92,68),2)), B(-4,8,-3.5,7,5,7,'leather',('trim',(90,90,96)))]),
 P('left_arm', None, (7.5,1,0), boxes=[B(-2.5,-2,-3,6,16,6,'skin',('scars',),('cuff',(132,92,68),2)), B(-3,8,-3.5,7,5,7,'leather',('trim',(90,90,96)))]),
 P('right_leg', None, (-3,12,0), boxes=[B(-2.5,0,-2.5,5,12,5,'leather',('belt',(40,30,20),9))]),
 P('left_leg', None, (3,12,0), boxes=[B(-2.5,0,-2.5,5,12,5,'leather',('belt',(40,30,20),9))]),
])

# Leskelődő: nagyon magas és vékony, görnyedt, fekete öltönyben, sápadt arctalan fej, földig érő karok
RIGS['stalker'] = dict(tex=(64,64), parts=[
 P('body', None, (0,-8,0), (8,0,0), boxes=[B(-3,0,-1.5,6,12,3,'suit',('buttons',(200,200,200)))]),
 P('head', 'body', (0,0,0), (12,0,8), boxes=[B(-3,-7,-3,6,7,6,'pale',('grin',(255,255,255)))]),
 P('right_arm', 'body', (-4,1,0), boxes=[B(-1,-1,-1,2,23,2,'suit',('tip',(200,190,180)))]),
 P('left_arm', 'body', (4,1,0), boxes=[B(-1,-1,-1,2,23,2,'suit',('tip',(200,190,180)))]),
 P('right_leg', None, (-1.4,4,0), boxes=[B(-1,0,-1,2,20,2,'suit')]),
 P('left_leg', None, (1.4,4,0), boxes=[B(-1,0,-1,2,20,2,'suit')]),
])

# Elveszett lélek: áttetsző, szomorú lélek, kis karok, füstös farok
RIGS['lost_soul'] = dict(tex=(64,32), parts=[
 P('head', None, (0,9,0), boxes=[B(-3,-6,-3,6,6,6,'soul_lost',('glow',(170,240,250)),('sad',(30,70,90)))]),
 P('body', 'head', (0,0,0), boxes=[B(-2.5,0,-2,5,6,4,'soul_lost',('edge_glow',(190,250,255)),('fade',))]),
 P('tail_0', 'body', (0,6,0), boxes=[B(-1.5,0,-1,3,5,2,'soul_lost',('fade',))]),
 P('tail_1', 'tail_0', (0,5,0), boxes=[B(-0.5,0,-0.5,1,4,1,'soul_lost',('fade',))]),
 P('arm_l', 'body', (2.5,0.5,0), (0,0,-20), boxes=[B(0,0,-0.5,1,4,1,'soul_lost')]),
 P('arm_r', 'body', (-2.5,0.5,0), (0,0,20), boxes=[B(-1,0,-0.5,1,4,1,'soul_lost')]),
])

# Kultista: csuklyás, vörös övvel díszített sötét köpeny, a csuklya mélyén fehér szemek
RIGS['cultist'] = dict(tex=(64,64), parts=[
 P('head', None, (0,0,0), boxes=[B(-3.5,-7.5,-3.5,7,7,7,'hood_black',('eyes',(255,255,255),3,1)), B(-4.5,-8.5,-4.5,9,9,9,'cult_robe',('hollow',),('trim',(150,22,26)))]),
 P('body', None, (0,0,0), boxes=[B(-4,0,-2,8,12,4,'cult_robe',('sash',(150,22,26)),('belt',(150,22,26),8))]),
 P('right_arm', None, (-5,2,0), boxes=[B(-3,-2,-2,4,12,4,'cult_robe',('belt',(150,22,26),8))]),
 P('left_arm', None, (5,2,0), boxes=[B(-1,-2,-2,4,12,4,'cult_robe',('belt',(150,22,26),8))]),
 P('right_leg', None, (-1.9,12,0), boxes=[B(-2,0,-2,4,12,4,'hood_black')]),
 P('left_leg', None, (1.9,12,0), boxes=[B(-2,0,-2,4,12,4,'hood_black')]),
 P('skirt_front', None, (0,11,-2.4), boxes=[B(-4.5,0,-0.5,9,12,1,'cult_robe',('tatter',),('trim',(150,22,26)))]),
 P('skirt_back', None, (0,11,2.4), boxes=[B(-4.5,0,-0.5,9,12,1,'cult_robe',('tatter',))]),
])
