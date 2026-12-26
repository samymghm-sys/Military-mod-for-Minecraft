# MilitaryMod PBR texture maps

This resource pack includes paired OptiFine/LabPBR companion maps for the mod's existing albedo textures.

- `*_n.png`: tangent-space normal map (blue-forward neutral normals with subtle panel/cloth micro-normal variation).
- `*_s.png`: LabPBR specular map. Green stores roughness, blue stores metalness, red is porosity (kept at zero), and alpha is non-emissive (zero).
- Maps are dimension-matched to their source textures and placed beside them. Vehicle paint is matte/rough with metallic hardware accents; weapons use mixed polymer/metal roughness; soldier cloth/armor stays predominantly rough.
- The base game renderer does not implement PBR by itself. Use a compatible shader pipeline (for example OptiFine with a LabPBR-capable shader pack) to see normal/specular effects. Without shaders, the original albedo textures remain fully usable.
- This is a lightweight texture-data addition: no new runtime dependency and no changes to server gameplay/networking.

Texture companion maps are supplied for entity, item, and armor textures.
