"""
makes the flintlock pistols reload animation (a first pass to tweak by hand after)

    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b art/models/guns/flintlock_pistol_viewmodel.blend
        -P tools/viewmodel/make_pistol_reload.py

it replaces the "reload" action and saves the file. the right arm stays on the grip the whole time
(same spot it has in idle), the left arm does the work. the hammer and pan start how the fire
action leaves them (hammer down, pan open) and end how idle has them (hammer back, pan shut).
the first time it runs it also adds a little powder flask (a Flask bone) that only shows in here

what happens, at 30 fps:

    0 - 12     the gun tips up and comes in toward the middle
   12 - 38     the left hand brings the powder flask to the muzzle and pours powder down the barrel
   38 - 54     brings the ball up to the muzzle
   54 - 60     thumbs it into the barrel
   60 - 76     grabs the ramrod and pulls it out the front
   76 - 84     lines the ramrod up with the barrel
   84 - 100    rams the ball down, pulls back a bit and taps it again
  100 - 122    ramrod comes out, goes back under the barrel and slides home
  122 - 141    the flask again, a bit of powder in the pan
  140 - 143    the pan snaps shut
  142 - 156    the gun comes back down, 147 - 153 the hammer gets pulled back

all the timings and distances are the numbers in here, change them and run it again, or just move
the keys in blender (every frame has a key)
"""
import bpy
import bmesh
from math import sin
from math import radians
from mathutils import Matrix, Vector

scene = bpy.context.scene
rig = next(o for o in scene.objects if o.type == "ARMATURE")
ad = rig.animation_data
LENGTH = 156
T = 24      # the ball and ramrod part starts this many frames in, after the powder


def play(act):
    ad.action = act
    if len(act.slots):
        ad.action_slot = act.slots[0]


def ease(t, a, b):
    # 0 before frame a, 1 after frame b, smooth in between
    x = min(1.0, max(0.0, (t - a) / float(b - a)))
    return x * x * (3 - 2 * x)


def path(t, keys):
    # keys = [(frame, value), ...], eases from each one to the next
    value = keys[0][1]
    for (f0, v0), (f1, v1) in zip(keys, keys[1:]):
        if t >= f0:
            value = v0 + (v1 - v0) * ease(t, f0, f1)
    return value


def turn(pivot, axis, degrees):
    return Matrix.Translation(pivot) @ Matrix.Rotation(radians(degrees), 4, axis) @ Matrix.Translation(-Vector(pivot))


# the powder flask, made the first time this runs: a little horn with its spout on the bone
if "Flask" not in rig.data.bones:
    bpy.context.view_layer.objects.active = rig
    bpy.ops.object.mode_set(mode="OBJECT")
    rig.data.pose_position = "REST"
    bpy.ops.object.mode_set(mode="EDIT")
    ebs = rig.data.edit_bones
    flask = ebs.new("Flask")
    flask.parent = ebs["Handle"]
    flask.head = ebs["Ball"].head + Vector((0, 0, -0.05))
    flask.tail = flask.head + (ebs["Ball"].tail - ebs["Ball"].head)
    flask.roll = ebs["Ball"].roll
    spout = flask.head.copy()
    bpy.ops.object.mode_set(mode="OBJECT")
    pb = rig.pose.bones["Flask"]
    pb.rotation_mode = "QUATERNION"
    pb.custom_shape = rig.pose.bones["Ball"].custom_shape
    pb.custom_shape_scale_xyz = rig.pose.bones["Ball"].custom_shape_scale_xyz
    me = bpy.data.meshes.new("FlintlockPistol_Flask")
    bm = bmesh.new()
    # the spout is at 0 and the body goes out along -z (away from the muzzle when its pouring)
    bmesh.ops.create_cone(bm, cap_ends=True, segments=12, radius1=0.035, radius2=0.12, depth=0.55,
                          matrix=Matrix.Translation((0, 0, -0.275)) @ Matrix.Rotation(radians(180), 4, "X"))
    for face in bm.faces:
        face.smooth = len(face.verts) == 4
    bm.to_mesh(me)
    bm.free()
    mat = bpy.data.materials.new("Flask_Horn")
    mat.diffuse_color = (0.23, 0.13, 0.06, 1)
    mat.use_nodes = True
    next(n for n in mat.node_tree.nodes if n.type == "BSDF_PRINCIPLED").inputs["Base Color"].default_value = (0.23, 0.13, 0.06, 1)
    me.materials.append(mat)
    ob = bpy.data.objects.new("FlintlockPistol_Flask", me)
    bpy.data.objects["FlintlockPistol_Ball"].users_collection[0].objects.link(ob)
    ob.parent, ob.parent_type, ob.parent_bone = rig, "BONE", "Flask"
    bpy.context.view_layer.update()
    ob.matrix_world = rig.matrix_world @ Matrix.Translation(spout)
    order = rig.data["export_bones"].split(",")
    order.insert(order.index("Ball") + 1, "Flask")
    rig.data["export_bones"] = ",".join(order)
    rig.data.pose_position = "POSE"
    # hidden in every other action
    for other in bpy.data.actions:
        if other.name.startswith("_") or other.name == "reload":
            continue
        play(other)
        pb.location, pb.rotation_quaternion, pb.scale = (0, 0, 0), (1, 0, 0, 0), (0, 0, 0)
        for channel in ("location", "rotation_quaternion", "scale"):
            pb.keyframe_insert(channel, frame=0)
    bpy.ops.object.mode_set(mode="POSE")
    print("RELOAD added the Flask bone")

