"""
makes the put down animation for a gun: one smooth move from how its held to where the pick up
animation (equip) starts, so it goes away the same way it came

    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b art/models/guns/musket_viewmodel.blend
        -P tools/viewmodel/make_unequip.py

it makes (or replaces) an action called "unequip" and saves the file. the game plays it when u
switch off the gun, before the next thing comes up

its NOT just equip played backwards: equip has a little shake when the gun settles at the end and
backwards that shake would be at the start. this only takes equips first pose and last pose and
slides between them (slow at first then faster, like dropping ur arm). it takes exactly as long
as equip does

run it again if u change equip, or just animate unequip by hand after, its a normal action
"""
import bpy


scene = bpy.context.scene
rig = next(o for o in scene.objects if o.type == "ARMATURE")
ad = rig.animation_data
keep = ad.action


def play(act):
    ad.action = act
    if len(act.slots):
        ad.action_slot = act.slots[0]


def pose_at(act, frame):
    play(act)
    scene.frame_set(int(frame))
    bpy.context.view_layer.update()
    return {pb.name: (pb.location.copy(), pb.rotation_quaternion.copy(), pb.scale.copy()) for pb in rig.pose.bones}


equip = bpy.data.actions["equip"]
# as long as the pick up so they feel the same
FRAMES = max(1, int(round(equip.frame_end - equip.frame_start)))
held, away = pose_at(equip, equip.frame_end), pose_at(equip, equip.frame_start)
old = bpy.data.actions.get("unequip")
if old:
    bpy.data.actions.remove(old)
unequip = bpy.data.actions.new("unequip")
unequip.use_fake_user = True
ad.action = unequip
for f in range(FRAMES + 1):
    t = f / FRAMES
    t = t * t * (1.6 - 0.6 * t)       # starts slow and speeds up
    for pb in rig.pose.bones:
        (l0, q0, s0), (l1, q1, s1) = held[pb.name], away[pb.name]
        pb.location = l0.lerp(l1, t)
        pb.rotation_quaternion = q0.slerp(q1, t)
        pb.scale = s0.lerp(s1, t)
        for channel in ("location", "rotation_quaternion", "scale"):
            pb.keyframe_insert(channel, frame=f)
unequip.use_frame_range = True
unequip.frame_start, unequip.frame_end = 0, FRAMES
unequip.use_cyclic = False
print("UNEQUIP made, %d frames" % (FRAMES + 1))
play(keep if keep and keep.name != "unequip" else bpy.data.actions["idle"])
scene.frame_set(0)
bpy.ops.wm.save_mainfile()

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
