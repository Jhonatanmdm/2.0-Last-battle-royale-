import * as THREE from "./three/three.module.min.js";
import { GLTFLoader } from "./three/GLTFLoader.js";
import { buildWeaponMesh, applySkinToWeaponGroup, getWeaponAttachment, disposeWeaponGroup } from "./weapons.js";
import { makeGlooWallTexture, makeContactShadowTexture } from "./textures.js";

// Per-character anatomical right-hand weapon attachment sockets (hip & ADS positions)
const WEAPON_SOCKETS = {
  kaelen: { x: 0.0, y: -0.22, z: 0.02, scale: 0.90 },
  chisel_dream: { x: 0.25, y: 1.06, z: 0.26, adsX: 0.17, adsY: 1.24, adsZ: 0.34, scale: 0.96 },
  chisel_dream_beta: { x: 0.25, y: 1.06, z: 0.26, adsX: 0.17, adsY: 1.24, adsZ: 0.34, scale: 0.96 },
  bonebruiser: { x: 0.29, y: 1.04, z: 0.28, adsX: 0.20, adsY: 1.20, adsZ: 0.36, scale: 0.98 },
  defiers_anthem: { x: 0.24, y: 1.05, z: 0.26, adsX: 0.16, adsY: 1.22, adsZ: 0.34, scale: 0.95 },
  futuristic_soldier: { x: 0.25, y: 1.05, z: 0.26, adsX: 0.17, adsY: 1.22, adsZ: 0.34, scale: 0.96 },
  splatterella: { x: 0.23, y: 1.04, z: 0.25, adsX: 0.15, adsY: 1.22, adsZ: 0.33, scale: 0.94 },
  steve_aegis: { x: 0.24, y: 1.08, z: 0.28, adsX: 0.16, adsY: 1.26, adsZ: 0.36, scale: 0.94 },
};

const gltfLoader = new GLTFLoader();
const modelCache = new Map();

function reportGlbError(msg) {
  console.error(msg);
  if (typeof window !== "undefined" && typeof window.LBR_REPORT_ERROR === "function") {
    window.LBR_REPORT_ERROR(msg);
  }
}

let globalSoftwareGl = false;

export function setGlobalSoftwareGl(flag) {
  globalSoftwareGl = !!flag;
}

export function loadGlbModel(path, opts = {}) {
  const maxTexDim = opts.maxTexDim || (globalSoftwareGl ? 256 : 512);
  const cacheKey = `${path}@${maxTexDim}`;
  if (modelCache.has(cacheKey)) {
    return modelCache.get(cacheKey).then((scene) => scene.clone(true));
  }
  const p = new Promise((resolve) => {
    gltfLoader.load(
      path,
      (gltf) => {
        const seenImages = new Map();
        gltf.scene.traverse((child) => {
          if (child.isLight) {
            child.intensity = 0;
            child.visible = false;
            return;
          }
          if (child.isMesh) {
            child.castShadow = !globalSoftwareGl;
            child.receiveShadow = true;
            child.frustumCulled = false;
            const mats = Array.isArray(child.material) ? child.material : [child.material];
            mats.forEach((mat) => {
              if (!mat) return;
              TEXTURE_SLOTS.forEach((slot) => {
                if (mat[slot]) clampTextureInPlace(mat[slot], maxTexDim, seenImages);
              });
              mat.needsUpdate = true;
            });
          }
        });
        resolve(gltf.scene);
      },
      undefined,
      (err) => {
        modelCache.delete(cacheKey);
        reportGlbError(`Falha ao carregar ${path}: ${(err && err.message) || err}`);
        resolve(new THREE.Group());
      }
    );
  });
  modelCache.set(cacheKey, p);
  return p.then((scene) => scene.clone(true));
}

const TEXTURE_SLOTS = [
  "map",
  "normalMap",
  "roughnessMap",
  "metalnessMap",
  "emissiveMap",
  "aoMap",
  "specularIntensityMap",
  "specularColorMap",
  "bumpMap",
  "alphaMap",
];

function clampTextureInPlace(tex, maxDim, seenImages) {
  if (!tex || !tex.image) return;
  try {
    const img = tex.image;
    if (seenImages.has(img)) {
      tex.image = seenImages.get(img);
      tex.needsUpdate = true;
      return;
    }
    const w = img.width || img.naturalWidth || 0;
    const h = img.height || img.naturalHeight || 0;
    if (w <= maxDim && h <= maxDim) {
      seenImages.set(img, img);
      return;
    }
    const scale = maxDim / Math.max(w, h);
    const nw = Math.max(1, Math.round(w * scale));
    const nh = Math.max(1, Math.round(h * scale));
    const canvas = document.createElement("canvas");
    canvas.width = nw;
    canvas.height = nh;
    const ctx = canvas.getContext("2d");
    if (!ctx) return;
    ctx.imageSmoothingEnabled = true;
    ctx.imageSmoothingQuality = "high";
    ctx.drawImage(img, 0, 0, nw, nh);
    seenImages.set(img, canvas);
    tex.image = canvas;
    tex.generateMipmaps = true;
    tex.anisotropy = 4;
    tex.minFilter = THREE.LinearMipmapLinearFilter;
    tex.magFilter = THREE.LinearFilter;
    tex.needsUpdate = true;
  } catch (_) {}
}

function enhanceModelQuality(root, { metalness = null, roughness = null, maxRoughness = null, envMapIntensity = null, doubleSide = false } = {}) {
  if (!root) return;
  root.traverse((c) => {
    if (!c.isMesh || !c.material) return;
    const mats = Array.isArray(c.material) ? c.material : [c.material];
    mats.forEach((m) => {
      if (!m) return;
      TEXTURE_SLOTS.forEach((slot) => {
        const tex = m[slot];
        if (!tex) return;
        try {
          if (!globalSoftwareGl) tex.anisotropy = 4;
          tex.generateMipmaps = true;
          tex.minFilter = THREE.LinearMipmapLinearFilter;
          tex.magFilter = THREE.LinearFilter;
          tex.needsUpdate = true;
        } catch (_) {}
      });
      if (m.map && "colorSpace" in m.map) m.map.colorSpace = THREE.SRGBColorSpace;
      if (m.emissiveMap && "colorSpace" in m.emissiveMap) m.emissiveMap.colorSpace = THREE.SRGBColorSpace;
      if (metalness !== null && "metalness" in m) m.metalness = metalness;
      if (roughness !== null && "roughness" in m) m.roughness = roughness;
      if (maxRoughness !== null && "roughness" in m && typeof m.roughness === "number") {
        m.roughness = Math.min(m.roughness, maxRoughness);
      }
      if (envMapIntensity !== null && "envMapIntensity" in m) m.envMapIntensity = envMapIntensity;
      if (doubleSide) m.side = THREE.DoubleSide;
      m.needsUpdate = true;
    });
  });
}

function cloneSkinnedRoot(source) {
  const clone = source.clone(true);
  const srcToClone = new Map();

  function mapNodes(srcNode, cloneNode) {
    srcToClone.set(srcNode, cloneNode);
    for (let i = 0; i < srcNode.children.length; i++) {
      if (cloneNode.children[i]) {
        mapNodes(srcNode.children[i], cloneNode.children[i]);
      }
    }
  }
  mapNodes(source, clone);

  srcToClone.forEach((clonedNode, srcNode) => {
    if (srcNode.isSkinnedMesh && srcNode.skeleton) {
      const remappedBones = srcNode.skeleton.bones.map((bone) => srcToClone.get(bone) || bone);
      const inverses = srcNode.skeleton.boneInverses.map((inv) => inv.clone());
      clonedNode.bind(new THREE.Skeleton(remappedBones, inverses), srcNode.bindMatrix.clone());
      clonedNode.frustumCulled = false;
    }
  });
  return clone;
}

export function loadClampedGlbModel(path, opts = {}) {
  const {
    maxTexDim = 512,
    castShadow = false,
    receiveShadow = true,
    frustumCulled = true,
    doubleSide = false,
    disableLights = true,
    cacheKey = `${path}@${maxTexDim}`,
  } = opts;
  if (modelCache.has(cacheKey)) {
    return modelCache.get(cacheKey).then((scene) => scene.clone(true));
  }
  const p = new Promise((resolve) => {
    gltfLoader.load(
      path,
      (gltf) => {
        try {
          const seenImages = new Map();
          gltf.scene.traverse((child) => {
            if (child.isLight && disableLights) {
              child.intensity = 0;
              child.visible = false;
              return;
            }
            if (!child.isMesh) return;
            child.castShadow = castShadow;
            child.receiveShadow = receiveShadow;
            child.frustumCulled = frustumCulled;
            const mats = Array.isArray(child.material) ? child.material : [child.material];
            mats.forEach((mat) => {
              if (!mat) return;
              TEXTURE_SLOTS.forEach((slot) => {
                if (mat[slot]) clampTextureInPlace(mat[slot], maxTexDim, seenImages);
              });
              if (doubleSide) mat.side = THREE.DoubleSide;
              mat.needsUpdate = true;
            });
          });
          resolve(gltf.scene);
        } catch (err) {
          modelCache.delete(cacheKey);
          reportGlbError(`Erro ao preparar ${path}: ${(err && err.message) || err}`);
          resolve(new THREE.Group());
        }
      },
      undefined,
      (err) => {
        modelCache.delete(cacheKey);
        reportGlbError(`Falha ao carregar ${path}: ${(err && err.message) || err}`);
        resolve(new THREE.Group());
      }
    );
  });
  modelCache.set(cacheKey, p);
  return p.then((scene) => scene.clone(true));
}

export const CUSTOM_BACKPACK_IDS = [
  "pack_cyber_jetpack",
  "pack_dragon_wings",
  "pack_katana_shield",
  "pack_crystal_core",
  "pack_solar_drone",
  "pack_shadow_dragon",
  "pack_pink_bunny",
];

export const GLB_BACKPACK_IDS = [
  "pack_electrify_bunny",
];

/**
 * Builds 5 genuinely distinct 3D backpack shapes facing outward toward -Z,
 * with the flat spine mount seated at z = 0 (aligned with mochila_militar.glb).
 */
export function buildCustomBackpackMesh(backpackId, isSoftwareGl = false) {
  const root = new THREE.Group();
  root.name = "custom_pack_" + backpackId;
  root.userData.isCustomPack = true;

  const std = (color, rough = 0.34, metal = 0.72, emissive = 0x000000, emInt = 0) =>
    new THREE.MeshStandardMaterial({ color, roughness: rough, metalness: metal, emissive, emissiveIntensity: emInt });
  const basic = (color, opacity = 0.92) =>
    new THREE.MeshBasicMaterial({ color, transparent: opacity < 1, opacity, side: THREE.DoubleSide });

  const add = (parent, geo, mat, x, y, z, rx = 0, ry = 0, rz = 0) => {
    const m = new THREE.Mesh(geo, mat);
    m.position.set(x, y, z);
    m.rotation.set(rx, ry, rz);
    m.castShadow = !isSoftwareGl;
    m.receiveShadow = true;
    parent.add(m);
    return m;
  };

  if (backpackId === "pack_cyber_jetpack") {
    const hull = std(0x111827, 0.28, 0.85);
    const steel = std(0x334155, 0.35, 0.78);
    const cyan = std(0x22d3ee, 0.16, 0.4, 0x06b6d4, 1.35);
    const glow = basic(0x67e8f9, 0.9);

    // Core spine chassis
    add(root, new THREE.BoxGeometry(0.28, 0.34, 0.11), hull, 0, 0.02, -0.06);
    add(root, new THREE.BoxGeometry(0.18, 0.24, 0.08), steel, 0, 0.04, -0.12);
    // Glowing central reactor ring
    const ring = add(root, new THREE.TorusGeometry(0.068, 0.015, 8, 20), cyan, 0, 0.04, -0.165);
    add(root, new THREE.SphereGeometry(0.042, 12, 12), glow, 0, 0.04, -0.155);
    ring.userData.animPulse = true;

    // Twin angled turbine thruster pods
    [-1, 1].forEach((s) => {
      const pod = new THREE.Group();
      pod.position.set(s * 0.175, 0.01, -0.11);
      pod.rotation.set(0.18, 0, s * -0.16);
      root.add(pod);
      add(pod, new THREE.CylinderGeometry(0.062, 0.072, 0.36, 12), hull, 0, 0, 0);
      add(pod, new THREE.CylinderGeometry(0.07, 0.07, 0.05, 12), cyan, 0, 0.11, 0);
      add(pod, new THREE.CylinderGeometry(0.078, 0.056, 0.08, 12), steel, 0, -0.19, 0);
      // Side stabilizer fin
      add(pod, new THREE.BoxGeometry(0.016, 0.18, 0.12), steel, s * 0.075, 0.04, -0.04, 0, 0, s * -0.2);
      // Glowing exhaust jet cone
      const flame = add(pod, new THREE.ConeGeometry(0.052, 0.18, 10), glow, 0, -0.30, 0, Math.PI, 0, 0);
      flame.userData.animPulse = true;
    });

    // Twin upper intake horns
    add(root, new THREE.BoxGeometry(0.055, 0.12, 0.08), steel, -0.14, 0.21, -0.09, -0.25, 0, -0.18);
    add(root, new THREE.BoxGeometry(0.055, 0.12, 0.08), steel, 0.14, 0.21, -0.09, -0.25, 0, 0.18);
  } else if (backpackId === "pack_dragon_wings") {
    const obsidian = std(0x18121e, 0.34, 0.68);
    const crimson = std(0xdc2626, 0.25, 0.45, 0xef4444, 0.95);
    const ember = basic(0xf97316, 0.92);

    // Armored dorsal spine core
    add(root, new THREE.BoxGeometry(0.14, 0.34, 0.10), obsidian, 0, 0.02, -0.055);
    add(root, new THREE.OctahedronGeometry(0.075, 0), crimson, 0, 0.05, -0.11);
    const coreGlow = add(root, new THREE.OctahedronGeometry(0.042, 0), ember, 0, 0.05, -0.145);
    coreGlow.userData.animPulse = true;

    // Sculpted wing shape (positive X side; mirror for left)
    const wingShape = new THREE.Shape();
    wingShape.moveTo(0, 0.06);
    wingShape.lineTo(0.16, 0.28);
    wingShape.lineTo(0.46, 0.36);
    wingShape.lineTo(0.38, 0.12);
    wingShape.lineTo(0.52, 0.06);
    wingShape.lineTo(0.32, -0.06);
    wingShape.lineTo(0.38, -0.19);
    wingShape.lineTo(0.16, -0.12);
    wingShape.lineTo(0, -0.09);
    wingShape.closePath();
    const wingGeo = new THREE.ExtrudeGeometry(wingShape, { depth: 0.026, bevelEnabled: true, bevelSize: 0.008, bevelThickness: 0.008, bevelSegments: 1 });

    [-1, 1].forEach((s) => {
      const wingPivot = new THREE.Group();
      wingPivot.position.set(s * 0.05, 0.04, -0.085);
      wingPivot.rotation.set(0.08, s * 0.34, 0);
      wingPivot.userData.animFlap = s;
      root.add(wingPivot);

      const blade = new THREE.Mesh(wingGeo, obsidian);
      blade.scale.set(s, 1, 1);
      wingPivot.add(blade);

      // Glowing ember veins along wing ridges
      add(wingPivot, new THREE.BoxGeometry(0.42, 0.022, 0.042), crimson, s * 0.22, 0.22, 0.014, 0, 0, s * 0.44);
      add(wingPivot, new THREE.BoxGeometry(0.36, 0.018, 0.04), ember, s * 0.22, 0.04, 0.014, 0, 0, s * 0.05);
      add(wingPivot, new THREE.BoxGeometry(0.28, 0.016, 0.038), crimson, s * 0.19, -0.11, 0.014, 0, 0, s * -0.26);
    });
  } else if (backpackId === "pack_katana_shield") {
    const steel = std(0x1f2937, 0.3, 0.88);
    const gold = std(0xfacc15, 0.2, 0.92, 0xeab308, 0.42);
    const bladeMat = std(0xe2e8f0, 0.12, 0.96, 0x93c5fd, 0.38);
    const wrapRed = std(0xb91c1c, 0.58, 0.18);

    // Hexagonal armored samurai back shield
    const shield = add(root, new THREE.CylinderGeometry(0.21, 0.21, 0.065, 6), steel, 0, 0.01, -0.065, Math.PI / 2, Math.PI / 6, 0);
    shield.scale.set(1.0, 1.0, 1.24);
    add(root, new THREE.CylinderGeometry(0.15, 0.15, 0.075, 6), gold, 0, 0.01, -0.078, Math.PI / 2, Math.PI / 6, 0);
    add(root, new THREE.CylinderGeometry(0.105, 0.105, 0.085, 6), steel, 0, 0.01, -0.084, Math.PI / 2, Math.PI / 6, 0);
    add(root, new THREE.OctahedronGeometry(0.05, 0), gold, 0, 0.01, -0.13);

    // Twin crossed katanas (scabbard + exposed glowing edge + gold tsuba + red wrapped hilt)
    [-1, 1].forEach((s) => {
      const k = new THREE.Group();
      k.position.set(0, 0.04, -0.115 + s * 0.012);
      k.rotation.set(0, 0, s * 0.62);
      root.add(k);
      // Lower scabbard
      add(k, new THREE.BoxGeometry(0.032, 0.56, 0.022), steel, 0, -0.12, 0);
      // Glowing upper blade tip peeking down/side
      add(k, new THREE.BoxGeometry(0.024, 0.22, 0.014), bladeMat, 0, -0.44, 0);
      // Gold guard (tsuba)
      add(k, new THREE.BoxGeometry(0.095, 0.02, 0.052), gold, 0, 0.16, 0);
      // Wrapped katana handle rising over shoulders
      add(k, new THREE.BoxGeometry(0.032, 0.22, 0.032), wrapRed, 0, 0.28, 0);
      add(k, new THREE.BoxGeometry(0.038, 0.032, 0.038), gold, 0, 0.39, 0);
    });
  } else if (backpackId === "pack_crystal_core") {
    const iceDark = std(0x0c4a6e, 0.22, 0.72, 0x0284c7, 0.35);
    const crystal = std(0x38bdf8, 0.08, 0.32, 0x0ea5e9, 1.05);
    const diamond = std(0xe0f2fe, 0.06, 0.65, 0x67e8f9, 0.85);
    const ringMat = std(0x7dd3fc, 0.15, 0.85, 0x38bdf8, 1.2);

    // Compact obsidian cradle
    add(root, new THREE.CylinderGeometry(0.14, 0.10, 0.22, 6), iceDark, 0, -0.02, -0.065);

    // Floating central prism crystal core
    const core = add(root, new THREE.OctahedronGeometry(0.11, 0), diamond, 0, 0.05, -0.15);
    core.scale.set(0.85, 1.45, 0.85);
    core.userData.animPulse = true;

    // Spinning halo orbit ring
    const halo = add(root, new THREE.TorusGeometry(0.19, 0.012, 8, 24), ringMat, 0, 0.05, -0.15, 0.55, 0.25, 0);
    halo.userData.animSpin = true;

    // 6 radiating glacial crystal shards
    const shardDefs = [
      { x: 0, y: 0.24, z: -0.10, rx: -0.25, rz: 0, sy: 1.5, r: 0.055 },
      { x: -0.15, y: 0.14, z: -0.11, rx: -0.18, rz: 0.62, sy: 1.35, r: 0.048 },
      { x: 0.15, y: 0.14, z: -0.11, rx: -0.18, rz: -0.62, sy: 1.35, r: 0.048 },
      { x: -0.19, y: -0.02, z: -0.10, rx: -0.1, rz: 1.15, sy: 1.1, r: 0.042 },
      { x: 0.19, y: -0.02, z: -0.10, rx: -0.1, rz: -1.15, sy: 1.1, r: 0.042 },
      { x: 0, y: -0.18, z: -0.09, rx: 0.25, rz: Math.PI, sy: 0.95, r: 0.042 },
    ];
    shardDefs.forEach((s, idx) => {
      const m = add(root, new THREE.ConeGeometry(s.r, 0.20, 5), idx % 2 === 0 ? crystal : diamond, s.x, s.y, s.z, s.rx, 0, s.rz);
      m.scale.set(1, s.sy, 0.85);
    });
  } else if (backpackId === "pack_shadow_dragon") {
    // Mochila Dragão Sombrio — Charcoal matte armored winged dragon matching user artwork
    const scaleDark = std(0x272a2e, 0.42, 0.55);
    const scaleDeep = std(0x14171a, 0.52, 0.42);
    const bronze = std(0xa0644a, 0.46, 0.35);
    const hornBone = std(0xcfd4da, 0.32, 0.18);
    const eyeGold = basic(0xfacc15, 1.0);
    const fangWhite = std(0xf8fafc, 0.22, 0.08);
    const ridgeGray = std(0x646b73, 0.4, 0.5);

    // Tapered segmented dragon torso plates (7 stacked ridges)
    const segSpecs = [
      { y: 0.20, w: 0.14, h: 0.07, d: 0.10, z: -0.075 },
      { y: 0.14, w: 0.19, h: 0.075, d: 0.12, z: -0.082 },
      { y: 0.07, w: 0.24, h: 0.08, d: 0.13, z: -0.088 },
      { y: 0.00, w: 0.25, h: 0.08, d: 0.13, z: -0.088 },
      { y: -0.07, w: 0.22, h: 0.078, d: 0.12, z: -0.082 },
      { y: -0.14, w: 0.17, h: 0.072, d: 0.10, z: -0.072 },
      { y: -0.21, w: 0.11, h: 0.068, d: 0.08, z: -0.062 },
    ];
    segSpecs.forEach((sg, idx) => {
      const seg = add(root, new THREE.CylinderGeometry(sg.w * 0.48, sg.w * 0.52, sg.h, 7), idx % 2 === 0 ? scaleDark : scaleDeep, 0, sg.y, sg.z);
      seg.scale.set(1.08, 1, 0.72);
      // Dorsal spine ridge stripe
      add(root, new THREE.BoxGeometry(0.016, sg.h * 0.96, 0.025), ridgeGray, 0, sg.y, sg.z - sg.d * 0.36);
      // Bronze belly edge peeks on sides
      if (idx >= 2 && idx <= 5) {
        add(root, new THREE.BoxGeometry(0.032, sg.h * 0.85, 0.055), bronze, sg.w * 0.46, sg.y, sg.z + 0.02);
      }
    });
    // Tapered curled tail tip
    const tail = add(root, new THREE.ConeGeometry(0.055, 0.16, 6), scaleDark, 0.02, -0.30, -0.06, 0.18, 0, 2.75);
    tail.scale.set(1, 1, 0.75);

    // Turned dragon head looking right with horns, golden eye & white fangs
    const headPivot = new THREE.Group();
    headPivot.position.set(0.05, 0.27, -0.088);
    headPivot.rotation.set(0.05, -0.35, -0.08);
    root.add(headPivot);
    const skull = add(headPivot, new THREE.BoxGeometry(0.15, 0.105, 0.12), scaleDark, 0.01, 0.01, 0);
    skull.scale.set(1.05, 0.95, 0.92);
    // Snout
    add(headPivot, new THREE.BoxGeometry(0.12, 0.065, 0.095), scaleDark, 0.10, -0.012, 0.005);
    // Bronze lower jaw accent
    add(headPivot, new THREE.BoxGeometry(0.11, 0.028, 0.08), bronze, 0.04, -0.042, 0.01);
    // Glowing amber eyes
    add(headPivot, new THREE.BoxGeometry(0.034, 0.02, 0.018), eyeGold, 0.065, 0.018, -0.058, 0, 0, -0.18);
    // Bared white fangs
    for (let f = 0; f < 4; f++) {
      add(headPivot, new THREE.ConeGeometry(0.009, 0.026, 4), fangWhite, 0.075 + f * 0.021, -0.028, -0.042, Math.PI, 0, 0);
    }
    // Swept pale grey horns
    add(headPivot, new THREE.ConeGeometry(0.018, 0.135, 6), hornBone, -0.045, 0.095, -0.028, -0.45, 0, 0.55);
    add(headPivot, new THREE.ConeGeometry(0.015, 0.11, 6), hornBone, -0.02, 0.082, 0.032, 0.35, 0, 0.65);

    // Wide sculpted bat-like dragon wings with bone claws
    const wingShape = new THREE.Shape();
    wingShape.moveTo(0, 0.06);
    wingShape.lineTo(0.16, 0.18);
    wingShape.lineTo(0.38, 0.12);
    wingShape.lineTo(0.46, -0.08);
    wingShape.lineTo(0.38, -0.18);
    wingShape.lineTo(0.28, -0.06);
    wingShape.lineTo(0.20, -0.16);
    wingShape.lineTo(0.12, -0.08);
    wingShape.lineTo(0, -0.10);
    wingShape.closePath();
    const wingGeo = new THREE.ExtrudeGeometry(wingShape, { depth: 0.02, bevelEnabled: true, bevelSize: 0.005, bevelThickness: 0.005, bevelSegments: 1 });

    [-1, 1].forEach((s) => {
      const wp = new THREE.Group();
      wp.position.set(s * 0.07, 0.07, -0.105);
      wp.rotation.set(0.06, s * 0.24, 0);
      wp.userData.animFlap = s;
      root.add(wp);
      const blade = new THREE.Mesh(wingGeo, scaleDark);
      blade.scale.set(s, 1, 1);
      wp.add(blade);
      // Darker recessed membrane panels + bone claws
      add(wp, new THREE.BoxGeometry(0.22, 0.018, 0.03), ridgeGray, s * 0.12, 0.12, 0.01, 0, 0, s * 0.35);
      add(wp, new THREE.BoxGeometry(0.26, 0.015, 0.028), ridgeGray, s * 0.24, 0.02, 0.01, 0, 0, s * -0.52);
      // Pale bone claw spikes on wing tips
      add(wp, new THREE.ConeGeometry(0.019, 0.07, 5), hornBone, s * 0.17, 0.19, 0.012, 0, 0, s * 0.35);
      add(wp, new THREE.ConeGeometry(0.016, 0.06, 5), hornBone, s * 0.45, -0.09, 0.012, 0, 0, s * -2.2);
      add(wp, new THREE.ConeGeometry(0.014, 0.055, 5), hornBone, s * 0.38, -0.18, 0.012, 0, 0, s * -2.6);
      add(wp, new THREE.ConeGeometry(0.013, 0.05, 5), hornBone, s * 0.20, -0.16, 0.012, 0, 0, s * 2.8);
    });
  } else if (backpackId === "pack_pink_bunny") {
    // Mochila Coelhinha Retalho — Plush hot-pink stitched bunny matching user artwork
    const pink = std(0xff52c8, 0.78, 0.04);
    const pinkLight = std(0xffa8e2, 0.82, 0.02);
    const pinkInner = std(0xb92b8b, 0.84, 0.02);
    const bowRed = std(0xef233c, 0.55, 0.08);
    const patchGrey = std(0xa1a1aa, 0.72, 0.05);
    const buttonDark = std(0x3f3f46, 0.35, 0.25);
    const stitchWhite = basic(0xfdf2f8, 0.95);
    const heartRed = basic(0xe11d48, 1.0);

    // Wide plush bunny head (main upper cushion)
    const head = add(root, new THREE.SphereGeometry(0.185, 16, 12), pink, 0, 0.11, -0.105);
    head.scale.set(1.26, 0.84, 0.62);

    // Upright LEFT ear (viewer's left looking at back = -X)
    const leftEar = new THREE.Group();
    leftEar.position.set(-0.10, 0.25, -0.105);
    leftEar.rotation.set(-0.08, 0, 0.28);
    root.add(leftEar);
    const lOuter = add(leftEar, new THREE.SphereGeometry(0.068, 10, 12), pink, 0, 0.14, 0);
    lOuter.scale.set(0.82, 2.35, 0.42);
    const lInner = add(leftEar, new THREE.SphereGeometry(0.042, 8, 10), pinkInner, 0, 0.135, -0.024);
    lInner.scale.set(0.75, 2.15, 0.24);

    // Floppy RIGHT ear bent down with tiny red heart emblem
    const rightEar = new THREE.Group();
    rightEar.position.set(0.11, 0.24, -0.105);
    rightEar.rotation.set(-0.06, 0, -0.24);
    root.add(rightEar);
    const rBase = add(rightEar, new THREE.SphereGeometry(0.058, 10, 10), pink, 0, 0.09, 0);
    rBase.scale.set(0.82, 1.55, 0.42);
    const rFold = new THREE.Group();
    rFold.position.set(0.07, 0.15, -0.01);
    rFold.rotation.set(0, 0, -2.55);
    rightEar.add(rFold);
    const rTip = add(rFold, new THREE.SphereGeometry(0.054, 10, 10), pink, 0, 0.105, 0);
    rTip.scale.set(0.82, 2.0, 0.42);
    // Tiny red heart charm on floppy ear tip
    add(rFold, new THREE.SphereGeometry(0.014, 6, 6), heartRed, -0.008, 0.165, -0.028);
    add(rFold, new THREE.SphereGeometry(0.014, 6, 6), heartRed, 0.008, 0.165, -0.028);
    add(rFold, new THREE.ConeGeometry(0.02, 0.026, 4), heartRed, 0, 0.148, -0.028, 0, 0, Math.PI);

    // Grey stitched patch on left forehead
    add(root, new THREE.BoxGeometry(0.078, 0.062, 0.02), patchGrey, -0.125, 0.175, -0.195, 0.15, 0.25, 0.35);
    // Diagonal white stitches across face
    for (let st = 0; st < 5; st++) {
      add(root, new THREE.BoxGeometry(0.032, 0.008, 0.012), stitchWhite, -0.01 + st * 0.038, 0.215 - st * 0.036, -0.215 + st * 0.01, 0, 0, -0.78);
    }
    // Two dark grey vertical slit button eyes
    add(root, new THREE.BoxGeometry(0.022, 0.064, 0.022), buttonDark, -0.09, 0.115, -0.218);
    add(root, new THREE.BoxGeometry(0.022, 0.064, 0.022), buttonDark, 0.09, 0.115, -0.218);
    // Tiny black stitched nose
    add(root, new THREE.BoxGeometry(0.03, 0.015, 0.015), buttonDark, 0, 0.052, -0.222);

    // Bright red plush bow tie under chin
    const bow = new THREE.Group();
    bow.position.set(0, -0.025, -0.165);
    root.add(bow);
    add(bow, new THREE.BoxGeometry(0.048, 0.042, 0.034), bowRed, 0, 0, 0);
    const bL = add(bow, new THREE.ConeGeometry(0.044, 0.088, 6), bowRed, -0.056, 0, 0, 0, 0, -Math.PI / 2);
    bL.scale.set(1, 1, 0.55);
    const bR = add(bow, new THREE.ConeGeometry(0.044, 0.088, 6), bowRed, 0.056, 0, 0, 0, 0, Math.PI / 2);
    bR.scale.set(1, 1, 0.55);

    // Rounded plush bunny body + light belly + zigzag stitch
    const bodyP = add(root, new THREE.SphereGeometry(0.115, 14, 10), pink, 0, -0.125, -0.095);
    bodyP.scale.set(1.0, 1.18, 0.65);
    const belly = add(root, new THREE.SphereGeometry(0.072, 10, 10), pinkLight, 0, -0.14, -0.158);
    belly.scale.set(0.88, 1.05, 0.32);
    for (let z = 0; z < 4; z++) {
      add(root, new THREE.BoxGeometry(0.026, 0.007, 0.012), stitchWhite, -0.018 + (z % 2) * 0.018, -0.095 - z * 0.022, -0.175, 0, 0, z % 2 === 0 ? 0.55 : -0.55);
    }

    // Dangling plush arms & legs
    [-1, 1].forEach((s) => {
      const arm = add(root, new THREE.SphereGeometry(0.04, 8, 8), pink, s * 0.115, -0.11, -0.10, 0, 0, s * -0.25);
      arm.scale.set(0.75, 1.95, 0.68);
      const leg = add(root, new THREE.SphereGeometry(0.042, 8, 8), pink, s * 0.056, -0.25, -0.095);
      leg.scale.set(0.82, 1.38, 0.72);
    });
  } else {
    // pack_solar_drone — Sleek White/Gold Aerospace Drone Pack
    const white = std(0xf1f5f9, 0.26, 0.48);
    const dark = std(0x1e293b, 0.4, 0.72);
    const gold = std(0xf59e0b, 0.22, 0.88, 0xfbbf24, 0.55);
    const amber = basic(0xfde047, 0.95);

    // Rounded aerodynamic carapace
    const shell = add(root, new THREE.SphereGeometry(0.16, 12, 10), white, 0, 0.03, -0.08);
    shell.scale.set(1.05, 1.25, 0.52);
    // Glowing solar energy dish
    add(root, new THREE.CylinderGeometry(0.082, 0.092, 0.035, 16), dark, 0, 0.04, -0.155, Math.PI / 2, 0, 0);
    const dish = add(root, new THREE.CylinderGeometry(0.06, 0.06, 0.042, 16), gold, 0, 0.04, -0.158, Math.PI / 2, 0, 0);
    dish.userData.animPulse = true;
    add(root, new THREE.SphereGeometry(0.025, 8, 8), amber, 0, 0.04, -0.18);

    // 4 folded quad-rotor drone arms + spinning rotor blades
    const armDefs = [
      { sx: -1, sy: 1, y: 0.16, rotZ: -0.58 },
      { sx: 1, sy: 1, y: 0.16, rotZ: 0.58 },
      { sx: -1, sy: -1, y: -0.10, rotZ: 0.65 },
      { sx: 1, sy: -1, y: -0.10, rotZ: -0.65 },
    ];
    armDefs.forEach((a) => {
      add(root, new THREE.BoxGeometry(0.24, 0.028, 0.034), dark, a.sx * 0.18, a.y, -0.11, 0, 0, a.rotZ);
      const podX = a.sx * 0.28;
      const podY = a.y + a.sy * 0.08;
      add(root, new THREE.CylinderGeometry(0.046, 0.042, 0.028, 12), white, podX, podY, -0.125, Math.PI / 2, 0, 0);
      add(root, new THREE.TorusGeometry(0.056, 0.008, 6, 16), gold, podX, podY, -0.135);
      const rotor = add(root, new THREE.BoxGeometry(0.095, 0.014, 0.008), amber, podX, podY, -0.145);
      rotor.userData.animSpin = true;
    });
  }

  return root;
}