# how the hammer and pan are right after a shot (the last frame of fire)
fire = bpy.data.actions["fire"]
play(fire)
scene.frame_set(int(fire.frame_end))
bpy.context.view_layer.update()
fired = {n: rig.pose.bones[n].rotation_quaternion.copy() for n in ("Cock", "Frizzen")}

# everything starts from the idle pose
play(bpy.data.actions["idle"])
scene.frame_set(0)
bpy.context.view_layer.update()
bones = rig.pose.bones
H0, L0 = bones["Handle"].matrix.copy(), bones["LeftArm"].matrix.copy()
grip = H0.inverted() @ bones["RightArm"].matrix
basis0 = {pb.name: pb.matrix_basis.copy() for pb in bones}
rest = {b.name: b.matrix_local.copy() for b in rig.data.bones}
ready = {n: bones[n].rotation_quaternion.copy() for n in ("Cock", "Frizzen")}   # how idle has the hammer and pan
PAN = rest["Frizzen"].to_translation() + Vector((0.0, 0.22, 0.12))             # just above the pan
SPOUT = rest["Flask"].to_translation()                                          # the flasks spout, in front of the muzzle
hold = H0.to_translation()                      # the gun turns around the grip

# spots on the gun when its in its rest pose (x right, y up, -z out the barrel)
BALL = rest["Ball"].to_translation()            # the ball sitting just in front of the muzzle
ROD_TIP = Vector((0.0, 0.298, -4.28))           # the front end of the ramrod
ROD_OUT = -2.25                                 # how far the ramrod slides forward to clear the muzzle
ROD_UP = BALL.y - ROD_TIP.y                     # from its slot up to the barrel
HAND = Vector((0.0, 0.9, 0.0))                  # the middle of the hand, in the arm bone
ELBOW = Vector((-3.2, -3.6, -1.2))              # the left arm always comes from down here (bottom left of the screen)
LOADING = Vector((0.95, -1.65, -1.55))             # where the grip is held while loading (x right, y up, -z away from ur eyes)
TIP_UP = 34                                     # how far the muzzle tips up while loading, degrees
TURN_IN = 25                                    # and how far it turns in toward the middle of the screen
FINGERS = Vector((-0.28, -0.3, 0.1))            # the hand sits a bit left and under what its holding

old = bpy.data.actions.get("reload")
if old:
    bpy.data.actions.remove(old)
act = bpy.data.actions.new("reload")
act.use_fake_user = True
ad.action = act
last = {}

