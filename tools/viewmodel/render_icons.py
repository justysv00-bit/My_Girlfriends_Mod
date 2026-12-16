"""renders a guns inventory icon (a side view of its viewmodel in the rest pose)

    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b art/models/guns/musket_viewmodel.blend -P tools/viewmodel/render_icons.py

writes src/main/resources/assets/my_girlfriends_mod/textures/item/<gun>.png (32 x 32, the gun
lying on the diagonal like a vanilla tool). nothing in the .blend gets saved
"""
import math
import os

import bpy
from mathutils import Vector

SIZE = 32
arm = next(o for o in bpy.data.objects if o.type == "ARMATURE" and "rig_scale" in o.data)
gun = os.path.splitext(os.path.basename(str(arm.data["export_path"])))[0]
d = os.path.dirname(bpy.path.abspath(bpy.data.filepath))
while not os.path.isfile(os.path.join(d, "gradle.properties")):
    d = os.path.dirname(d)
out = os.path.join(d, "src", "main", "resources", "assets", "my_girlfriends_mod", "textures", "item", gun + ".png")

scene = bpy.context.scene
arm.animation_data.action = None
for pb in arm.pose.bones:
    pb.matrix_basis.identity()
ys, zs = [], []
for ob in arm.children:
    if ob.type != "MESH":
        continue
    if ob.name.endswith("ArmBox") or ob.parent_bone in ("Cartridge", "Shell"):
        ob.hide_render = True
        continue
    ys += [v.co.y for v in ob.data.vertices]
    zs += [v.co.z for v in ob.data.vertices]
centre = Vector((0, (min(ys) + max(ys)) / 2, (min(zs) + max(zs)) / 2))
cam = bpy.data.objects.new("IconCam", bpy.data.cameras.new("IconCam"))
scene.collection.objects.link(cam)
cam.data.type = "ORTHO"
cam.data.ortho_scale = (max(ys) - min(ys)) * 0.78      # the gun runs corner to corner
cam.location = centre + Vector((50, 0, 0))             # looking at the lock side
cam.rotation_euler = (math.radians(90), math.radians(-45), math.radians(90))
scene.camera = cam
scene.render.engine = "BLENDER_WORKBENCH"
scene.display.shading.light = "FLAT"
scene.display.shading.color_type = "TEXTURE"
scene.display.shading.show_object_outline = True
scene.display.shading.object_outline_color = (0.05, 0.04, 0.03)
scene.render.film_transparent = True
scene.render.resolution_x = scene.render.resolution_y = SIZE
scene.render.resolution_percentage = 100
scene.render.image_settings.file_format = "PNG"
scene.render.image_settings.color_mode = "RGBA"
scene.view_settings.view_transform = "Standard"
scene.display.render_aa = "OFF"
scene.render.filepath = out
bpy.ops.render.render(write_still=True)
print("WROTE", out)

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