let backpackPromise = null;
export function loadBackpackTemplate(isSoftwareGl = false) {
  if (backpackPromise) return backpackPromise.then((g) => (g ? g.clone(true) : null));
  const maxTexDim = isSoftwareGl ? 512 : 1024;
  backpackPromise = new Promise((resolve) => {
    loadClampedGlbModel("./models/mochila_militar.glb", {
      maxTexDim,
      castShadow: !isSoftwareGl,
      receiveShadow: true,
      frustumCulled: false,
      doubleSide: true,
      disableLights: true,
      cacheKey: "mochila_raw_" + maxTexDim,
    }).then((raw) => {
      if (!raw || raw.children.length === 0) {
        backpackPromise = null;
        resolve(null);
        return;
      }
      try {
        raw.updateMatrixWorld(true);
        const box = new THREE.Box3().setFromObject(raw);
        const size = new THREE.Vector3();
        box.getSize(size);
        const targetH = 0.44;
        const scale = Number.isFinite(size.y) && size.y > 0.01 ? targetH / size.y : 1.0;
        // Keep natural bag thickness & tuck shoulder straps slightly so they hug human torsos cleanly
        raw.scale.set(scale, scale, scale * 0.90);
        raw.updateMatrixWorld(true);
        const sb = new THREE.Box3().setFromObject(raw);
        const sc = new THREE.Vector3();
        sb.getCenter(sc);
        // mochila_militar.glb has solid bag on minZ..0 and hollow shoulder strap loops on 0..maxZ (35.2% split).
        // Seating that inner spine wall at z=0 places the bag flush on the back while straps wrap over the shoulders!
        const innerPadZ = sb.min.z + (sb.max.z - sb.min.z) * 0.352;
        raw.position.set(-sc.x, -sc.y, -innerPadZ);
        const holder = new THREE.Group();
        holder.name = "mochila_militar_normalized";
        enhanceModelQuality(raw, { roughness: 0.52, metalness: 0.14, envMapIntensity: 1.15, doubleSide: true });
        holder.add(raw);
        resolve(holder);
      } catch (err) {
        backpackPromise = null;
        reportGlbError("Erro ao preparar mochila_militar.glb: " + ((err && err.message) || err));
        resolve(null);
      }
    });
  });
  return backpackPromise.then((g) => (g ? g.clone(true) : null));
}

let bunnyBackpackPromise = null;
export function loadElectrifyBunnyBackpackTemplate(isSoftwareGl = false) {
  if (bunnyBackpackPromise) return bunnyBackpackPromise.then((g) => (g ? g.clone(true) : null));
  const maxTexDim = isSoftwareGl ? 512 : 1024;
  bunnyBackpackPromise = new Promise((resolve) => {
    loadClampedGlbModel("./models/electrify_bunny_free_fire_backpack.glb", {
      maxTexDim,
      castShadow: !isSoftwareGl,
      receiveShadow: true,
      frustumCulled: false,
      doubleSide: true,
      disableLights: true,
      cacheKey: "electrify_bunny_raw_" + maxTexDim,
    }).then((raw) => {
      if (!raw || raw.children.length === 0) {
        bunnyBackpackPromise = null;
        resolve(null);
        return;
      }
      try {
        raw.updateMatrixWorld(true);
        const box = new THREE.Box3().setFromObject(raw);
        const size = new THREE.Vector3();
        box.getSize(size);
        const targetH = 0.48;
        const scale = Number.isFinite(size.y) && size.y > 0.01 ? targetH / size.y : 1.0;
        raw.scale.setScalar(scale);
        raw.updateMatrixWorld(true);
        const sb = new THREE.Box3().setFromObject(raw);
        const sc = new THREE.Vector3();
        sb.getCenter(sc);
        // Seat the front/inner spine face flush at z=0 so it hugs every character's back
        raw.position.set(-sc.x, -sc.y, -sb.max.z);
        const holder = new THREE.Group();
        holder.name = "electrify_bunny_backpack_normalized";
        enhanceModelQuality(raw, { roughness: 0.46, metalness: 0.18, envMapIntensity: 1.2, doubleSide: true });
        holder.add(raw);
        resolve(holder);
      } catch (err) {
        bunnyBackpackPromise = null;
        reportGlbError("Erro ao preparar electrify_bunny_free_fire_backpack.glb: " + ((err && err.message) || err));
        resolve(null);
      }
    });
  });
  return bunnyBackpackPromise.then((g) => (g ? g.clone(true) : null));
}

// NOTE: j.b_chimpanski.glb is NOT present in assets/models/.
// We gracefully resolve loadChimpanskiTemplate to null without emitting a broken 404/error banner,
// and normalizeCharId() maps legacy "chimpanski" profiles to the real bundled chisel_dream.glb character.
let chimpanskiLoaded = false;
let chimpanskiData = null;
let activeChimpanskiRig = null;

export function loadChimpanskiTemplate(_isSoftwareGl = false) {
  return Promise.resolve(null);
}

// ---- New GitHub Free Fire GLB Templates (Clamped textures + exact grounding) ----
function createNormalizedGlbLoader(path, opts = {}) {
  let promise = null;
  return function load(isSoftwareGl = false) {
    if (promise) return promise.then((g) => (g ? g.clone(true) : null));
    const maxTexDim = isSoftwareGl ? (opts.swTexDim || 256) : (opts.hwTexDim || 512);
    promise = loadClampedGlbModel(path, {
      maxTexDim,
      castShadow: !isSoftwareGl && !!opts.castShadow,
      receiveShadow: true,
      frustumCulled: opts.frustumCulled !== false,
      doubleSide: opts.doubleSide !== false,
      disableLights: true,
      cacheKey: `${path}_norm_${maxTexDim}`,
    }).then((raw) => {
      if (!raw || raw.children.length === 0) {
        promise = null;
        return null;
      }
      try {
        raw.updateMatrixWorld(true);
        const box = new THREE.Box3().setFromObject(raw);
        const size = new THREE.Vector3();
        box.getSize(size);
        let scale = 1.0;
        if (opts.targetHeight && Number.isFinite(size.y) && size.y > 0.01) {
          scale = opts.targetHeight / size.y;
        } else if (opts.targetWidth && Number.isFinite(size.x) && size.x > 0.01) {
          scale = opts.targetWidth / Math.max(size.x, size.z);
        } else if (opts.maxSpan) {
          const maxDim = Math.max(size.x, size.y, size.z);
          if (Number.isFinite(maxDim) && maxDim > 0.01) scale = opts.maxSpan / maxDim;
        }
        raw.scale.setScalar(scale);
        raw.updateMatrixWorld(true);
        const sb = new THREE.Box3().setFromObject(raw);
        const sc = new THREE.Vector3();
        sb.getCenter(sc);
        const yOff = opts.centerY ? -sc.y : (Number.isFinite(sb.min.y) ? -sb.min.y : 0);
        raw.position.set(-sc.x, yOff, -sc.z);
        const holder = new THREE.Group();
        holder.name = opts.name || "glb_normalized";
        holder.add(raw);
        return holder;
      } catch (err) {
        reportGlbError(`Erro ao normalizar ${path}: ${(err && err.message) || err}`);
        return null;
      }
    });
    return promise.then((g) => (g ? g.clone(true) : null));
  };
}

export const loadBonebruiserTemplate = createNormalizedGlbLoader(
  "./models/bonebruiser_scorch_bundle_free_fire.glb",
  { targetHeight: 1.76, swTexDim: 256, hwTexDim: 512, castShadow: true, frustumCulled: false, doubleSide: true, name: "bonebruiser_normalized" }
);

export const loadDefiersAnthemTemplate = createNormalizedGlbLoader(
  "./models/defiers_anthem_bundle__free_fire.glb",
  { targetHeight: 1.76, swTexDim: 256, hwTexDim: 512, castShadow: true, frustumCulled: false, doubleSide: true, name: "defiers_anthem_normalized" }
);

let _stevePromise = null;
let _ramChutePromise = null;
let _chickenPetPromise = null;

function loadRamAirParachuteTemplate() {
  if (_ramChutePromise) return _ramChutePromise.then((g) => (g ? g.clone(true) : null));
  _ramChutePromise = new Promise((resolve) => {
    gltfLoader.load(
      "./models/ram-air-skydiving-parachute.glb",
      (gltf) => {
        try {
          const wrap = new THREE.Group();
          const inner = gltf.scene;
          inner.updateMatrixWorld(true);
          const b = new THREE.Box3().setFromObject(inner);
          const sz = new THREE.Vector3();
          const ctr = new THREE.Vector3();
          b.getSize(sz);
          b.getCenter(ctr);
          const sx = Math.max(sz.x, 0.01);
          const sy = Math.max(sz.y, 0.01);
          const szLen = Math.max(sz.z, 0.01);
          const sc = 4.35 / Math.max(sz.x, sz.z, 0.01);
          inner.scale.setScalar(sc);
          // Align bottom harness risers right onto local pivot (0, -0.04, 0) at operator shoulders
          inner.position.set(-ctr.x * sc, -b.min.y * sc - 0.04, -ctr.z * sc);
          const seenImages = new Map();
          const maxTexDim = globalSoftwareGl ? 512 : 1024;
          inner.traverse((c) => {
            if (c.isMesh) {
              c.castShadow = false;
              c.receiveShadow = true;
              c.frustumCulled = false;
              if (c.material) {
                // Clone per operator/preview so canopy tints stay independent (handle single or array materials)
                const srcMats = Array.isArray(c.material) ? c.material : [c.material];
                const clonedMats = srcMats.map((mat) => {
                  if (!mat) return mat;
                  const cm = mat.clone();
                  TEXTURE_SLOTS.forEach((slot) => {
                    if (cm[slot]) clampTextureInPlace(cm[slot], maxTexDim, seenImages);
                  });
                  return cm;
                });
                c.material = Array.isArray(c.material) ? clonedMats : clonedMats[0];
              }
            }
          });
          // ram-air-skydiving-parachute.glb exports metallic=1.0 & roughness=1.0 (dark dead metal).
          // Tune to crisp ripstop nylon fabric so sky lighting and canopy colors read accurately.
          enhanceModelQuality(inner, {
            metalness: 0.08,
            roughness: 0.62,
            envMapIntensity: 1.05,
            doubleSide: true,
          });
          wrap.add(inner);
          resolve(wrap);
        } catch (_) {
          _ramChutePromise = null;
          resolve(null);
        }
      },
      undefined,
      () => {
        _ramChutePromise = null;
        resolve(null);
      }
    );
  });
  return _ramChutePromise.then((g) => (g ? g.clone(true) : null));
}

let _simpleChutePromise = null;
export function loadSimpleParachuteTemplate() {
  if (_simpleChutePromise) return _simpleChutePromise.then((g) => (g ? g.clone(true) : null));
  const maxTexDim = globalSoftwareGl ? 512 : 1024;
  _simpleChutePromise = loadClampedGlbModel("./models/parachute_simple.glb", {
    maxTexDim,
    castShadow: false,
    receiveShadow: true,
    frustumCulled: false,
    doubleSide: true,
    cacheKey: "parachute_simple_" + maxTexDim,
  }).then((raw) => {
    if (!raw || raw.children.length === 0) {
      _simpleChutePromise = null;
      return null;
    }
    try {
      raw.updateMatrixWorld(true);
      const b = new THREE.Box3().setFromObject(raw);
      const sz = new THREE.Vector3();
      const ctr = new THREE.Vector3();
      b.getSize(sz);
      b.getCenter(ctr);
      const sc = 4.2 / Math.max(sz.x, sz.z, 0.01);
      raw.scale.setScalar(sc);
      raw.position.set(-ctr.x * sc, -b.min.y * sc - 0.04, -ctr.z * sc);
      raw.traverse((c) => {
        if (c.isMesh && c.material) {
          c.material = Array.isArray(c.material)
            ? c.material.map((m) => (m ? m.clone() : m))
            : c.material.clone();
        }
      });
      enhanceModelQuality(raw, {
        metalness: 0.06,
        roughness: 0.64,
        envMapIntensity: 1.05,
        doubleSide: true,
      });
      const wrap = new THREE.Group();
      wrap.add(raw);
      return wrap;
    } catch (_) {
      _simpleChutePromise = null;
      return null;
    }
  });
  return _simpleChutePromise.then((g) => (g ? g.clone(true) : null));
}

const _animatedGlbCache = new Map();
function loadAnimatedGlbAsset(path, opts = {}) {
  const maxTexDim = opts.maxTexDim || (globalSoftwareGl ? 128 : 256);
  const targetHeight = opts.targetHeight || 1.76;
  const stripMeshes = !!opts.stripMeshes;
  const cacheKey = `${path}@anim@${stripMeshes ? "skel" : maxTexDim}`;
  if (_animatedGlbCache.has(cacheKey)) {
    return _animatedGlbCache.get(cacheKey);
  }
  const p = new Promise((resolve) => {
    gltfLoader.load(
      path,
      (gltf) => {
        try {
          const root = gltf.scene;
          const seenImages = new Map();
          root.traverse((child) => {
            if (child.isLight) {
              child.intensity = 0;
              child.visible = false;
              return;
            }
            if (!child.isMesh) return;
            if (stripMeshes) {
              child.visible = false;
              return;
            }
            child.castShadow = !globalSoftwareGl && !!opts.castShadow;
            child.receiveShadow = true;
            child.frustumCulled = false;
            const mats = Array.isArray(child.material) ? child.material : [child.material];
            mats.forEach((mat) => {
              if (!mat) return;
              TEXTURE_SLOTS.forEach((slot) => {
                if (mat[slot]) clampTextureInPlace(mat[slot], maxTexDim, seenImages);
              });
              // Fix Sketchfab GLBs that export dark dead-metal materials without an environment map
              if (mat.map && "colorSpace" in mat.map) mat.map.colorSpace = THREE.SRGBColorSpace;
              if (mat.emissiveMap && "colorSpace" in mat.emissiveMap) mat.emissiveMap.colorSpace = THREE.SRGBColorSpace;
              if (typeof mat.metalness === "number" && mat.metalness > 0.65 && typeof mat.roughness === "number" && mat.roughness > 0.72) {
                mat.metalness = 0.25;
                mat.roughness = 0.56;
              }
              if (typeof mat.roughness === "number" && mat.roughness > 0.88) mat.roughness = 0.72;
              if ("envMapIntensity" in mat) mat.envMapIntensity = 1.15;
              mat.side = THREE.DoubleSide;
              mat.needsUpdate = true;
            });
          });
          root.updateMatrixWorld(true);
          let sc = 1.0;
          if (!stripMeshes) {
            const b = new THREE.Box3().setFromObject(root);
            const sz = new THREE.Vector3();
            b.getSize(sz);
            sc = Number.isFinite(sz.y) && sz.y > 0.01 ? targetHeight / sz.y : 1.0;
            root.scale.setScalar(sc);
            root.updateMatrixWorld(true);
            const sb = new THREE.Box3().setFromObject(root);
            const sctr = new THREE.Vector3();
            sb.getCenter(sctr);
            root.position.set(-sctr.x, Number.isFinite(sb.min.y) ? -sb.min.y : 0, -sctr.z);
          } else {
            // Compute skeleton height purely from bone positions (no mesh textures touched)
            let minY = Infinity, maxY = -Infinity;
            const wp = new THREE.Vector3();
            root.traverse((n) => {
              if (n.isBone || /hips|pelvis|head|foot|ankle|toe/i.test(n.name || "")) {
                n.getWorldPosition(wp);
                if (Number.isFinite(wp.y)) {
                  if (wp.y < minY) minY = wp.y;
                  if (wp.y > maxY) maxY = wp.y;
                }
              }
            });
            const rawH = (Number.isFinite(maxY - minY) && maxY - minY > 0.01) ? (maxY - minY) : 1.76;
            sc = targetHeight / rawH;
            root.scale.setScalar(sc);
            root.updateMatrixWorld(true);
          }
          resolve({ scene: root, animations: gltf.animations || [] });
        } catch (err) {
          _animatedGlbCache.delete(cacheKey);
          reportGlbError(`Erro ao carregar animado ${path}: ${(err && err.message) || err}`);
          resolve(null);
        }
      },
      undefined,
      (err) => {
        _animatedGlbCache.delete(cacheKey);
        reportGlbError(`Falha ao carregar ${path}: ${(err && err.message) || err}`);
        resolve(null);
      }
    );
  });
  _animatedGlbCache.set(cacheKey, p);
  return p;
}

function loadFuturisticSoldierAsset() {
  return loadAnimatedGlbAsset("./models/futuristic_soldier_lowpoly.glb", {
    targetHeight: 1.76,
    maxTexDim: globalSoftwareGl ? 128 : 256,
    castShadow: true,
  });
}

function loadSplatterellaAsset() {
  return loadAnimatedGlbAsset("./models/fortnite_splatterella_with_criss_cross_emote.glb", {
    targetHeight: 1.74,
    maxTexDim: globalSoftwareGl ? 128 : 256,
    castShadow: true,
  });
}

// === Real GLB Animation Library (ONLY user-provided GitHub GLBs — NO invented emotes/FX) ===
const REAL_EMOTE_GLB_FILES = {
  emote_aura: "./models/aura_free_fire_emote.glb",
  emote_boss_energy: "./models/boss_energy_emote_free_fire.glb",
  emote_funk_carnival: "./models/funk_canival_free_fire_emote.glb",
  emote_panther_move: "./models/phanter_move_emote_free_fire.glb",
  emote_criss_cross: "./models/fortnite_splatterella_with_criss_cross_emote.glb",
  emote_chicken: "./models/Acts_like_a_chicken.glb",
  emote_clap: "./models/Claps_the_hands.glb",
  emote_laugh: "./models/Laughs_out_loud.glb",
};

const REAL_ACTION_GLB_FILES = {
  stand_fight: "./models/Stands_in_a_fighting_stance.glb",
  run_soldier: "./models/Runs_forward_like_a_soldier.glb",
  sprint_soldier: "./models/Sprints_forward_like_a_soldier.glb",
  aim_rifle: "./models/Aims_a_rifle.glb",
  shoot_rifle: "./models/Shoots_a_rifle.glb",
  death_fall: "./models/Death_-_fall_backwards.glb",
};

const CANONICAL_BONE_ORDER = [
  "hips", "spine", "spine1", "spine2", "neck", "head",
  "clavL", "upperArmL", "lowerArmL", "handL",
  "clavR", "upperArmR", "lowerArmR", "handR",
  "thighL", "calfL", "footL", "toeL",
  "thighR", "calfR", "footR", "toeR",
];

// Matches all 4 real skeleton conventions in the repo:
// 1) Mixamo (futuristic_soldier_lowpoly.glb)
// 2) Free Fire (aura/boss_energy/funk_canival/phanter_move GLBs)
// 3) Fortnite (splatterella / safety_first_steve GLBs)
// 4) UE Mannequin (Acts_like_a_chicken / Aims_a_rifle / Shoots_a_rifle / Runs / Sprints / Stands / Claps / Laughs / Death)
// Plus auto-rigged static GLBs (defiers_anthem / bonebruiser / chisel_dream / chisel_dream_beta)
const CANONICAL_BONE_REGEXES = {
  hips: /^(mixamorig:?Hips|bone_Hips|pelvis)(_\d+)?$/i,
  spine: /^(mixamorig:?Spine|bone_Spine|spine_01)(_\d+)?$/i,
  spine1: /^(mixamorig:?Spine1|bone_Spine1|spine_02)(_\d+)?$/i,
  spine2: /^(mixamorig:?Spine2|spine_03|spine_04|spine_05)(_\d+)?$/i,
  neck: /^(mixamorig:?Neck|bone_Neck|neck_01)(_\d+)?$/i,
  head: /^(mixamorig:?Head|bone_Head|head)(_\d+)?$/i,
  clavL: /^(mixamorig:?LeftShoulder|bone_LeftClav|clavicle_l)(_\d+)?$/i,
  upperArmL: /^(mixamorig:?LeftArm|bone_LeftArm|upperarm_l)(_\d+)?$/i,
  lowerArmL: /^(mixamorig:?LeftForeArm|bone_LeftForeArm|lowerarm_l)(_\d+)?$/i,
  handL: /^(mixamorig:?LeftHand|bone_LeftHand|hand_l)(_\d+)?$/i,
  clavR: /^(mixamorig:?RightShoulder|bone_RightClav|clavicle_r)(_\d+)?$/i,
  upperArmR: /^(mixamorig:?RightArm|bone_RightArm|upperarm_r)(_\d+)?$/i,
  lowerArmR: /^(mixamorig:?RightForeArm|bone_RightForeArm|lowerarm_r)(_\d+)?$/i,
  handR: /^(mixamorig:?RightHand|bone_RightHand|hand_r)(_\d+)?$/i,
  thighL: /^(mixamorig:?LeftUpLeg|bone_LeftLegUpper|thigh_l)(_\d+)?$/i,
  calfL: /^(mixamorig:?LeftLeg|bone_LeftLeg|calf_l)(_\d+)?$/i,
  footL: /^(mixamorig:?LeftFoot|bone_LeftAnkle|foot_l)(_\d+)?$/i,
  toeL: /^(mixamorig:?LeftToeBase|bone_LeftToe|ball_l)(_\d+)?$/i,
  thighR: /^(mixamorig:?RightUpLeg|bone_RightLegUpper|thigh_r)(_\d+)?$/i,
  calfR: /^(mixamorig:?RightLeg|bone_RightLeg|calf_r)(_\d+)?$/i,
  footR: /^(mixamorig:?RightFoot|bone_RightAnkle|foot_r)(_\d+)?$/i,
  toeR: /^(mixamorig:?RightToeBase|bone_RightToe|ball_r)(_\d+)?$/i,
};

function findCanonicalBones(root) {
  const found = {};
  root.traverse((n) => {
    const nm = n.name || "";
    if (!nm) return;
    if (/\.001|end|leaf|dummy|twist|deform|finger|index|middle|pinky|ring|thumb|weapon|backpack|attach|helper|col|volume|top_end|dyn_|ik_|corrective/i.test(nm)) return;
    for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) {
      const key = CANONICAL_BONE_ORDER[i];
      if (!found[key] && CANONICAL_BONE_REGEXES[key].test(nm)) {
        found[key] = n;
        break;
      }
    }
  });
  return found;
}

const _Y_AXIS = new THREE.Vector3(0, 1, 0);
const _X_AXIS = new THREE.Vector3(1, 0, 0);
const _Z_AXIS = new THREE.Vector3(0, 0, 1);
const _retargetRootQInv = new THREE.Quaternion();
const _retargetLiveQ = new THREE.Quaternion();
const _retargetParentQ = new THREE.Quaternion();
const _retargetDesiredQ = new THREE.Quaternion();
const _retargetDeltaQ = new THREE.Quaternion();
const _retargetHipPos = new THREE.Vector3();
const _retargetHipDelta = new THREE.Vector3();
const _retargetVecA = new THREE.Vector3();
const _retargetVecB = new THREE.Vector3();
const _retargetEuler = new THREE.Euler(0, 0, 0, "XYZ");
const _retargetEulerQ = new THREE.Quaternion();
const _IDENTITY_Q = new THREE.Quaternion();

function captureCharSpaceBoneRest(bone, charRoot) {
  if (!bone) return null;
  charRoot.updateMatrixWorld(true);
  charRoot.getWorldQuaternion(_retargetRootQInv).invert();
  const restWorldQ = new THREE.Quaternion();
  bone.getWorldQuaternion(restWorldQ);
  const restCharQ = _retargetRootQInv.clone().multiply(restWorldQ);
  const restWorldPos = new THREE.Vector3();
  bone.getWorldPosition(restWorldPos);
  const restCharPos = charRoot.worldToLocal(restWorldPos.clone());
  return {
    bone,
    restLocalQ: bone.quaternion.clone(),
    restLocalPos: bone.position.clone(),
    restCharQ,
    restCharQInv: restCharQ.clone().invert(),
    restCharPos,
  };
}

function computeRigAlignment(bones) {
  let yawAlign = 0;
  const pL = bones.thighL ? bones.thighL.restCharPos : (bones.upperArmL ? bones.upperArmL.restCharPos : null);
  const pR = bones.thighR ? bones.thighR.restCharPos : (bones.upperArmR ? bones.upperArmR.restCharPos : null);
  if (pL && pR) {
    const dx = pL.x - pR.x;
    const dz = pL.z - pR.z;
    if (dx * dx + dz * dz > 1e-6) {
      yawAlign = Math.atan2(dz, dx);
    }
  }
  const alignQ = new THREE.Quaternion().setFromAxisAngle(_Y_AXIS, yawAlign);
  const alignQInv = alignQ.clone().invert();
  let minY = 0;
  ["footL", "footR", "toeL", "toeR"].forEach((fk) => {
    if (bones[fk] && bones[fk].restCharPos.y < minY) minY = bones[fk].restCharPos.y;
  });
  const rawHipY = bones.hips ? (bones.hips.restCharPos.y - minY) : 0.92;
  const hipHeight = THREE.MathUtils.clamp(Number.isFinite(rawHipY) && rawHipY > 0.2 ? rawHipY : 0.92, 0.35, 1.45);
  return { yawAlign, alignQ, alignQInv, hipHeight };
}

function captureCanonicalRigData(skelRoot, charRoot, isAutoRigged = false) {
  const raw = findCanonicalBones(skelRoot);
  const bones = {};
  const presentKeys = [];
  for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) {
    const k = CANONICAL_BONE_ORDER[i];
    if (raw[k]) {
      bones[k] = captureCharSpaceBoneRest(raw[k], charRoot);
      presentKeys.push(k);
    }
  }
  const align = computeRigAlignment(bones);
  return {
    bones,
    presentKeys,
    boneCount: presentKeys.length,
    hipHeight: align.hipHeight,
    yawAlign: align.yawAlign,
    alignQ: align.alignQ,
    alignQInv: align.alignQInv,
    isAutoRigged,
  };
}

function captureCanonicalRigRest(skelRoot, charRoot) {
  return captureCanonicalRigData(skelRoot, charRoot, false).bones;
}

function createBonePoseMap() {
  const m = {};
  for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) {
    m[CANONICAL_BONE_ORDER[i]] = new THREE.Quaternion();
  }
  return m;
}

function resetBonePoseMap(map) {
  for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) {
    map[CANONICAL_BONE_ORDER[i]].identity();
  }
}

// Smooth anatomical bone-weight auto-rigging for unrigged static Free Fire GLB bundles
// (defiers_anthem, bonebruiser, chisel_dream, chisel_dream_beta).
// Preserves 100% of original geometry, normals, UVs, textures, and materials while converting
// static meshes into real THREE.SkinnedMesh bound to a 20-bone THREE.Skeleton!
const AUTO_RIG_PROFILES = {
  defiers_anthem: {
    hipY: 0.45, waistY: 0.56, spine1Y: 0.65, spine2Y: 0.73, shoulderY: 0.795, neckY: 0.84, headY: 0.885,
    hipX: 0.052, kneeX: 0.056, ankleX: 0.058, kneeY: 0.255, ankleY: 0.055,
    clavX: 0.04, shoulderX: 0.112, elbowX: 0.132, handX: 0.145, elbowY: 0.635, handY: 0.485,
    armStartX: 0.106, armFullX: 0.138, armMinY: 0.44, armMaxY: 0.83,
  },
  bonebruiser: {
    hipY: 0.47, waistY: 0.56, spine1Y: 0.64, spine2Y: 0.71, shoulderY: 0.765, neckY: 0.815, headY: 0.865,
    hipX: 0.072, kneeX: 0.088, ankleX: 0.098, kneeY: 0.26, ankleY: 0.058,
    clavX: 0.055, shoulderX: 0.15, elbowX: 0.215, handX: 0.275, elbowY: 0.625, handY: 0.485,
    armStartX: 0.145, armFullX: 0.195, armMinY: 0.42, armMaxY: 0.81,
  },
  chisel_dream: {
    hipY: 0.47, waistY: 0.56, spine1Y: 0.645, spine2Y: 0.72, shoulderY: 0.78, neckY: 0.83, headY: 0.88,
    hipX: 0.068, kneeX: 0.078, ankleX: 0.082, kneeY: 0.255, ankleY: 0.055,
    clavX: 0.05, shoulderX: 0.142, elbowX: 0.228, handX: 0.305, elbowY: 0.65, handY: 0.515,
    armStartX: 0.138, armFullX: 0.188, armMinY: 0.45, armMaxY: 0.82,
  },
  chisel_dream_beta: {
    hipY: 0.47, waistY: 0.56, spine1Y: 0.645, spine2Y: 0.72, shoulderY: 0.78, neckY: 0.83, headY: 0.88,
    hipX: 0.062, kneeX: 0.068, ankleX: 0.072, kneeY: 0.255, ankleY: 0.055,
    clavX: 0.048, shoulderX: 0.135, elbowX: 0.205, handX: 0.265, elbowY: 0.635, handY: 0.49,
    armStartX: 0.132, armFullX: 0.182, armMinY: 0.43, armMaxY: 0.82,
  },
};

function _smooth01(edge0, edge1, x) {
  const t = Math.max(0, Math.min(1, (x - edge0) / Math.max(1e-5, edge1 - edge0)));
  return t * t * (3 - 2 * t);
}

