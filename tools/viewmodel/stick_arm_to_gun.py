"""
makes an arm hold onto the gun through every animation

    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b art/models/guns/flintlock_pistol_viewmodel.blend
        -P tools/viewmodel/stick_arm_to_gun.py -- --arm=RightArm

how to use it: pose the arm on the gun how u want it (any action, any frame), save the file, run this.
it looks at where the arm is compared to the gun (the Handle bone) in the pose the file was saved in
and then keys the arm on every frame of every action so its always in that same spot on the gun,
so when the gun moves or kicks the arm goes with it. then it saves the file

run it again any time after u change how the gun moves. --skip=reload,inspect leaves those actions alone
"""
import bpy
import sys

ARGS = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
ARM = next((a.split("=", 1)[1] for a in ARGS if a.startswith("--arm=")), "RightArm")
SKIP = next((a.split("=", 1)[1] for a in ARGS if a.startswith("--skip=")), "").split(",")

scene = bpy.context.scene
rig = next(o for o in scene.objects if o.type == "ARMATURE")
ad = rig.animation_data
arm, handle = rig.pose.bones[ARM], rig.pose.bones["Handle"]
bpy.context.view_layer.update()
# where the arm sits compared to the gun right now, this is what gets kept
grip = handle.matrix.inverted() @ arm.matrix

for act in bpy.data.actions:
    if act.name.startswith("_") or act.name in SKIP:
        continue
    ad.action = act
    if len(act.slots):
        ad.action_slot = act.slots[0]
    start, end = (int(act.frame_start), int(act.frame_end)) if act.use_frame_range else (int(act.frame_range[0]), int(act.frame_range[1]))
    last = None
    for f in range(start, end + 1):
        scene.frame_set(f)
        bpy.context.view_layer.update()
        arm.matrix = handle.matrix @ grip
        bpy.context.view_layer.update()
        q = arm.rotation_quaternion.copy()
        if last is not None and last.dot(q) < 0:
            arm.rotation_quaternion = -q
        last = arm.rotation_quaternion.copy()
        for channel in ("location", "rotation_quaternion", "scale"):
            arm.keyframe_insert(channel, frame=f)
    print("STUCK %s in %s (%d frames)" % (ARM, act.name, end - start + 1))

ad.action = bpy.data.actions["idle"]
if len(ad.action.slots):
    ad.action_slot = ad.action.slots[0]
scene.frame_set(0)
bpy.ops.wm.save_mainfile()

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