for f in range(LENGTH + 1):
    # the gun: up and in, then back down. it dips a little when the ramrod pushes
    up = ease(f, 0, 12) - ease(f, 142, LENGTH)
    push = (ease(f, T + 60, T + 66) - ease(f, T + 66, T + 70)) + (ease(f, T + 72, T + 75) - ease(f, T + 75, T + 78))
    at = hold.lerp(LOADING, up) + Vector((0, -0.07 * push, 0))
    H = (Matrix.Translation(at) @ Matrix.Rotation(radians(TURN_IN * up), 4, "Y") @ Matrix.Rotation(radians(TIP_UP * up), 4, "X")
         @ Matrix.Rotation(radians(-8 * up), 4, "Z") @ Matrix.Translation(-hold) @ H0)
    gun = H @ rest["Handle"].inverted()         # takes a spot on the resting gun to where it is now

    rod = Vector((0.0,
                  path(f, [(T + 52, 0.0), (T + 60, ROD_UP), (T + 84, ROD_UP), (T + 90, 0.0)]),
                  path(f, [(T + 40, 0.0), (T + 52, ROD_OUT), (T + 60, ROD_OUT), (T + 68, ROD_OUT + 1.5), (T + 72, ROD_OUT + 1.0),
                           (T + 76, ROD_OUT + 1.5), (T + 84, ROD_OUT), (T + 90, ROD_OUT), (T + 98, 0.0)])))
    carried = Vector((-0.9, -1.0, 0.4)) * (1 - ease(f, T + 14, T + 30))
    ball = carried + Vector((0, 0, path(f, [(T + 30, 0.0), (T + 36, 0.15), (T + 60, 0.15), (T + 68, 1.65)])))
    ball_shown = T + 14 <= f < T + 64

    # the powder flask: first at the muzzle pouring down the barrel, later tipped over the pan
    priming = f >= 100
    if not priming:
        away = Vector((-0.9, -1.0, 0.4)) * ((1 - ease(f, 12, 20)) + ease(f, 32, 38))
        shake = Vector((0, 0, 0.03 * sin(f * 1.9))) * (ease(f, 20, 22) - ease(f, 30, 32))
        flask_at, flask_turn = SPOUT + away + shake, Matrix.Identity(4)
        flask_shown = 12 <= f < 38
    else:
        away = Vector((-0.7, 0.5, 0.2)) * ((1 - ease(f, 122, 128)) + ease(f, 136, 141))
        tip = 60 + 30 * (ease(f, 128, 130) - ease(f, 135, 137))      # tips right over to pour
        flask_at, flask_turn = PAN + away, Matrix.Rotation(radians(tip), 4, "X")
        flask_shown = 122 <= f < 141
    flask = Matrix.Translation(flask_at) @ flask_turn @ Matrix.Translation(-SPOUT)
    flask_grip = flask_at + flask_turn.to_3x3() @ Vector((0, 0, -0.3))

    # the left hand: on the flask, the ball, the ramrod, the flask again, then back where it was
    on_flask = gun @ (flask_grip + FINGERS)
    on_ball = gun @ (BALL + ball + FINGERS)
    on_rod = gun @ (ROD_TIP + rod + FINGERS)
    target = on_flask.lerp(on_ball, ease(f, 36, 41)).lerp(on_rod, ease(f, T + 36, T + 41))
    if priming:
        # over the pan the hand stays off to the left so it doesnt cover the whole gun
        target = on_rod.lerp(gun @ (flask_grip + Vector((-0.75, 0.05, 0.25))), ease(f, 120, 125))
    reach = (target - ELBOW).normalized()
    R0 = L0.to_quaternion()
    q = (R0 @ Vector((0, 1, 0))).rotation_difference(reach) @ R0
    working = ease(f, 4, 14) - ease(f, 142, LENGTH)
    q = R0.slerp(q, working)
    spot = L0.to_translation().lerp(target - q @ HAND, working)
    L = Matrix.Translation(spot) @ q.to_matrix().to_4x4()

    parts = {
        "Ramrod": Matrix.Translation(rod),
        "Ball": Matrix.Translation(ball),
        "Flask": flask,
    }

    for pb in bones:
        pb.matrix_basis = basis0[pb.name]
    # the pan snaps shut once its primed and the hammer gets thumbed back at the end
    bones["Frizzen"].rotation_quaternion = fired["Frizzen"].slerp(ready["Frizzen"], ease(f, 140, 143))
    bones["Cock"].rotation_quaternion = fired["Cock"].slerp(ready["Cock"], ease(f, 147, 153))
    bones["Handle"].matrix = H
    bpy.context.view_layer.update()
    bones["RightArm"].matrix = H @ grip
    bones["LeftArm"].matrix = L
    for name, moved in parts.items():
        bones[name].matrix = gun @ moved @ rest[name]
    bpy.context.view_layer.update()
    bones["Ball"].scale = (1, 1, 1) if ball_shown else (0, 0, 0)
    bones["Flask"].scale = (1, 1, 1) if flask_shown else (0, 0, 0)
    for pb in bones:
        q = pb.rotation_quaternion.copy()
        if pb.name in last and last[pb.name].dot(q) < 0:
            pb.rotation_quaternion = -q
        last[pb.name] = pb.rotation_quaternion.copy()
        for channel in ("location", "rotation_quaternion", "scale"):
            pb.keyframe_insert(channel, frame=f)

act.use_frame_range = True
act.frame_start, act.frame_end = 0, LENGTH
act.use_cyclic = False
print("RELOAD made, %d frames" % (LENGTH + 1), "idle grip at", [round(v, 2) for v in hold])
play(bpy.data.actions["idle"])
scene.frame_set(0)
bpy.ops.wm.save_mainfile()

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
