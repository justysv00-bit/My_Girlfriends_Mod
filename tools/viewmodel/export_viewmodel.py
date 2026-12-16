"""writes a gun viewmodel (the .blend in art/models/guns) out as the json the mod reads

in blender: scripting tab, pick export_to_game.py in the text editor, run script. or in a terminal:
    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b art/models/guns/musket_viewmodel.blend -P tools/viewmodel/export_viewmodel.py

what it writes (to the rigs export_path, thats a custom property on the armature data):
  bones   the bones in export order (the rigs export_bones)
  parts   every mesh thats parented to a bone: triangles in the rigs rest pose with normals, uvs
          and each triangles material (its color and its image textures file name if it has one,
          a 512 px copy of each texture goes to assets/my_girlfriends_mod/textures/viewmodel)
          the 2 arm boxes dont get written as meshes, "arms" gives their bone, center and size
          so the game can draw the players own skin there
  sight   only if theres an empty called Sight parented to the Handle bone: the point the eye
          looks along when aiming down the sights (the game guesses it from the model if its not there)
  clips   every action that keys the rig (a name starting with "_" gets skipped). a clip runs over
          the actions manual frame range, or its keys if it doesnt have one, and loops when cyclic
          animation is on. each frame has 8 numbers per bone: position xyz, rotation quaternion
          xyzw, scale. that moves the bones parts from the rest pose to where they are on that
          frame (constraints and everything) relative to the rig

everything is in minecrafts view space: +X right, +Y up, -Z forward, the eye at 0,0,0, in blocks
(positions get multiplied by the rigs rig_scale)
"""
import json
import os

import bpy
from mathutils import Matrix

# blender world (x right, y forward, z up)  ->  minecraft view space (x right, y up, -z forward)
VIEW = Matrix(((1, 0, 0, 0), (0, 0, 1, 0), (0, -1, 0, 0), (0, 0, 0, 1)))
# rig space -> view space, export() sets these from how the armature object is turned
C = VIEW
CI = C.inverted()


def curves(act):
    if hasattr(act, "fcurves"):
        return list(act.fcurves)
    return [fc for layer in act.layers for strip in layer.strips for bag in strip.channelbags for fc in bag.fcurves]


def play(ob, act):
    ad = ob.animation_data
    ad.action = act
    if act is not None and hasattr(ad, "action_slot") and ad.action_slot is None and len(act.slots):
        ad.action_slot = act.slots[0]


def repo_root():
    starts = []
    if bpy.data.filepath:
        starts.append(os.path.dirname(bpy.path.abspath(bpy.data.filepath)))
    if "__file__" in globals():
        starts.append(os.path.dirname(os.path.abspath(__file__)))
    for d in starts:
        for _ in range(5):
            if os.path.isfile(os.path.join(d, "gradle.properties")):
                return d
            d = os.path.dirname(d)
    raise RuntimeError("could not find the mod's folder (gradle.properties) around this file")


def r(v, n=5):
    return [round(x, n) for x in v]


def rest_matrix(ob, bone):
    """where a bone-parented object sits, relative to the rig, in the rest pose"""
    return bone.matrix_local @ Matrix.Translation((0, bone.length, 0)) @ ob.matrix_parent_inverse @ ob.matrix_basis


GAME_TEXTURE_SIZE = 512
GAME_TEXTURES = "src/main/resources/assets/my_girlfriends_mod/textures/viewmodel"


def image_of(mat):
    """the file name of a material's image texture; a GAME_TEXTURE_SIZE copy of it is written to the game's assets"""
    if mat and mat.use_nodes and mat.node_tree:
        for node in mat.node_tree.nodes:
            if node.type == "TEX_IMAGE" and node.image:
                name = (os.path.basename(bpy.path.abspath(node.image.filepath)) or node.image.name).lower()
                name = os.path.splitext(name)[0] + ".png"
                save_game_texture(node.image, name)
                return name
    return None


def save_game_texture(image, name):
    out_dir = os.path.join(repo_root(), GAME_TEXTURES)
    os.makedirs(out_dir, exist_ok=True)
    copy = image.copy()
    copy.scale(GAME_TEXTURE_SIZE, GAME_TEXTURE_SIZE)
    scene = bpy.context.scene
    settings, view = scene.render.image_settings, scene.view_settings
    keep = (settings.file_format, settings.color_mode, settings.color_depth, view.view_transform, view.look)
    try:    # 8-bit PNG, colours left exactly as they are in the texture
        settings.file_format, settings.color_mode, settings.color_depth = "PNG", "RGBA", "8"
        view.view_transform, view.look = "Standard", "None"
        copy.save_render(os.path.join(out_dir, name), scene=scene)
    finally:
        settings.file_format, settings.color_mode, settings.color_depth, view.view_transform, view.look = keep
        bpy.data.images.remove(copy)
    white = os.path.join(out_dir, "white.png")      # for parts that only have a colour
    if not os.path.exists(white):
        img = bpy.data.images.new("white", 4, 4)
        img.pixels = [1.0] * 64
        img.filepath_raw, img.file_format = white, "PNG"
        img.save()
        bpy.data.images.remove(img)


