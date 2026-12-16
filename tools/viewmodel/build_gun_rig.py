"""builds the first person (viewmodel) rigs for the guns in the mod

    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b -P tools/viewmodel/build_gun_rig.py
    ... -P tools/viewmodel/build_gun_rig.py -- musket          (just one gun)
    ... -P tools/viewmodel/build_gun_rig.py -- --models=E:/somewhere/else

it writes art/models/guns/<gun>_viewmodel.blend for each gun. the rig is set up the same way as my
cat warfare G17 viewmodel: solid parts parented to bones (no skinning), Root > Handle > the moving
parts, LeftArm / RightArm / Camera under Root, a PlayerView camera that follows the Camera bone
and one action per clip (idle, equip, fire, reload, inspect...)

the guns are the models i bought (cgtrader "Flintlock Guns Collection", the grenade launcher is from it too, and "PBR Winchester Model
1887"), it reads them from the folder i unzipped them to (D:/MGM_PurchasedModels or --models=...)
those source files are NOT in the repo btw. each separate part of a model goes on the bone with the
matching name and a 1024 px copy of its color texture gets saved to art/textures/guns
if the model folder isnt there the gun gets built as a grey block out instead

rest pose: the gun sits at the rigs origin, grip at 0,0,0, muzzle pointing +Y, up is +Z. the eye is
at the origin aswell and looks down +Y so the actions move the gun out in front of it
an arm is 0.8 x 0.8 x 2.4 (4 x 4 x 12 px) and the guns are UNITS_PER_METRE rig units per metre
if a pivot is off just move the bone in edit mode (the winchester ones are placed by eye)

running this again REPLACES the .blend files it made so dont run it over a file ive animated in
(it wont do it unless u pass --force)
"""
import math
import os
import sys

import bpy
from mathutils import Matrix, Vector

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
OUT_DIR = os.path.join(REPO, "art", "models", "guns")
TEX_DIR = os.path.join(REPO, "art", "textures", "guns")
PX = 0.3125             # blocks per rig unit (5 px)
UNITS_PER_METRE = 9.0   # size of the bought models next to the 0.8-wide arms
TEX_SIZE = 1024

ARGS = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
MODELS_DIR = next((a.split("=", 1)[1] for a in ARGS if a.startswith("--models=")), "D:/MGM_PurchasedModels")

WOOD, WOOD_DARK = (0.30, 0.17, 0.08, 1), (0.20, 0.11, 0.05, 1)
IRON, BRASS, STEEL = (0.22, 0.22, 0.24, 1), (0.72, 0.55, 0.20, 1), (0.45, 0.46, 0.50, 1)
PAPER, SHELL = (0.80, 0.74, 0.60, 1), (0.65, 0.12, 0.10, 1)
SKIN, SLEEVE = (0.78, 0.60, 0.48, 1), (0.25, 0.45, 0.55, 1)

# where the grip sits in the idle pose, same spot my remington viewmodel holds its gun
# (a bit right of the eye, close, the top of the gun about eye height)
HOLD = (0.43, 1.4, -0.93)

FLINT_CLIPS = [("idle", 60, True), ("equip", 20, False), ("fire", 14, False), ("reload", 120, False), ("inspect", 100, False)]
LEVER_CLIPS = [("idle", 60, True), ("equip", 20, False), ("fire", 14, False), ("cycle", 18, False),
               ("reload_start", 14, False), ("shell_insert", 22, False), ("reload_end", 16, False), ("inspect", 100, False)]


def box(x0, x1, y0, y1, z0, z1, color):
    return ((x0, y0, z0), (x1, y1, z1), color)