function autoRigStaticHumanoid(holder, charId) {
  if (!holder) return null;
  // Isolate holder at identity origin so world position/yaw/scale NEVER corrupts bone rest frames or skin weights!
  const savedParent = holder.parent;
  const savedPos = holder.position.clone();
  const savedQuat = holder.quaternion.clone();
  const savedScale = holder.scale.clone();
  if (savedParent) savedParent.remove(holder);
  holder.position.set(0, 0, 0);
  holder.quaternion.identity();
  holder.scale.set(1, 1, 1);

  try {
  let alreadySkinned = false;
  const staticMeshes = [];
  holder.updateMatrixWorld(true);
  holder.traverse((obj) => {
    if (obj.isSkinnedMesh) alreadySkinned = true;
    else if (obj.isMesh && obj.geometry && obj.geometry.attributes.position) {
      staticMeshes.push(obj);
    }
  });
  if (alreadySkinned || staticMeshes.length === 0) return null;

  const box = new THREE.Box3().setFromObject(holder);
  const size = new THREE.Vector3();
  const center = new THREE.Vector3();
  box.getSize(size);
  box.getCenter(center);
  const h = Number.isFinite(size.y) && size.y > 0.4 ? size.y : 1.76;
  const minY = Number.isFinite(box.min.y) ? box.min.y : 0;
  const cx = Number.isFinite(center.x) ? center.x : 0;
  const cz = Number.isFinite(center.z) ? center.z : 0;
  const p = AUTO_RIG_PROFILES[charId] || AUTO_RIG_PROFILES.defiers_anthem;

  const makeBone = (name, parent, wx, wy, wz, pwx, pwy, pwz) => {
    const b = new THREE.Bone();
    b.name = name;
    b.position.set(wx - pwx, wy - pwy, wz - pwz);
    parent.add(b);
    return b;
  };

  const hipY = minY + h * p.hipY;
  const waistY = minY + h * p.waistY;
  const spine1Y = minY + h * p.spine1Y;
  const spine2Y = minY + h * p.spine2Y;
  const shY = minY + h * p.shoulderY;
  const neckY = minY + h * p.neckY;
  const headY = minY + h * p.headY;
  const kneeY = minY + h * p.kneeY;
  const ankleY = minY + h * p.ankleY;
  const elbowY = minY + h * p.elbowY;
  const handY = minY + h * p.handY;

  const hips = makeBone("pelvis", holder, cx, hipY, cz, 0, 0, 0);
  const spine = makeBone("spine_01", hips, cx, waistY, cz, cx, hipY, cz);
  const spine1 = makeBone("spine_02", spine, cx, spine1Y, cz, cx, waistY, cz);
  const spine2 = makeBone("spine_03", spine1, cx, spine2Y, cz, cx, spine1Y, cz);
  const neck = makeBone("neck_01", spine2, cx, neckY, cz, cx, spine2Y, cz);
  const head = makeBone("head", neck, cx, headY, cz, cx, neckY, cz);

  // Left = +X, Right = -X in right-handed +Z-forward space (matches all real GLBs in repo!)
  const clavL = makeBone("clavicle_l", spine2, cx + h * p.clavX, shY, cz, cx, spine2Y, cz);
  const upperArmL = makeBone("upperarm_l", clavL, cx + h * p.shoulderX, shY, cz, cx + h * p.clavX, shY, cz);
  const lowerArmL = makeBone("lowerarm_l", upperArmL, cx + h * p.elbowX, elbowY, cz, cx + h * p.shoulderX, shY, cz);
  const handL = makeBone("hand_l", lowerArmL, cx + h * p.handX, handY, cz, cx + h * p.elbowX, elbowY, cz);

  const clavR = makeBone("clavicle_r", spine2, cx - h * p.clavX, shY, cz, cx, spine2Y, cz);
  const upperArmR = makeBone("upperarm_r", clavR, cx - h * p.shoulderX, shY, cz, cx - h * p.clavX, shY, cz);
  const lowerArmR = makeBone("lowerarm_r", upperArmR, cx - h * p.elbowX, elbowY, cz, cx - h * p.shoulderX, shY, cz);
  const handR = makeBone("hand_r", lowerArmR, cx - h * p.handX, handY, cz, cx - h * p.elbowX, elbowY, cz);

  const thighL = makeBone("thigh_l", hips, cx + h * p.hipX, hipY, cz, cx, hipY, cz);
  const calfL = makeBone("calf_l", thighL, cx + h * p.kneeX, kneeY, cz, cx + h * p.hipX, hipY, cz);
  const footL = makeBone("foot_l", calfL, cx + h * p.ankleX, ankleY, cz, cx + h * p.kneeX, kneeY, cz);

  const thighR = makeBone("thigh_r", hips, cx - h * p.hipX, hipY, cz, cx, hipY, cz);
  const calfR = makeBone("calf_r", thighR, cx - h * p.kneeX, kneeY, cz, cx - h * p.hipX, hipY, cz);
  const footR = makeBone("foot_r", calfR, cx - h * p.ankleX, ankleY, cz, cx - h * p.kneeX, kneeY, cz);

  const bones = [
    hips, spine, spine1, spine2, neck, head,
    clavL, upperArmL, lowerArmL, handL,
    clavR, upperArmR, lowerArmR, handR,
    thighL, calfL, footL,
    thighR, calfR, footR,
  ];
  // Bone index table
  const IDX = {
    hips: 0, spine: 1, spine1: 2, spine2: 3, neck: 4, head: 5,
    clavL: 6, upperArmL: 7, lowerArmL: 8, handL: 9,
    clavR: 10, upperArmR: 11, lowerArmR: 12, handR: 13,
    thighL: 14, calfL: 15, footL: 16,
    thighR: 17, calfR: 18, footR: 19,
  };

  holder.updateMatrixWorld(true);
  const holderInv = holder.matrixWorld.clone().invert();
  const skeleton = new THREE.Skeleton(bones);
  const meshToHolder = new THREE.Matrix4();
  const v = new THREE.Vector3();

  // Compute vertex-space skin weights & replace each static mesh with a real SkinnedMesh
  for (let mIdx = 0; mIdx < staticMeshes.length; mIdx++) {
    const srcMesh = staticMeshes[mIdx];
    const parent = srcMesh.parent;
    if (!parent) continue;
    const geo = srcMesh.geometry.clone();
    const posAttr = geo.attributes.position;
    const vCount = posAttr.count;
    const skinIndices = new Uint16Array(vCount * 4);
    const skinWeights = new Float32Array(vCount * 4);

    meshToHolder.multiplyMatrices(holderInv, srcMesh.matrixWorld);

    for (let i = 0; i < vCount; i++) {
      v.set(posAttr.getX(i), posAttr.getY(i), posAttr.getZ(i)).applyMatrix4(meshToHolder);
      const ny = (v.y - minY) / h;
      const nx = (v.x - cx) / h;
      const ax = Math.abs(nx);

      let i0 = 0, i1 = 0, i2 = 0, i3 = 0;
      let w0 = 0, w1 = 0, w2 = 0, w3 = 0;

      const assign2 = (a, wa, b, wb) => {
        i0 = a; w0 = wa; i1 = b; w1 = wb;
      };
      const assign4 = (a, wa, b, wb, c, wc, d, wd) => {
        i0 = a; w0 = wa; i1 = b; w1 = wb; i2 = c; w2 = wc; i3 = d; w3 = wd;
      };

      if (ny >= p.neckY) {
        // Head & Neck
        const tH = _smooth01(p.neckY, p.headY - 0.015, ny);
        assign2(IDX.neck, 1 - tH, IDX.head, tH);
      } else if (ny < p.hipY + 0.025) {
        // Lower body (strict L/R leg separation across x = cx!)
        const isL = nx >= 0;
        const th = isL ? IDX.thighL : IDX.thighR;
        const cf = isL ? IDX.calfL : IDX.calfR;
        const ft = isL ? IDX.footL : IDX.footR;
        if (ny < p.ankleY + 0.03) {
          const tF = _smooth01(p.ankleY + 0.03, p.ankleY - 0.015, ny);
          assign2(cf, 1 - tF, ft, tF);
        } else if (ny < p.kneeY + 0.055) {
          const tK = _smooth01(p.kneeY - 0.05, p.kneeY + 0.055, ny);
          assign2(cf, 1 - tK, th, tK);
        } else {
          const tHip = _smooth01(p.hipY - 0.045, p.hipY + 0.035, ny);
          assign2(th, 1 - tHip, IDX.hips, tHip);
        }
      } else {
        // Upper body: smooth blend between torso spine chain and left/right arm chains
        let spA = IDX.hips, spB = IDX.spine, tS = 0;
        if (ny < p.waistY) {
          tS = _smooth01(p.hipY + 0.01, p.waistY, ny);
          spA = IDX.hips; spB = IDX.spine;
        } else if (ny < p.spine1Y) {
          tS = _smooth01(p.waistY, p.spine1Y, ny);
          spA = IDX.spine; spB = IDX.spine1;
        } else if (ny < p.spine2Y) {
          tS = _smooth01(p.spine1Y, p.spine2Y, ny);
          spA = IDX.spine1; spB = IDX.spine2;
        } else {
          tS = _smooth01(p.spine2Y, p.neckY, ny);
          spA = IDX.spine2; spB = IDX.neck;
        }
        const inArmBand = ny >= p.armMinY && ny <= p.armMaxY;
        const armMask = inArmBand
          ? _smooth01(p.armStartX, p.armFullX, ax) * (1 - _smooth01(p.armMaxY - 0.025, p.armMaxY + 0.01, ny))
          : 0;

        if (armMask > 0.005) {
          const isL = nx >= 0;
          const cl = isL ? IDX.clavL : IDX.clavR;
          const ua = isL ? IDX.upperArmL : IDX.upperArmR;
          const la = isL ? IDX.lowerArmL : IDX.lowerArmR;
          const ha = isL ? IDX.handL : IDX.handR;
          // Project along arm segment (shoulder -> elbow -> hand)
          const shX = p.shoulderX, shY = p.shoulderY;
          const elX = p.elbowX, elY = p.elbowY;
          const haX = p.handX, haY = p.handY;
          const dShEl = Math.hypot(elX - shX, elY - shY);
          const dElHa = Math.hypot(haX - elX, haY - elY);
          const dFromSh = Math.hypot(ax - shX, ny - shY);
          let armBoneA = ua, armBoneB = la, tA = 0;
          if (ny > p.shoulderY - 0.015 && ax < p.shoulderX + 0.035) {
            const tC = _smooth01(p.clavX + 0.01, p.shoulderX + 0.025, ax);
            armBoneA = cl; armBoneB = ua; tA = tC;
          } else if (dFromSh < dShEl + 0.02) {
            tA = _smooth01(dShEl - 0.045, dShEl + 0.035, dFromSh);
            armBoneA = ua; armBoneB = la;
          } else {
            const dFromEl = Math.hypot(ax - elX, ny - elY);
            tA = _smooth01(dElHa - 0.055, dElHa - 0.005, dFromEl);
            armBoneA = la; armBoneB = ha;
          }
          assign4(
            spA, (1 - armMask) * (1 - tS),
            spB, (1 - armMask) * tS,
            armBoneA, armMask * (1 - tA),
            armBoneB, armMask * tA
          );
        } else {
          assign2(spA, 1 - tS, spB, tS);
        }
      }

      const sum = w0 + w1 + w2 + w3;
      const invSum = sum > 1e-6 ? 1 / sum : 0;
      const o = i * 4;
      skinIndices[o] = i0;
      skinIndices[o + 1] = i1;
      skinIndices[o + 2] = i2;
      skinIndices[o + 3] = i3;
      if (invSum > 0) {
        skinWeights[o] = w0 * invSum;
        skinWeights[o + 1] = w1 * invSum;
        skinWeights[o + 2] = w2 * invSum;
        skinWeights[o + 3] = w3 * invSum;
      } else {
        skinIndices[o] = IDX.hips;
        skinWeights[o] = 1;
      }
    }

    geo.setAttribute("skinIndex", new THREE.Uint16BufferAttribute(skinIndices, 4));
    geo.setAttribute("skinWeight", new THREE.Float32BufferAttribute(skinWeights, 4));

    const skinned = new THREE.SkinnedMesh(geo, srcMesh.material);
    skinned.name = srcMesh.name ? `${srcMesh.name}_skinned` : `auto_skinned_${mIdx}`;
    skinned.position.copy(srcMesh.position);
    skinned.quaternion.copy(srcMesh.quaternion);
    skinned.scale.copy(srcMesh.scale);
    skinned.castShadow = srcMesh.castShadow;
    skinned.receiveShadow = srcMesh.receiveShadow;
    skinned.frustumCulled = false;
    skinned.userData = Object.assign({}, srcMesh.userData, { autoRigged: true });

    const bindMat = srcMesh.matrixWorld.clone();
    parent.add(skinned);
    parent.remove(srcMesh);
    skinned.bind(skeleton, bindMat);
  }

  holder.updateMatrixWorld(true);
  return { skeleton, bones, boneCount: bones.length };
  } finally {
    holder.position.copy(savedPos);
    holder.quaternion.copy(savedQuat);
    holder.scale.copy(savedScale);
    if (savedParent) savedParent.add(holder);
    holder.updateMatrixWorld(true);
  }
}

function createGlbPoseDriver(assetData, clipName = null) {
  if (!assetData || !assetData.scene || !assetData.animations || assetData.animations.length === 0) {
    return null;
  }
  const wrap = new THREE.Group();
  const cloned = cloneSkinnedRoot(assetData.scene);
  wrap.add(cloned);
  wrap.updateMatrixWorld(true);

  const srcData = captureCanonicalRigData(cloned, wrap, false);
  const { bones, presentKeys, alignQ, alignQInv, hipHeight } = srcData;
  const hipsInfo = bones.hips || null;

  const clips = {};
  assetData.animations.forEach((c) => { clips[c.name] = c; });
  const chosenClip = (clipName && clips[clipName]) || assetData.animations[0];
  if (!chosenClip) return null;

  const mixer = new THREE.AnimationMixer(cloned);
  const actions = {};
  assetData.animations.forEach((c) => {
    const a = mixer.clipAction(c);
    a.enabled = true;
    actions[c.name] = a;
  });
  let currentActionName = chosenClip.name;
  let activeAction = actions[currentActionName];
  activeAction.reset().play();

  const deltas = createBonePoseMap();
  const present = {};
  const hipPosDelta = new THREE.Vector3();

  const sampleCache = new Map();
  const MAX_CACHE_ENTRIES = 128;

  function sampleInto(timeSec, outDeltas, outHipDelta, outPresent, loop = true) {
    const dur = Math.max(0.05, (clips[currentActionName] && clips[currentActionName].duration) || 1.0);
    const tMod = loop
      ? ((timeSec % dur) + dur) % dur
      : Math.max(0, Math.min(dur - 0.02, timeSec));
    // Quantize to 30Hz buckets so 18+ bots sharing a clip reuse cached bone deltas instead of re-evaluating AnimationMixer every frame!
    const qTick = Math.round(tMod * 30);
    const cacheKey = `${currentActionName}|${loop ? 1 : 0}|${qTick}`;
    let cached = sampleCache.get(cacheKey);
    if (!cached) {
      mixer.setTime(tMod);
      wrap.updateMatrixWorld(true);

      const cDeltas = createBonePoseMap();
      const cPresent = {};
      for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) cPresent[CANONICAL_BONE_ORDER[i]] = false;
      for (let i = 0; i < presentKeys.length; i++) {
        const k = presentKeys[i];
        const info = bones[k];
        if (!info) continue;
        info.bone.getWorldQuaternion(_retargetLiveQ);
        // srcDelta = liveWorldQ * restCharQInv, then aligned into canonical +Z-forward space:
        // canonicalDelta = alignQ * srcDelta * alignQInv
        _retargetDeltaQ.copy(_retargetLiveQ).multiply(info.restCharQInv);
        cDeltas[k].copy(alignQ).multiply(_retargetDeltaQ).multiply(alignQInv);
        cPresent[k] = true;
      }
      const cHip = new THREE.Vector3(0, 0, 0);
      if (hipsInfo) {
        hipsInfo.bone.getWorldPosition(_retargetHipPos);
        cHip.subVectors(_retargetHipPos, hipsInfo.restCharPos);
        cHip.applyQuaternion(alignQ);
        const invH = 1 / Math.max(0.25, hipHeight);
        cHip.multiplyScalar(invH);
      }
      cached = { deltas: cDeltas, hip: cHip, present: cPresent };
      if (sampleCache.size >= MAX_CACHE_ENTRIES) {
        const firstKey = sampleCache.keys().next().value;
        sampleCache.delete(firstKey);
      }
      sampleCache.set(cacheKey, cached);
    }

    if (outPresent) {
      for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) {
        const k = CANONICAL_BONE_ORDER[i];
        outPresent[k] = !!cached.present[k];
      }
    }
    for (let i = 0; i < presentKeys.length; i++) {
      const k = presentKeys[i];
      outDeltas[k].copy(cached.deltas[k]);
    }
    outHipDelta.copy(cached.hip);
    return { deltas: outDeltas, hipPosDelta: outHipDelta, present: outPresent || present };
  }

  return {
    duration: chosenClip.duration || 1.0,
    actions,
    clips,
    presentKeys,
    boneCount: presentKeys.length,
    hipHeight,
    getClipName: () => currentActionName,
    getDuration: (name) => (clips[name] ? clips[name].duration : chosenClip.duration) || 1.0,
    setClip(name) {
      if (!name || !actions[name] || name === currentActionName) return false;
      actions[currentActionName].stop();
      currentActionName = name;
      activeAction = actions[name];
      activeAction.reset().play();
      return true;
    },
    sampleInto,
    sampleAt(timeSec, loop = true) {
      return sampleInto(timeSec, deltas, hipPosDelta, present, loop);
    },
    applyToTargetRig(targetRigData, targetCharRoot, sample) {
      applyCanonicalPoseToRig(targetRigData, targetCharRoot, sample && sample.deltas, sample && sample.hipPosDelta, sample && sample.present);
    },
    resetTargetRig(targetBones) {
      resetCanonicalRigBones(targetBones);
    },
  };
}

function resetCanonicalRigBones(targetRigOrBones) {
  const bones = (targetRigOrBones && targetRigOrBones.bones) ? targetRigOrBones.bones : targetRigOrBones;
  if (!bones) return;
  for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) {
    const tInfo = bones[CANONICAL_BONE_ORDER[i]];
    if (!tInfo) continue;
    tInfo.bone.quaternion.copy(tInfo.restLocalQ);
    tInfo.bone.position.copy(tInfo.restLocalPos);
  }
}

const _retargetDecompPos = new THREE.Vector3();
const _retargetDecompScale = new THREE.Vector3();
const _retargetChain = [];
const _retargetUpdatedBones = new Set();

function _syncChainToRoot(node, stopRoot) {
  if (!node || node === stopRoot) return;
  _retargetChain.length = 0;
  let cur = node;
  let hops = 0;
  while (cur && cur !== stopRoot && hops < 12) {
    _retargetChain.push(cur);
    if (_retargetUpdatedBones.has(cur)) break;
    cur = cur.parent;
    hops++;
  }
  for (let i = _retargetChain.length - 1; i >= 0; i--) {
    const n = _retargetChain[i];
    if (n.parent) {
      n.matrixWorld.multiplyMatrices(n.parent.matrixWorld, n.matrix);
    }
    _retargetUpdatedBones.add(n);
  }
}

function applyCanonicalPoseToRig(targetRigOrBones, targetCharRoot, deltas, hipDeltaNorm, presentMask, maxHipXZ = 0.28, maxHipY = 0.42) {
  if (!targetRigOrBones || !deltas || !targetCharRoot) return;
  const isWrapped = !!targetRigOrBones.bones;
  const targetBones = isWrapped ? targetRigOrBones.bones : targetRigOrBones;
  const tgtAlignQ = isWrapped ? targetRigOrBones.alignQ : _IDENTITY_Q;
  const tgtAlignQInv = isWrapped ? targetRigOrBones.alignQInv : _IDENTITY_Q;
  const tgtHipH = isWrapped ? targetRigOrBones.hipHeight : 0.92;

  // One ancestor walk + subtree refresh; everything inside the bone loop reads matrixWorld directly!
  targetCharRoot.updateWorldMatrix(true, true);
  targetCharRoot.matrixWorld.decompose(_retargetDecompPos, _retargetRootQInv, _retargetVecB);
  _retargetRootQInv.invert();
  _retargetUpdatedBones.clear();
  _retargetUpdatedBones.add(targetCharRoot);

  // Apply normalized hip translation onto real hips bone so jump/land/crouch/emote bounce stays grounded
  const hipsInfo = targetBones.hips;
  if (hipsInfo && hipDeltaNorm && hipsInfo.bone.parent) {
    _retargetHipDelta.set(
      THREE.MathUtils.clamp(hipDeltaNorm.x * tgtHipH, -maxHipXZ, maxHipXZ),
      THREE.MathUtils.clamp(hipDeltaNorm.y * tgtHipH, -maxHipY, maxHipY),
      THREE.MathUtils.clamp(hipDeltaNorm.z * tgtHipH, -maxHipXZ, maxHipXZ)
    );
    _retargetHipDelta.applyQuaternion(tgtAlignQInv);
    const hParent = hipsInfo.bone.parent;
    _syncChainToRoot(hParent, targetCharRoot);
    hParent.matrixWorld.decompose(_retargetDecompPos, _retargetParentQ, _retargetVecA);
    _retargetParentQ.premultiply(_retargetRootQInv).invert();
    _retargetHipDelta.applyQuaternion(_retargetParentQ);
    const sx = Math.abs(_retargetVecA.x) > 1e-4 ? Math.abs(_retargetVecB.x / _retargetVecA.x) : 1;
    const sy = Math.abs(_retargetVecA.y) > 1e-4 ? Math.abs(_retargetVecB.y / _retargetVecA.y) : 1;
    const sz = Math.abs(_retargetVecA.z) > 1e-4 ? Math.abs(_retargetVecB.z / _retargetVecA.z) : 1;
    _retargetHipDelta.set(_retargetHipDelta.x * sx, _retargetHipDelta.y * sy, _retargetHipDelta.z * sz);
    hipsInfo.bone.position.copy(hipsInfo.restLocalPos).add(_retargetHipDelta);
    hipsInfo.bone.updateMatrix();
    hipsInfo.bone.matrixWorld.multiplyMatrices(hParent.matrixWorld, hipsInfo.bone.matrix);
    _retargetUpdatedBones.add(hipsInfo.bone);
  }

  for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) {
    const k = CANONICAL_BONE_ORDER[i];
    if (presentMask && !presentMask[k]) continue;
    const tInfo = targetBones[k];
    const dqCanon = deltas[k];
    if (!tInfo || !dqCanon) continue;
    // Transform canonical delta into target rig's own yaw frame: tgtDelta = tgtAlignQInv * dqCanon * tgtAlignQ
    if (isWrapped && targetRigOrBones.yawAlign !== 0) {
      _retargetDeltaQ.copy(tgtAlignQInv).multiply(dqCanon).multiply(tgtAlignQ);
      _retargetDesiredQ.copy(_retargetDeltaQ).multiply(tInfo.restCharQ);
    } else {
      _retargetDesiredQ.copy(dqCanon).multiply(tInfo.restCharQ);
    }
    const parent = tInfo.bone.parent;
    if (parent) {
      _syncChainToRoot(parent, targetCharRoot);
      parent.matrixWorld.decompose(_retargetDecompPos, _retargetParentQ, _retargetDecompScale);
      _retargetParentQ.premultiply(_retargetRootQInv).invert();
      tInfo.bone.quaternion.copy(_retargetParentQ).multiply(_retargetDesiredQ);
      tInfo.bone.updateMatrix();
      tInfo.bone.matrixWorld.multiplyMatrices(parent.matrixWorld, tInfo.bone.matrix);
      _retargetUpdatedBones.add(tInfo.bone);
    } else {
      tInfo.bone.quaternion.copy(_retargetDesiredQ);
      tInfo.bone.updateMatrix();
    }
  }
}

// Multiply an extra anatomical Euler rotation (in canonical +Z-forward char space) onto a bone delta
function addBoneEulerDelta(deltas, boneKey, rx, ry, rz) {
  const dq = deltas[boneKey];
  if (!dq) return;
  _retargetEuler.set(rx, ry, rz, "XYZ");
  _retargetEulerQ.setFromEuler(_retargetEuler);
  dq.premultiply(_retargetEulerQ);
}

// === Priority-based Skeletal Animation Controller (Zero conflicts, smooth crossfades!) ===
const ANIM_STATE_BLEND_SEC = {
  DEATH: 0.14,
  EMOTE: 0.20,
  RELOAD: 0.11,
  SHOOT: 0.06,
  AIM: 0.10,
  LAND: 0.08,
  FALL: 0.13,
  JUMP: 0.08,
  PRONE: 0.18,
  CROUCH: 0.14,
  FREEFALL: 0.16,
  PARACHUTE: 0.16,
  SPRINT: 0.14,
  RUN: 0.14,
  WALK: 0.16,
  IDLE: 0.22,
};

