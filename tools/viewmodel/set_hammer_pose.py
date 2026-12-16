"""
makes the hammer (and the pan cover) sit the same way in every animation of a flintlock

    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b art/models/guns/musket_viewmodel.blend
        -P tools/viewmodel/set_hammer_pose.py

the fire action is the boss: its FIRST frame is the normal ready pose (hammer pulled back, pan shut)
and its LAST frame is the fired pose (hammer down, pan open)
  - idle, equip and inspect get the ready pose
  - a reload starts in the fired pose (the keys in its first 4 frames). --no-reload skips that
then it saves the file. run it again if u change the hammer in the fire action
"""
import bpy
import sys

PARTS = ("Cock", "Frizzen")
READY_IN = ("idle", "equip", "inspect")
do_reload = "--no-reload" not in sys.argv


def curves(act):
    return [fc for layer in act.layers for strip in layer.strips for cb in strip.channelbags for fc in cb.fcurves]


def part_curves(act):
    for fc in curves(act):
        if 'pose.bones["' in fc.data_path and fc.data_path.endswith("rotation_quaternion") and fc.data_path.split('"')[1] in PARTS:
            yield fc.data_path.split('"')[1], fc


fire = bpy.data.actions["fire"]
ready, fired = {}, {}
for bone, fc in part_curves(fire):
    ready[(bone, fc.array_index)] = fc.evaluate(fire.frame_start)
    fired[(bone, fc.array_index)] = fc.evaluate(fire.frame_end)

for act in bpy.data.actions:
    if act.name in READY_IN:
        for bone, fc in part_curves(act):
            for k in fc.keyframe_points:
                k.co.y = ready[(bone, fc.array_index)]
                k.handle_left.y = k.handle_right.y = k.co.y
            fc.update()
        print("HAMMER ready pose in", act.name)
    elif act.name == "reload" and do_reload:
        for bone, fc in part_curves(act):
            for k in fc.keyframe_points:
                if k.co.x <= 4:
                    k.co.y = fired[(bone, fc.array_index)]
                    k.handle_left.y = k.handle_right.y = k.co.y
            fc.update()
        print("HAMMER reload starts fired")
bpy.ops.wm.save_mainfile()

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