# ---- the bought models -------------------------------------------------------------------
# Positions here are in the model's own space, in metres. The flintlocks point their muzzle
# down -Y (flip turns them round); each of their parts has its origin on its pivot already.
def flint_model(folder, stem, tex, left=None, hold=HOLD):
    return dict(
        fbx="flintlock/%s/FBX/FBX/%s_LOD0.fbx" % (folder, stem),
        textures={"*": "flintlock/%s/Textures_PBRmetalRough/Textures_PBRmetalRough/%s_BaseColor.png" % (folder, tex)},
        flip=True, grip_from=("Trigger", (0, 0.11, -0.035)),
        parts={"body": "Handle", "hammer": "Cock", "cap": "Frizzen", "fuse": "Safety", "trigger": "Trigger", "ramrod": "Ramrod"},
        bones=["Cock", "Frizzen", "Safety", "Trigger", "Ramrod"], cartridge=True, left=left, hold=hold, clips=FLINT_CLIPS)


WIN_TEX = "winchester/Winchester M1887 MetalRough Textures/"
MODELS = {
    "flintlock_pistol": flint_model("flintlock-pistol-01", "Pistol01", "Pistol_01_Classic"),
    "musket": flint_model("flintlock-rifle-01-classic", "Rifle01", "Rifle_01_Classic", left=(0, -0.5, -0.01)),
    "blunderbuss": flint_model("flintlock-blunderbuss-01", "Blunderbuss01", "Blunderbuss_01_Classic", left=(0, -0.4, -0.02)),
    # the hand mortar: short and fat, held like the pistol. it only has a body, hammer, cap and trigger
    # (no ramrod or fuse) and the paper cartridge block out is the grenade that goes down the barrel
    "grenade_launcher": flint_model("flintlock-grenade-launcher-01-classic", "Grenadelauncher01", "Grenadelauncher_01_Classic"),
    "lever_shotgun": dict(   # the sawn-off, big-loop one from Terminator 2
        fbx="winchester/WinchesterM1887_Terminator2.fbx",
        extra=[("winchester/WinchesterM1887_12GShell.fbx", "Shell", (0, 0.0, -0.1))],
        textures={"WinchesterM1887_Receiver": WIN_TEX + "WinchesterM1887_Receiver_BaseColor.png",
                  "WinchesterM1887_Barrel": WIN_TEX + "WinchesterM1887_Barrel_BaseColor.png",
                  "WinchesterM1887_Wood": WIN_TEX + "WinchesterM1887_Woods_BaseColor.png",
                  "Winchester_12GShell": WIN_TEX + "12GuageShell_BaseColor.png"},
        flip=False, grip=(0, -0.13, -0.03),
        parts={"Frame": "Handle", "ShellLock": "Handle", "BreechBolt": "Lever", "Hammer": "Hammer",
               "Trigger": "Trigger", "ShellGuide": "Carrier", "Shell": "Shell"},
        bones=["Lever", "Hammer", "Trigger", "Carrier", "Shell"],
        pivots={"Lever": (0, -0.005, -0.011), "Hammer": (0, 0.005, 0.003), "Trigger": (0, -0.066, -0.008),
                "Carrier": (0, -0.04, 0.005), "Shell": (0, 0.0, -0.1)},
        cartridge=False, left=(0, 0.2, -0.03), hold=HOLD, clips=LEVER_CLIPS),
}