function createSkeletalAnimationController() {
  const blendedDeltas = createBonePoseMap();
  const targetDeltas = createBonePoseMap();
  const overlayDeltas = createBonePoseMap();
  const blendedHip = new THREE.Vector3();
  const targetHip = new THREE.Vector3();
  const targetPresent = {};
  const overlayPresent = {};
  let currentState = "IDLE";
  let prevState = "IDLE";
  let stateElapsed = 0;
  let blendWeight = 1;
  let wasOnGround = true;
  let landTimer = 0;
  let lastActionKey = "";
  let hasPrimed = false;

  function resolveState(ctx) {
    if (ctx.dead) return "DEATH";
    if (ctx.emoteActive) return "EMOTE";
    if (ctx.dropping) return ctx.dropStage === "FREEFALL" ? "FREEFALL" : "PARACHUTE";
    if (ctx.reloading) return "RELOAD";
    if (ctx.recoil > 0.08) return "SHOOT";
    if (ctx.aiming) return "AIM";
    if (!ctx.onGround) return ctx.vy > 1.2 ? "JUMP" : "FALL";
    if (landTimer > 0) return "LAND";
    if (ctx.proning) return "PRONE";
    if (ctx.crouching) return "CROUCH";
    if (ctx.speed > 9.3) return "SPRINT";
    if (ctx.speed > 2.2) return "RUN";
    if (ctx.speed > 0.35) return "WALK";
    return "IDLE";
  }

  function applyProceduralSkeletalPose(state, t, ctx) {
    // Full-body real skeletal layers — NEVER whole-mesh bobbing!
    const cycle = Math.sin(t * (ctx.speed > 9.3 ? 13.5 : (ctx.speed > 2.2 ? 10.6 : 6.2)));
    const stride = THREE.MathUtils.clamp(ctx.speed / 7.5, 0, 1.0);
    const pitch = THREE.MathUtils.clamp(ctx.aimPitch || 0, -0.68, 0.68);
    const recoil = THREE.MathUtils.clamp(ctx.recoil || 0, 0, 1.5);

    if (state === "IDLE" || state === "CROUCH") {
      // Natural breathing & alive upper-body micro-sway on real spine/clavicle/head bones
      const breath = Math.sin(t * 2.15);
      const sway = Math.sin(t * 0.92);
      addBoneEulerDelta(targetDeltas, "spine", breath * 0.022, sway * 0.025, sway * 0.014);
      addBoneEulerDelta(targetDeltas, "spine1", breath * 0.028, -sway * 0.015, 0);
      addBoneEulerDelta(targetDeltas, "spine2", breath * 0.032, 0, 0);
      addBoneEulerDelta(targetDeltas, "clavL", 0, 0, breath * 0.022);
      addBoneEulerDelta(targetDeltas, "clavR", 0, 0, -breath * 0.022);
      addBoneEulerDelta(targetDeltas, "head", -breath * 0.018 + Math.sin(t * 1.1) * 0.025, Math.sin(t * 0.65) * 0.06, 0);
      if (state === "CROUCH") {
        // True articulated crouch kneel on hips, thighs, calves, ankles & torso
        targetHip.y -= 0.28;
        addBoneEulerDelta(targetDeltas, "spine", 0.24, 0, 0);
        addBoneEulerDelta(targetDeltas, "spine1", 0.14, 0, 0);
        addBoneEulerDelta(targetDeltas, "head", -0.22, 0, 0);
        addBoneEulerDelta(targetDeltas, "thighL", -0.88 + cycle * stride * 0.28, 0, 0.08);
        addBoneEulerDelta(targetDeltas, "calfL", 1.28 + Math.max(0, -cycle) * stride * 0.22, 0, 0);
        addBoneEulerDelta(targetDeltas, "footL", -0.40, 0, 0);
        addBoneEulerDelta(targetDeltas, "thighR", -0.78 - cycle * stride * 0.28, 0, -0.08);
        addBoneEulerDelta(targetDeltas, "calfR", 1.18 + Math.max(0, cycle) * stride * 0.22, 0, 0);
        addBoneEulerDelta(targetDeltas, "footR", -0.40, 0, 0);
      }
      return;
    }

    if (state === "WALK" || state === "RUN" || state === "SPRINT") {
      // Fallback / enrichment stride directly on real bones (ensures natural full-body motion even before GLB action finishes loading!)
      const amp = state === "SPRINT" ? 0.68 : (state === "RUN" ? 0.48 : 0.30);
      const useFallbackLegs = !ctx.hasLocomotionDriver;
      if (useFallbackLegs) {
        targetHip.y += Math.abs(Math.sin(t * (state === "SPRINT" ? 13.5 : 10.6))) * (state === "SPRINT" ? 0.045 : 0.025) - 0.02;
        addBoneEulerDelta(targetDeltas, "hips", state === "SPRINT" ? 0.14 : 0.07, -cycle * 0.12, cycle * 0.04);
        addBoneEulerDelta(targetDeltas, "spine", state === "SPRINT" ? 0.12 : 0.05, cycle * 0.12, 0);
        addBoneEulerDelta(targetDeltas, "spine1", 0.04, cycle * 0.08, 0);
        addBoneEulerDelta(targetDeltas, "thighL", cycle * amp, 0, 0);
        addBoneEulerDelta(targetDeltas, "calfL", Math.max(0, -cycle) * amp * 1.15 + 0.08, 0, 0);
        addBoneEulerDelta(targetDeltas, "footL", -cycle * 0.18, 0, 0);
        addBoneEulerDelta(targetDeltas, "thighR", -cycle * amp, 0, 0);
        addBoneEulerDelta(targetDeltas, "calfR", Math.max(0, cycle) * amp * 1.15 + 0.08, 0, 0);
        addBoneEulerDelta(targetDeltas, "footR", cycle * 0.18, 0, 0);
        addBoneEulerDelta(targetDeltas, "upperArmL", -cycle * amp * 0.72, 0, 0.12);
        addBoneEulerDelta(targetDeltas, "lowerArmL", -0.42 - Math.max(0, -cycle) * 0.25, 0, 0);
        addBoneEulerDelta(targetDeltas, "upperArmR", cycle * amp * 0.65, 0, -0.12);
        addBoneEulerDelta(targetDeltas, "lowerArmR", -0.48 - Math.max(0, cycle) * 0.22, 0, 0);
      } else {
        // Subtle pitch/turn responsiveness on top of real GLB Run/Sprint clip
        addBoneEulerDelta(targetDeltas, "spine1", 0.03, THREE.MathUtils.clamp(ctx.yawVel * 0.04, -0.16, 0.16), 0);
        addBoneEulerDelta(targetDeltas, "head", -0.04, THREE.MathUtils.clamp(ctx.yawVel * 0.06, -0.22, 0.22), 0);
      }
      return;
    }

    if (state === "JUMP") {
      targetHip.y += 0.07;
      addBoneEulerDelta(targetDeltas, "spine", -0.08, 0, 0);
      addBoneEulerDelta(targetDeltas, "spine1", -0.06, 0, 0);
      addBoneEulerDelta(targetDeltas, "thighL", -0.62, 0, 0.08);
      addBoneEulerDelta(targetDeltas, "calfL", 0.96, 0, 0);
      addBoneEulerDelta(targetDeltas, "footL", 0.22, 0, 0);
      addBoneEulerDelta(targetDeltas, "thighR", -0.32, 0, -0.08);
      addBoneEulerDelta(targetDeltas, "calfR", 0.58, 0, 0);
      addBoneEulerDelta(targetDeltas, "footR", 0.28, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmL", -0.45, 0, 0.34);
      addBoneEulerDelta(targetDeltas, "lowerArmL", -0.52, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmR", -0.38, 0, -0.30);
      addBoneEulerDelta(targetDeltas, "lowerArmR", -0.60, 0, 0);
      return;
    }

    if (state === "FALL") {
      const flutter = Math.sin(t * 7.5) * 0.06;
      addBoneEulerDelta(targetDeltas, "spine", 0.14, 0, 0);
      addBoneEulerDelta(targetDeltas, "spine1", 0.08, 0, 0);
      addBoneEulerDelta(targetDeltas, "thighL", -0.36 + flutter, 0, 0.14);
      addBoneEulerDelta(targetDeltas, "calfL", 0.54, 0, 0);
      addBoneEulerDelta(targetDeltas, "thighR", 0.18 - flutter, 0, -0.14);
      addBoneEulerDelta(targetDeltas, "calfR", 0.42, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmL", -0.32 + flutter, 0, 0.62);
      addBoneEulerDelta(targetDeltas, "lowerArmL", -0.42, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmR", -0.28 - flutter, 0, -0.58);
      addBoneEulerDelta(targetDeltas, "lowerArmR", -0.48, 0, 0);
      return;
    }

    if (state === "LAND") {
      const k = Math.sin(Math.min(1, landTimer / 0.26) * Math.PI);
      targetHip.y -= 0.19 * k;
      addBoneEulerDelta(targetDeltas, "spine", 0.24 * k, 0, 0);
      addBoneEulerDelta(targetDeltas, "spine1", 0.12 * k, 0, 0);
      addBoneEulerDelta(targetDeltas, "head", -0.18 * k, 0, 0);
      addBoneEulerDelta(targetDeltas, "thighL", -0.68 * k, 0, 0.08 * k);
      addBoneEulerDelta(targetDeltas, "calfL", 1.05 * k, 0, 0);
      addBoneEulerDelta(targetDeltas, "footL", -0.36 * k, 0, 0);
      addBoneEulerDelta(targetDeltas, "thighR", -0.62 * k, 0, -0.08 * k);
      addBoneEulerDelta(targetDeltas, "calfR", 0.98 * k, 0, 0);
      addBoneEulerDelta(targetDeltas, "footR", -0.34 * k, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmL", -0.28 * k, 0, 0.26 * k);
      addBoneEulerDelta(targetDeltas, "upperArmR", -0.28 * k, 0, -0.26 * k);
      return;
    }

    if (state === "FREEFALL") {
      const wind = Math.sin(t * 7.2) * 0.09;
      addBoneEulerDelta(targetDeltas, "spine", -0.22, 0, 0);
      addBoneEulerDelta(targetDeltas, "spine1", -0.14, 0, 0);
      addBoneEulerDelta(targetDeltas, "head", -0.35, 0, 0);
      addBoneEulerDelta(targetDeltas, "thighL", 0.26 + wind, 0, 0.22);
      addBoneEulerDelta(targetDeltas, "calfL", 0.92, 0, 0);
      addBoneEulerDelta(targetDeltas, "thighR", 0.22 - wind, 0, -0.22);
      addBoneEulerDelta(targetDeltas, "calfR", 0.88, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmL", -0.22, 0, 1.02 + wind * 0.5);
      addBoneEulerDelta(targetDeltas, "lowerArmL", -0.46, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmR", -0.22, 0, -1.02 - wind * 0.5);
      addBoneEulerDelta(targetDeltas, "lowerArmR", -0.46, 0, 0);
      return;
    }

    if (state === "PARACHUTE") {
      const sway = Math.sin(t * 2.2) * 0.06;
      addBoneEulerDelta(targetDeltas, "thighL", -0.28 + sway, 0, 0.10);
      addBoneEulerDelta(targetDeltas, "calfL", 0.44, 0, 0);
      addBoneEulerDelta(targetDeltas, "thighR", -0.22 - sway, 0, -0.10);
      addBoneEulerDelta(targetDeltas, "calfR", 0.36, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmL", -2.18 + ctx.fwd * 0.12, 0, 0.32 - ctx.strafe * 0.12);
      addBoneEulerDelta(targetDeltas, "lowerArmL", -0.40, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmR", -2.18 + ctx.fwd * 0.12, 0, -0.32 - ctx.strafe * 0.12);
      addBoneEulerDelta(targetDeltas, "lowerArmR", -0.40, 0, 0);
      return;
    }

    if (state === "PRONE") {
      addBoneEulerDelta(targetDeltas, "head", -0.52, 0, 0);
      addBoneEulerDelta(targetDeltas, "spine2", -0.18, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmL", -0.95 + cycle * stride * 0.22, 0, 0.28);
      addBoneEulerDelta(targetDeltas, "lowerArmL", -0.78, 0, 0);
      addBoneEulerDelta(targetDeltas, "upperArmR", -0.95 - cycle * stride * 0.22, 0, -0.28);
      addBoneEulerDelta(targetDeltas, "lowerArmR", -0.78, 0, 0);
      addBoneEulerDelta(targetDeltas, "calfL", 0.22 + Math.max(0, cycle) * stride * 0.32, 0, 0);
      addBoneEulerDelta(targetDeltas, "calfR", 0.22 + Math.max(0, -cycle) * stride * 0.32, 0, 0);
      return;
    }

    if (state === "AIM" || state === "SHOOT") {
      // Distributed upper-body skeletal aim pitch + recoil kick!
      addBoneEulerDelta(targetDeltas, "spine1", -pitch * 0.18 - recoil * 0.06, 0, 0);
      addBoneEulerDelta(targetDeltas, "spine2", -pitch * 0.24 - recoil * 0.10, 0, 0);
      addBoneEulerDelta(targetDeltas, "neck", -pitch * 0.14, 0, 0);
      addBoneEulerDelta(targetDeltas, "head", -pitch * 0.30 - recoil * 0.05, 0, 0);
      if (!ctx.hasActionDriver) {
        addBoneEulerDelta(targetDeltas, "upperArmR", -1.18 - pitch * 0.55 - recoil * 0.22, 0.12, -0.18);
        addBoneEulerDelta(targetDeltas, "lowerArmR", -0.45 - recoil * 0.14, 0, 0);
        addBoneEulerDelta(targetDeltas, "upperArmL", -1.12 - pitch * 0.48 - recoil * 0.16, -0.38, 0.22);
        addBoneEulerDelta(targetDeltas, "lowerArmL", -0.72, 0, 0);
      } else if (recoil > 0.02) {
        addBoneEulerDelta(targetDeltas, "upperArmR", -recoil * 0.18, 0, 0);
        addBoneEulerDelta(targetDeltas, "upperArmL", -recoil * 0.14, 0, 0);
      }
      return;
    }

    if (state === "RELOAD") {
      // Realistic magazine-change skeletal gesture across upper body & head
      const p = (Math.sin(t * 6.2) * 0.5 + 0.5);
      const magOut = Math.sin(p * Math.PI);
      addBoneEulerDelta(targetDeltas, "spine1", 0.12, -0.10, 0);
      addBoneEulerDelta(targetDeltas, "spine2", 0.16, -0.18 + magOut * 0.12, -0.06);
      addBoneEulerDelta(targetDeltas, "head", 0.26, -0.08, 0);
      addBoneEulerDelta(targetDeltas, "upperArmR", -0.82 - magOut * 0.22, 0.24, -0.26);
      addBoneEulerDelta(targetDeltas, "lowerArmR", -0.92 + magOut * 0.18, 0.18, 0);
      addBoneEulerDelta(targetDeltas, "upperArmL", -0.68 - magOut * 0.46, -0.36 + magOut * 0.22, 0.18);
      addBoneEulerDelta(targetDeltas, "lowerArmL", -1.18 + magOut * 0.48, 0, 0);
      return;
    }
  }

  return {
    getState: () => currentState,
    getPrevState: () => prevState,
    getBlendWeight: () => blendWeight,
    getActionKey: () => lastActionKey,
    step(ctx, dt, t, primaryDriver, primaryLoop = true, overlayDriver = null) {
      const clampedDt = Math.min(0.05, Math.max(0.001, dt || 0.016));
      // Trigger automatic skeletal Land impact absorption on touchdown
      if (!ctx.dropping && !wasOnGround && ctx.onGround) {
        landTimer = 0.26;
      }
      wasOnGround = !!ctx.onGround || !!ctx.dropping;
      if (landTimer > 0) landTimer = Math.max(0, landTimer - clampedDt);

      const nextState = resolveState(ctx);
      if (nextState !== currentState) {
        prevState = currentState;
        currentState = nextState;
        stateElapsed = 0;
        blendWeight = 0;
      } else {
        stateElapsed += clampedDt;
      }
      lastActionKey = ctx.actionKey || "";

      // 1. Sample primary real GLB clip into targetDeltas (or identity rest pose)
      resetBonePoseMap(targetDeltas);
      targetHip.set(0, 0, 0);
      for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) targetPresent[CANONICAL_BONE_ORDER[i]] = true;

      if (primaryDriver) {
        const sampleTime = (nextState === "EMOTE" || nextState === "DEATH") ? ctx.clipTime : t;
        primaryDriver.sampleInto(sampleTime, targetDeltas, targetHip, targetPresent, primaryLoop);
        // Keep missing source bones at rest delta cleanly (except during emotes/death where full-body matters)
        for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) {
          const k = CANONICAL_BONE_ORDER[i];
          if (!targetPresent[k]) targetDeltas[k].identity();
        }
      }

      // 2. If running/walking while reloading/aiming/shooting, keep REAL lower-body GLB clip driving legs!
      if (overlayDriver && (nextState === "RELOAD" || nextState === "AIM" || nextState === "SHOOT")) {
        overlayDriver.sampleInto(t, overlayDeltas, _retargetHipDelta, overlayPresent, true);
        const legKeys = ["hips", "thighL", "calfL", "footL", "toeL", "thighR", "calfR", "footR", "toeR"];
        for (let i = 0; i < legKeys.length; i++) {
          const lk = legKeys[i];
          if (overlayPresent[lk]) targetDeltas[lk].copy(overlayDeltas[lk]);
        }
        targetHip.y = _retargetHipDelta.y;
      }

      // 3. Apply procedural real-bone layers (breathing, jump, fall, land, crouch, aim pitch, recoil, reload)
      if (nextState !== "EMOTE" && nextState !== "DEATH") {
        applyProceduralSkeletalPose(nextState, t, ctx);
      }

      // 4. Smooth per-bone Quaternion.slerp + hip Vector3.lerp crossfade!
      const blendDur = ANIM_STATE_BLEND_SEC[nextState] || 0.14;
      const alpha = !hasPrimed ? 1.0 : Math.min(1.0, clampedDt / Math.max(0.02, blendDur * 0.42));
      blendWeight = !hasPrimed ? 1.0 : Math.min(1.0, blendWeight + clampedDt / Math.max(0.02, blendDur));
      hasPrimed = true;

      for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) {
        const k = CANONICAL_BONE_ORDER[i];
        blendedDeltas[k].slerp(targetDeltas[k], alpha);
      }
      blendedHip.lerp(targetHip, alpha);

      return { deltas: blendedDeltas, hipPosDelta: blendedHip, present: null };
    },
    reset() {
      resetBonePoseMap(blendedDeltas);
      resetBonePoseMap(targetDeltas);
      blendedHip.set(0, 0, 0);
      targetHip.set(0, 0, 0);
      currentState = "IDLE";
      prevState = "IDLE";
      stateElapsed = 0;
      blendWeight = 1;
      landTimer = 0;
      hasPrimed = false;
    },
  };
}

const _sharedEmoteDriverPromises = new Map();
function getSharedEmoteDriver(emoteId) {
  const path = REAL_EMOTE_GLB_FILES[emoteId];
  if (!path) return Promise.resolve(null);
  if (_sharedEmoteDriverPromises.has(emoteId)) {
    return _sharedEmoteDriverPromises.get(emoteId);
  }
  const loader = emoteId === "emote_criss_cross"
    ? loadSplatterellaAsset()
    : loadAnimatedGlbAsset(path, { targetHeight: 1.76, stripMeshes: true });
  const p = loader.then((data) => (data ? createGlbPoseDriver(data) : null));
  _sharedEmoteDriverPromises.set(emoteId, p);
  return p;
}

const _sharedActionDriverPromises = new Map();
function getSharedActionDriver(actionKey) {
  const path = REAL_ACTION_GLB_FILES[actionKey];
  if (!path) return Promise.resolve(null);
  if (_sharedActionDriverPromises.has(actionKey)) {
    return _sharedActionDriverPromises.get(actionKey);
  }
  const p = loadAnimatedGlbAsset(path, { targetHeight: 1.76, stripMeshes: true })
    .then((data) => (data ? createGlbPoseDriver(data) : null));
  _sharedActionDriverPromises.set(actionKey, p);
  return p;
}

let _sharedSoldierDriverPromise = null;
function getSharedSoldierDriver() {
  if (!_sharedSoldierDriverPromise) {
    _sharedSoldierDriverPromise = loadFuturisticSoldierAsset().then((data) =>
      data ? createGlbPoseDriver(data, "Idle") : null
    );
  }
  return _sharedSoldierDriverPromise;
}


export const CAR_SKIN_CONFIGS = {
  car_default: {
    color: 0xffffff,
    emissive: 0x000000,
    emissiveIntensity: 0.0,
    metalness: 0.18,
    roughness: 0.14,
    glow: 0x38bdf8,
    aeroKit: false,
  },
};

export function applyCarSkin(carRoot, skinId = "car_default") {
  if (!carRoot) return;
  if (carRoot.userData.__aeroKit) {
    carRoot.userData.__aeroKit.visible = false;
  }
  if (!skinId || skinId === "car_default") return;
  carRoot.traverse((c) => {
    if (!c.isMesh || !c.material || c.userData.__isAeroKit) return;
    if (!c.userData.__origMatCloned) {
      c.material = c.material.clone();
      c.userData.__origMatCloned = true;
    }
    const m = c.material;
    if (m.color) m.color.setHex(0xffffff);
    if (m.emissive) {
      m.emissive.setHex(0x000000);
      m.emissiveIntensity = 0.0;
    }
    m.needsUpdate = true;
  });
}

export const PET_SKIN_CONFIGS = {
  pet_chicken_default: { color: 0xffffff, glow: 0xfacc15 },
};

export function applyPetSkin(petRoot, skinId = "pet_chicken_default") {
  if (!petRoot) return;
  const cfg = PET_SKIN_CONFIGS[skinId] || PET_SKIN_CONFIGS.pet_chicken_default;
  petRoot.traverse((c) => {
    if (!c.isMesh || !c.material) return;
    if (!c.userData.__origPetMatCloned) {
      c.material = c.material.clone();
      c.userData.__origPetMatCloned = true;
    }
    if (c.material.color) c.material.color.setHex(cfg.color);
    c.material.needsUpdate = true;
  });
}

function loadChickenPetGltf() {
  if (!_chickenPetPromise) {
    _chickenPetPromise = new Promise((resolve) => {
      gltfLoader.load(
        "./models/chicken_pet.glb",
        (gltf) => {
          const seenImages = new Map();
          const maxTexDim = globalSoftwareGl ? 256 : 512;
          gltf.scene.traverse((c) => {
            if (c.isMesh) {
              c.castShadow = !globalSoftwareGl;
              c.receiveShadow = true;
              c.frustumCulled = false;
              const mats = Array.isArray(c.material) ? c.material : [c.material];
              mats.forEach((mat) => {
                if (!mat) return;
                TEXTURE_SLOTS.forEach((slot) => {
                  if (mat[slot]) clampTextureInPlace(mat[slot], maxTexDim, seenImages);
                });
              });
            }
          });
          resolve(gltf);
        },
        undefined,
        () => {
          _chickenPetPromise = null;
          resolve(null);
        }
      );
    });
  }
  return _chickenPetPromise;
}

export function loadChickenPetTemplate(skinId = "pet_chicken_default") {
  return loadChickenPetGltf().then((gltf) => {
    if (!gltf) return null;
    const cloned = cloneSkinnedRoot(gltf.scene);
    const b = new THREE.Box3().setFromObject(cloned);
    const sz = new THREE.Vector3();
    const ctr = new THREE.Vector3();
    b.getSize(sz);
    b.getCenter(ctr);
    const sc = 1.15 / Math.max(sz.y, 0.05);
    cloned.scale.setScalar(sc);
    cloned.position.set(-ctr.x * sc, -b.min.y * sc, -ctr.z * sc);
    applyPetSkin(cloned, skinId);
    const holder = new THREE.Group();
    holder.name = "chicken_pet_preview";
    holder.add(cloned);
    return holder;
  });
}

function captureBoneRest(bone) {
  if (!bone) return null;
  const restWorldQ = new THREE.Quaternion();
  bone.getWorldQuaternion(restWorldQ);
  return {
    bone,
    restLocalQ: bone.quaternion.clone(),
    restWorldQInv: restWorldQ.clone().invert(),
    restLocalPos: bone.position.clone(),
  };
}

const _tmpCharQ = new THREE.Quaternion();
const _tmpEuler = new THREE.Euler(0, 0, 0, "XYZ");
const _tmpAxis = new THREE.Vector3();
const _tmpDeltaQ = new THREE.Quaternion();

function setBoneCharEuler(info, rx, ry, rz) {
  if (!info || !info.bone) return;
  _tmpEuler.set(rx, ry, rz, "XYZ");
  _tmpCharQ.setFromEuler(_tmpEuler);
  // Extract axis-angle in character root space and map into bone's exact rest-local frame
  const w = Math.max(-1, Math.min(1, _tmpCharQ.w));
  const angle = 2 * Math.acos(w);
  const s = Math.sqrt(Math.max(0, 1 - w * w));
  if (s < 1e-5 || angle < 1e-5) {
    info.bone.quaternion.copy(info.restLocalQ);
    return;
  }
  _tmpAxis.set(_tmpCharQ.x / s, _tmpCharQ.y / s, _tmpCharQ.z / s);
  _tmpAxis.applyQuaternion(info.restWorldQInv).normalize();
  _tmpDeltaQ.setFromAxisAngle(_tmpAxis, angle);
  info.bone.quaternion.copy(info.restLocalQ).multiply(_tmpDeltaQ);
}

function buildSteveInstance(sourceScene) {
  const cloned = cloneSkinnedRoot(sourceScene);
  const wrap = new THREE.Group();
  wrap.name = "steve_aegis_rigged";
  wrap.add(cloned);
  wrap.updateMatrixWorld(true);

  const b = new THREE.Box3().setFromObject(cloned);
  const sz = new THREE.Vector3();
  b.getSize(sz);
  const sc = 1.76 / Math.max(sz.y, 0.1);
  cloned.scale.setScalar(sc);
  cloned.position.set(0, -b.min.y * sc, 0);
  wrap.updateMatrixWorld(true);

  const findBone = (regex) => {
    let found = null;
    cloned.traverse((n) => {
      if (!found && n.name && regex.test(n.name)) found = n;
    });
    return captureBoneRest(found);
  };

  const bones = {
    pelvis: findBone(/^pelvis/i),
    spine1: findBone(/^spine_01/i),
    spine2: findBone(/^spine_03|^spine_02/i),
    neck: findBone(/^neck_01/i),
    head: findBone(/^head_/i),
    upperArmL: findBone(/^upperarm_l/i),
    lowerArmL: findBone(/^lowerarm_l/i),
    handL: findBone(/^hand_l/i),
    upperArmR: findBone(/^upperarm_r/i),
    lowerArmR: findBone(/^lowerarm_r/i),
    handR: findBone(/^hand_r/i),
    thighL: findBone(/^thigh_l/i),
    calfL: findBone(/^calf_l/i),
    footL: findBone(/^foot_l/i),
    thighR: findBone(/^thigh_r/i),
    calfR: findBone(/^calf_r/i),
    footR: findBone(/^foot_r/i),
  };
  return { wrapper: wrap, bones };
}

function loadSteveAegisSource() {
  if (_stevePromise) return _stevePromise;
  _stevePromise = new Promise((resolve) => {
    gltfLoader.load(
      "./models/safety_first_steve_-_fortnite_skin.glb",
      (gltf) => {
        try {
          const seenImages = new Map();
          const maxTexDim = globalSoftwareGl ? 256 : 512;
          gltf.scene.traverse((c) => {
            if (c.isMesh) {
              c.castShadow = !globalSoftwareGl;
              c.receiveShadow = true;
              c.frustumCulled = false;
              const mats = Array.isArray(c.material) ? c.material : [c.material];
              mats.forEach((m) => {
                if (!m) return;
                TEXTURE_SLOTS.forEach((slot) => {
                  if (m[slot]) clampTextureInPlace(m[slot], maxTexDim, seenImages);
                });
                if (m.map && "colorSpace" in m.map) {
                  m.map.colorSpace = THREE.SRGBColorSpace;
                }
              });
            }
          });
          resolve(gltf.scene);
        } catch (err) {
          _stevePromise = null;
          reportGlbError("Steve Aegis parse failed: " + err);
          resolve(null);
        }
      },
      undefined,
      (err) => {
        _stevePromise = null;
        reportGlbError("Falha ao carregar safety_first_steve: " + err);
        resolve(null);
      }
    );
  });
  return _stevePromise;
}

export function createLobbyPetCompanion() {
  const root = new THREE.Group();
  root.name = "lobby_pet_chicken";
  let mixer = null;
  let standAction = null;
  let runAction = null;
  let petMesh = null;
  let currentPetSkinId = "pet_chicken_default";

  const petShadow = new THREE.Mesh(
    new THREE.PlaneGeometry(0.95, 0.95),
    new THREE.MeshBasicMaterial({
      map: getContactShadowTexture(),
      transparent: true,
      opacity: 0.72,
      depthWrite: false,
    })
  );
  petShadow.rotation.x = -Math.PI / 2;
  petShadow.position.y = 0.008;
  root.add(petShadow);

  loadChickenPetGltf().then((gltf) => {
    if (!gltf) return;
    const cloned = cloneSkinnedRoot(gltf.scene);
    const b = new THREE.Box3().setFromObject(cloned);
    const sz = new THREE.Vector3();
    b.getSize(sz);
    const sc = 0.56 / Math.max(sz.y, 0.05);
    cloned.scale.setScalar(sc);
    cloned.position.set(0, -b.min.y * sc, 0);
    applyPetSkin(cloned, currentPetSkinId);
    petMesh = cloned;
    root.add(cloned);

    if (gltf.animations && gltf.animations.length > 0) {
      mixer = new THREE.AnimationMixer(cloned);
      const standClip = gltf.animations.find((a) => /stand|idle/i.test(a.name)) || gltf.animations[0];
      const runClip = gltf.animations.find((a) => /run|walk/i.test(a.name));
      standAction = mixer.clipAction(standClip);
      standAction.play();
      if (runClip) runAction = mixer.clipAction(runClip);
    }
  });

  return {
    root,
    setPetSkin(skinId) {
      currentPetSkinId = skinId || "pet_chicken_default";
      if (petMesh) applyPetSkin(petMesh, currentPetSkinId);
    },
    update(dt, t) {
      if (mixer) mixer.update(dt);
      root.rotation.y = -0.35 + Math.sin(t * 0.65) * 0.14;
    },
    setHappyHop() {
      if (runAction && standAction) {
        standAction.fadeOut(0.15);
        runAction.reset().fadeIn(0.15).play();
        setTimeout(() => {
          if (runAction && standAction) {
            runAction.fadeOut(0.2);
            standAction.reset().fadeIn(0.2).play();
          }
        }, 1600);
      }
    },
  };
}

const CHISEL_ALFA_NAMES = new Set(["Object_2", "Object_3", "Object_4", "Object_5", "Object_6", "Object_7"]);
const CHISEL_BETA_NAMES = new Set(["Object_8", "Object_9", "Object_10", "Object_11", "Object_12", "Object_13", "Object_14"]);

function createChiselHalfLoader(keepNames, keepLeftFallback, name) {
  let promise = null;
  return function load(isSoftwareGl = false) {
    if (promise) return promise.then((g) => (g ? g.clone(true) : null));
    const maxTexDim = isSoftwareGl ? 256 : 512;
    promise = loadClampedGlbModel("./models/chisel_dream.glb", {
      maxTexDim,
      castShadow: !isSoftwareGl,
      receiveShadow: true,
      frustumCulled: false,
      doubleSide: true,
      disableLights: true,
      cacheKey: `./models/chisel_dream.glb_norm_${maxTexDim}`,
    }).then((raw) => {
      if (!raw || raw.children.length === 0) {
        promise = null;
        return null;
      }
      try {
        raw.updateMatrixWorld(true);
        const meshes = [];
        raw.traverse((obj) => {
          if (obj.isMesh) meshes.push(obj);
        });
        let matchedByName = 0;
        const toRemove = [];
        meshes.forEach((m) => {
          const hitName = keepNames.has(m.name) || (m.parent && keepNames.has(m.parent.name));
          if (hitName) matchedByName++;
        });
        meshes.forEach((m) => {
          let keep = false;
          if (matchedByName > 0) {
            keep = keepNames.has(m.name) || (m.parent && keepNames.has(m.parent.name));
          } else {
            const mb = new THREE.Box3().setFromObject(m);
            const mc = new THREE.Vector3();
            mb.getCenter(mc);
            keep = keepLeftFallback ? mc.x < 0.0 : mc.x >= 0.0;
          }
          if (!keep) toRemove.push(m);
        });
        toRemove.forEach((m) => {
          if (m.parent) m.parent.remove(m);
        });

        raw.updateMatrixWorld(true);
        const box = new THREE.Box3().setFromObject(raw);
        const size = new THREE.Vector3();
        box.getSize(size);
        const scale = Number.isFinite(size.y) && size.y > 0.01 ? 1.76 / size.y : 1.0;
        raw.scale.setScalar(scale);
        raw.updateMatrixWorld(true);
        const sb = new THREE.Box3().setFromObject(raw);
        const sc = new THREE.Vector3();
        sb.getCenter(sc);
        raw.position.set(-sc.x, Number.isFinite(sb.min.y) ? -sb.min.y : 0, -sc.z);
        const holder = new THREE.Group();
        holder.name = name;
        holder.add(raw);
        return holder;
      } catch (err) {
        reportGlbError(`Erro ao separar chisel_dream.glb (${name}): ${(err && err.message) || err}`);
        return null;
      }
    });
    return promise.then((g) => (g ? g.clone(true) : null));
  };
}

export const loadChiselDreamAlfaTemplate = createChiselHalfLoader(CHISEL_ALFA_NAMES, true, "chisel_dream_alfa_normalized");
export const loadChiselDreamBetaTemplate = createChiselHalfLoader(CHISEL_BETA_NAMES, false, "chisel_dream_beta_normalized");
export const loadChiselDreamTemplate = loadChiselDreamAlfaTemplate;

export const loadSupplyCrateTemplate = createNormalizedGlbLoader(
  "./models/supply_crate.glb",
  { maxSpan: 1.25, centerY: true, swTexDim: 256, hwTexDim: 512, castShadow: true, doubleSide: true, name: "supply_crate_normalized" }
);

export const loadLootCaseTemplate = createNormalizedGlbLoader(
  "./models/loot_case.glb",
  { maxSpan: 1.15, centerY: true, swTexDim: 256, hwTexDim: 512, castShadow: true, doubleSide: true, name: "loot_case_normalized" }
);

export const loadTacticalRifleTemplate = createNormalizedGlbLoader(
  "./models/tactical_rifle.glb",
  { maxSpan: 1.65, centerY: true, swTexDim: 256, hwTexDim: 512, castShadow: true, doubleSide: true, name: "tactical_rifle_normalized" }
);

export const loadLootBoxTemplate = createNormalizedGlbLoader(
  "./models/free_fire_loot_box_3d_model.glb",
  { maxSpan: 0.92, swTexDim: 256, hwTexDim: 512, castShadow: false, doubleSide: true, name: "ff_loot_box_normalized" }
);

export const loadMedkitTemplate = createNormalizedGlbLoader(
  "./models/medkit_2.glb",
  { maxSpan: 0.62, centerY: true, swTexDim: 256, hwTexDim: 512, castShadow: false, doubleSide: true, name: "medkit_normalized" }
);

const _baseGlooWallLoader = createNormalizedGlbLoader(
  "./models/gloo_wall_free_fire.glb",
  { targetWidth: 3.7, swTexDim: 256, hwTexDim: 512, castShadow: true, doubleSide: true, name: "gloo_wall_normalized" }
);

let _glooIceTex = null;
function getGlooIceTexture() {
  if (!_glooIceTex) _glooIceTex = makeGlooWallTexture();
  return _glooIceTex;
}

const GLOO_SKIN_CONFIGS = {
  skin_gloo_lbr:           { url: "./gloo_lbr_rare.jpg",       emissive: 0x0c4a6e, emissiveIntensity: 0.14, arcColor: 0xfacc15, name: "gloo_wall_lbr_rare", shape: "arc" },
  skin_gloo_inferno:       { url: "./gloo_inferno_dragon.jpg", emissive: 0x7f1d1d, emissiveIntensity: 0.18, arcColor: 0xef4444, name: "gloo_wall_inferno_dragon", shape: "arc" },
  skin_gloo_cyber:         { url: "./gloo_cyber_pulse.jpg",    emissive: 0x0e7490, emissiveIntensity: 0.22, arcColor: 0x22d3ee, name: "gloo_wall_cyber_pulse", shape: "arc" },
  skin_gloo_solar:         { url: "./gloo_solar_phoenix.jpg",  emissive: 0x92400e, emissiveIntensity: 0.16, arcColor: 0xfacc15, name: "gloo_wall_solar_phoenix", shape: "arc" },
  skin_gloo_hex_aegis:     { url: "./gloo_hex_aegis.jpg",      emissive: 0x0f172a, emissiveIntensity: 0.26, arcColor: 0x22d3ee, name: "gloo_wall_hex_aegis", shape: "hex_aegis" },
  skin_gloo_crystal_spire: { url: "./gloo_crystal_spire.jpg",  emissive: 0x1e3a8a, emissiveIntensity: 0.28, arcColor: 0x67e8f9, name: "gloo_wall_crystal_spire", shape: "crystal_spire" },
};

const _glooSkinTexCache = {};
function getGlooSkinTexture(skinId) {
  const cfg = GLOO_SKIN_CONFIGS[skinId];
  if (!cfg) return null;
  if (!_glooSkinTexCache[skinId]) {
    const loader = new THREE.TextureLoader();
    const tex = loader.load(cfg.url, (loaded) => {
      clampTextureInPlace(loaded, 512, new Map());
    });
    tex.wrapS = THREE.ClampToEdgeWrapping;
    tex.wrapT = THREE.ClampToEdgeWrapping;
    tex.flipY = true;
    if (tex.colorSpace !== undefined && THREE.SRGBColorSpace !== undefined) {
      tex.colorSpace = THREE.SRGBColorSpace;
    }
    tex.needsUpdate = true;
    _glooSkinTexCache[skinId] = tex;
  }
  return _glooSkinTexCache[skinId];
}

export function createGlooIceMaterial(skinId = "gloo_default") {
  const cfg = GLOO_SKIN_CONFIGS[skinId];
  if (cfg) {
    return new THREE.MeshStandardMaterial({
      map: getGlooSkinTexture(skinId),
      color: 0xffffff,
      emissive: cfg.emissive,
      emissiveIntensity: cfg.emissiveIntensity,
      roughness: 0.24,
      metalness: 0.18,
      transparent: true,
      opacity: 0.97,
      side: THREE.DoubleSide,
    });
  }
  const tex = getGlooIceTexture();
  return new THREE.MeshStandardMaterial({
    map: tex,
    color: 0xe6f9ff,
    emissive: 0x0ea5e9,
    emissiveIntensity: 0.48,
    roughness: 0.14,
    metalness: 0.24,
    transparent: true,
    opacity: 0.88,
    side: THREE.DoubleSide,
  });
}

function applyPlanarWallUVs(holder, mat, isSoftwareGl) {
  holder.updateMatrixWorld(true);
  const wallBox = new THREE.Box3().setFromObject(holder);
  const spanX = Math.max(0.001, wallBox.max.x - wallBox.min.x);
  const spanY = Math.max(0.001, wallBox.max.y - wallBox.min.y);
  const tmpV = new THREE.Vector3();
  holder.traverse((child) => {
    if (!child.isMesh || !child.userData.applyWallArt || !child.geometry || !child.geometry.attributes.position) return;
    const geo = child.geometry.clone();
    const posAttr = geo.attributes.position;
    const uvs = new Float32Array(posAttr.count * 2);
    child.updateWorldMatrix(true, false);
    for (let i = 0; i < posAttr.count; i++) {
      tmpV.set(posAttr.getX(i), posAttr.getY(i), posAttr.getZ(i)).applyMatrix4(child.matrixWorld);
      uvs[i * 2] = THREE.MathUtils.clamp((tmpV.x - wallBox.min.x) / spanX, 0, 1);
      uvs[i * 2 + 1] = THREE.MathUtils.clamp((tmpV.y - wallBox.min.y) / spanY, 0, 1);
    }
    geo.setAttribute("uv", new THREE.BufferAttribute(uvs, 2));
    child.geometry = geo;
    child.material = mat;
    child.castShadow = !isSoftwareGl;
    child.receiveShadow = true;
  });
}

function buildHexAegisGlooWall(isSoftwareGl) {
  const holder = new THREE.Group();
  holder.name = "gloo_wall_hex_aegis";
  const artMat = new THREE.MeshStandardMaterial({
    map: getGlooSkinTexture("skin_gloo_hex_aegis"),
    color: 0xffffff,
    emissive: 0x0e7490,
    emissiveIntensity: 0.22,
    roughness: 0.26,
    metalness: 0.45,
    side: THREE.DoubleSide,
  });
  const frameMat = new THREE.MeshStandardMaterial({
    color: 0x0f172a,
    roughness: 0.35,
    metalness: 0.85,
  });
  const cyanNeonMat = new THREE.MeshBasicMaterial({ color: 0x22d3ee, transparent: true, opacity: 0.92 });
  const goldNeonMat = new THREE.MeshBasicMaterial({ color: 0xfacc15, transparent: true, opacity: 0.92 });

  // Center armored hexagonal bunker plate (ExtrudeGeometry)
  const hexShape = new THREE.Shape();
  hexShape.moveTo(-1.02, 0.0);
  hexShape.lineTo(1.02, 0.0);
  hexShape.lineTo(1.16, 1.35);
  hexShape.lineTo(0.76, 2.38);
  hexShape.lineTo(-0.76, 2.38);
  hexShape.lineTo(-1.16, 1.35);
  hexShape.closePath();

  const centerGeo = new THREE.ExtrudeGeometry(hexShape, {
    depth: 0.26,
    bevelEnabled: true,
    bevelThickness: 0.04,
    bevelSize: 0.04,
    bevelSegments: 2,
  });
  centerGeo.translate(0, 0, -0.13);
  const centerPlate = new THREE.Mesh(centerGeo, artMat);
  centerPlate.userData.applyWallArt = true;
  holder.add(centerPlate);

  // Angled flanking bunker wings folded forward at ~28° to wrap around the defender
  const wingShape = new THREE.Shape();
  wingShape.moveTo(0.0, 0.0);
  wingShape.lineTo(1.08, 0.0);
  wingShape.lineTo(0.92, 1.98);
  wingShape.lineTo(0.0, 2.22);
  wingShape.closePath();
  const wingGeo = new THREE.ExtrudeGeometry(wingShape, {
    depth: 0.22,
    bevelEnabled: true,
    bevelThickness: 0.03,
    bevelSize: 0.03,
    bevelSegments: 2,
  });
  wingGeo.translate(0, 0, -0.11);

  [-1, 1].forEach((dir) => {
    const wingPivot = new THREE.Group();
    wingPivot.position.set(dir * 1.01, 0, 0.04);
    wingPivot.rotation.y = dir * -0.48;
    const wing = new THREE.Mesh(wingGeo, artMat);
    if (dir < 0) {
      wing.scale.x = -1;
    }
    wing.userData.applyWallArt = true;
    wingPivot.add(wing);

    // Armored titanium vertical seam pillar & neon edge rail
    const pillar = new THREE.Mesh(new THREE.BoxGeometry(0.14, 2.26, 0.34), frameMat);
    pillar.position.set(0, 1.13, 0);
    wingPivot.add(pillar);
    const rail = new THREE.Mesh(new THREE.BoxGeometry(0.06, 2.02, 0.36), cyanNeonMat);
    rail.position.set(dir * 0.96, 1.02, 0);
    rail.rotation.z = dir * 0.08;
    wingPivot.add(rail);
    holder.add(wingPivot);
  });

  // Top tactical brow visor & glowing gold emblem bar
  const brow = new THREE.Mesh(new THREE.BoxGeometry(1.62, 0.14, 0.42), frameMat);
  brow.position.set(0, 2.38, 0.04);
  holder.add(brow);
  const goldCrest = new THREE.Mesh(new THREE.BoxGeometry(1.24, 0.06, 0.44), goldNeonMat);
  goldCrest.position.set(0, 2.39, 0.05);
  holder.add(goldCrest);

  // Heavy hex footing strip + cyan emitter line
  const foot = new THREE.Mesh(new THREE.BoxGeometry(2.18, 0.12, 0.42), frameMat);
  foot.position.set(0, 0.06, 0);
  holder.add(foot);
  const footGlow = new THREE.Mesh(new THREE.BoxGeometry(1.92, 0.045, 0.45), cyanNeonMat);
  footGlow.position.set(0, 0.11, 0.02);
  holder.add(footGlow);

  applyPlanarWallUVs(holder, artMat, isSoftwareGl);
  return holder;
}

function buildCrystalSpireGlooWall(isSoftwareGl) {
  const holder = new THREE.Group();
  holder.name = "gloo_wall_crystal_spire";
  const crystalMat = new THREE.MeshStandardMaterial({
    map: getGlooSkinTexture("skin_gloo_crystal_spire"),
    color: 0xf0f9ff,
    emissive: 0x0284c7,
    emissiveIntensity: 0.28,
    roughness: 0.12,
    metalness: 0.32,
    transparent: true,
    opacity: 0.94,
    side: THREE.DoubleSide,
  });
  const shardGlowMat = new THREE.MeshBasicMaterial({ color: 0x67e8f9, transparent: true, opacity: 0.88 });
  const violetGlowMat = new THREE.MeshBasicMaterial({ color: 0xa78bfa, transparent: true, opacity: 0.72 });

  // 9 towering asymmetric faceted crystal prisms forming a sweeping protective crescent fortress
  const spires = [
    { x: -1.62, z: 0.44, r: 0.34, h: 1.92, tiltZ: 0.22, tiltX: -0.06, ry: 0.5 },
    { x: -1.16, z: 0.22, r: 0.44, h: 2.66, tiltZ: 0.14, tiltX: -0.04, ry: 0.2 },
    { x: -0.64, z: 0.08, r: 0.46, h: 2.24, tiltZ: 0.07, tiltX: 0.02, ry: 0.4 },
    { x: -0.22, z: 0.0,  r: 0.42, h: 2.04, tiltZ: 0.02, tiltX: 0.0, ry: 0.1 },
    { x: 0.22,  z: 0.0,  r: 0.42, h: 2.08, tiltZ: -0.02, tiltX: 0.0, ry: 0.6 },
    { x: 0.64,  z: 0.08, r: 0.46, h: 2.30, tiltZ: -0.07, tiltX: 0.02, ry: 0.3 },
    { x: 1.16,  z: 0.22, r: 0.44, h: 2.74, tiltZ: -0.14, tiltX: -0.04, ry: 0.8 },
    { x: 1.62,  z: 0.44, r: 0.34, h: 1.88, tiltZ: -0.22, tiltX: -0.06, ry: 0.2 },
  ];

  spires.forEach((s, idx) => {
    const geo = new THREE.CylinderGeometry(s.r * 0.16, s.r, s.h, 6, 1);
    geo.translate(0, s.h * 0.5, 0);
    const spire = new THREE.Mesh(geo, crystalMat);
    spire.position.set(s.x, 0, s.z);
    spire.rotation.set(s.tiltX, s.ry, s.tiltZ);
    spire.userData.applyWallArt = true;
    holder.add(spire);

    // Tapered crystalline cap tip
    const tipGeo = new THREE.ConeGeometry(s.r * 0.22, 0.38, 6);
    tipGeo.translate(0, s.h + 0.14, 0);
    const tip = new THREE.Mesh(tipGeo, idx % 2 === 0 ? shardGlowMat : violetGlowMat);
    tip.position.set(s.x, 0, s.z);
    tip.rotation.set(s.tiltX, s.ry, s.tiltZ);
    holder.add(tip);
  });

  // Low dense interlocking crystal core block sealing any gaps between prisms
  const coreGeo = new THREE.BoxGeometry(3.15, 1.38, 0.42);
  coreGeo.translate(0, 0.69, 0.12);
  const core = new THREE.Mesh(coreGeo, crystalMat);
  core.userData.applyWallArt = true;
  holder.add(core);

  // Diagonal outer crystal ribs glowing at the base
  const frostArc = new THREE.Mesh(
    new THREE.TorusGeometry(1.96, 0.055, 6, 18, Math.PI * 0.64),
    shardGlowMat
  );
  frostArc.rotation.x = Math.PI / 2;
  frostArc.rotation.z = Math.PI * 1.18;
  frostArc.position.set(0, 0.06, 1.18);
  holder.add(frostArc);

  applyPlanarWallUVs(holder, crystalMat, isSoftwareGl);
  return holder;
}

export function loadGlooWallTemplate(isSoftwareGl = false, skinId = "gloo_default") {
  if (skinId === "skin_gloo_hex_aegis") {
    return Promise.resolve(buildHexAegisGlooWall(isSoftwareGl));
  }
  if (skinId === "skin_gloo_crystal_spire") {
    return Promise.resolve(buildCrystalSpireGlooWall(isSoftwareGl));
  }
  return _baseGlooWallLoader(isSoftwareGl).then((tpl) => {
    if (!tpl) return null;
    const skinCfg = GLOO_SKIN_CONFIGS[skinId] || null;
    const isCustomSkin = !!skinCfg;
    const holder = new THREE.Group();
    holder.name = skinCfg ? skinCfg.name : "gloo_wall_holder";
    const rawBox = new THREE.Box3().setFromObject(tpl);
    const rawSize = new THREE.Vector3();
    rawBox.getSize(rawSize);
    if (Number.isFinite(rawSize.y) && rawSize.y > 0.1 && rawSize.y < 2.15) {
      tpl.scale.y *= 2.25 / rawSize.y;
    }
    tpl.rotation.y = Math.PI;
    tpl.updateMatrixWorld(true);
    const groundedBox = new THREE.Box3().setFromObject(tpl);
    const gCenter = new THREE.Vector3();
    groundedBox.getCenter(gCenter);
    tpl.position.set(-gCenter.x, Number.isFinite(groundedBox.min.y) ? -groundedBox.min.y : 0, -gCenter.z);

    const wallMat = createGlooIceMaterial(isCustomSkin ? skinId : "gloo_default");

    // Compute seamless planar UVs directly on the jagged curved 3D gloo wall mesh itself
    // so every custom mural wraps edge-to-edge across the entire shield silhouette (zero floating planes!)
    if (isCustomSkin) {
      holder.add(tpl);
      holder.updateMatrixWorld(true);
      const wallBox = new THREE.Box3().setFromObject(holder);
      const spanX = Math.max(0.001, wallBox.max.x - wallBox.min.x);
      const spanY = Math.max(0.001, wallBox.max.y - wallBox.min.y);
      const tmpV = new THREE.Vector3();

      tpl.traverse((child) => {
        if (!child.isMesh || !child.geometry || !child.geometry.attributes.position) return;
        const geo = child.geometry.clone();
        const posAttr = geo.attributes.position;
        const uvs = new Float32Array(posAttr.count * 2);
        child.updateWorldMatrix(true, false);
        for (let i = 0; i < posAttr.count; i++) {
          tmpV.set(posAttr.getX(i), posAttr.getY(i), posAttr.getZ(i)).applyMatrix4(child.matrixWorld);
          const u = THREE.MathUtils.clamp((tmpV.x - wallBox.min.x) / spanX, 0, 1);
          const v = THREE.MathUtils.clamp((tmpV.y - wallBox.min.y) / spanY, 0, 1);
          uvs[i * 2] = u;
          uvs[i * 2 + 1] = v;
        }
        geo.setAttribute("uv", new THREE.BufferAttribute(uvs, 2));
        child.geometry = geo;
        child.material = wallMat;
        child.castShadow = !isSoftwareGl;
        child.receiveShadow = true;
      });
    } else {
      tpl.traverse((child) => {
        if (child.isMesh) {
          child.material = wallMat;
          child.castShadow = !isSoftwareGl;
          child.receiveShadow = true;
        }
      });
      holder.add(tpl);
    }

    // Subtle curved frost glow tracing the base arc of the shield
    const frostArc = new THREE.Mesh(
      new THREE.TorusGeometry(2.05, 0.05, 6, 20, Math.PI * 0.62),
      new THREE.MeshBasicMaterial({ color: skinCfg ? skinCfg.arcColor : 0x7dd3fc, transparent: true, opacity: skinCfg ? 0.80 : 0.72 })
    );
    frostArc.rotation.x = Math.PI / 2;
    frostArc.rotation.z = Math.PI * 1.19;
    frostArc.position.set(0, 0.05, 1.32);
    holder.add(frostArc);
    return holder;
  });
}

export const CHARACTER_PALETTES = {
  chisel_dream:      { primary: 0x1e293b, accent: 0xfacc15, armor: 0x334155, visor: 0x38bdf8, skin: 0xd4a373 },
  chisel_dream_beta: { primary: 0x172554, accent: 0x38bdf8, armor: 0x1e3a8a, visor: 0xfacc15, skin: 0xd4a373 },
  kaelen:            { primary: 0x1e293b, accent: 0x22d3ee, armor: 0x334155, visor: 0x38bdf8, skin: 0xd4a373 },
  bonebruiser:       { primary: 0x2b1414, accent: 0xf97316, armor: 0x451a1a, visor: 0xef4444, skin: 0xd4a373 },
  defiers_anthem:    { primary: 0x1e1b4b, accent: 0xa855f7, armor: 0x312e81, visor: 0x22d3ee, skin: 0xd4a373 },
  futuristic_soldier:{ primary: 0x0f172a, accent: 0x38bdf8, armor: 0x1e293b, visor: 0x22d3ee, skin: 0xd4a373 },
  splatterella:      { primary: 0x2e1065, accent: 0xec4899, armor: 0x4c1d95, visor: 0xfacc15, skin: 0xe8be9e },
  steve_aegis:       { primary: 0x1e293b, accent: 0xf59e0b, armor: 0x334155, visor: 0x38bdf8, skin: 0xd4a373 },
};

// Exact measured upper-spine anchors keeping mochila_militar.glb flush with straps wrapped over the shoulders
const PACK_ANCHORS = {
  chisel_dream:      { x: 0.0, y: 1.22, z: -0.13, scale: 0.90 },
  chisel_dream_beta: { x: 0.0, y: 1.22, z: -0.15, scale: 0.90 },
  bonebruiser:       { x: 0.0, y: 1.22, z: -0.12, scale: 0.95 },
  defiers_anthem:    { x: 0.0, y: 1.22, z: -0.13, scale: 0.90 },
  futuristic_soldier:{ x: 0.0, y: 1.22, z: -0.13, scale: 0.90 },
  splatterella:      { x: 0.0, y: 1.18, z: -0.12, scale: 0.86 },
  steve_aegis:       { x: 0.0, y: 1.24, z: -0.14, scale: 0.90 },
  kaelen:            { x: 0.0, y: 0.36, z: -0.12, scale: 0.88 },
};

// Universal per-character parachute shoulder harness fit so straps & risers align cleanly on every operator
const CHUTE_ANCHORS = {
  chisel_dream:      { y: 1.38, z: -0.07, halfWidth: 0.175, strapH: 0.34, strapZ: 0.05 },
  chisel_dream_beta: { y: 1.38, z: -0.08, halfWidth: 0.175, strapH: 0.34, strapZ: 0.05 },
  bonebruiser:       { y: 1.40, z: -0.09, halfWidth: 0.21,  strapH: 0.38, strapZ: 0.06 },
  defiers_anthem:    { y: 1.37, z: -0.07, halfWidth: 0.165, strapH: 0.34, strapZ: 0.04 },
  futuristic_soldier:{ y: 1.38, z: -0.08, halfWidth: 0.175, strapH: 0.35, strapZ: 0.05 },
  splatterella:      { y: 1.34, z: -0.07, halfWidth: 0.155, strapH: 0.32, strapZ: 0.04 },
  steve_aegis:       { y: 1.39, z: -0.08, halfWidth: 0.18,  strapH: 0.35, strapZ: 0.05 },
  kaelen:            { y: 1.36, z: -0.08, halfWidth: 0.17,  strapH: 0.34, strapZ: 0.05 },
};

export const SKIN_COLORS = {
  skin_default: 0x475569,
  skin_solar_amber: 0xf59e0b,
  skin_cyber_cyan: 0x22d3ee,
  skin_crimson_apex: 0xef4444,
  skin_neon_violet: 0xa855f7,
  skin_arctic_blue: 0x38bdf8,
  skin_emerald_ops: 0x10b981,
  skin_royal_gold: 0xfacc15,
  skin_plasma_magenta: 0xec4899,
  skin_toxic_venom: 0x84cc16,
  skin_obsidian_gold: 0x18181b,
  skin_frost_diamond: 0x67e8f9,
};

let _sharedContactShadowTex = null;
function getContactShadowTexture() {
  if (!_sharedContactShadowTex) _sharedContactShadowTex = makeContactShadowTexture();
  return _sharedContactShadowTex;
}

function applyWeaponSkinToMesh(weaponMesh, skinId) {
  applySkinToWeaponGroup(weaponMesh, skinId);
}

function normalizeCharId(raw) {
  if (raw === "bonebruiser") return "bonebruiser";
  if (raw === "defiers_anthem") return "defiers_anthem";
  if (raw === "chisel_dream_beta") return "chisel_dream_beta";
  if (raw === "futuristic_soldier") return "futuristic_soldier";
  if (raw === "splatterella") return "splatterella";
  if (raw === "chisel_dream" || raw === "chimpanski") return "chisel_dream";
  // Removed placeholder characters (kaelen, steve_aegis) fall back to real GLB hero
  return "defiers_anthem";
}

export function createOperatorRig(charId = "defiers_anthem", skinId = "skin_default", isSoftwareGl = false, useRealBackpack = true) {
  let currentCharId = normalizeCharId(charId);
  const pal = CHARACTER_PALETTES[currentCharId] || CHARACTER_PALETTES.defiers_anthem;
  const root = new THREE.Group();

  // Soft realistic contact shadow grounded directly beneath the operator's boots
  const contactShadow = new THREE.Mesh(
    new THREE.PlaneGeometry(1.72, 1.72),
    new THREE.MeshBasicMaterial({
      map: getContactShadowTexture(),
      transparent: true,
      opacity: 0.96,
      depthWrite: false,
    })
  );
  contactShadow.rotation.x = -Math.PI / 2;
  contactShadow.position.y = 0.012;
  root.add(contactShadow);

  // ---- Custom GLB Group (J.B. Chimpanski) ----
  const customGroup = new THREE.Group();
  customGroup.name = "chimpanski_group";
  root.add(customGroup);

  // Subtle holographic loading beacon shown only while the 3D GLB initializes
  const loadingRing = new THREE.Mesh(
    new THREE.TorusGeometry(0.42, 0.025, 8, 28),
    new THREE.MeshBasicMaterial({ color: 0xfacc15, transparent: true, opacity: 0.75 })
  );
  loadingRing.rotation.x = Math.PI / 2;
  loadingRing.position.y = 0.9;
  customGroup.add(loadingRing);

  // Unified torso pivot keeps J.B. Chimpanski, mochila_militar.glb & tactical_rifle.glb 100% locked together!
  const customTorsoPivot = new THREE.Group();
  customTorsoPivot.name = "chimpanski_torso_pivot";
  customGroup.add(customTorsoPivot);

  const customWeaponMount = new THREE.Group();
  customWeaponMount.position.set(0.28, 0.98, 0.34);
  customWeaponMount.visible = false;
  customTorsoPivot.add(customWeaponMount);

  // Real 3D Military Backpack mount attached to the same leaning torso (zero clipping/drift!)
  const customPackMount = new THREE.Group();
  customPackMount.name = "custom_backpack_mount";
  customPackMount.position.set(0, 1.14, -0.20);
  customTorsoPivot.add(customPackMount);

  const customMuzzle = new THREE.Mesh(
    new THREE.SphereGeometry(0.14, 8, 8),
    new THREE.MeshBasicMaterial({ color: 0xffd166, transparent: true, opacity: 0.95 })
  );
  customMuzzle.position.set(0, 0.04, 0.85);
  customMuzzle.visible = false;
  customWeaponMount.add(customMuzzle);

  let customModel = null;
  let customWeaponModel = null;
  let currentWeaponId = "ar_valkyrie";

  function claimChimpanski() {
    if (!chimpanskiData) return;
    customGroup.remove(loadingRing);
    if (chimpanskiData.wrapper.parent && chimpanskiData.wrapper.parent !== customTorsoPivot) {
      chimpanskiData.wrapper.parent.remove(chimpanskiData.wrapper);
    }
    customTorsoPivot.add(chimpanskiData.wrapper);
    customModel = chimpanskiData.wrapper;
    customModel.position.set(0, 0, 0);
    customModel.rotation.set(0, 0, 0);
    customModel.scale.set(1, 1, 1);
    activeChimpanskiRig = rig;
  }

  loadChimpanskiTemplate(isSoftwareGl).then((data) => {
    if (!data) return;
    customGroup.remove(loadingRing);
    // Attach directly to the active player rig (avoids corrupting 193-bone SkinnedMesh by premature cloning)
    if (activeChimpanskiRig === null || activeChimpanskiRig === rig || currentCharId === "chimpanski") {
      claimChimpanski();
    }
  });

  let currentBackpackId = "vault_pack_default";
  let defaultPackLoaded = false;

  function animateCustomBackpack(packMount, t) {
    if (!packMount || !packMount.visible) return;
    for (let i = 0; i < packMount.children.length; i++) {
      const ch = packMount.children[i];
      if (!ch.userData || !ch.userData.isCustomPack) continue;
      ch.traverse((node) => {
        if (!node.userData) return;
        if (node.userData.animSpin) {
          node.rotation.z = t * (node.name ? 3.2 : 5.5);
        }
        if (node.userData.animPulse) {
          const p = 0.92 + Math.sin(t * 5.2) * 0.14;
          node.scale.set(p, p, p);
        }
        if (node.userData.animFlap) {
          const s = node.userData.animFlap;
          node.rotation.y = s * (0.34 + Math.sin(t * 2.8) * 0.14);
        }
      });
    }
  }

  // ---- Static-GLB Free Fire Bundle Rig Helper (Bonebruiser Scorch & Defier's Anthem) ----
  function createBundleSlot(name, accentHex, loaderFn) {
    const group = new THREE.Group();
    group.name = `${name}_group`;
    group.visible = false;
    root.add(group);

    const ring = new THREE.Mesh(
      new THREE.TorusGeometry(0.42, 0.025, 8, 28),
      new THREE.MeshBasicMaterial({ color: accentHex, transparent: true, opacity: 0.78 })
    );
    ring.rotation.x = Math.PI / 2;
    ring.position.y = 0.9;
    group.add(ring);

    const torsoPivot = new THREE.Group();
    torsoPivot.name = `${name}_torso_pivot`;
    group.add(torsoPivot);

    const weaponSocket = WEAPON_SOCKETS[name] || WEAPON_SOCKETS.defiers_anthem;
    const weaponMountSlot = new THREE.Group();
    weaponMountSlot.name = `${name}_right_hand_weapon_socket`;
    weaponMountSlot.position.set(weaponSocket.x, weaponSocket.y, weaponSocket.z);
    weaponMountSlot.visible = false;
    torsoPivot.add(weaponMountSlot);

    const packAnchor = { ...(PACK_ANCHORS[name] || { x: 0, y: 1.16, z: -0.11, scale: 0.88 }) };
    const packMountSlot = new THREE.Group();
    packMountSlot.position.set(packAnchor.x, packAnchor.y, packAnchor.z);
    torsoPivot.add(packMountSlot);

    const muzzleSlot = new THREE.Mesh(
      new THREE.SphereGeometry(0.16, 10, 10),
      new THREE.MeshBasicMaterial({ color: 0xfff3c4, transparent: true, opacity: 0.98 })
    );
    const muzzleSlotOuter = new THREE.Mesh(
      new THREE.SphereGeometry(0.28, 8, 8),
      new THREE.MeshBasicMaterial({ color: 0xff8c1a, transparent: true, opacity: 0.55, depthWrite: false })
    );
    muzzleSlot.add(muzzleSlotOuter);
    muzzleSlot.position.set(0, 0.04, 0.85);
    muzzleSlot.visible = false;
    weaponMountSlot.add(muzzleSlot);

    const slot = {
      group,
      ring,
      torsoPivot,
      weaponMount: weaponMountSlot,
      weaponSocket,
      packMount: packMountSlot,
      packAnchor,
      muzzle: muzzleSlot,
      weaponModel: null,
      retargetRig: null,
      retargetBones: null,
      skeleton: null,
      loaded: false,
      loading: false,
      ensureLoaded() {
        if (slot.loaded || slot.loading) return;
        slot.loading = true;
        loaderFn(isSoftwareGl).then((mesh) => {
          if (!mesh) {
            slot.loading = false;
            return;
          }
          let meshCount = 0;
          mesh.traverse((c) => {
            if (!c.isMesh) return;
            meshCount++;
            c.frustumCulled = false;
            if (!c.material) return;
            const mats = Array.isArray(c.material) ? c.material : [c.material];
            mats.forEach((m) => {
              if (!m) return;
              if (m.map && "colorSpace" in m.map) m.map.colorSpace = THREE.SRGBColorSpace;
              if (m.emissiveMap && "colorSpace" in m.emissiveMap) m.emissiveMap.colorSpace = THREE.SRGBColorSpace;
              if (typeof m.metalness === "number" && m.metalness > 0.65 && typeof m.roughness === "number" && m.roughness > 0.72) {
                m.metalness = 0.25;
                m.roughness = 0.56;
              }
              if (typeof m.roughness === "number" && m.roughness > 0.88) m.roughness = 0.72;
              if ("envMapIntensity" in m) m.envMapIntensity = 1.15;
              m.side = THREE.DoubleSide;
              m.needsUpdate = true;
            });
          });
          if (meshCount === 0) {
            slot.loading = false;
            return;
          }
          // Calibrate backpack anchor and auto-rig BEFORE attaching to torsoPivot (strict local space!)
          try {
            mesh.position.set(0, 0, 0);
            mesh.quaternion.identity();
            mesh.scale.set(1, 1, 1);
            mesh.updateMatrixWorld(true);
            const mb = new THREE.Box3().setFromObject(mesh);
            const mSize = new THREE.Vector3();
            mb.getSize(mSize);
            if (Number.isFinite(mSize.y) && mSize.y > 0.8) {
              const targetY = THREE.MathUtils.clamp(mb.min.y + mSize.y * 0.69, 0.95, 1.38);
              const safeBackZ = Math.min(packAnchor.z, -0.105);
              packAnchor.y = targetY;
              packAnchor.z = safeBackZ;
              packMountSlot.position.set(0, targetY, safeBackZ);
            }
          } catch (_) {}
          let rigged = null;
          try {
            rigged = autoRigStaticHumanoid(mesh, name);
            if (rigged) {
              slot.skeleton = rigged.skeleton;
            }
          } catch (err) {
            reportGlbError(`Auto-rig warning (${name}): ${(err && err.message) || err}`);
          }
          group.remove(ring);
          torsoPivot.add(mesh);
          if (rigged) {
            try {
              slot.retargetRig = captureCanonicalRigData(mesh, torsoPivot, true);
              slot.retargetBones = slot.retargetRig.bones;
            } catch (err) {
              reportGlbError(`Retarget capture warning (${name}): ${(err && err.message) || err}`);
            }
          }
          slot.loaded = true;
          slot.loading = false;
          try {
            if (typeof syncActiveVisibility === "function") syncActiveVisibility();
            if (currentBackpackId && typeof rig !== "undefined") rig.setBackpackStyle(currentBackpackId);
            if (slot.weaponModel && typeof rig !== "undefined") applyWeaponSkinToMesh(slot.weaponModel, rig.skinId);
          } catch (_) {}
        }).catch(() => {
          slot.loading = false;
        });
      },
    };
    return slot;
  }

  const chiselSlot = createBundleSlot("chisel_dream", CHARACTER_PALETTES.chisel_dream.accent, loadChiselDreamAlfaTemplate);
  const chiselBetaSlot = createBundleSlot("chisel_dream_beta", CHARACTER_PALETTES.chisel_dream_beta.accent, loadChiselDreamBetaTemplate);
  const boneSlot = createBundleSlot("bonebruiser", CHARACTER_PALETTES.bonebruiser.accent, loadBonebruiserTemplate);
  const defierSlot = createBundleSlot("defiers_anthem", CHARACTER_PALETTES.defiers_anthem.accent, loadDefiersAnthemTemplate);
  const soldierSlot = createBundleSlot("futuristic_soldier", CHARACTER_PALETTES.futuristic_soldier.accent, () => Promise.resolve(null));
  soldierSlot.mixer = null;
  soldierSlot.actions = {};
  soldierSlot.activeActionName = "";
  soldierSlot.retargetBones = null;
  soldierSlot.ensureLoaded = function ensureSoldierLoaded() {
    if (soldierSlot.loaded || soldierSlot.loading) return;
    soldierSlot.loading = true;
    loadFuturisticSoldierAsset().then((data) => {
      if (!data || !data.scene) {
        soldierSlot.loading = false;
        return;
      }
      const cloned = cloneSkinnedRoot(data.scene);
      soldierSlot.group.remove(soldierSlot.ring);
      soldierSlot.torsoPivot.add(cloned);
      soldierSlot.torsoPivot.updateMatrixWorld(true);
      soldierSlot.retargetRig = captureCanonicalRigData(cloned, soldierSlot.torsoPivot, false);
      soldierSlot.retargetBones = soldierSlot.retargetRig.bones;
      if (data.animations && data.animations.length > 0) {
        const mixer = new THREE.AnimationMixer(cloned);
        data.animations.forEach((clip) => {
          soldierSlot.actions[clip.name] = mixer.clipAction(clip);
        });
        const idleClip = soldierSlot.actions.Idle || soldierSlot.actions.Rifle_stand || Object.values(soldierSlot.actions)[0];
        if (idleClip) {
          idleClip.play();
          soldierSlot.activeActionName = idleClip.getClip().name;
        }
        soldierSlot.mixer = mixer;
      }
      soldierSlot.loaded = true;
      soldierSlot.loading = false;
      try {
        if (typeof syncActiveVisibility === "function") syncActiveVisibility();
        if (currentBackpackId && typeof rig !== "undefined") rig.setBackpackStyle(currentBackpackId);
        if (soldierSlot.weaponModel && typeof rig !== "undefined") applyWeaponSkinToMesh(soldierSlot.weaponModel, rig.skinId);
      } catch (_) {}
    }).catch(() => {
      soldierSlot.loading = false;
    });
  };
  const splatterSlot = createBundleSlot("splatterella", CHARACTER_PALETTES.splatterella.accent, () => Promise.resolve(null));
  splatterSlot.mixer = null;
  splatterSlot.mainAction = null;
  splatterSlot.retargetBones = null;
  splatterSlot.retargetRig = null;
  splatterSlot.ensureLoaded = function ensureSplatterLoaded() {
    if (splatterSlot.loaded || splatterSlot.loading) return;
    splatterSlot.loading = true;
    loadSplatterellaAsset().then((data) => {
      if (!data || !data.scene) {
        splatterSlot.loading = false;
        return;
      }
      const cloned = cloneSkinnedRoot(data.scene);
      splatterSlot.group.remove(splatterSlot.ring);
      splatterSlot.torsoPivot.add(cloned);
      splatterSlot.torsoPivot.updateMatrixWorld(true);
      splatterSlot.retargetRig = captureCanonicalRigData(cloned, splatterSlot.torsoPivot, false);
      splatterSlot.retargetBones = splatterSlot.retargetRig.bones;
      if (data.animations && data.animations.length > 0) {
        const mixer = new THREE.AnimationMixer(cloned);
        const action = mixer.clipAction(data.animations[0]);
        splatterSlot.mixer = mixer;
        splatterSlot.mainAction = action;
      }
      splatterSlot.loaded = true;
      splatterSlot.loading = false;
      try {
        if (typeof syncActiveVisibility === "function") syncActiveVisibility();
        if (currentBackpackId && typeof rig !== "undefined") rig.setBackpackStyle(currentBackpackId);
        if (splatterSlot.weaponModel && typeof rig !== "undefined") applyWeaponSkinToMesh(splatterSlot.weaponModel, rig.skinId);
      } catch (_) {}
    }).catch(() => {
      splatterSlot.loading = false;
    });
  };
  // Local per-rig cache of resolved real GLB animation drivers + priority Animation Controller
  const animController = createSkeletalAnimationController();
  const emoteDrivers = {};
  const actionDrivers = {};
  let soldierDriver = null;
  let lastEmoteApplied = false;
  let soldierActionOverride = false;
  let lastSoldierOverride = false;
  let deathElapsed = 0;
  let lastFrameDt = 0.016;
  getSharedSoldierDriver().then((drv) => { soldierDriver = drv; });
  function ensureEmoteDriver(emoteId) {
    if (!emoteId || !REAL_EMOTE_GLB_FILES[emoteId]) return null;
    if (emoteDrivers[emoteId] !== undefined) return emoteDrivers[emoteId];
    emoteDrivers[emoteId] = null;
    getSharedEmoteDriver(emoteId).then((drv) => {
      emoteDrivers[emoteId] = drv;
    });
    return null;
  }
  function ensureActionDriver(actionKey) {
    if (!actionKey || !REAL_ACTION_GLB_FILES[actionKey]) return null;
    if (actionDrivers[actionKey] !== undefined) return actionDrivers[actionKey];
    actionDrivers[actionKey] = null;
    getSharedActionDriver(actionKey).then((drv) => {
      actionDrivers[actionKey] = drv;
    });
    return null;
  }
  function pickCombatActionKey(speed, aiming, recoil, isSprinting) {
    if (recoil > 0.08) return "shoot_rifle";
    if (aiming) return "aim_rifle";
    if (isSprinting) return "sprint_soldier";
    if (speed > 2.2) return "run_soldier";
    return "stand_fight";
  }
  function getActiveSlotForChar(cId) {
    if (cId === "chisel_dream") return chiselSlot;
    if (cId === "chisel_dream_beta") return chiselBetaSlot;
    if (cId === "bonebruiser") return boneSlot;
    if (cId === "defiers_anthem") return defierSlot;
    if (cId === "futuristic_soldier") return soldierSlot;
    if (cId === "splatterella") return splatterSlot;
    if (cId === "steve_aegis") return steveSlot;
    return null;
  }
  function resetAllRetargetRigs() {
    resetCanonicalRigBones(chiselSlot.retargetRig);
    resetCanonicalRigBones(chiselBetaSlot.retargetRig);
    resetCanonicalRigBones(boneSlot.retargetRig);
    resetCanonicalRigBones(defierSlot.retargetRig);
    resetCanonicalRigBones(soldierSlot.retargetRig);
    resetCanonicalRigBones(splatterSlot.retargetRig);
    resetCanonicalRigBones(steveSlot.retargetRig);
    resetCanonicalRigBones(kaelenRetargetBones);
  }
  const steveSlot = createBundleSlot("steve_aegis", CHARACTER_PALETTES.steve_aegis.accent, () => Promise.resolve(null));
  steveSlot.bones = null;
  steveSlot.retargetBones = null;
  steveSlot.retargetRig = null;
  steveSlot.ensureLoaded = function ensureSteveLoaded() {
    if (steveSlot.loaded || steveSlot.loading) return;
    steveSlot.loading = true;
    loadSteveAegisSource().then((src) => {
      if (!src) {
        steveSlot.loading = false;
        return;
      }
      const inst = buildSteveInstance(src);
      steveSlot.group.remove(steveSlot.ring);
      steveSlot.torsoPivot.add(inst.wrapper);
      steveSlot.torsoPivot.updateMatrixWorld(true);
      steveSlot.bones = inst.bones;
      steveSlot.retargetRig = captureCanonicalRigData(inst.wrapper, steveSlot.torsoPivot, false);
      steveSlot.retargetBones = steveSlot.retargetRig.bones;
      steveSlot.loaded = true;
      steveSlot.loading = false;
      try {
        if (typeof syncActiveVisibility === "function") syncActiveVisibility();
      } catch (_) {}
    }).catch(() => {
      steveSlot.loading = false;
    });
  };
  if (currentCharId === "chisel_dream") chiselSlot.ensureLoaded();
  if (currentCharId === "chisel_dream_beta") chiselBetaSlot.ensureLoaded();
  if (currentCharId === "bonebruiser") boneSlot.ensureLoaded();
  if (currentCharId === "defiers_anthem") defierSlot.ensureLoaded();
  if (currentCharId === "futuristic_soldier") soldierSlot.ensureLoaded();
  if (currentCharId === "splatterella") splatterSlot.ensureLoaded();
  if (currentCharId === "steve_aegis") steveSlot.ensureLoaded();

  // ---- Procedural Articulated Group (Kaelen — Sleek Athletic Free Fire ~1.76m Proportions) ----
  const proceduralGroup = new THREE.Group();
  proceduralGroup.name = "kaelen_group";
  proceduralGroup.scale.set(0.88, 0.89, 0.88);
  root.add(proceduralGroup);

  const kaelenPal = CHARACTER_PALETTES.kaelen;
  const primaryMat = new THREE.MeshStandardMaterial({ color: 0x111827, roughness: 0.58, metalness: 0.28 });
  const hoodieMat = new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.68, metalness: 0.12 });
  const armorMat = new THREE.MeshStandardMaterial({ color: 0x334155, roughness: 0.34, metalness: 0.68 });
  const accentMat = new THREE.MeshStandardMaterial({
    color: kaelenPal.accent, roughness: 0.25, metalness: 0.45, emissive: kaelenPal.accent, emissiveIntensity: 0.42
  });
  const visorMat = new THREE.MeshStandardMaterial({
    color: 0x38bdf8, roughness: 0.1, metalness: 0.92, emissive: 0x0ea5e9, emissiveIntensity: 0.9
  });
  const skinMat = new THREE.MeshStandardMaterial({ color: kaelenPal.skin, roughness: 0.68, metalness: 0.04 });
  const hairMat = new THREE.MeshStandardMaterial({ color: 0xe2e8f0, roughness: 0.55, metalness: 0.1 });
  const soleMat = new THREE.MeshStandardMaterial({ color: 0xf8fafc, roughness: 0.5 });

  // Body pivot for walk/breathing/physics animation (feet grounded flush at y = 0.00m!)
  const body = new THREE.Group();
  body.position.y = 0.92;
  proceduralGroup.add(body);

  // Tapered pelvis & tactical utility belt
  const pelvis = new THREE.Mesh(new THREE.CylinderGeometry(0.18, 0.16, 0.18, 12), primaryMat);
  pelvis.scale.set(1.12, 1.0, 0.72);
  pelvis.castShadow = !isSoftwareGl;
  body.add(pelvis);

  const beltTrim = new THREE.Mesh(new THREE.CylinderGeometry(0.195, 0.195, 0.055, 12), accentMat);
  beltTrim.scale.set(1.12, 1.0, 0.74);
  beltTrim.position.y = 0.05;
  body.add(beltTrim);

  // Athletic tapered hoodie torso + chest plate
  const torso = new THREE.Mesh(new THREE.CylinderGeometry(0.24, 0.175, 0.56, 12), hoodieMat);
  torso.scale.set(1.08, 1.0, 0.66);
  torso.position.y = 0.34;
  torso.castShadow = !isSoftwareGl;
  body.add(torso);

  const vest = new THREE.Mesh(new THREE.BoxGeometry(0.42, 0.34, 0.28), armorMat);
  vest.position.y = 0.38;
  vest.castShadow = !isSoftwareGl;
  body.add(vest);

  // Dual glowing chest straps & tactical core
  [-0.13, 0.13].forEach((sx) => {
    const strap = new THREE.Mesh(new THREE.BoxGeometry(0.05, 0.37, 0.3), accentMat);
    strap.position.set(sx, 0.38, 0);
    body.add(strap);
  });
  const chestCore = new THREE.Mesh(new THREE.OctahedronGeometry(0.055, 0), visorMat);
  chestCore.position.set(0, 0.44, 0.16);
  body.add(chestCore);

  // Dynamic backpack pivot (sways with running, jump/fall & strafe physics!)
  const proceduralPackMount = new THREE.Group();
  proceduralPackMount.name = "procedural_backpack_mount";
  proceduralPackMount.position.set(0, 0.38, -0.2);
  body.add(proceduralPackMount);

  // Fallback sleek angled backpack with live comms antenna (replaced visually when mochila_militar.glb loads)
  const fallbackPack = new THREE.Group();
  const pack = new THREE.Mesh(new THREE.BoxGeometry(0.3, 0.36, 0.14), primaryMat);
  pack.castShadow = !isSoftwareGl;
  fallbackPack.add(pack);
  const packCore = new THREE.Mesh(new THREE.BoxGeometry(0.06, 0.26, 0.16), accentMat);
  packCore.position.set(0, 0.01, 0);
  fallbackPack.add(packCore);
  const antenna = new THREE.Mesh(new THREE.CylinderGeometry(0.012, 0.018, 0.42, 6), armorMat);
  antenna.position.set(-0.1, 0.34, 0);
  fallbackPack.add(antenna);
  const antTip = new THREE.Mesh(new THREE.SphereGeometry(0.025, 6, 6), visorMat);
  antTip.position.set(-0.1, 0.55, 0);
  fallbackPack.add(antTip);
  proceduralPackMount.add(fallbackPack);

  // Neck + sculpted head + masked face + silver tactical hair
  const neck = new THREE.Mesh(new THREE.CylinderGeometry(0.065, 0.08, 0.12, 10), skinMat);
  neck.position.y = 0.65;
  body.add(neck);

  const head = new THREE.Group();
  head.position.y = 0.82;
  body.add(head);

  const cranium = new THREE.Mesh(new THREE.SphereGeometry(0.145, 14, 12), skinMat);
  cranium.scale.set(0.95, 1.08, 1.02);
  cranium.castShadow = !isSoftwareGl;
  head.add(cranium);

  // Lower tactical mask
  const mask = new THREE.Mesh(new THREE.CylinderGeometry(0.132, 0.118, 0.12, 12), primaryMat);
  mask.position.set(0, -0.055, 0.02);
  mask.scale.set(0.96, 1.0, 1.0);
  head.add(mask);

  // Swept silver hair crown
  const hairBase = new THREE.Mesh(new THREE.SphereGeometry(0.15, 12, 10, 0, Math.PI * 2, 0, Math.PI * 0.56), hairMat);
  hairBase.position.set(0, 0.035, -0.01);
  head.add(hairBase);
  for (let i = -2; i <= 2; i++) {
    const spike = new THREE.Mesh(new THREE.ConeGeometry(0.048, 0.14, 5), hairMat);
    spike.position.set(i * 0.045, 0.15, 0.04 - Math.abs(i) * 0.02);
    spike.rotation.x = -0.35;
    spike.rotation.z = -i * 0.18;
    head.add(spike);
  }

  // Wrap-around glowing tactical visor
  const visor = new THREE.Mesh(new THREE.BoxGeometry(0.24, 0.068, 0.08), visorMat);
  visor.position.set(0, 0.02, 0.12);
  head.add(visor);

  // Modular Tactical Combat Helmet (toggled & tinted live from Vault!)
  const helmetGroup = new THREE.Group();
  helmetGroup.name = "tactical_helmet_group";
  const helmetMat = new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.34, metalness: 0.62 });
  const helmetAccentMat = new THREE.MeshStandardMaterial({ color: 0x22d3ee, emissive: 0x22d3ee, emissiveIntensity: 0.45, roughness: 0.25, metalness: 0.4 });
  const helmetShell = new THREE.Mesh(
    new THREE.SphereGeometry(0.172, 14, 10, 0, Math.PI * 2, 0, Math.PI * 0.58),
    helmetMat
  );
  helmetShell.position.set(0, 0.032, -0.006);
  helmetShell.scale.set(1.0, 1.04, 1.08);
  helmetGroup.add(helmetShell);
  const helmetBrow = new THREE.Mesh(new THREE.BoxGeometry(0.26, 0.034, 0.11), helmetAccentMat);
  helmetBrow.position.set(0, 0.072, 0.125);
  helmetGroup.add(helmetBrow);
  const helmetCrest = new THREE.Mesh(new THREE.BoxGeometry(0.055, 0.05, 0.26), helmetAccentMat);
  helmetCrest.position.set(0, 0.18, 0.0);
  helmetGroup.add(helmetCrest);
  [-0.165, 0.165].forEach((ex) => {
    const earGuard = new THREE.Mesh(new THREE.BoxGeometry(0.04, 0.11, 0.12), helmetMat);
    earGuard.position.set(ex, 0.0, -0.01);
    helmetGroup.add(earGuard);
  });
  helmetGroup.visible = false;
  head.add(helmetGroup);

  // Rounded shoulders + articulated upper/lower arms with elbows
  const leftArmPivot = new THREE.Group();
  leftArmPivot.position.set(-0.29, 0.54, 0);
  body.add(leftArmPivot);
  const leftPad = new THREE.Mesh(new THREE.SphereGeometry(0.1, 10, 8), armorMat);
  leftPad.scale.set(1.1, 0.85, 1.0);
  leftArmPivot.add(leftPad);
  const leftUpperArm = new THREE.Mesh(new THREE.CylinderGeometry(0.064, 0.056, 0.24, 10), hoodieMat);
  leftUpperArm.position.set(-0.01, -0.12, 0.01);
  leftUpperArm.castShadow = !isSoftwareGl;
  leftArmPivot.add(leftUpperArm);
  const leftElbowPivot = new THREE.Group();
  leftElbowPivot.position.set(-0.01, -0.23, 0.01);
  leftArmPivot.add(leftElbowPivot);
  const leftForearm = new THREE.Mesh(new THREE.CylinderGeometry(0.054, 0.048, 0.22, 10), hoodieMat);
  leftForearm.position.set(0, -0.11, 0.01);
  leftElbowPivot.add(leftForearm);
  const leftBand = new THREE.Mesh(new THREE.CylinderGeometry(0.058, 0.058, 0.055, 10), accentMat);
  leftBand.position.set(0, -0.14, 0.01);
  leftElbowPivot.add(leftBand);
  const leftGlove = new THREE.Mesh(new THREE.SphereGeometry(0.056, 8, 8), primaryMat);
  leftGlove.position.set(0, -0.23, 0.02);
  leftElbowPivot.add(leftGlove);

  const rightArmPivot = new THREE.Group();
  rightArmPivot.position.set(0.29, 0.54, 0);
  body.add(rightArmPivot);
  const rightPad = new THREE.Mesh(new THREE.SphereGeometry(0.1, 10, 8), armorMat);
  rightPad.scale.set(1.1, 0.85, 1.0);
  rightArmPivot.add(rightPad);
  const rightUpperArm = new THREE.Mesh(new THREE.CylinderGeometry(0.064, 0.056, 0.24, 10), hoodieMat);
  rightUpperArm.position.set(0.01, -0.12, 0.01);
  rightUpperArm.castShadow = !isSoftwareGl;
  rightArmPivot.add(rightUpperArm);
  const rightElbowPivot = new THREE.Group();
  rightElbowPivot.position.set(0.01, -0.23, 0.01);
  rightArmPivot.add(rightElbowPivot);
  const rightForearm = new THREE.Mesh(new THREE.CylinderGeometry(0.054, 0.048, 0.22, 10), hoodieMat);
  rightForearm.position.set(0, -0.11, 0.01);
  rightElbowPivot.add(rightForearm);
  const rightBand = new THREE.Mesh(new THREE.CylinderGeometry(0.058, 0.058, 0.055, 10), accentMat);
  rightBand.position.set(0, -0.14, 0.01);
  rightElbowPivot.add(rightBand);
  const rightGlove = new THREE.Mesh(new THREE.SphereGeometry(0.056, 8, 8), primaryMat);
  rightGlove.position.set(0, -0.23, 0.02);
  rightElbowPivot.add(rightGlove);

  // Right-Hand Weapon Attachment socket seated directly inside rightGlove palm!
  const weaponMount = new THREE.Group();
  weaponMount.name = "kaelen_right_hand_weapon_socket";
  weaponMount.position.set(WEAPON_SOCKETS.kaelen.x, WEAPON_SOCKETS.kaelen.y, WEAPON_SOCKETS.kaelen.z);
  rightElbowPivot.add(weaponMount);

  const muzzle = new THREE.Mesh(
    new THREE.SphereGeometry(0.16, 10, 10),
    new THREE.MeshBasicMaterial({ color: 0xfff3c4, transparent: true, opacity: 0.98 })
  );
  const muzzleOuter = new THREE.Mesh(
    new THREE.SphereGeometry(0.28, 8, 8),
    new THREE.MeshBasicMaterial({ color: 0xff8c1a, transparent: true, opacity: 0.55, depthWrite: false })
  );
  muzzle.add(muzzleOuter);
  muzzle.position.set(0, 0.04, 0.85);
  muzzle.visible = false;
  weaponMount.add(muzzle);

  // Sculpted articulated legs with TRUE knee hinges, calves, knee guards & grounded sneakers
  const leftLegPivot = new THREE.Group();
  leftLegPivot.position.set(-0.115, -0.05, 0);
  body.add(leftLegPivot);
  const leftThigh = new THREE.Mesh(new THREE.CylinderGeometry(0.084, 0.068, 0.39, 10), primaryMat);
  leftThigh.position.y = -0.195;
  leftThigh.castShadow = !isSoftwareGl;
  leftLegPivot.add(leftThigh);
  const leftKneePivot = new THREE.Group();
  leftKneePivot.position.set(0, -0.39, 0);
  leftLegPivot.add(leftKneePivot);
  const leftKnee = new THREE.Mesh(new THREE.SphereGeometry(0.066, 8, 8), accentMat);
  leftKnee.scale.set(1.0, 1.15, 0.6);
  leftKnee.position.set(0, 0, 0.05);
  leftKneePivot.add(leftKnee);
  const leftShin = new THREE.Mesh(new THREE.CylinderGeometry(0.066, 0.054, 0.37, 10), primaryMat);
  leftShin.position.y = -0.185;
  leftShin.castShadow = !isSoftwareGl;
  leftKneePivot.add(leftShin);
  const leftBoot = new THREE.Mesh(new THREE.BoxGeometry(0.135, 0.12, 0.25), armorMat);
  leftBoot.position.set(0, -0.39, 0.045);
  leftBoot.castShadow = !isSoftwareGl;
  leftKneePivot.add(leftBoot);
  const leftSole = new THREE.Mesh(new THREE.BoxGeometry(0.145, 0.045, 0.27), soleMat);
  leftSole.position.set(0, -0.46, 0.045);
  leftKneePivot.add(leftSole);

  const rightLegPivot = new THREE.Group();
  rightLegPivot.position.set(0.115, -0.05, 0);
  body.add(rightLegPivot);
  const rightThigh = new THREE.Mesh(new THREE.CylinderGeometry(0.084, 0.068, 0.39, 10), primaryMat);
  rightThigh.position.y = -0.195;
  rightThigh.castShadow = !isSoftwareGl;
  rightLegPivot.add(rightThigh);
  const rightKneePivot = new THREE.Group();
  rightKneePivot.position.set(0, -0.39, 0);
  rightLegPivot.add(rightKneePivot);
  const rightKnee = new THREE.Mesh(new THREE.SphereGeometry(0.066, 8, 8), accentMat);
  rightKnee.scale.set(1.0, 1.15, 0.6);
  rightKnee.position.set(0, 0, 0.05);
  rightKneePivot.add(rightKnee);
  const rightShin = new THREE.Mesh(new THREE.CylinderGeometry(0.066, 0.054, 0.37, 10), primaryMat);
  rightShin.position.y = -0.185;
  rightShin.castShadow = !isSoftwareGl;
  rightKneePivot.add(rightShin);
  const rightBoot = new THREE.Mesh(new THREE.BoxGeometry(0.135, 0.12, 0.25), armorMat);
  rightBoot.position.set(0, -0.39, 0.045);
  rightBoot.castShadow = !isSoftwareGl;
  rightKneePivot.add(rightBoot);
  const rightSole = new THREE.Mesh(new THREE.BoxGeometry(0.145, 0.045, 0.27), soleMat);
  rightSole.position.set(0, -0.46, 0.045);
  rightKneePivot.add(rightSole);

  // Parachute canopy pivoted at shoulder harness (0, 1.36, -0.08) so risers NEVER detach on tilt/sway!
  const chute = new THREE.Group();
  chute.position.set(0, 1.36, -0.08);
  const harnessMat = new THREE.MeshStandardMaterial({ color: 0x0f172a, roughness: 0.55, metalness: 0.35 });
  const ringMat = new THREE.MeshStandardMaterial({ color: 0xfacc15, roughness: 0.28, metalness: 0.85 });
  // Twin shoulder straps + carabiner rings dynamically fitted to each operator's shoulder width & back depth
  const harnessGroup = new THREE.Group();
  const harnessStraps = [];
  const harnessRings = [];
  [-1, 1].forEach((side) => {
    const strap = new THREE.Mesh(new THREE.BoxGeometry(0.055, 0.34, 0.14), harnessMat);
    strap.position.set(side * 0.17, -0.14, 0.05);
    harnessGroup.add(strap);
    harnessStraps.push({ side, mesh: strap });
    const ring = new THREE.Mesh(new THREE.TorusGeometry(0.04, 0.012, 6, 14), ringMat);
    ring.position.set(side * 0.17, 0.04, 0.0);
    ring.rotation.y = Math.PI / 2;
    harnessGroup.add(ring);
    harnessRings.push({ side, mesh: ring });
  });
  chute.add(harnessGroup);
  const canopyGroup = new THREE.Group();
  const canopy = new THREE.Mesh(
    new THREE.SphereGeometry(2.05, 16, 9, 0, Math.PI * 2, 0, Math.PI * 0.48),
    new THREE.MeshStandardMaterial({ color: pal.accent, roughness: 0.58, metalness: 0.06, side: THREE.DoubleSide })
  );
  canopy.scale.set(1.28, 0.62, 0.84);
  canopy.position.set(0, 2.95, 0);
  canopyGroup.add(canopy);
  const canopyBand = new THREE.Mesh(
    new THREE.TorusGeometry(2.03, 0.075, 6, 28),
    new THREE.MeshStandardMaterial({ color: 0xfacc15, emissive: 0xfacc15, emissiveIntensity: 0.35 })
  );
  canopyBand.rotation.x = Math.PI / 2;
  canopyBand.scale.set(1.28, 0.84, 1.0);
  canopyBand.position.set(0, 3.00, 0);
  canopyGroup.add(canopyBand);
  const cordMat = new THREE.LineBasicMaterial({ color: 0xe2e8f0 });
  const chuteCords = [];
  [[-1.85, -0.82], [1.85, -0.82], [-1.85, 0.82], [1.85, 0.82]].forEach(([cx, cz]) => {
    const geom = new THREE.BufferGeometry().setFromPoints([
      new THREE.Vector3(cx, 3.05, cz),
      new THREE.Vector3(cx > 0 ? 0.17 : -0.17, 0.04, 0),
    ]);
    const line = new THREE.Line(geom, cordMat);
    canopyGroup.add(line);
    chuteCords.push({ cx, cz, geom });
  });
  chute.add(canopyGroup);
  let ramChuteMesh = null;
  let pendingChutePrimary = null;
  chute.visible = false;
  root.add(chute);

  function applyChuteFit(charIdToFit) {
    const a = CHUTE_ANCHORS[charIdToFit] || CHUTE_ANCHORS.defiers_anthem;
    chute.position.set(0, a.y, a.z);
    harnessStraps.forEach(({ side, mesh }) => {
      mesh.scale.set(1, a.strapH / 0.34, 1);
      mesh.position.set(side * a.halfWidth, -a.strapH * 0.41, a.strapZ);
    });
    harnessRings.forEach(({ side, mesh }) => {
      mesh.position.set(side * a.halfWidth, 0.04, 0.0);
    });
    chuteCords.forEach(({ cx, geom }) => {
      const pos = geom.getAttribute("position");
      if (pos) {
        pos.setXYZ(1, cx > 0 ? a.halfWidth : -a.halfWidth, 0.04, 0);
        pos.needsUpdate = true;
      }
    });
  }
  applyChuteFit(currentCharId);

  function tintRamChute(meshRoot, hexColor) {
    if (!meshRoot || !hexColor) return;
    meshRoot.traverse((c) => {
      if (!c.isMesh || !c.material) return;
      const mats = Array.isArray(c.material) ? c.material : [c.material];
      mats.forEach((m) => {
        if (m && m.color) m.color.set(hexColor);
      });
    });
  }

  // Seamlessly upgrade procedural parachute canopy to real 3D ram-air parachute from GitHub
  // while keeping the shoulder harness straps & carabiner rings visible on the character!
  let simpleChuteMesh = null;
  let currentChuteModel = "ram_air";
  loadRamAirParachuteTemplate().then((ramMesh) => {
    if (!ramMesh) return;
    ramChuteMesh = ramMesh;
    if (pendingChutePrimary) tintRamChute(ramChuteMesh, pendingChutePrimary);
    canopyGroup.visible = false;
    ramMesh.visible = currentChuteModel !== "simple";
    chute.add(ramMesh);
  });
  function ensureSimpleChuteLoaded() {
    if (simpleChuteMesh) {
      simpleChuteMesh.visible = currentChuteModel === "simple";
      return;
    }
    loadSimpleParachuteTemplate().then((scMesh) => {
      if (!scMesh) return;
      simpleChuteMesh = scMesh;
      if (pendingChutePrimary) tintRamChute(simpleChuteMesh, pendingChutePrimary);
      canopyGroup.visible = false;
      simpleChuteMesh.visible = currentChuteModel === "simple";
      chute.add(scMesh);
    });
  }

  // Free Fire-style secondary spring physics state
  const phys = {
    squash: 0,
    squashVel: 0,
    leanX: 0,
    leanZ: 0,
    twistY: 0,
    crouchBlend: 0,
    airBlend: 0,
    packPitch: 0,
    packPitchVel: 0,
    packRoll: 0,
    packRollVel: 0,
    packBounceY: 0,
    flinchX: 0,
    flinchZ: 0,
    chuteTiltX: 0,
    chuteTiltZ: 0,
    hitFlashTimer: 0,
    dead: false,
    deathProgress: 0,
  };

  let backpackVisible = useRealBackpack;
  let proneBlend = 0;
  let chutePreviewActive = false;
  let activeEmoteId = "";
  let emoteStartMs = 0;
  let emoteEndMs = 0;
  let customChuteColorSet = false;

  // Optional glowing accent halo on back mount for Vault backpack skin differentiation
  const packAuraMat = new THREE.MeshBasicMaterial({ color: 0x22d3ee, transparent: true, opacity: 0.55 });
  const packAura = new THREE.Mesh(new THREE.TorusGeometry(0.24, 0.015, 6, 18), packAuraMat);
  packAura.position.set(0, 0.02, -0.14);
  packAura.visible = false;
  proceduralPackMount.add(packAura);

  function syncActiveVisibility() {
    // Always keep the player's OWN equipped character visible — and show procedural fallback while any GLB loads!
    const isChisel = currentCharId === "chisel_dream";
    const isChiselBeta = currentCharId === "chisel_dream_beta";
    const isKaelen = currentCharId === "kaelen";
    const isBone = currentCharId === "bonebruiser";
    const isDefier = currentCharId === "defiers_anthem";
    const isSoldier = currentCharId === "futuristic_soldier";
    const isSplatter = currentCharId === "splatterella";
    const isSteve = currentCharId === "steve_aegis";
    const activeSlot = getActiveSlotForChar(currentCharId);
    const slotLoaded = activeSlot ? !!activeSlot.loaded : false;
    const showFallback = isKaelen || (activeSlot ? !slotLoaded : true);
    customGroup.visible = false;
    proceduralGroup.visible = showFallback;
    if (showFallback && !isKaelen) {
      const p = CHARACTER_PALETTES[currentCharId] || CHARACTER_PALETTES.defiers_anthem;
      primaryMat.color.setHex(p.primary);
      hoodieMat.color.setHex(p.primary);
      armorMat.color.setHex(p.armor);
      accentMat.color.setHex(p.accent);
      accentMat.emissive.setHex(p.accent);
      visorMat.color.setHex(p.visor);
      visorMat.emissive.setHex(p.visor);
      skinMat.color.setHex(p.skin);
    }
    chiselSlot.group.visible = isChisel && slotLoaded;
    chiselBetaSlot.group.visible = isChiselBeta && slotLoaded;
    boneSlot.group.visible = isBone && slotLoaded;
    defierSlot.group.visible = isDefier && slotLoaded;
    soldierSlot.group.visible = isSoldier && slotLoaded;
    splatterSlot.group.visible = isSplatter && slotLoaded;
    steveSlot.group.visible = isSteve && slotLoaded;
    if (isChisel) chiselSlot.ensureLoaded();
    if (isChiselBeta) chiselBetaSlot.ensureLoaded();
    if (isBone) boneSlot.ensureLoaded();
    if (isDefier) defierSlot.ensureLoaded();
    if (isSoldier) soldierSlot.ensureLoaded();
    if (isSplatter) splatterSlot.ensureLoaded();
    if (isSteve) steveSlot.ensureLoaded();
    rig.muzzle = slotLoaded && activeSlot ? activeSlot.muzzle : muzzle;
    applyChuteFit(currentCharId);
    if (!customChuteColorSet) {
      const p = CHARACTER_PALETTES[currentCharId] || CHARACTER_PALETTES.defiers_anthem;
      canopy.material.color.setHex(p.accent);
    }
  }

  proceduralGroup.updateMatrixWorld(true);
  const kaelenRetargetBones = {
    hips: captureCharSpaceBoneRest(body, proceduralGroup),
    head: captureCharSpaceBoneRest(head, proceduralGroup),
    upperArmL: captureCharSpaceBoneRest(leftArmPivot, proceduralGroup),
    lowerArmL: captureCharSpaceBoneRest(leftElbowPivot, proceduralGroup),
    upperArmR: captureCharSpaceBoneRest(rightArmPivot, proceduralGroup),
    lowerArmR: captureCharSpaceBoneRest(rightElbowPivot, proceduralGroup),
    thighL: captureCharSpaceBoneRest(leftLegPivot, proceduralGroup),
    calfL: captureCharSpaceBoneRest(leftKneePivot, proceduralGroup),
    thighR: captureCharSpaceBoneRest(rightLegPivot, proceduralGroup),
    calfR: captureCharSpaceBoneRest(rightKneePivot, proceduralGroup),
  };
  function resetTargetRigBones(targetBones) {
    if (!targetBones) return;
    for (let i = 0; i < CANONICAL_BONE_ORDER.length; i++) {
      const tInfo = targetBones[CANONICAL_BONE_ORDER[i]];
      if (!tInfo) continue;
      tInfo.bone.quaternion.copy(tInfo.restLocalQ);
      tInfo.bone.position.copy(tInfo.restLocalPos);
    }
  }
  const _hipQuatTmp = new THREE.Quaternion();
  const _hipEulerTmp = new THREE.Euler(0, 0, 0, "XYZ");
  function applyHipDeltaToPivot(pivot, sample, baseX = 0, baseY = 0, baseZ = 0, maxXZ = 0.28, maxY = 0.42) {
    if (!sample) {
      pivot.position.set(baseX, baseY, baseZ);
      pivot.rotation.set(0, 0, 0);
      return;
    }
    const hd = sample.hipPosDelta;
    const dx = THREE.MathUtils.clamp(hd.x, -maxXZ, maxXZ);
    const dy = THREE.MathUtils.clamp(hd.y, -maxY, maxY);
    const dz = THREE.MathUtils.clamp(hd.z, -maxXZ, maxXZ);
    pivot.position.set(baseX + dx, baseY + dy, baseZ + dz);
    const hq = sample.deltas && sample.deltas.hips;
    if (hq) {
      _hipQuatTmp.copy(hq);
      _hipEulerTmp.setFromQuaternion(_hipQuatTmp, "XYZ");
      pivot.rotation.set(_hipEulerTmp.x, _hipEulerTmp.y, _hipEulerTmp.z);
    } else {
      pivot.rotation.set(0, 0, 0);
    }
  }
  function desiredSoldierClip(dropping, crouching, moveAmt, isMelee) {
    if (!dropping && crouching) return isMelee ? "Crouch" : "Rifle_crouch";
    if (moveAmt > 0.35) return isMelee ? "Run" : "Rifle_run";
    if (moveAmt > 0.08) return isMelee ? "Walk" : "Rifle_stand";
    return isMelee ? "Idle" : "Rifle_stand";
  }

  const rig = {
    root,
    body,
    head,
    contactShadow,
    leftArmPivot,
    rightArmPivot,
    leftLegPivot,
    rightLegPivot,
    weaponMount,
    muzzle: currentCharId === "chisel_dream" ? chiselSlot.muzzle : (currentCharId === "chisel_dream_beta" ? chiselBetaSlot.muzzle : muzzle),
    chute,
    materials: { primaryMat, hoodieMat, armorMat, accentMat, visorMat, skinMat, hairMat, soleMat, helmetMat, helmetAccentMat },
    weaponModel: null,
    skinId,
    isChimpanskiLoaded: () => false,
    claimChimpanski() {},
    updateAnim(dt = 0.016) {
      const d = Math.min(0.05, Math.max(0.001, dt || 0.016));
      lastFrameDt = d;
      const emActive = !!activeEmoteId && performance.now() < emoteEndMs;
      // Pause soldier native mixer whenever retargeted GLB emote/action/death owns the skeleton (zero conflicts!)
      if (soldierSlot.mixer && currentCharId === "futuristic_soldier" && !emActive && !soldierActionOverride && !phys.dead) {
        if (lastSoldierOverride) {
          resetCanonicalRigBones(soldierSlot.retargetRig);
          const act = soldierSlot.actions && soldierSlot.actions[soldierSlot.activeActionName];
          if (act) act.reset().fadeIn(0.18).play();
          lastSoldierOverride = false;
        }
        soldierSlot.mixer.update(d);
      }
      if (splatterSlot.mixer && currentCharId === "splatterella" && emActive && activeEmoteId === "emote_criss_cross" && !phys.dead) {
        splatterSlot.mixer.update(d);
      }
    },
    getAnimDebugState() {
      const activeSlot = getActiveSlotForChar(currentCharId);
      const rRig = activeSlot ? activeSlot.retargetRig : null;
      return {
        charId: currentCharId,
        rigType: activeSlot ? (rRig && rRig.isAutoRigged ? "auto_skinned_glb" : "native_skinned_glb") : "procedural",
        boneCount: rRig ? rRig.boneCount : (kaelenRetargetBones ? Object.keys(kaelenRetargetBones).length : 0),
        state: animController.getState(),
        prevState: animController.getPrevState(),
        blendWeight: Number(animController.getBlendWeight().toFixed(3)),
        activeEmote: activeEmoteId || null,
        soldierNativeAction: currentCharId === "futuristic_soldier" ? (soldierSlot.activeActionName || null) : null,
        soldierOverride: soldierActionOverride,
        loaded: activeSlot ? !!activeSlot.loaded : true,
      };
    },
    setCharacter(nextCharId) {
      const normalized = normalizeCharId(nextCharId);
      const changed = normalized !== currentCharId;
      currentCharId = normalized;
      syncActiveVisibility();
      if (changed) {
        equipWeaponVisual(currentWeaponId);
      }
    },
    setWeapon(nextWeaponId) {
      if (!nextWeaponId) return;
      const activeWeaponId = getActiveWeaponId();
      if (nextWeaponId === currentWeaponId && activeWeaponId === nextWeaponId) {
        return;
      }
      if (nextWeaponId !== currentWeaponId) {
        phys.swapTimer = 0.26;
      }
      currentWeaponId = nextWeaponId;
      equipWeaponVisual(nextWeaponId);
    },
    setWeaponSkin(nextSkinId) {
      rig.skinId = nextSkinId;
      applyWeaponSkinToMesh(rig.weaponModel, nextSkinId);
      applyWeaponSkinToMesh(chiselSlot.weaponModel, nextSkinId);
      applyWeaponSkinToMesh(chiselBetaSlot.weaponModel, nextSkinId);
      applyWeaponSkinToMesh(boneSlot.weaponModel, nextSkinId);
      applyWeaponSkinToMesh(defierSlot.weaponModel, nextSkinId);
      applyWeaponSkinToMesh(soldierSlot.weaponModel, nextSkinId);
      applyWeaponSkinToMesh(splatterSlot.weaponModel, nextSkinId);
      applyWeaponSkinToMesh(steveSlot.weaponModel, nextSkinId);
    },
    setBackpackVisible(visible) {
      backpackVisible = !!visible;
      chiselSlot.packMount.visible = backpackVisible;
      chiselBetaSlot.packMount.visible = backpackVisible;
      boneSlot.packMount.visible = backpackVisible;
      defierSlot.packMount.visible = backpackVisible;
      soldierSlot.packMount.visible = backpackVisible;
      splatterSlot.packMount.visible = backpackVisible;
      steveSlot.packMount.visible = backpackVisible;
      proceduralPackMount.visible = backpackVisible;
    },
    setBackpackStyle(nextBackpackId) {
      const id = nextBackpackId || "vault_pack_default";
      currentBackpackId = id;
      const isNone = id === "vault_pack_none";
      const isCustom = CUSTOM_BACKPACK_IDS.includes(id);
      const isGlbCustom = GLB_BACKPACK_IDS.includes(id);
      const isAnyCustom = isCustom || isGlbCustom;
      rig.setBackpackVisible(!isNone);

      const syncMount = (mount, scale) => {
        // Remove previous custom backpack meshes
        for (let i = mount.children.length - 1; i >= 0; i--) {
          if (mount.children[i].userData && mount.children[i].userData.isCustomPack) {
            mount.remove(mount.children[i]);
          }
        }
        // Toggle default GLB & fallback packs
        mount.children.forEach((child) => {
          if (child.userData && child.userData.isDefaultPack) {
            child.visible = !isAnyCustom && !isNone;
          } else if (child === fallbackPack) {
            child.visible = !isAnyCustom && !isNone && !defaultPackLoaded;
          }
        });
        if (isCustom) {
          const customMesh = buildCustomBackpackMesh(id, isSoftwareGl);
          const s = (scale || 0.9) * 1.12;
          customMesh.scale.set(s, s, s);
          mount.add(customMesh);
        }
      };

      syncMount(chiselSlot.packMount, chiselSlot.packAnchor.scale);
      syncMount(chiselBetaSlot.packMount, chiselBetaSlot.packAnchor.scale);
      syncMount(boneSlot.packMount, boneSlot.packAnchor.scale);
      syncMount(defierSlot.packMount, defierSlot.packAnchor.scale);
      syncMount(soldierSlot.packMount, soldierSlot.packAnchor.scale);
      syncMount(splatterSlot.packMount, splatterSlot.packAnchor.scale);
      syncMount(steveSlot.packMount, steveSlot.packAnchor.scale);
      syncMount(proceduralPackMount, PACK_ANCHORS.kaelen.scale);
      proceduralPackMount.position.set(PACK_ANCHORS.kaelen.x, PACK_ANCHORS.kaelen.y, PACK_ANCHORS.kaelen.z);

      if (isGlbCustom) {
        const reqId = id;
        loadElectrifyBunnyBackpackTemplate(isSoftwareGl).then((tpl) => {
          if (!tpl || currentBackpackId !== reqId) return;
          const attachGlb = (mount, scale) => {
            for (let i = mount.children.length - 1; i >= 0; i--) {
              if (mount.children[i].userData && mount.children[i].userData.isCustomPack) {
                mount.remove(mount.children[i]);
              }
            }
            const clone = tpl.clone(true);
            clone.userData.isCustomPack = true;
            const s = (scale || 0.9) * 1.12;
            clone.scale.set(s, s, s);
            mount.add(clone);
          };
          attachGlb(chiselSlot.packMount, chiselSlot.packAnchor.scale);
          attachGlb(chiselBetaSlot.packMount, chiselBetaSlot.packAnchor.scale);
          attachGlb(boneSlot.packMount, boneSlot.packAnchor.scale);
          attachGlb(defierSlot.packMount, defierSlot.packAnchor.scale);
          attachGlb(soldierSlot.packMount, soldierSlot.packAnchor.scale);
          attachGlb(splatterSlot.packMount, splatterSlot.packAnchor.scale);
          attachGlb(steveSlot.packMount, steveSlot.packAnchor.scale);
          attachGlb(proceduralPackMount, PACK_ANCHORS.kaelen.scale);
        });
      }

      if (id === "vault_pack_cyber") {
        packAuraMat.color.set("#22d3ee");
        packAura.visible = true;
      } else if (id === "vault_pack_gold") {
        packAuraMat.color.set("#facc15");
        packAura.visible = true;
      } else if (!isAnyCustom) {
        packAura.visible = false;
      } else {
        packAura.visible = false;
      }
    },
    setChuteStyle(primaryHex, accentHex, chuteId = "") {
      if (chuteId === "vault_chute_simple") {
        currentChuteModel = "simple";
        ensureSimpleChuteLoaded();
        if (ramChuteMesh) ramChuteMesh.visible = false;
        if (simpleChuteMesh) simpleChuteMesh.visible = true;
      } else if (chuteId) {
        currentChuteModel = "ram_air";
        if (ramChuteMesh) ramChuteMesh.visible = true;
        if (simpleChuteMesh) simpleChuteMesh.visible = false;
      }
      if (primaryHex) {
        canopy.material.color.set(primaryHex);
        pendingChutePrimary = primaryHex;
        if (ramChuteMesh) tintRamChute(ramChuteMesh, primaryHex);
        if (simpleChuteMesh) tintRamChute(simpleChuteMesh, primaryHex);
        customChuteColorSet = true;
      }
      if (accentHex) {
        canopyBand.material.color.set(accentHex);
        canopyBand.material.emissive.set(accentHex);
      }
    },
    setChutePreview(visible, primaryHex, accentHex, chuteId = "") {
      chutePreviewActive = !!visible;
      if (visible) {
        chute.scale.set(1, 1, 1);
      }
      if (primaryHex || accentHex || chuteId) {
        rig.setChuteStyle(primaryHex, accentHex, chuteId);
      }
    },
    setChuteDeploy(deployFrac, tiltX = 0, tiltZ = 0) {
      const d = THREE.MathUtils.clamp(deployFrac, 0, 1.16);
      if (d <= 0.02) {
        chute.visible = false;
        return;
      }
      chute.visible = true;
      const sxz = THREE.MathUtils.lerp(0.20, 1.0, Math.min(1.12, d));
      const sy = THREE.MathUtils.lerp(0.30, 1.0, Math.min(1.06, d * 1.1));
      chute.scale.set(sxz, sy, sxz);
      chute.rotation.set(
        THREE.MathUtils.clamp(tiltX, -0.22, 0.22),
        0,
        THREE.MathUtils.clamp(tiltZ, -0.22, 0.22)
      );
    },
    playEmote(emoteId, durationSec = 0) {
      const validId = (emoteId && REAL_EMOTE_GLB_FILES[emoteId]) ? emoteId : "";
      activeEmoteId = validId;
      const nowMs = performance.now();
      emoteStartMs = nowMs;
      if (validId) {
        const drv = ensureEmoteDriver(validId);
        // Play exact GLB clip duration (loop short clips ~1.07s to ~3.2s; otherwise play once cleanly)
        const rawDur = drv ? drv.duration : 0;
        const effectiveDur = durationSec > 0
          ? durationSec
          : (rawDur > 0 ? (rawDur < 1.8 ? rawDur * 3 : rawDur) : 6.0);
        emoteEndMs = nowMs + effectiveDur * 1000;
        if (validId === "emote_criss_cross" && currentCharId === "splatterella" && splatterSlot.mainAction) {
          splatterSlot.mainAction.reset().play();
        }
      } else {
        emoteEndMs = 0;
      }
      syncActiveVisibility();
    },
    stopEmote() {
      activeEmoteId = "";
      emoteEndMs = 0;
      if (lastEmoteApplied) {
        lastEmoteApplied = false;
        if (currentCharId === "futuristic_soldier" && soldierActionOverride) {
          soldierActionOverride = false;
          lastSoldierOverride = true;
        }
        resetAllRetargetRigs();
      }
      if (splatterSlot.mainAction) splatterSlot.mainAction.stop();
    },
    setFashionStyle(opts = {}) {
      if (opts.hoodieHex) hoodieMat.color.set(opts.hoodieHex);
      if (opts.pantsHex) primaryMat.color.set(opts.pantsHex);
      if (opts.accentHex) {
        accentMat.color.set(opts.accentHex);
        accentMat.emissive.set(opts.accentHex);
      }
      if (opts.hairHex) hairMat.color.set(opts.hairHex);
      if (opts.visorHex) {
        visorMat.color.set(opts.visorHex);
        visorMat.emissive.set(opts.visorHex);
      }
      if (opts.shoeHex) {
        armorMat.color.set(opts.shoeHex);
        soleMat.color.set(opts.shoeAccentHex || "#f8fafc");
      }
      if (typeof opts.maskVisible === "boolean") {
        mask.visible = opts.maskVisible;
      }
      if (opts.maskHex) {
        mask.material = primaryMat.clone();
        mask.material.color.set(opts.maskHex);
      }
      if (typeof opts.helmetVisible === "boolean") {
        helmetGroup.visible = opts.helmetVisible;
      }
      if (opts.helmetHex) {
        helmetMat.color.set(opts.helmetHex);
      }
      if (opts.helmetAccentHex) {
        helmetAccentMat.color.set(opts.helmetAccentHex);
        helmetAccentMat.emissive.set(opts.helmetAccentHex);
      }
      if (typeof opts.backpackId === "string" && opts.backpackId.length > 0) {
        rig.setBackpackStyle(opts.backpackId);
      } else if (typeof opts.backpackVisible === "boolean") {
        rig.setBackpackVisible(opts.backpackVisible);
      }
      if (opts.backpackAuraHex) {
        packAuraMat.color.set(opts.backpackAuraHex);
        packAura.visible = true;
      } else if (opts.backpackAuraHex === null) {
        packAura.visible = false;
      }
      if (opts.chuteHex || opts.chuteAccentHex || opts.chuteId) {
        rig.setChuteStyle(opts.chuteHex, opts.chuteAccentHex, opts.chuteId || "");
      }
    },
    kickJump() {
      phys.squashVel = 5.4;
      phys.packPitchVel = 3.6;
    },
    kickLand(strength = 1.0) {
      const s = Math.min(1.5, Math.max(0.3, strength));
      phys.squashVel = -6.2 * s;
      phys.packPitchVel = -4.8 * s;
    },
    kickHitFlash(impulseX = 0, impulseZ = 0) {
      phys.hitFlashTimer = 0.14;
      phys.flinchX = THREE.MathUtils.clamp(-impulseZ * 0.22 - 0.12, -0.32, 0.32);
      phys.flinchZ = THREE.MathUtils.clamp(impulseX * 0.22, -0.28, 0.28);
      if (accentMat) accentMat.emissiveIntensity = 1.85;
    },
    setDead(flag) {
      phys.dead = !!flag;
      if (!phys.dead) {
        phys.deathProgress = 0;
        deathElapsed = 0;
        root.rotation.x = 0;
        root.rotation.z = 0;
        soldierActionOverride = false;
        animController.reset();
        resetAllRetargetRigs();
      }
    },
    poseLobby(t) {
      deathElapsed = 0;
      chute.visible = chutePreviewActive;
      if (chutePreviewActive) {
        chute.rotation.set(0.08 + Math.sin(t * 1.4) * 0.04, Math.sin(t * 0.7) * 0.12, Math.cos(t * 1.2) * 0.04);
      }
      const nowMs = performance.now();
      const emActive = !!activeEmoteId && nowMs < emoteEndMs;
      const emT = emActive ? Math.max(0, (nowMs - emoteStartMs) * 0.001) : 0;
      if (!emActive) {
        if (activeEmoteId || lastEmoteApplied) {
          activeEmoteId = "";
          lastEmoteApplied = false;
          if (currentCharId === "futuristic_soldier") {
            soldierActionOverride = false;
            lastSoldierOverride = true;
          }
          resetAllRetargetRigs();
          if (splatterSlot.mainAction) splatterSlot.mainAction.stop();
        }
      }
      const emDrv = emActive ? ensureEmoteDriver(activeEmoteId) : null;
      const useSoldierIdle = !emActive && !!soldierDriver;
      if (useSoldierIdle && soldierDriver.getClipName() !== "Idle") {
        soldierDriver.setClip("Idle");
      }
      const lobbyPrimaryDrv = emActive ? emDrv : (useSoldierIdle ? soldierDriver : null);
      const lobbyCtx = {
        dead: false,
        emoteActive: emActive,
        dropping: false,
        dropStage: "PARACHUTE",
        reloading: false,
        recoil: 0,
        aiming: false,
        onGround: true,
        vy: 0,
        proning: false,
        crouching: false,
        speed: 0,
        yawVel: 0,
        fwd: 0,
        strafe: 0,
        aimPitch: 0,
        clipTime: emT,
        actionKey: emActive ? activeEmoteId : "lobby_idle",
        hasLocomotionDriver: false,
        hasActionDriver: !!lobbyPrimaryDrv,
      };
      const lobbyPose = animController.step(lobbyCtx, lastFrameDt, t, lobbyPrimaryDrv, true, null);

      contactShadow.visible = true;
      contactShadow.scale.set(1.0, 1.0, 1.0);
      root.rotation.x = 0;
      root.rotation.z = 0;
      root.scale.set(1, 1, 1);
      proceduralGroup.position.y = 0;
      chiselSlot.group.position.y = 0;
      chiselBetaSlot.group.position.y = 0;
      boneSlot.group.position.y = 0;
      defierSlot.group.position.y = 0;
      soldierSlot.group.position.y = 0;
      splatterSlot.group.position.y = 0;
      steveSlot.group.position.y = 0;
      proceduralPackMount.rotation.set(0, 0, 0);
      chiselSlot.packMount.rotation.set(0, 0, 0);
      chiselBetaSlot.packMount.rotation.set(0, 0, 0);
      boneSlot.packMount.rotation.set(0, 0, 0);
      defierSlot.packMount.rotation.set(0, 0, 0);
      soldierSlot.packMount.rotation.set(0, 0, 0);
      splatterSlot.packMount.rotation.set(0, 0, 0);
      steveSlot.packMount.rotation.set(0, 0, 0);
      animateCustomBackpack(proceduralPackMount, t);

      if (currentCharId === "steve_aegis") {
        steveSlot.ensureLoaded();
        steveSlot.weaponMount.visible = false;
        steveSlot.packMount.visible = backpackVisible;
        animateCustomBackpack(steveSlot.packMount, t);
        if (steveSlot.ring.parent === steveSlot.group) {
          steveSlot.ring.rotation.z = t * 2.2;
          steveSlot.ring.position.y = 0.9 + Math.sin(t * 3.0) * 0.12;
        }
        steveSlot.torsoPivot.scale.set(1, 1, 1);
        steveSlot.torsoPivot.position.set(0, 0, 0);
        steveSlot.torsoPivot.rotation.set(0, 0, 0);
        if (steveSlot.retargetRig) {
          if (emActive && emDrv) lastEmoteApplied = true;
          applyCanonicalPoseToRig(steveSlot.retargetRig, steveSlot.torsoPivot, lobbyPose.deltas, lobbyPose.hipPosDelta, null, 0.30, 0.38);
        }
        steveSlot.packMount.position.set(steveSlot.packAnchor.x, steveSlot.packAnchor.y, steveSlot.packAnchor.z);
        return;
      }

      if (currentCharId === "chisel_dream" || currentCharId === "chisel_dream_beta" || currentCharId === "bonebruiser" || currentCharId === "defiers_anthem" || currentCharId === "futuristic_soldier" || currentCharId === "splatterella") {
        const activeSlot = getActiveSlotForChar(currentCharId);
        activeSlot.ensureLoaded();
        activeSlot.weaponMount.visible = false;
        activeSlot.packMount.visible = backpackVisible;
        animateCustomBackpack(activeSlot.packMount, t);
        if (activeSlot.ring.parent === activeSlot.group) {
          activeSlot.ring.rotation.z = t * 2.2;
          activeSlot.ring.position.y = 0.9 + Math.sin(t * 3.0) * 0.12;
        }
        activeSlot.torsoPivot.scale.set(1, 1, 1);
        activeSlot.torsoPivot.position.set(0, 0, 0);
        activeSlot.torsoPivot.rotation.set(0, 0, 0);

        if (currentCharId === "futuristic_soldier") {
          if (emActive && emDrv && soldierSlot.retargetRig) {
            if (!soldierActionOverride) lastSoldierOverride = true;
            soldierActionOverride = true;
            lastEmoteApplied = true;
            applyCanonicalPoseToRig(soldierSlot.retargetRig, soldierSlot.torsoPivot, lobbyPose.deltas, lobbyPose.hipPosDelta, null, 0.30, 0.38);
          } else {
            if (soldierActionOverride) {
              soldierActionOverride = false;
              lastSoldierOverride = true;
            }
            if (soldierSlot.mixer && soldierSlot.actions) {
              const desired = soldierSlot.actions.Idle ? "Idle" : (soldierSlot.actions.Rifle_stand ? "Rifle_stand" : "");
              if (desired && soldierSlot.activeActionName !== desired) {
                const prev = soldierSlot.actions[soldierSlot.activeActionName];
                const next = soldierSlot.actions[desired];
                if (prev) prev.fadeOut(0.18);
                if (next) next.reset().fadeIn(0.18).play();
                soldierSlot.activeActionName = desired;
              }
            }
          }
        } else if (currentCharId === "splatterella") {
          if (emActive && activeEmoteId === "emote_criss_cross" && splatterSlot.mainAction) {
            lastEmoteApplied = true;
            if (!splatterSlot.mainAction.isRunning()) {
              splatterSlot.mainAction.reset().fadeIn(0.18).play();
            }
          } else if (splatterSlot.retargetRig) {
            if (splatterSlot.mainAction) splatterSlot.mainAction.stop();
            if (emActive && emDrv) lastEmoteApplied = true;
            applyCanonicalPoseToRig(splatterSlot.retargetRig, splatterSlot.torsoPivot, lobbyPose.deltas, lobbyPose.hipPosDelta, null, 0.30, 0.38);
          }
        } else if (activeSlot.retargetRig) {
          // Real 20-bone auto-rigged SkinnedMesh bundles (defiers_anthem, bonebruiser, chisel_dream, chisel_dream_beta)!
          if (emActive && emDrv) lastEmoteApplied = true;
          applyCanonicalPoseToRig(activeSlot.retargetRig, activeSlot.torsoPivot, lobbyPose.deltas, lobbyPose.hipPosDelta, null, 0.30, 0.38);
        }

        activeSlot.packMount.position.set(activeSlot.packAnchor.x, activeSlot.packAnchor.y + lobbyPose.hipPosDelta.y * 0.25, activeSlot.packAnchor.z);
        if (activeSlot.loaded) return;
      }

      // Kaelen (articulated rig): driven by smooth Animation Controller
      proceduralPackMount.visible = backpackVisible;
      weaponMount.position.set(0.01, -0.16, 0.24);
      if (emActive && emDrv) {
        lastEmoteApplied = true;
        weaponMount.visible = false;
        body.position.set(0, 0.92 + THREE.MathUtils.clamp(lobbyPose.hipPosDelta.y * 0.9, -0.35, 0.35), 0);
        applyCanonicalPoseToRig(kaelenRetargetBones, proceduralGroup, lobbyPose.deltas, null, null);
      } else {
        if (soldierDriver) {
          body.position.set(0, 0.92 + THREE.MathUtils.clamp(lobbyPose.hipPosDelta.y * 0.8, -0.18, 0.18), 0);
          applyCanonicalPoseToRig(kaelenRetargetBones, proceduralGroup, lobbyPose.deltas, null, null);
        } else {
          body.position.set(0, 0.92, 0);
          body.rotation.set(0, 0, 0);
          head.rotation.set(0, 0, 0);
          leftLegPivot.rotation.set(0, 0, 0);
          leftKneePivot.rotation.set(0, 0, 0);
          rightLegPivot.rotation.set(0, 0, 0);
          rightKneePivot.rotation.set(0, 0, 0);
        }
        weaponMount.visible = currentWeaponId !== "melee_fists";
        if (weaponMount.visible) {
          const att = getWeaponAttachment(currentWeaponId);
          const rArmX = -0.78;
          const rElbX = -0.34;
          rightArmPivot.rotation.set(rArmX, -0.18, -0.06);
          rightElbowPivot.rotation.set(rElbX, 0.05, 0);
          weaponMount.position.set(WEAPON_SOCKETS.kaelen.x, WEAPON_SOCKETS.kaelen.y, WEAPON_SOCKETS.kaelen.z);
          weaponMount.rotation.set(-(rArmX + rElbX) - 0.14, 0.08, 0.04);
          leftArmPivot.rotation.set(att.profile === "pistol" ? -0.66 : -0.72, 0.42, 0.08);
          leftElbowPivot.rotation.set(-0.52, 0.22, 0);
        }
      }
    },
    poseMatch(t, speed, crouching, aiming, recoil, dropping, dt = 0.016, strafe = 0, fwd = 0, yawVel = 0, vy = 0, onGround = true, proning = false, reloading = false, aimPitch = 0, dropStage = "PARACHUTE") {
      // Universal real GLB emote support INSIDE MATCH! Auto-cancels immediately if player moves, aims, shoots, jumps, crouches, prones, reloads, or drops.
      const matchEmoteActive = !!activeEmoteId && performance.now() < emoteEndMs;
      if (matchEmoteActive) {
        if (dropping || !onGround || speed > 0.7 || crouching || proning || aiming || recoil > 0.05 || reloading || phys.dead) {
          rig.stopEmote();
        } else {
          rig.poseLobby(t);
          return;
        }
      } else if (lastEmoteApplied) {
        rig.stopEmote();
      }
      const isFreefall = dropping && dropStage === "FREEFALL";
      const isParachute = dropping && !isFreefall;
      contactShadow.visible = !dropping;
      if (phys.dead) {
        chute.visible = false;
        deathElapsed += Math.min(0.05, Math.max(0.001, dt));
        phys.deathProgress = Math.min(1, phys.deathProgress + dt * 3.1);
        const deathDrv = ensureActionDriver("death_fall");
        const deathSlot = getActiveSlotForChar(currentCharId);
        const deathRig = deathSlot ? deathSlot.retargetRig : (currentCharId === "kaelen" ? kaelenRetargetBones : null);
        if (deathDrv && deathRig) {
          if (currentCharId === "futuristic_soldier") {
            if (!soldierActionOverride) lastSoldierOverride = true;
            soldierActionOverride = true;
          }
          const dPose = animController.step({
            dead: true,
            emoteActive: false,
            dropping: false,
            onGround: true,
            clipTime: deathElapsed,
            actionKey: "death_fall",
          }, Math.min(0.05, Math.max(0.001, dt)), t, deathDrv, false, null);
          const pivot = deathSlot ? deathSlot.torsoPivot : body;
          root.rotation.set(0, root.rotation.y, 0);
          applyCanonicalPoseToRig(deathRig, pivot, dPose.deltas, dPose.hipPosDelta, null, 0.95, 0.95);
          return;
        }
        const p = phys.deathProgress;
        const eased = p < 0.78
          ? (p / 0.78) * (p / 0.78) * 1.04
          : 1.04 - Math.sin(((p - 0.78) / 0.22) * Math.PI) * 0.07;
        root.rotation.x = -Math.min(1.04, eased) * (Math.PI * 0.47);
        root.rotation.z = Math.sin(p * Math.PI * 0.5) * 0.14;
        const lift = Math.min(1, eased) * 0.22;
        proceduralGroup.position.y = lift;
        chiselSlot.group.position.y = lift;
        chiselBetaSlot.group.position.y = lift;
        boneSlot.group.position.y = lift;
        defierSlot.group.position.y = lift;
        soldierSlot.group.position.y = lift;
        splatterSlot.group.position.y = lift;
        steveSlot.group.position.y = lift;
        return;
      }
      deathElapsed = 0;

      const clampedDt = Math.min(0.05, Math.max(0.001, dt));
      proneBlend = THREE.MathUtils.lerp(proneBlend, (!dropping && proning) ? 1 : 0, Math.min(1, clampedDt * 11));
      contactShadow.scale.set(1.0 + proneBlend * 0.35, 1.0 + proneBlend * 0.55, 1.0);

      // Lay body flat when prone (stays flush with terrain!)
      root.rotation.x = -proneBlend * (Math.PI * 0.46);
      root.rotation.z = 0;
      const proneLift = proneBlend * 0.22;
      proceduralGroup.position.y = proneLift;
      chiselSlot.group.position.y = proneLift;
      chiselBetaSlot.group.position.y = proneLift;
      boneSlot.group.position.y = proneLift;
      defierSlot.group.position.y = proneLift;
      soldierSlot.group.position.y = proneLift;
      splatterSlot.group.position.y = proneLift;
      steveSlot.group.position.y = proneLift;

      // Spring-damped squash/stretch physics
      const stiffness = 148;
      const damping = 15;
      const force = -stiffness * phys.squash - damping * phys.squashVel;
      phys.squashVel += force * clampedDt;
      phys.squash += phys.squashVel * clampedDt;
      const airStretch = !dropping && !onGround ? THREE.MathUtils.clamp(vy * 0.012, -0.06, 0.09) : 0;
      const sy = THREE.MathUtils.clamp(1 + phys.squash * 0.22 + airStretch, 0.74, 1.24);
      const sxz = 1 / Math.sqrt(sy);
      root.scale.set(sxz, sy, sxz);

      // Hit flash + physical flinch impulse decay
      if (phys.hitFlashTimer > 0) {
        phys.hitFlashTimer -= clampedDt;
        if (phys.hitFlashTimer <= 0) accentMat.emissiveIntensity = 0.42;
      }
      phys.flinchX = THREE.MathUtils.lerp(phys.flinchX, 0, Math.min(1, clampedDt * 11));
      phys.flinchZ = THREE.MathUtils.lerp(phys.flinchZ, 0, Math.min(1, clampedDt * 11));

      // Smooth crouch & airborne blend transitions
      phys.crouchBlend = THREE.MathUtils.lerp(phys.crouchBlend, crouching ? 1 : 0, Math.min(1, clampedDt * 12));
      phys.airBlend = THREE.MathUtils.lerp(phys.airBlend, (!dropping && !onGround) ? 1 : 0, Math.min(1, clampedDt * 10));

      // Velocity banking, sprint lean & turn-flick twist
      const moveAmt = THREE.MathUtils.clamp(speed / 10.5, 0, 1.15);
      const sprintBoost = speed > 9.6 ? 1.32 : 1.0;
      const targetLeanX = isFreefall
        ? 0.92 + fwd * 0.28
        : (isParachute
          ? fwd * 0.12
          : (proning ? 0 : (crouching ? moveAmt * 0.14 : moveAmt * 0.19 * sprintBoost) * (fwd >= -0.2 ? 1 : -0.6)));
      const clampedYawVel = THREE.MathUtils.clamp(yawVel, -6.5, 6.5);
      const targetLeanZ = isFreefall
        ? -strafe * 0.36
        : (isParachute
          ? -strafe * 0.12
          : (-strafe * 0.13 + clampedYawVel * 0.022) * (1 - proneBlend * 0.7));
      const targetTwistY = THREE.MathUtils.clamp(clampedYawVel * 0.048, -0.24, 0.24) * (1 - proneBlend * 0.7);

      phys.leanX = THREE.MathUtils.lerp(phys.leanX, targetLeanX, Math.min(1, clampedDt * 10));
      phys.leanZ = THREE.MathUtils.lerp(phys.leanZ, targetLeanZ, Math.min(1, clampedDt * 10));
      phys.twistY = THREE.MathUtils.lerp(phys.twistY, targetTwistY, Math.min(1, clampedDt * 12));

      // Secondary backpack pendulum physics
      const cadence = speed > 9.6 ? 14.5 : 11.6;
      const cycle = Math.sin(t * cadence) * Math.min(1, moveAmt);
      const doubleCycle = Math.abs(Math.sin(t * cadence)) * Math.min(1, moveAmt);
      const targetPackPitch = dropping
        ? (isFreefall ? 0.08 : 0.06 + fwd * 0.08)
        : (-phys.leanX * 0.6 + THREE.MathUtils.clamp(-vy * 0.026, -0.28, 0.28) + doubleCycle * 0.09);
      const targetPackRoll = THREE.MathUtils.clamp(-strafe * 0.12 - clampedYawVel * 0.04 + cycle * 0.06, -0.34, 0.34);

      phys.packPitchVel += ((targetPackPitch - phys.packPitch) * 95 - phys.packPitchVel * 11) * clampedDt;
      phys.packPitch += phys.packPitchVel * clampedDt;
      phys.packRollVel += ((targetPackRoll - phys.packRoll) * 90 - phys.packRollVel * 11) * clampedDt;
      phys.packRoll += phys.packRollVel * clampedDt;
      phys.packBounceY = THREE.MathUtils.lerp(phys.packBounceY, doubleCycle * 0.045, Math.min(1, clampedDt * 14));

      if (!dropping || isFreefall) {
        chute.visible = false;
      } else {
        // Keep harness pivot locked directly onto operator's upper shoulders!
        chute.position.set(
          Math.sin(phys.leanZ) * 0.06,
          1.36 + (currentCharId === "kaelen" ? 0.0 : 0.02),
          -0.08 - Math.sin(phys.leanX) * 0.06
        );
        if (!chute.visible) {
          chute.visible = true;
          chute.scale.set(1, 1, 1);
          phys.chuteTiltX = THREE.MathUtils.lerp(phys.chuteTiltX, fwd * 0.14 + Math.sin(t * 1.9) * 0.03, Math.min(1, clampedDt * 7));
          phys.chuteTiltZ = THREE.MathUtils.lerp(phys.chuteTiltZ, -strafe * 0.16 + Math.cos(t * 1.5) * 0.03, Math.min(1, clampedDt * 7));
          chute.rotation.set(phys.chuteTiltX, 0, phys.chuteTiltZ);
        }
      }

      const att = getWeaponAttachment(currentWeaponId);
      const isMelee = currentWeaponId === "melee_fists" || currentWeaponId === "melee_katana_cobra";
      const isSprinting = !aiming && !crouching && !proning && !reloading && speed > 9.4;

      // Weapon swap dip-out / snap-up blend
      if (typeof phys.swapTimer !== "number") phys.swapTimer = 0;
      if (phys.swapTimer > 0) phys.swapTimer = Math.max(0, phys.swapTimer - clampedDt);
      const swapDip = Math.sin((phys.swapTimer / 0.26) * Math.PI);

      // Multi-phase reload gesture (dip -> roll mag side -> tap up)
      const reloadPhase = reloading ? (Math.sin(t * 7.2) * 0.5 + 0.5) : 0;
      const reloadTilt = reloading ? (att.reloadTilt + reloadPhase * 0.18) : 0;
      const reloadRoll = reloading ? att.reloadRoll : 0;
      const reloadDrop = reloading ? -0.08 : 0;
      const pitchClamp = THREE.MathUtils.clamp(aimPitch || 0, -0.68, 0.68);

      // Smooth ADS blend for silky hipfire -> shoulder-aim transitions
      if (typeof phys.adsBlend !== "number") phys.adsBlend = 0;
      phys.adsBlend = THREE.MathUtils.lerp(phys.adsBlend, aiming ? 1 : 0, Math.min(1, clampedDt * 14));
      const ads = phys.adsBlend;

      const actionKey = (!dropping && !crouching && !proning)
        ? pickCombatActionKey(speed, aiming, recoil, isSprinting)
        : null;
      const actionDrv = actionKey ? ensureActionDriver(actionKey) : null;
      // Lazily pre-warm all core real GLB combat/movement/death drivers on match entry
      if (!dropping) {
        if (actionDrivers.death_fall === undefined) ensureActionDriver("death_fall");
        if (actionDrivers.stand_fight === undefined) ensureActionDriver("stand_fight");
        if (actionDrivers.run_soldier === undefined) ensureActionDriver("run_soldier");
        if (actionDrivers.sprint_soldier === undefined) ensureActionDriver("sprint_soldier");
        if (actionDrivers.aim_rifle === undefined) ensureActionDriver("aim_rifle");
        if (actionDrivers.shoot_rifle === undefined) ensureActionDriver("shoot_rifle");
      }

      const activeSlot = getActiveSlotForChar(currentCharId);
      const locoKey = isSprinting ? "sprint_soldier" : (speed > 0.7 ? "run_soldier" : null);
      const locoDrv = (!dropping && !crouching && !proning && onGround && locoKey) ? ensureActionDriver(locoKey) : null;
      const isActionState = !dropping && onGround && !crouching && !proning && (recoil > 0.08 || aiming);
      const primaryDrv = isActionState
        ? actionDrv
        : ((!dropping && onGround && !crouching && !proning) ? (locoDrv || actionDrv || soldierDriver) : null);

      const matchCtx = {
        dead: false,
        emoteActive: false,
        dropping,
        dropStage,
        reloading,
        recoil,
        aiming,
        onGround,
        vy,
        proning,
        crouching,
        speed,
        yawVel: clampedYawVel,
        fwd,
        strafe,
        aimPitch: pitchClamp,
        clipTime: t,
        actionKey: actionKey || locoKey || "",
        hasLocomotionDriver: !!locoDrv,
        hasActionDriver: !!actionDrv,
      };

      if (currentCharId === "steve_aegis") {
        steveSlot.ensureLoaded();
        steveSlot.weaponMount.visible = !dropping && !isMelee;
        steveSlot.packMount.visible = backpackVisible;
        animateCustomBackpack(steveSlot.packMount, t);
        if (steveSlot.ring.parent === steveSlot.group) steveSlot.ring.rotation.z = t * 2.2;

        const mPose = animController.step(matchCtx, clampedDt, t, primaryDrv, true, locoDrv);
        steveSlot.torsoPivot.scale.set(1, 1, 1);
        steveSlot.torsoPivot.position.set(0, 0, 0);
        steveSlot.torsoPivot.rotation.set(phys.flinchX * 0.25, phys.twistY * 0.3, phys.flinchZ * 0.25);
        if (steveSlot.retargetRig) {
          applyCanonicalPoseToRig(steveSlot.retargetRig, steveSlot.torsoPivot, mPose.deltas, mPose.hipPosDelta, null, 0.22, 0.44);
        }
        const ws = WEAPON_SOCKETS.steve_aegis;
        steveSlot.weaponMount.position.set(
          THREE.MathUtils.lerp(ws.x, ws.adsX, ads),
          THREE.MathUtils.lerp(ws.y, ws.adsY, ads) + reloadDrop - swapDip * 0.24,
          THREE.MathUtils.lerp(ws.z, ws.adsZ, ads) - recoil * att.recoilKick
        );
        steveSlot.weaponMount.rotation.set(
          -pitchClamp * 0.88 - recoil * att.recoilRise + reloadTilt + swapDip * 0.6 + (isSprinting ? att.sprintCantX : 0),
          -0.02 + (isSprinting ? att.sprintCantY : 0),
          reloadRoll
        );
        if (contactShadow) {
          const shScale = dropping ? 0.35 : THREE.MathUtils.clamp(1.0 - phys.airBlend * 0.32, 0.58, 1.08);
          contactShadow.scale.setScalar(shScale);
          contactShadow.material.opacity = dropping ? 0.30 : (0.96 - phys.airBlend * 0.42);
        }
        return;
      }

      if (currentCharId === "chisel_dream" || currentCharId === "chisel_dream_beta" || currentCharId === "bonebruiser" || currentCharId === "defiers_anthem" || currentCharId === "futuristic_soldier" || currentCharId === "splatterella") {
        activeSlot.ensureLoaded();
        const desired = desiredSoldierClip(dropping, crouching, moveAmt, isMelee);
        activeSlot.weaponMount.visible = !dropping && (currentWeaponId !== "melee_fists");
        if (activeSlot.ring.parent === activeSlot.group) {
          activeSlot.ring.rotation.z = t * 2.2;
        }
        activeSlot.torsoPivot.scale.set(1, 1, 1);

        // Compute smooth crossfaded skeletal pose once per frame
        const mPose = animController.step(matchCtx, clampedDt, t, primaryDrv, true, locoDrv);
        const curState = animController.getState();

        if (currentCharId === "futuristic_soldier") {
          const useNativeMix = !dropping && onGround && !proning && !reloading && !aiming && recoil <= 0.08
            && curState !== "LAND" && curState !== "JUMP" && curState !== "FALL"
            && !(actionDrv && (curState === "SPRINT" || curState === "RUN"));
          if (useNativeMix && soldierSlot.mixer && soldierSlot.actions && soldierSlot.actions[desired]) {
            if (soldierActionOverride) {
              soldierActionOverride = false;
              lastSoldierOverride = true;
            }
            if (soldierSlot.activeActionName !== desired) {
              const prev = soldierSlot.actions[soldierSlot.activeActionName];
              const next = soldierSlot.actions[desired];
              if (prev) prev.fadeOut(0.18);
              next.reset().fadeIn(0.18).play();
              soldierSlot.activeActionName = desired;
            }
            soldierSlot.torsoPivot.position.set(0, 0, 0);
            soldierSlot.torsoPivot.rotation.set(phys.flinchX * 0.28, phys.twistY * 0.25, phys.flinchZ * 0.28);
          } else if (soldierSlot.retargetRig) {
            if (!soldierActionOverride) lastSoldierOverride = true;
            soldierActionOverride = true;
            soldierSlot.torsoPivot.position.set(0, 0, 0);
            soldierSlot.torsoPivot.rotation.set(phys.flinchX * 0.28, phys.twistY * 0.25, phys.flinchZ * 0.28);
            applyCanonicalPoseToRig(soldierSlot.retargetRig, soldierSlot.torsoPivot, mPose.deltas, mPose.hipPosDelta, null, 0.22, 0.44);
          }
        } else if (currentCharId === "splatterella") {
          if (splatterSlot.mainAction) splatterSlot.mainAction.stop();
          splatterSlot.torsoPivot.position.set(0, 0, 0);
          splatterSlot.torsoPivot.rotation.set(phys.flinchX * 0.28, phys.twistY * 0.25, phys.flinchZ * 0.28);
          if (splatterSlot.retargetRig) {
            applyCanonicalPoseToRig(splatterSlot.retargetRig, splatterSlot.torsoPivot, mPose.deltas, mPose.hipPosDelta, null, 0.22, 0.44);
          }
        } else if (activeSlot.retargetRig) {
          // Real auto-rigged 20-bone SkinnedMesh (defiers_anthem, bonebruiser, chisel_dream, chisel_dream_beta):
          // Full-body skeletal animation with ZERO wooden mesh tilting or scale squashing!
          activeSlot.torsoPivot.position.set(0, 0, 0);
          activeSlot.torsoPivot.rotation.set(phys.flinchX * 0.26, phys.twistY * 0.22, phys.flinchZ * 0.26);
          applyCanonicalPoseToRig(activeSlot.retargetRig, activeSlot.torsoPivot, mPose.deltas, mPose.hipPosDelta, null, 0.22, 0.44);
        } else {
          // Brief 1-frame pre-load fallback only while GLB is still downloading
          activeSlot.torsoPivot.position.set(0, 0, 0);
          activeSlot.torsoPivot.rotation.set(0, 0, 0);
        }
        // Subtle altitude-responsive contact shadow
        if (contactShadow) {
          const shScale = dropping ? 0.35 : THREE.MathUtils.clamp(1.0 - phys.airBlend * 0.32, 0.58, 1.08);
          contactShadow.scale.setScalar(shScale);
          contactShadow.material.opacity = dropping ? 0.30 : (0.96 - phys.airBlend * 0.42);
        }
        activeSlot.packMount.visible = backpackVisible;
        activeSlot.packMount.position.set(activeSlot.packAnchor.x, activeSlot.packAnchor.y + phys.packBounceY, activeSlot.packAnchor.z);
        activeSlot.packMount.rotation.set(phys.packPitch * 0.52, 0, phys.packRoll * 0.52);
        animateCustomBackpack(activeSlot.packMount, t);

        const ws = activeSlot.weaponSocket || WEAPON_SOCKETS.defiers_anthem;
        const swayAmp = THREE.MathUtils.lerp(1.0, 0.28, ads);
        const swayX = Math.cos(t * cadence * 0.5) * Math.min(1, moveAmt) * 0.022 * swayAmp - phys.twistY * 0.06;
        const swayY = Math.sin(t * cadence) * Math.min(1, moveAmt) * 0.016 * swayAmp + Math.sin(t * 2.1) * 0.006 * swayAmp;
        const sprintShiftX = isSprinting ? -0.08 : 0;
        const sprintShiftY = isSprinting ? -0.04 : 0;
        const kickZ = recoil * att.recoilKick;

        activeSlot.weaponMount.position.set(
          THREE.MathUtils.lerp(ws.x, ws.adsX, ads) + swayX + sprintShiftX,
          THREE.MathUtils.lerp(ws.y, ws.adsY, ads) + swayY + reloadDrop - swapDip * 0.26 + sprintShiftY,
          THREE.MathUtils.lerp(ws.z, ws.adsZ, ads) - kickZ + Math.sin(pitchClamp) * 0.05
        );
        activeSlot.weaponMount.rotation.set(
          -pitchClamp * 0.88 - recoil * att.recoilRise + phys.flinchX * 0.35 + reloadTilt + swapDip * 0.65 + (isSprinting ? att.sprintCantX : 0) + proneBlend * (Math.PI * 0.42),
          -0.02 + phys.twistY * 0.4 + (isSprinting ? att.sprintCantY : 0),
          reloadRoll
        );
        if (activeSlot.loaded) return;
      }

      // ---- Articulated Right-Hand + Left-Foregrip Physics for Kaelen & Bots ----
      proceduralPackMount.visible = backpackVisible;
      animateCustomBackpack(proceduralPackMount, t);
      const baseH = THREE.MathUtils.lerp(0.915, 0.69, phys.crouchBlend * (1 - proneBlend));
      const bobY = dropping ? Math.sin(t * 2.8) * 0.04 : doubleCycle * 0.064 * (1 - phys.airBlend) * (1 - proneBlend);
      body.position.y = baseH + bobY;
      body.rotation.x = phys.leanX * 0.8 + phys.flinchX;
      body.rotation.z = phys.leanZ * 0.72 + phys.flinchZ;
      body.rotation.y = phys.twistY * 0.52 + (dropping ? 0 : cycle * 0.06);
      head.rotation.y = -phys.leanZ * 0.38 + phys.twistY * 0.78;
      head.rotation.x = THREE.MathUtils.clamp(-pitchClamp * 0.65 - phys.leanX * 0.28 + phys.flinchX * 0.4 + proneBlend * 0.55, -0.7, 0.7);

      proceduralPackMount.position.set(0, 0.38 + phys.packBounceY * 0.8, -0.2);
      proceduralPackMount.rotation.set(phys.packPitch * 0.65, -phys.twistY * 0.2, phys.packRoll * 0.65);

      const legStride = isSprinting ? 0.94 : 0.70;
      const crouchHip = phys.crouchBlend * 0.52 * (1 - proneBlend);
      const crouchKnee = phys.crouchBlend * 0.96 * (1 - proneBlend);
      const airLeft = phys.airBlend * 0.52;
      const airRight = phys.airBlend * -0.26;
      const lSwing = cycle * legStride * (1 - proneBlend * 0.7);
      const rSwing = -cycle * legStride * (1 - proneBlend * 0.7);

      if (isFreefall) {
        leftLegPivot.rotation.x = -0.28 + Math.sin(t * 7.0) * 0.09;
        rightLegPivot.rotation.x = -0.22 - Math.sin(t * 7.0) * 0.09;
        leftKneePivot.rotation.x = 0.85;
        rightKneePivot.rotation.x = 0.78;
      } else if (isParachute) {
        leftLegPivot.rotation.x = 0.28 + Math.sin(t * 2.4) * 0.07;
        rightLegPivot.rotation.x = -0.14 - Math.sin(t * 2.4) * 0.07;
        leftKneePivot.rotation.x = 0.42;
        rightKneePivot.rotation.x = 0.28;
      } else {
        leftLegPivot.rotation.x = THREE.MathUtils.lerp(lSwing - crouchHip, airLeft, phys.airBlend);
        rightLegPivot.rotation.x = THREE.MathUtils.lerp(rSwing - crouchHip, airRight, phys.airBlend);
        const lKneeRun = Math.max(0.08, -lSwing * 0.85 + Math.abs(lSwing) * 0.25);
        const rKneeRun = Math.max(0.08, -rSwing * 0.85 + Math.abs(rSwing) * 0.25);
        leftKneePivot.rotation.x = THREE.MathUtils.lerp(Math.max(lKneeRun, crouchKnee), 0.75, phys.airBlend);
        rightKneePivot.rotation.x = THREE.MathUtils.lerp(Math.max(rKneeRun, crouchKnee), 0.45, phys.airBlend);
      }

      // Hide weapon while airborne/parachuting and drive realistic skydiving & toggle-grip poses!
      weaponMount.visible = !dropping && !isMelee;
      if (isFreefall) {
        rightArmPivot.rotation.set(-0.28, -0.25, 1.08 + Math.sin(t * 7.0) * 0.06);
        rightElbowPivot.rotation.set(-0.48, 0, 0);
        leftArmPivot.rotation.set(-0.28, 0.25, -1.08 - Math.sin(t * 7.0) * 0.06);
        leftElbowPivot.rotation.set(-0.48, 0, 0);
      } else if (isParachute) {
        // Raise both hands cleanly upward onto the parachute steering toggles/risers
        rightArmPivot.rotation.set(-2.48 + fwd * 0.14, -0.18, 0.28 - strafe * 0.12);
        rightElbowPivot.rotation.set(-0.42, 0, 0);
        leftArmPivot.rotation.set(-2.48 + fwd * 0.14, 0.18, -0.28 - strafe * 0.12);
        leftElbowPivot.rotation.set(-0.42, 0, 0);
      } else {
        // Compute exact right-arm & elbow angles so hand grips pistol-grip & weapon stays LEVEL on crosshair!
        const sprintPitch = isSprinting ? 0.26 : 0;
        const armPump = (aiming ? 0.015 : (isSprinting ? 0.16 : 0.09)) * cycle * (1 - phys.airBlend);
        const rArmX = THREE.MathUtils.lerp(att.rightArmIdle[0], -1.46, ads) - pitchClamp * 0.78 + sprintPitch + recoil * att.recoilRise + armPump + reloadTilt * 0.65 + swapDip * 0.55 + proneBlend * 0.52;
        const rArmY = THREE.MathUtils.lerp(att.rightArmIdle[1], -0.06, ads) + phys.twistY * 0.25 + (isSprinting ? -0.18 : 0);
        const rArmZ = att.rightArmIdle[2] - phys.leanZ * 0.15;
        const rElbX = THREE.MathUtils.lerp(att.rightElbowIdle[0], -0.18, ads) - recoil * (att.recoilRise * 0.55);
        const rElbY = reloading ? 0.34 : att.rightElbowIdle[1];

        rightArmPivot.rotation.set(rArmX, rArmY, rArmZ);
        rightElbowPivot.rotation.set(rElbX, rElbY, 0);

        // Counter-level the weapon socket in right-wrist space so barrel ALWAYS points straight along camera aim!
        weaponMount.position.set(
          WEAPON_SOCKETS.kaelen.x,
          WEAPON_SOCKETS.kaelen.y + (swapDip * -0.05),
          WEAPON_SOCKETS.kaelen.z - recoil * att.recoilKick
        );
        weaponMount.rotation.set(
          -(rArmX + rElbX) - pitchClamp * 0.90 + reloadTilt * 0.32 + swapDip * 0.45 + (isSprinting ? att.sprintCantX : 0) - recoil * (att.recoilRise * 0.65),
          -(rArmY + rElbY) + (isSprinting ? att.sprintCantY : 0),
          reloadRoll
        );

        // Dynamic left-hand foregrip coupling matched to each weapon's profile (pistol / smg / ar / sniper / shotgun)
        const lBaseX = THREE.MathUtils.lerp(att.rightArmIdle[0] + 0.04, -1.38, ads);
        const lPump = (isSprinting ? -0.14 : -0.05) * cycle * (1 - phys.airBlend);
        const lReloadDrop = reloading ? (0.34 - reloadPhase * 0.26) : 0;
        leftArmPivot.rotation.set(
          lBaseX - pitchClamp * 0.72 + sprintPitch * 0.8 + recoil * (att.recoilRise * 0.7) + lPump + lReloadDrop + swapDip * 0.35 + proneBlend * 0.50,
          att.leftArmOffset[1] + (isSprinting ? 0.16 : 0) + phys.twistY * 0.22 - (reloading ? 0.12 : 0),
          att.leftArmOffset[2] + phys.airBlend * 0.14
        );
        leftElbowPivot.rotation.set(
          att.leftElbowIdle[0] - (reloading ? 0.32 : 0),
          att.leftElbowIdle[1],
          0
        );
      }
    }
  };

  syncActiveVisibility();

  function applyAttachmentToWeapon(built, charKey) {
    const att = built.attach || getWeaponAttachment(currentWeaponId);
    const sock = WEAPON_SOCKETS[charKey] || WEAPON_SOCKETS.kaelen;
    const s = att.scale * sock.scale;
    built.group.scale.set(s, s, s);
    // Align weapon's RightHandGrip socket directly onto the attachment origin (0,0,0)
    built.group.position.set(
      -att.gripPos[0] * s,
      -att.gripPos[1] * s,
      -att.gripPos[2] * s
    );
    built.group.rotation.set(att.gripRot[0], att.gripRot[1], att.gripRot[2]);
    return {
      mx: -att.gripPos[0] * s,
      my: (built.muzzleY - att.gripPos[1]) * s,
      mz: (built.muzzleZ - att.gripPos[2]) * s,
    };
  }

  function getActiveWeaponId() {
    if (currentCharId === "chisel_dream") return chiselSlot.weaponId || "";
    if (currentCharId === "chisel_dream_beta") return chiselBetaSlot.weaponId || "";
    if (currentCharId === "bonebruiser") return boneSlot.weaponId || "";
    if (currentCharId === "defiers_anthem") return defierSlot.weaponId || "";
    if (currentCharId === "futuristic_soldier") return soldierSlot.weaponId || "";
    if (currentCharId === "splatterella") return splatterSlot.weaponId || "";
    if (currentCharId === "steve_aegis") return steveSlot.weaponId || "";
    return rig.weaponId || "";
  }

  function clearAndDisposeWeaponSlot(targetObj, mount, weaponKey, idKey) {
    if (targetObj[weaponKey]) {
      if (targetObj[weaponKey].parent === mount) mount.remove(targetObj[weaponKey]);
      disposeWeaponGroup(targetObj[weaponKey]);
      targetObj[weaponKey] = null;
      targetObj[idKey] = "";
    }
  }

  function equipWeaponVisual(wId) {
    const mountForChar = (key) => {
      if (key === "chisel_dream") return { obj: chiselSlot, mount: chiselSlot.weaponMount, muzzleRef: chiselSlot.muzzle };
      if (key === "chisel_dream_beta") return { obj: chiselBetaSlot, mount: chiselBetaSlot.weaponMount, muzzleRef: chiselBetaSlot.muzzle };
      if (key === "bonebruiser") return { obj: boneSlot, mount: boneSlot.weaponMount, muzzleRef: boneSlot.muzzle };
      if (key === "defiers_anthem") return { obj: defierSlot, mount: defierSlot.weaponMount, muzzleRef: defierSlot.muzzle };
      if (key === "futuristic_soldier") return { obj: soldierSlot, mount: soldierSlot.weaponMount, muzzleRef: soldierSlot.muzzle };
      if (key === "splatterella") return { obj: splatterSlot, mount: splatterSlot.weaponMount, muzzleRef: splatterSlot.muzzle };
      if (key === "steve_aegis") return { obj: steveSlot, mount: steveSlot.weaponMount, muzzleRef: steveSlot.muzzle };
      return { obj: rig, mount: weaponMount, muzzleRef: muzzle };
    };

    const allKeys = ["kaelen", "chisel_dream", "chisel_dream_beta", "bonebruiser", "defiers_anthem", "futuristic_soldier", "splatterella", "steve_aegis"];
    allKeys.forEach((key) => {
      const { obj, mount, muzzleRef } = mountForChar(key);
      if (key !== currentCharId) {
        clearAndDisposeWeaponSlot(obj, mount, "weaponModel", "weaponId");
        return;
      }
      if (obj.weaponModel && obj.weaponId === wId) {
        applyWeaponSkinToMesh(obj.weaponModel, rig.skinId);
        return;
      }
      clearAndDisposeWeaponSlot(obj, mount, "weaponModel", "weaponId");
      const built = buildWeaponMesh(wId, rig.skinId);
      const m = applyAttachmentToWeapon(built, key);
      mount.add(built.group);
      obj.weaponModel = built.group;
      obj.weaponId = wId;
      muzzleRef.position.set(m.mx, m.my, m.mz);
    });
  }
  equipWeaponVisual(currentWeaponId);

  // Equip real 3D military backpack (mochila_militar.glb) snug & aligned on every operator's back
  if (useRealBackpack) {
    loadBackpackTemplate(isSoftwareGl).then((packMesh) => {
      if (!packMesh) return;
      defaultPackLoaded = true;
      const showDefault = currentBackpackId !== "vault_pack_none"
        && !CUSTOM_BACKPACK_IDS.includes(currentBackpackId)
        && !GLB_BACKPACK_IDS.includes(currentBackpackId);
      const attach = (slot, targetScale) => {
        const p = packMesh.clone(true);
        p.userData.isDefaultPack = true;
        p.visible = showDefault;
        p.scale.set(targetScale, targetScale, targetScale);
        slot.packMount.add(p);
      };
      attach(chiselSlot, chiselSlot.packAnchor.scale);
      attach(chiselBetaSlot, chiselBetaSlot.packAnchor.scale);
      attach(boneSlot, boneSlot.packAnchor.scale);
      attach(defierSlot, defierSlot.packAnchor.scale);
      attach(soldierSlot, soldierSlot.packAnchor.scale);
      attach(splatterSlot, splatterSlot.packAnchor.scale);
      attach(steveSlot, steveSlot.packAnchor.scale);
      const pKaelen = packMesh.clone(true);
      pKaelen.userData.isDefaultPack = true;
      pKaelen.visible = showDefault;
      const kaelenScale = PACK_ANCHORS.kaelen.scale;
      pKaelen.scale.set(kaelenScale, kaelenScale, kaelenScale);
      proceduralPackMount.position.set(PACK_ANCHORS.kaelen.x, PACK_ANCHORS.kaelen.y, PACK_ANCHORS.kaelen.z);
      proceduralPackMount.add(pKaelen);
      fallbackPack.visible = false;
    });
  }

  return rig;
}

export function createTransportPlane() {
  const plane = new THREE.Group();

  const hullMat = new THREE.MeshStandardMaterial({ color: 0x334155, roughness: 0.45, metalness: 0.55 });
  const darkMat = new THREE.MeshStandardMaterial({ color: 0x0f172a, roughness: 0.5, metalness: 0.7 });
  const stripeMat = new THREE.MeshStandardMaterial({
    color: 0xf59e0b, roughness: 0.35, metalness: 0.35, emissive: 0xf59e0b, emissiveIntensity: 0.2
  });
  const glowCyan = new THREE.MeshBasicMaterial({ color: 0x22d3ee });
  const glowRed = new THREE.MeshBasicMaterial({ color: 0xef4444 });

  // Main fuselage
  const fuse = new THREE.Mesh(new THREE.BoxGeometry(4.8, 4.2, 18.0), hullMat);
  fuse.castShadow = true;
  plane.add(fuse);

  const nose = new THREE.Mesh(new THREE.ConeGeometry(2.6, 5.2, 8), darkMat);
  nose.rotation.x = Math.PI / 2;
  nose.position.z = 11.5;
  plane.add(nose);

  const cockpitGlass = new THREE.Mesh(new THREE.BoxGeometry(3.2, 1.1, 2.6), glowCyan);
  cockpitGlass.position.set(0, 1.25, 9.2);
  plane.add(cockpitGlass);

  // Orange livery stripes
  const stripeL = new THREE.Mesh(new THREE.BoxGeometry(0.16, 1.1, 16.5), stripeMat);
  stripeL.position.set(-2.45, 0.2, -0.5);
  plane.add(stripeL);
  const stripeR = stripeL.clone();
  stripeR.position.x = 2.45;
  plane.add(stripeR);

  // Open rear ramp glow
  const rampGlow = new THREE.Mesh(new THREE.BoxGeometry(3.0, 2.2, 0.3), stripeMat);
  rampGlow.position.set(0, -0.5, -9.05);
  plane.add(rampGlow);

  // High wings
  const wing = new THREE.Mesh(new THREE.BoxGeometry(26.0, 0.55, 4.2), hullMat);
  wing.position.set(0, 2.1, 1.4);
  wing.castShadow = true;
  plane.add(wing);

  // Tail fin + horizontal stabilizer
  const tailFin = new THREE.Mesh(new THREE.BoxGeometry(0.6, 5.8, 3.8), stripeMat);
  tailFin.position.set(0, 4.2, -7.8);
  plane.add(tailFin);
  const tailWing = new THREE.Mesh(new THREE.BoxGeometry(10.5, 0.4, 2.6), hullMat);
  tailWing.position.set(0, 2.6, -7.8);
  plane.add(tailWing);

  // 4 turboprop engines + spinning blades
  const props = [];
  [-9.5, -5.0, 5.0, 9.5].forEach((xPos) => {
    const nacelle = new THREE.Mesh(new THREE.CylinderGeometry(0.65, 0.72, 3.2, 10), darkMat);
    nacelle.rotation.x = Math.PI / 2;
    nacelle.position.set(xPos, 1.4, 2.8);
    plane.add(nacelle);

    const bladeGroup = new THREE.Group();
    bladeGroup.position.set(xPos, 1.4, 4.55);
    const blade1 = new THREE.Mesh(new THREE.BoxGeometry(3.0, 0.2, 0.08), stripeMat);
    const blade2 = new THREE.Mesh(new THREE.BoxGeometry(0.2, 3.0, 0.08), stripeMat);
    bladeGroup.add(blade1, blade2);
    plane.add(bladeGroup);
    props.push(bladeGroup);
  });

  // Wingtip strobe lights
  const strobeL = new THREE.Mesh(new THREE.SphereGeometry(0.32, 8, 8), glowRed);
  strobeL.position.set(-13.1, 2.1, 1.4);
  plane.add(strobeL);
  const strobeR = new THREE.Mesh(new THREE.SphereGeometry(0.32, 8, 8), glowCyan);
  strobeR.position.set(13.1, 2.1, 1.4);
  plane.add(strobeR);

  // Real 3D transport helicopter extracted from so-alterados.zip (clamped crisp textures + spinning rotors)
  const rotors = [];
  const maxTexDim = globalSoftwareGl ? 512 : 1024;
  loadClampedGlbModel("./models/helicoptero.glb", {
    maxTexDim,
    castShadow: !globalSoftwareGl,
    receiveShadow: true,
    frustumCulled: false,
    doubleSide: true,
    disableLights: true,
    cacheKey: "helicoptero_glb_" + maxTexDim,
  }).then((heliRaw) => {
    if (!heliRaw || heliRaw.children.length === 0) return;
    try {
      const heli = new THREE.Group();
      heli.name = "helicoptero_transport";
      heliRaw.rotation.y = Math.PI / 2; // nose aligned with +Z flight path
      heliRaw.updateMatrixWorld(true);
      const rawBox = new THREE.Box3().setFromObject(heliRaw);
      const rawSize = new THREE.Vector3();
      const rawCenter = new THREE.Vector3();
      rawBox.getSize(rawSize);
      rawBox.getCenter(rawCenter);
      const span = Math.max(rawSize.x, rawSize.z, 0.01);
      const sc = 26.0 / span;
      heliRaw.scale.setScalar(sc);
      heliRaw.position.set(-rawCenter.x * sc, -rawCenter.y * sc, -rawCenter.z * sc);
      heli.add(heliRaw);
      heli.updateMatrixWorld(true);

      // Tune helicopter paint & cockpit glass PBR (model omits metallicFactor -> defaults to 1.0 dark metal)
      heli.traverse((c) => {
        if (!c.isMesh || !c.material) return;
        const mats = Array.isArray(c.material) ? c.material : [c.material];
        mats.forEach((m) => {
          if (!m) return;
          const mName = String(m.name || "").toLowerCase();
          TEXTURE_SLOTS.forEach((slot) => {
            const tex = m[slot];
            if (!tex) return;
            try {
              tex.anisotropy = 4;
              tex.generateMipmaps = true;
              tex.minFilter = THREE.LinearMipmapLinearFilter;
              tex.magFilter = THREE.LinearFilter;
              tex.needsUpdate = true;
            } catch (_) {}
          });
          if (m.map && "colorSpace" in m.map) m.map.colorSpace = THREE.SRGBColorSpace;
          if (m.emissiveMap && "colorSpace" in m.emissiveMap) m.emissiveMap.colorSpace = THREE.SRGBColorSpace;
          if (mName.includes("window")) {
            m.metalness = 0.82;
            m.roughness = 0.14;
            if ("envMapIntensity" in m) m.envMapIntensity = 1.4;
          } else {
            m.metalness = 0.28;
            m.roughness = 0.42;
            if ("envMapIntensity" in m) m.envMapIntensity = 1.25;
          }
          m.side = THREE.DoubleSide;
          m.needsUpdate = true;
        });
      });

      // Reparent main & tail rotor meshes onto hub-centered pivot Groups so they spin in place cleanly
      const attachRotorPivot = (mesh, axis) => {
        if (!mesh || !mesh.parent) return;
        heli.updateMatrixWorld(true);
        const wb = new THREE.Box3().setFromObject(mesh);
        const wc = new THREE.Vector3();
        wb.getCenter(wc);
        const pivot = new THREE.Group();
        pivot.position.copy(wc);
        heli.worldToLocal(pivot.position);
        heli.add(pivot);
        pivot.attach(mesh);
        rotors.push({ obj: pivot, axis, speed: axis === "y" ? 20 : 32 });
      };

      const mainRotorCandidates = [];
      const tailRotorCandidates = [];
      heli.traverse((c) => {
        if (!c.isMesh) return;
        const nm = String(c.name || "").toLowerCase();
        if (nm.includes("backprop")) tailRotorCandidates.push(c);
        else if (nm.includes("prop")) mainRotorCandidates.push(c);
      });
      mainRotorCandidates.forEach((m) => attachRotorPivot(m, "y"));
      tailRotorCandidates.forEach((m) => attachRotorPivot(m, "x"));

      // Reposition strobes to helicopter width & hide procedural fallback plane parts
      strobeL.position.set(-4.2, 0.2, 0);
      strobeR.position.set(4.2, 0.2, 0);
      plane.children.forEach((child) => {
        child.visible = child === strobeL || child === strobeR;
      });
      plane.add(heli);
    } catch (err) {
      reportGlbError("Erro ao preparar helicoptero.glb: " + ((err && err.message) || err));
    }
  });

  return { group: plane, props, rotors, strobes: [strobeL, strobeR] };
}

export function createTrainingTarget(id, x, y, z) {
  const g = new THREE.Group();
  g.position.set(x, y, z);

  const stand = new THREE.Mesh(
    new THREE.BoxGeometry(0.9, 0.2, 0.5),
    new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.7 })
  );
  stand.position.y = 0.1;
  g.add(stand);

  const post = new THREE.Mesh(
    new THREE.BoxGeometry(0.14, 1.1, 0.14),
    new THREE.MeshStandardMaterial({ color: 0x475569 })
  );
  post.position.y = 0.75;
  g.add(post);

  const plate = new THREE.Mesh(
    new THREE.BoxGeometry(0.95, 1.25, 0.18),
    new THREE.MeshStandardMaterial({ color: 0xf59e0b, roughness: 0.4, metalness: 0.2 })
  );
  plate.position.y = 1.45;
  plate.castShadow = true;
  plate.userData = { targetId: id, isTarget: true };
  g.add(plate);

  const bullseye = new THREE.Mesh(
    new THREE.BoxGeometry(0.45, 0.45, 0.21),
    new THREE.MeshStandardMaterial({ color: 0xef4444, emissive: 0xef4444, emissiveIntensity: 0.35 })
  );
  bullseye.position.y = 1.5;
  bullseye.userData = { targetId: id, isTarget: true };
  g.add(bullseye);

  const head = new THREE.Mesh(
    new THREE.BoxGeometry(0.36, 0.36, 0.18),
    new THREE.MeshStandardMaterial({ color: 0xfacc15 })
  );
  head.position.y = 2.25;
  head.userData = { targetId: id, isTarget: true, isHead: true };
  g.add(head);

  return { id, group: g, meshes: [plate, bullseye, head], hp: 100, maxHp: 100, baseX: x, alive: true, respawnAt: 0 };
}