def export(out_path=None):
    ob = next((o for o in bpy.data.objects if o.type == "ARMATURE" and "rig_scale" in o.data), None)
    if not ob:
        raise RuntimeError("this file has no gun rig (an armature with a rig_scale property)")
    global C, CI
    C = VIEW @ ob.matrix_world
    CI = C.inverted()
    scene = bpy.context.scene
    fps = int(ob.data.get("fps", 30))
    scale = float(ob.data["rig_scale"])
    order = [b for b in str(ob.data.get("export_bones", "")).split(",") if b]
    missing = [b for b in order if b not in ob.data.bones]
    if missing:
        raise RuntimeError("export_bones names bones the rig does not have: " + ", ".join(missing))
    scene_fps = scene.render.fps / scene.render.fps_base
    deps = bpy.context.evaluated_depsgraph_get()

    # ---- parts ---------------------------------------------------------------------------
    parts, arms, materials, mat_index = [], [], [], {}
    # an empty called Sight parented to the Handle bone says where u look along when aiming
    # (put it at the back end of the sights). without one the game works it out from the model
    sight = None
    for child in ob.children:
        if child.type == "EMPTY" and child.name.startswith("Sight") and child.parent_type == "BONE" and child.parent_bone in ob.data.bones:
            sight = r([v * scale for v in (C @ rest_matrix(child, ob.data.bones[child.parent_bone])).translation])
    for child in sorted(ob.children, key=lambda o: o.name):
        if child.type != "MESH" or child.parent_type != "BONE" or child.parent_bone not in ob.data.bones:
            continue
        bone = ob.data.bones[child.parent_bone]
        if bone.name not in order:
            raise RuntimeError("%s is parented to %s, which is not in export_bones" % (child.name, bone.name))
        m = C @ rest_matrix(child, bone)
        if child.name.endswith("ArmBox"):
            corners = [m @ v.co for v in child.data.vertices]
            lo = [min(c[i] for c in corners) for i in range(3)]
            hi = [max(c[i] for c in corners) for i in range(3)]
            arms.append({"bone": bone.name, "center": r([(a + b) / 2 * scale for a, b in zip(lo, hi)]),
                         "size": r([(b - a) * scale for a, b in zip(lo, hi)])})
            continue
        ev = child.evaluated_get(deps)
        me = ev.to_mesh()
        me.calc_loop_triangles()
        nm = m.to_3x3().inverted().transposed()
        uv = me.uv_layers.active.data if me.uv_layers.active else None
        pos, nor, uvs, mats = [], [], [], []
        for tri in me.loop_triangles:
            mat = child.material_slots[tri.material_index].material if child.material_slots else None
            key = mat.name if mat else ""
            if key not in mat_index:
                mat_index[key] = len(materials)
                materials.append({"name": key, "color": r(mat.diffuse_color, 3) if mat else [1, 1, 1, 1],
                                  "texture": image_of(mat)})
            mats.append(mat_index[key])
            n = (nm @ tri.normal).normalized()
            for loop in tri.loops:
                pos += r((m @ me.vertices[me.loops[loop].vertex_index].co) * scale)
                nor += r(n, 3)
                uvs += r(uv[loop].uv, 4) if uv else [0, 0]
        ev.to_mesh_clear()
        parts.append({"name": child.name, "bone": bone.name, "triangles": len(mats),
                      "positions": pos, "normals": nor, "uvs": uvs, "materials": mats})

    # ---- clips ---------------------------------------------------------------------------
    if ob.animation_data is None:
        ob.animation_data_create()
    keep_action, keep_frame = ob.animation_data.action, scene.frame_current
    keep_slot = getattr(ob.animation_data, "action_slot", None)
    keep_pose = {pb.name: pb.matrix_basis.copy() for pb in ob.pose.bones}
    rest_inv = {b: ob.data.bones[b].matrix_local.inverted() for b in order}
    actions = sorted((a for a in bpy.data.actions if not a.name.startswith("_")
                      and any(fc.data_path.startswith('pose.bones["') for fc in curves(a))), key=lambda a: a.name)
    clips, report = {}, []
    try:
        for act in actions:
            play(ob, act)
            for pb in ob.pose.bones:
                pb.matrix_basis = Matrix.Identity(4)
            if act.use_frame_range:
                start, end, loop = act.frame_start, act.frame_end, act.use_cyclic
            else:
                (start, end), loop = act.frame_range, bool(act.get("loop", False))
            length = max(0.0, (end - start) / scene_fps)
            count = max(1, int(round(length * fps)) + 1)
            frames = []
            for i in range(count):
                f = round(start + min(length, i / fps) * scene_fps, 6)
                scene.frame_set(int(f // 1), subframe=f % 1)
                ev = ob.evaluated_get(bpy.context.evaluated_depsgraph_get())
                row = []
                for name in order:
                    d = C @ ev.pose.bones[name].matrix @ rest_inv[name] @ CI
                    p, q, s = d.decompose()
                    if q.w < 0:
                        q.negate()
                    row += r(p * scale) + r((q.x, q.y, q.z, q.w)) + [round((s.x + s.y + s.z) / 3, 4)]
                frames.append(row)
            clips[act.name] = {"loop": bool(loop), "length": round(length, 4), "frames": frames}
            report.append("%s %d frames%s" % (act.name, count, " (loops)" if loop else ""))
    finally:
        play(ob, keep_action)
        if keep_slot is not None:
            ob.animation_data.action_slot = keep_slot
        for pb in ob.pose.bones:
            pb.matrix_basis = keep_pose[pb.name]
        scene.frame_set(keep_frame)

    cam = scene.camera
    data = {
        "format": 1,
        "source": os.path.basename(bpy.data.filepath),
        "fps": fps,
        "fov": round(cam.data.angle_y * 57.29578, 3) if cam and cam.type == "CAMERA" else 70,
        "bones": order,
        "materials": materials,
        "parts": parts,
        "arms": arms,
        **({"sight": sight} if sight else {}),
        "clips": clips,
    }
    path = out_path or os.path.join(repo_root(), str(ob.data["export_path"]))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, separators=(",", ":"))
    print("WROTE %s: %d parts, %d triangles, clips: %s" % (path, len(parts), sum(p["triangles"] for p in parts), "; ".join(report)))
    return path


export()

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