# ---- block-outs (used when the bought models are not on this PC) ---------------------------
def flintlock(length, bore, shoulder_stock, flare=0.0, hold=(0.5, 1.9, -0.8), left_grip=None):
    b = bore
    handle = [
        box(-b, b, 0.15, length, 0.26, 0.26 + 2 * b, IRON),
        box(-b - 0.03, b + 0.03, -0.1, length * 0.8, 0.10, 0.27, WOOD),
        box(b + 0.03, b + 0.06, 0.05, 0.75, 0.14, 0.34, BRASS),
        box(b + 0.06, b + 0.13, 0.38, 0.55, 0.26, 0.31, IRON),
        box(-0.03, 0.03, -0.05, 0.4, -0.12, -0.08, BRASS),
    ]
    if flare:
        handle.append(box(-b - flare, b + flare, length, length + 0.25, 0.26 - flare, 0.26 + 2 * b + flare, BRASS))
    if shoulder_stock:
        handle += [box(-b - 0.03, b + 0.03, -0.7, -0.1, -0.05, 0.25, WOOD),
                   box(-b - 0.03, b + 0.03, -1.7, -0.7, -0.45, 0.15, WOOD_DARK)]
    else:
        handle += [box(-b - 0.03, b + 0.03, -0.35, 0.0, -0.25, 0.22, WOOD),
                   box(-b - 0.03, b + 0.03, -0.55, -0.25, -0.6, -0.05, WOOD_DARK),
                   box(-b - 0.05, b + 0.05, -0.6, -0.3, -0.7, -0.58, BRASS)]
    side = b + 0.06
    return dict(
        hold=hold, left_grip=left_grip, clips=FLINT_CLIPS,
        parts=[
            ("Handle", (0, 0, 0), handle),
            ("Cock", (side, 0.12, 0.28), [box(side, side + 0.06, 0.05, 0.19, 0.22, 0.6, IRON),
                                          box(side, side + 0.07, 0.15, 0.33, 0.52, 0.6, STEEL)]),
            ("Frizzen", (side, 0.56, 0.31), [box(side, side + 0.08, 0.38, 0.44, 0.31, 0.6, STEEL),
                                             box(side, side + 0.08, 0.38, 0.56, 0.31, 0.34, STEEL)]),
            ("Trigger", (0, 0.2, 0.1), [box(-0.02, 0.02, 0.16, 0.22, -0.07, 0.1, IRON)]),
            ("Ramrod", (0, length * 0.8, 0.06), [box(-0.03, 0.03, 0.3, length * 0.85, 0.03, 0.09, STEEL)]),
            ("Cartridge", (0, length + 0.3, 0.26 + b), [box(-0.05, 0.05, length + 0.15, length + 0.45, 0.21 + b, 0.31 + b, PAPER)]),
        ])


def lever_shotgun():
    handle = [
        box(-0.09, 0.09, -0.15, 0.75, 0.0, 0.42, IRON), box(-0.06, 0.06, 0.75, 4.0, 0.26, 0.40, IRON),
        box(-0.05, 0.05, 0.75, 3.3, 0.12, 0.24, IRON), box(-0.09, 0.09, 0.8, 2.0, 0.06, 0.30, WOOD),
        box(-0.08, 0.08, -0.6, -0.15, -0.1, 0.32, WOOD), box(-0.08, 0.08, -1.6, -0.6, -0.5, 0.22, WOOD_DARK),
    ]
    return dict(
        hold=(0.5, 1.7, -0.85), left_grip=(0, 1.5, 0.05), clips=LEVER_CLIPS,
        parts=[
            ("Handle", (0, 0, 0), handle),
            ("Lever", (0, 0.6, 0.02), [box(-0.03, 0.03, -0.1, 0.6, -0.04, 0.02, IRON), box(-0.03, 0.03, -0.75, -0.1, -0.42, -0.36, IRON),
                                       box(-0.03, 0.03, -0.14, -0.08, -0.4, 0.0, IRON), box(-0.03, 0.03, -0.78, -0.72, -0.4, -0.05, IRON),
                                       box(-0.07, 0.07, 0.05, 0.6, 0.2, 0.44, STEEL)]),
            ("Hammer", (0, -0.05, 0.3), [box(-0.03, 0.03, -0.14, -0.02, 0.3, 0.58, IRON)]),
            ("Trigger", (0, 0.05, 0.0), [box(-0.02, 0.02, 0.02, 0.08, -0.2, 0.0, IRON)]),
            ("Carrier", (0, 0.2, 0.05), [box(-0.05, 0.05, 0.1, 0.6, 0.02, 0.08, STEEL)]),
            ("Shell", (0, 0.3, -0.3), [box(-0.05, 0.05, 0.1, 0.5, -0.35, -0.25, SHELL), box(-0.05, 0.05, 0.1, 0.18, -0.35, -0.25, BRASS)]),
        ])


