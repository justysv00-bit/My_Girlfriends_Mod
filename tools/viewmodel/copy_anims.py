"""
copies the animations from one of my other viewmodels (the Remington or the G17) onto a gun rig

    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b art/models/guns/musket_viewmodel.blend
        -P tools/viewmodel/copy_anims.py -- "--source=D:/CAT anims/blender/Remington_Viewmodel.blend"

it opens the gun file, takes every action from the source file and bakes it onto this guns rig, then
saves the gun file. after that run the export (tools/viewmodel/export_viewmodel.py) like normal

the guns are not the same shape so it cant just copy the keys over (the hands would hold thin air).
what it copies is the MOVEMENT: for every frame it works out how far each bone moved from the source
guns idle pose and moves this guns bone the same amount from ITS idle pose. so the hands still start
on this guns grip and then do the same motion

  - only Handle, LeftArm, RightArm, Camera (and Shell if both rigs have one) get the movement
    the Shell is done different: it copies where the shell is compared to the gun, and when the
    source hides it (scale 0) its hidden here too
    the guns own little parts (hammer, lever, ramrod...) stay how they are, animate those by hand
  - every frame gets a key cause the movement cant be copied exact any other way
  - if the source has reload_start / shell_insert / reload_end but this gun reloads in 1 go
    (it had a "reload" action) the 3 get joined into 1 "reload"
  - the old actions in the gun file get replaced. an action the source doesnt have (like cycle) is removed
"""
import bpy
import sys
from mathutils import Matrix

ARGS = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
SOURCE = next((a.split("=", 1)[1] for a in ARGS if a.startswith("--source=")), None)
if not SOURCE:
    raise SystemExit("need --source=<the .blend to take the animations from>")

SHARED = ["Handle", "LeftArm", "RightArm", "Camera"]   # parents before children
RELOAD_PARTS = ["reload_start", "shell_insert", "reload_end"]

scene = bpy.context.scene
rig = next(o for o in scene.objects if o.type == "ARMATURE")
old_actions = [a for a in bpy.data.actions if not a.name.startswith("_")]
had_reload = any(a.name == "reload" for a in old_actions)


def play(ob, act):
    ad = ob.animation_data or ob.animation_data_create()
    ad.action = act
    if act is not None and hasattr(ad, "action_slot") and len(act.slots):
        ad.action_slot = act.slots[0]


def span(act):
    # (first frame, last frame, loops) the same way the exporter reads it
    if act.use_frame_range:
        return int(act.frame_start), int(act.frame_end), bool(act.use_cyclic)
    start, end = act.frame_range
    return int(round(start)), int(round(end)), bool(act.get("loop", False))


# this guns idle pose is where every copied movement starts from
idle = next(a for a in old_actions if a.name == "idle")
play(rig, idle)
scene.frame_set(span(idle)[0])
bpy.context.view_layer.update()
rest_matrix = {pb.name: pb.matrix.copy() for pb in rig.pose.bones}
rest_basis = {pb.name: pb.matrix_basis.copy() for pb in rig.pose.bones}

# bring in the source rig with its actions
with bpy.data.libraries.load(SOURCE) as (src, dst):
    dst.objects = [n for n in src.objects]
    dst.actions = list(src.actions)
src_actions = {a.name.split(".")[0]: a for a in dst.actions if a is not None and not a.name.startswith("_")}
src_rig = next(o for o in dst.objects if o is not None and o.type == "ARMATURE")
scene.collection.objects.link(src_rig)
bones = [b for b in SHARED if b in rig.pose.bones and b in src_rig.pose.bones]

play(src_rig, src_actions["idle"])
scene.frame_set(span(src_actions["idle"])[0])
bpy.context.view_layer.update()
src_rest_inv = {b: src_rig.pose.bones[b].matrix.inverted() for b in bones}
shell = "Shell" in rig.pose.bones and "Shell" in src_rig.pose.bones
if shell:
    src_handle_rest, src_shell_rest_inv = src_rig.data.bones["Handle"].matrix_local.copy(), src_rig.data.bones["Shell"].matrix_local.inverted()
    handle_rest_inv, shell_rest = rig.data.bones["Handle"].matrix_local.inverted(), rig.data.bones["Shell"].matrix_local.copy()


def sample(act):
    # how far each shared bone is from the sources idle pose, for every frame of the action
    start, end, loops = span(act)
    play(src_rig, act)
    frames = []
    for f in range(start, end + 1):
        scene.frame_set(f)
        bpy.context.view_layer.update()
        moved = {b: src_rig.pose.bones[b].matrix @ src_rest_inv[b] for b in bones}
        if shell:
            pose = src_rig.pose.bones["Shell"].matrix
            if abs(pose.to_3x3().determinant()) < 1e-9:
                moved["Shell"] = None    # hidden on this frame
            else:
                # how the shell moved compared to the gun its in
                gun = src_rig.pose.bones["Handle"].matrix @ src_handle_rest.inverted()
                moved["Shell"] = gun.inverted() @ pose @ src_shell_rest_inv
        frames.append(moved)
    return frames, loops


clips = {}
for name, act in src_actions.items():
    clips[name] = sample(act)
if had_reload and "reload" not in clips and all(p in clips for p in RELOAD_PARTS):
    joined = []
    for part in RELOAD_PARTS:
        joined += clips.pop(part)[0][1 if joined else 0:]
    clips["reload"] = (joined, False)

bpy.data.objects.remove(src_rig)
for act in list(src_actions.values()) + old_actions:
    bpy.data.actions.remove(act)

for name, (frames, loops) in sorted(clips.items()):
    act = bpy.data.actions.new(name)
    act.use_fake_user = True
    rig.animation_data.action = act
    last = {}
    for f, moved in enumerate(frames):
        for pb in rig.pose.bones:
            if pb.name not in moved:
                pb.matrix_basis = rest_basis[pb.name]
                if pb.scale.length < 1e-6:
                    pb.scale = (1, 1, 1)
        for b in bones:
            pb = rig.pose.bones[b]
            pb.matrix = moved[b] @ rest_matrix[b]
            bpy.context.view_layer.update()
            # keep the rotation on the same side as the frame before or it spins the long way round
            q = pb.rotation_quaternion.copy()
            if b in last and last[b].dot(q) < 0:
                pb.rotation_quaternion = -q
            last[b] = pb.rotation_quaternion.copy()
        if shell:
            pb = rig.pose.bones["Shell"]
            if moved["Shell"] is None:
                pb.matrix_basis = rest_basis["Shell"]
                pb.scale = (0, 0, 0)
            else:
                pb.matrix = rig.pose.bones["Handle"].matrix @ handle_rest_inv @ moved["Shell"] @ shell_rest
                bpy.context.view_layer.update()
        for pb in rig.pose.bones:
            if pb.name in moved or f == 0:
                for channel in ("location", "rotation_quaternion", "scale"):
                    pb.keyframe_insert(channel, frame=f)
    act.use_frame_range = True
    act.frame_start, act.frame_end = 0, len(frames) - 1
    act.use_cyclic = name == "idle"    # only idle loops in the game, the rest play once
    print("COPIED %s: %d frames%s" % (name, len(frames), " (loops)" if act.use_cyclic else ""))

play(rig, bpy.data.actions["idle"])
scene.frame_set(0)
bpy.ops.outliner.orphans_purge(do_local_ids=True, do_linked_ids=True, do_recursive=True)
bpy.ops.wm.save_mainfile()

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