BLOCKOUTS = {
    "flintlock_pistol": lambda: flintlock(2.3, 0.07, False),
    "musket": lambda: flintlock(5.2, 0.065, True, hold=(0.5, 1.7, -0.85), left_grip=(0, 1.8, 0.1)),
    "blunderbuss": lambda: flintlock(2.9, 0.09, True, flare=0.1, hold=(0.5, 1.7, -0.85), left_grip=(0, 1.3, 0.1)),
    "lever_shotgun": lever_shotgun,
    "grenade_launcher": lambda: flintlock(2.2, 0.2, False),
}


def material(color):
    name = "Blockout_%02x%02x%02x" % tuple(int(c * 255) for c in color[:3])
    mat = bpy.data.materials.get(name)
    if not mat:
        mat = bpy.data.materials.new(name)
        mat.diffuse_color = color
        mat.use_nodes = True
        bsdf = mat.node_tree.nodes.get("Principled BSDF")
        if bsdf:
            bsdf.inputs["Base Color"].default_value = color
    return mat


def box_mesh(name, boxes):
    verts, faces, colors = [], [], []
    for lo, hi, color in boxes:
        n = len(verts)
        (x0, y0, z0), (x1, y1, z1) = lo, hi
        verts += [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0),
                  (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]
        faces += [tuple(n + i for i in f) for f in
                  ((0, 3, 2, 1), (4, 5, 6, 7), (0, 1, 5, 4), (1, 2, 6, 5), (2, 3, 7, 6), (3, 0, 4, 7))]
        colors += [color] * 6
    me = bpy.data.meshes.new(name)
    me.from_pydata(verts, [], faces)
    slots = []
    for i, color in enumerate(colors):
        mat = material(color)
        if mat.name not in slots:
            slots.append(mat.name)
            me.materials.append(mat)
        me.polygons[i].material_index = slots.index(mat.name)
    me.update()
    return me


def wire_shape(name, verts, edges, coll):
    me = bpy.data.meshes.new(name)
    me.from_pydata(verts, edges, [])
    ob = bpy.data.objects.new(name, me)
    coll.objects.link(ob)
    return ob


def parent_to_bone(ob, arm, bone_name):
    """bone-parent an object and leave it where it is in the rest pose"""
    bone = arm.data.bones[bone_name]
    ob.parent, ob.parent_type, ob.parent_bone = arm, "BONE", bone_name
    ob.matrix_parent_inverse = (bone.matrix_local @ Matrix.Translation((0, bone.length, 0))).inverted()


def aim(hand, elbow, half):
    """armature-space matrix for an arm bone: +Y from the elbow to the hand, the box centred on its head"""
    y = (Vector(hand) - Vector(elbow)).normalized()
    x = y.cross(Vector((0, 0, 1))).normalized()
    z = x.cross(y)
    m = Matrix((x, y, z)).transposed().to_4x4()
    m.translation = Vector(hand) - y * half
    return m


def import_meshes(path):
    before = set(bpy.data.objects)
    bpy.ops.import_scene.fbx(filepath=path)
    new = [o for o in bpy.data.objects if o not in before]
    for o in new:
        if o.type != "MESH":
            bpy.data.objects.remove(o)
    return [o for o in new if o.type == "MESH"]


def texture_material(mat, src, gun):
    """point a material at a TEX_SIZE copy of its colour texture, saved in art/textures/guns"""
    os.makedirs(TEX_DIR, exist_ok=True)
    name = "%s_%s.png" % (gun, os.path.basename(src).replace("_BaseColor.png", "").lower())
    dst = os.path.join(TEX_DIR, name)
    img = bpy.data.images.load(src)
    img.scale(TEX_SIZE, TEX_SIZE)
    img.filepath_raw, img.file_format = dst, "PNG"
    img.save()
    img.name = name
    img.filepath = "//../../textures/guns/" + name
    mat.use_nodes = True
    nodes, links = mat.node_tree.nodes, mat.node_tree.links
    nodes.clear()
    out = nodes.new("ShaderNodeOutputMaterial")
    bsdf = nodes.new("ShaderNodeBsdfPrincipled")
    tex = nodes.new("ShaderNodeTexImage")
    tex.image = img
    bsdf.inputs["Roughness"].default_value = 0.6
    links.new(tex.outputs["Color"], bsdf.inputs["Base Color"])
    links.new(bsdf.outputs["BSDF"], out.inputs["Surface"])
    tex.location, bsdf.location, out.location = (-400, 0), (-100, 0), (250, 0)


def load_model(gun, title):
    """import a bought model into rig space. Returns [(object, bone)], {bone: pivot}, left-hand point, muzzle y"""
    m = MODELS[gun]
    found = []
    for ob in import_meshes(os.path.join(MODELS_DIR, m["fbx"])):
        bone = next((b for key, b in m["parts"].items() if ob.name == key or key in ob.name.split("_")), "Handle")
        found.append((ob, bone))
    for path, bone, at in m.get("extra", []):
        for ob in import_meshes(os.path.join(MODELS_DIR, path)):
            ob.location = Vector(at)
            found.append((ob, bone))
    bpy.context.view_layer.update()
    if "grip_from" in m:
        part, off = m["grip_from"]
        grip = next(o for o, b in found if b == part).matrix_world.translation + Vector(off)
    else:
        grip = Vector(m["grip"])
    to_rig = Matrix.Scale(UNITS_PER_METRE, 4) @ (Matrix.Rotation(math.pi, 4, "Z") if m["flip"] else Matrix.Identity(4)) @ Matrix.Translation(-grip)
    pivots, done = {}, set()
    for ob, bone in found:
        if bone != "Handle" and bone not in pivots:
            pivots[bone] = to_rig @ (Vector(m["pivots"][bone]) if "pivots" in m else ob.matrix_world.translation.copy())
        ob.data.transform(to_rig @ ob.matrix_world)
        ob.matrix_world = Matrix.Identity(4)
        ob.data.update()
        ob.name = ob.data.name = "%s_%s%s" % (title, bone, "" if bone not in done else "_" + ob.name.split("_")[-2 if "LOD" in ob.name else -1])
        done.add(bone)
        for slot in ob.material_slots:
            mat = slot.material
            src = m["textures"].get(mat.name if mat else "", m["textures"].get("*"))
            if mat and src and not mat.get("textured"):
                texture_material(mat, os.path.join(MODELS_DIR, src), gun)
                mat["textured"] = True
    muzzle = max((v.co.y, v.co.z) for ob, b in found if b == "Handle" for v in ob.data.vertices)
    left = (to_rig @ Vector(m["left"])) if m["left"] else None
    return found, pivots, left, muzzle


def build(gun):
    title = "".join(w.capitalize() for w in gun.split("_"))
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    coll = scene.collection

    real = gun in MODELS and os.path.isfile(os.path.join(MODELS_DIR, MODELS[gun]["fbx"]))
    if real:
        m = MODELS[gun]
        meshes, pivots, left_grip, muzzle = load_model(gun, title)
        hold, clips = m["hold"], m["clips"]
        bones = [(b, pivots[b]) for b in m["bones"] if b in pivots]
        if m["cartridge"]:      # no bought model for the paper cartridge: a block-out at the muzzle
            y, z = muzzle
            me = box_mesh(title + "_Cartridge", [box(-0.06, 0.06, y + 0.15, y + 0.5, z - 0.12, z, PAPER)])
            ob = bpy.data.objects.new(title + "_Cartridge", me)
            coll.objects.link(ob)
            meshes.append((ob, "Cartridge"))
            bones.append(("Cartridge", (0, y + 0.3, z - 0.06)))
    else:
        spec = BLOCKOUTS[gun]()
        hold, clips, left_grip = spec["hold"], spec["clips"], spec["left_grip"]
        bones, meshes = [], []
        for name, pivot, boxes in spec["parts"]:
            ob = bpy.data.objects.new("%s_%s" % (title, name), box_mesh("%s_%s" % (title, name), boxes))
            coll.objects.link(ob)
            meshes.append((ob, name))
            if name != "Handle":
                bones.append((name, pivot))

    scene.render.fps = 30
    scene.render.resolution_x, scene.render.resolution_y = 1920, 1080
    scene.frame_start, scene.frame_end = 0, max(n for _, n, _ in clips)

    shapes = bpy.data.collections.new("BoneShapes")
    coll.children.link(shapes)
    c = [(x, y, z) for x in (-1, 1) for y in (-1, 1) for z in (-1, 1)]
    sh_box = wire_shape("BoneShape_Box", c, [(0, 1), (2, 3), (4, 5), (6, 7), (0, 2), (1, 3), (4, 6), (5, 7), (0, 4), (1, 5), (2, 6), (3, 7)], shapes)
    sh_dia = wire_shape("BoneShape_Diamond", [(1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)],
                        [(a, b) for a in range(6) for b in range(a + 1, 6) if a // 2 != b // 2], shapes)
    ring = [(math.cos(i * math.tau / 32), 0, math.sin(i * math.tau / 32)) for i in range(32)]
    sh_ring = wire_shape("BoneShape_Ring", ring, [(i, (i + 1) % 32) for i in range(32)], shapes)
    shapes.hide_viewport = shapes.hide_render = True

    # --- armature -------------------------------------------------------------------------
    arm_data = bpy.data.armatures.new(title + "_Rig")
    arm = bpy.data.objects.new(title + "_Rig", arm_data)
    coll.objects.link(arm)
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="EDIT")
    eb = arm_data.edit_bones

    def bone(name, head, tail, parent=None):
        b = eb.new(name)
        b.head, b.tail = head, tail
        b.parent = eb[parent] if parent else None

    bone("Root", (0, 0, 0), (0, 0.6, 0))
    bone("Handle", (0, 0, 0), (0, 0.8, 0), "Root")
    for name, pivot in bones:
        bone(name, pivot, (pivot[0], pivot[1], pivot[2] + 0.4), "Handle")
    bone("LeftArm", (-1.6, -1.2, -1.9), (-1.6, -1.2, -0.5), "Root")
    bone("RightArm", (1.6, -1.2, -1.9), (1.6, -1.2, -0.5), "Root")
    bone("Camera", (0, 0, 0), (0, 0.5, 0), "Root")
    bpy.ops.object.mode_set(mode="OBJECT")
    arm.show_in_front = True

    order = ["Handle"] + [b for b, _ in bones] + ["LeftArm", "RightArm", "Camera"]
    arm_data["rig_scale"] = PX
    arm_data["fps"] = 30
    arm_data["export_bones"] = ",".join(order)
    arm_data["export_path"] = "src/main/resources/assets/my_girlfriends_mod/viewmodels/%s.json" % gun

    for pb in arm.pose.bones:
        pb.rotation_mode = "QUATERNION"
        pb.custom_shape = {"Root": sh_ring, "Handle": sh_box, "LeftArm": sh_box, "RightArm": sh_box}.get(pb.name, sh_dia)
        pb.custom_shape_scale_xyz = {"Root": (3, 3, 3), "Handle": (0.25, 0.9, 0.6), "LeftArm": (0.33, 0.9, 0.33),
                                     "RightArm": (0.33, 0.9, 0.33), "Camera": (0.25, 0.25, 0.25)}.get(pb.name, (0.4, 0.4, 0.4))

    # --- parts ----------------------------------------------------------------------------
    for ob, name in meshes:
        parent_to_bone(ob, arm, name)
    for side in ("Left", "Right"):
        h = arm_data.bones[side + "Arm"].head_local
        ob = bpy.data.objects.new(side + "ArmBox", box_mesh(side + "ArmBox", [
            box(h.x - 0.4, h.x + 0.4, h.y - 0.4, h.y + 0.4, h.z - 1.2, h.z + 0.4, SLEEVE),
            box(h.x - 0.4, h.x + 0.4, h.y - 0.4, h.y + 0.4, h.z + 0.4, h.z + 1.2, SKIN)]))   # the hand end
        coll.objects.link(ob)
        parent_to_bone(ob, arm, side + "Arm")

    cam_data = bpy.data.cameras.new("PlayerView")
    cam_data.sensor_fit = "VERTICAL"
    cam_data.angle_y = math.radians(70)     # Minecraft draws the held item at FOV 70 whatever the FOV setting
    cam_data.clip_start = 0.01
    cam = bpy.data.objects.new("PlayerView", cam_data)
    coll.objects.link(cam)
    parent_to_bone(cam, arm, "Camera")
    cam.rotation_euler = (math.radians(90), 0, 0)
    scene.camera = cam

    sun = bpy.data.objects.new("Sun", bpy.data.lights.new("Sun", "SUN"))
    sun.rotation_euler = (math.radians(50), 0, math.radians(30))
    coll.objects.link(sun)

    # --- the hold pose, keyed at both ends of every clip ----------------------------------
    hold = Vector(hold)
    rest = {b.name: b.matrix_local.copy() for b in arm_data.bones}
    right_hand = hold + Vector((0.26, 0.19, -0.48))      # the hand sits under the grip, forearm straight back
    if left_grip is not None:
        left_hand = hold + Vector(left_grip) + Vector((-0.1, 0.1, -0.45))
        left = aim(left_hand, left_hand - Vector((1.0, 3.5, 1.6)), 1.2)      # comes in from the lower left like the remington
    else:
        left = aim((-0.75, 1.5, -1.75), (-1.6, 0.0, -2.6), 1.2)      # off hand rests low, mostly out of view
    pose = {
        "Handle": Matrix.Translation(hold) @ Matrix.Rotation(math.radians(1), 4, "X") @ rest["Handle"],   # muzzle a tiny bit up
        "RightArm": aim(right_hand, right_hand - Vector((0, 2.4, 0.25)), 1.2),
        "LeftArm": left,
    }
    arm.animation_data_create()
    first = None
    for clip, frames, loop in clips:
        act = bpy.data.actions.new(clip)
        act.use_fake_user = True
        arm.animation_data.action = act
        for pb in arm.pose.bones:
            pb.matrix_basis = Matrix.Identity(4)
        for name in ("Handle", "LeftArm", "RightArm"):
            arm.pose.bones[name].matrix = pose[name]
            bpy.context.view_layer.update()
        for f in (0, frames):
            for name in order:
                pb = arm.pose.bones[name]
                pb.keyframe_insert("location", frame=f)
                pb.keyframe_insert("rotation_quaternion", frame=f)
        act.use_frame_range = True
        act.frame_start, act.frame_end = 0, frames
        act.use_cyclic = loop
        first = first or act
    arm.animation_data.action = first
    if hasattr(arm.animation_data, "action_slot") and len(first.slots):
        arm.animation_data.action_slot = first.slots[0]
    scene.frame_set(0)

    # everything above is built z up. my other viewmodels (and the gun shake addon) have the rig
    # y up and -z forward with the armature object stood up 90 degrees, so turn it into that
    # nothing moves in the scene, only the rigs own axes change
    to_y_up = Matrix.Rotation(math.radians(-90), 4, "X")
    arm_data.transform(to_y_up)
    arm.matrix_world = to_y_up.inverted()
    bpy.context.view_layer.update()

    text = bpy.data.texts.new("export_to_game.py")
    with open(os.path.join(HERE, "export_viewmodel.py"), encoding="utf-8") as f:
        text.write(f.read())

    os.makedirs(OUT_DIR, exist_ok=True)
    path = os.path.join(OUT_DIR, gun + "_viewmodel.blend")
    bpy.ops.wm.save_as_mainfile(filepath=path)
    return path, "bought model" if real else "BLOCK-OUT (no model found in %s)" % MODELS_DIR


def main():
    force = "--force" in ARGS
    names = [a for a in ARGS if not a.startswith("--")] or list(BLOCKOUTS)
    for gun in names:
        path = os.path.join(OUT_DIR, gun + "_viewmodel.blend")
        if os.path.exists(path) and not force:
            print("SKIPPED %s: it exists (pass --force to rebuild it and lose what is in it)" % path)
            continue
        print("WROTE %s: %s" % build(gun))


main()

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
