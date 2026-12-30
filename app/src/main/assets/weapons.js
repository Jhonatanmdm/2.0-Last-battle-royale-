import * as THREE from "./three/three.module.min.js";
import { GLTFLoader } from "./three/GLTFLoader.js";

const weaponGltfLoader = new GLTFLoader();
const weaponGlbCache = new Map();
let weaponSoftwareGl = false;

export function setWeaponSoftwareGl(flag) {
  weaponSoftwareGl = !!flag;
}

const WEAPON_TEX_SLOTS = [
  "map",
  "normalMap",
  "roughnessMap",
  "metalnessMap",
  "emissiveMap",
  "aoMap",
  "bumpMap",
  "alphaMap",
];

function enhanceWeaponTexSampling(tex) {
  if (!tex) return;
  try {
    tex.anisotropy = 4;
    tex.generateMipmaps = true;
    tex.minFilter = THREE.LinearMipmapLinearFilter;
    tex.magFilter = THREE.LinearFilter;
    tex.needsUpdate = true;
  } catch (_) {}
}

function clampWeaponTexture(tex, maxDim, seenImages) {
  if (!tex || !tex.image) return;
  try {
    const img = tex.image;
    if (seenImages.has(img)) {
      tex.image = seenImages.get(img);
      enhanceWeaponTexSampling(tex);
      return;
    }
    const w = img.width || img.naturalWidth || 0;
    const h = img.height || img.naturalHeight || 0;
    if (w <= maxDim && h <= maxDim) {
      seenImages.set(img, img);
      enhanceWeaponTexSampling(tex);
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
    enhanceWeaponTexSampling(tex);
  } catch (_) {}
}

// Real 3D weapon models synced from GitHub (high-clarity mobile WebView PBR)
const WEAPON_GLB_DEFS = {
  ar_valkyrie: { url: "./models/gun_m4a1.glb", targetLen: 1.04, zOffset: 0.24, yOffset: 0.04, rotY: Math.PI / 2 },
  smg_pulse: { url: "./models/mp5_gun.glb", targetLen: 0.72, zOffset: 0.14, yOffset: 0.04, rotY: 0 },
  dmr_solaris: { url: "./models/ots-14_groza.glb", targetLen: 0.90, zOffset: 0.18, yOffset: 0.04, rotY: Math.PI / 2 },
  sniper_apex: { url: "./models/flame_awm_bgmi_pubg_mobile.glb", targetLen: 1.38, zOffset: 0.34, yOffset: 0.05, rotY: -Math.PI / 2 },
  sg_titan: { url: "./models/shotgun_m10__m1014.glb", targetLen: 1.08, zOffset: 0.24, yOffset: 0.05, rotY: -Math.PI / 2 },
  dmr_woodpecker: { url: "./models/free_fire_gun_woodpecker.glb", targetLen: 1.06, zOffset: 0.24, yOffset: 0.04, rotY: Math.PI / 2 },
  sg_m1887: { url: "./models/free_fire_m1887.glb", targetLen: 0.96, zOffset: 0.20, yOffset: 0.04, rotY: Math.PI / 2 },
  lmg_stoner: { url: "./models/stoner_machine_gun_green.glb", targetLen: 1.18, zOffset: 0.28, yOffset: 0.05, rotY: Math.PI / 2 },
  ar_scifi: { url: "./models/sci_fi_gun.glb", targetLen: 1.02, zOffset: 0.22, yOffset: 0.04, rotY: Math.PI / 2 },
  ar_qbz95: { url: "./models/low-poly_qbz-95.glb", targetLen: 0.98, zOffset: 0.22, yOffset: 0.04, rotY: Math.PI / 2 },
  ar_as3: { url: "./models/low-poly_as-3.glb", targetLen: 1.02, zOffset: 0.22, yOffset: 0.04, rotY: Math.PI / 2 },
  ar_ef88: { url: "./models/low-poly_ef88_austeyr.glb", targetLen: 0.98, zOffset: 0.22, yOffset: 0.04, rotY: Math.PI / 2 },
  ar_fn_arka: { url: "./models/low-poly_fn_arka.glb", targetLen: 1.04, zOffset: 0.24, yOffset: 0.04, rotY: Math.PI / 2 },
  smg_msmc: { url: "./models/low-poly_msmc.glb", targetLen: 0.72, zOffset: 0.14, yOffset: 0.04, rotY: Math.PI / 2 },
  ar_sak21: { url: "./models/low-poly_sak-21.glb", targetLen: 1.00, zOffset: 0.22, yOffset: 0.04, rotY: Math.PI / 2 },
  dmr_sks_sage: { url: "./models/low-poly_sks_sage.glb", targetLen: 1.18, zOffset: 0.26, yOffset: 0.045, rotY: Math.PI / 2 },
  sniper_kar98k: { url: "./models/pubg_mobile_kar_98_new_skin.glb", targetLen: 1.32, zOffset: 0.30, yOffset: 0.05, rotY: Math.PI / 2 },
  sniper_awm_cube: { url: "./models/awm_cube.glb", targetLen: 1.34, zOffset: 0.32, yOffset: 0.05, rotX: Math.PI / 2, rotY: 0 },
  smg_p90_cat: { url: "./models/p90__cat_attacc.glb", targetLen: 0.78, zOffset: 0.16, yOffset: 0.04, rotX: Math.PI / 2, rotY: 0 },
  smg_mac10_cat: { url: "./models/mac-10__cat_attacc.glb", targetLen: 0.64, zOffset: 0.12, yOffset: 0.04, rotX: Math.PI / 2, rotY: 0 },
  ar_tactical: { url: "./models/tactical_rifle.glb", targetLen: 1.04, zOffset: 0.22, yOffset: 0.04, rotY: 0 },
  ar_custom_mk: { url: "./models/gun.glb", targetLen: 1.02, zOffset: 0.22, yOffset: 0.04, rotX: Math.PI / 2, rotY: 0 },
  ar_m16a4: { url: "./models/low-poly_m16a4.glb", targetLen: 1.06, zOffset: 0.24, yOffset: 0.04, rotY: Math.PI / 2 },
  smg_apc308: { url: "./models/low-poly_bt_apc-308.glb", targetLen: 0.84, zOffset: 0.18, yOffset: 0.04, rotY: Math.PI / 2 },
  sniper_l118a1: { url: "./models/low-poly_l118a1.glb", targetLen: 1.36, zOffset: 0.32, yOffset: 0.05, rotY: Math.PI / 2 },
  ar_vhsd: { url: "./models/low-poly_vhs-d.glb", targetLen: 0.98, zOffset: 0.22, yOffset: 0.04, rotY: Math.PI / 2 },
  ar_stg940: { url: "./models/low-poly_stg-940.glb", targetLen: 1.02, zOffset: 0.22, yOffset: 0.04, rotY: Math.PI / 2 },
  dmr_sks_bullpup: { url: "./models/low-poly_sks_bullpup.glb", targetLen: 1.06, zOffset: 0.24, yOffset: 0.045, rotY: Math.PI / 2 },
  ar_qbz192: { url: "./models/low-poly_qbz-192.glb", targetLen: 0.96, zOffset: 0.20, yOffset: 0.04, rotY: Math.PI / 2 },
  sniper_lee_metford: { url: "./models/low-poly_lee_metford.glb", targetLen: 1.30, zOffset: 0.30, yOffset: 0.05, rotY: Math.PI / 2 },
  sniper_barrett_mrad: { url: "./models/low-poly_barrett_mradelr.glb", targetLen: 1.44, zOffset: 0.35, yOffset: 0.05, rotY: Math.PI / 2 },
  sniper_hera_h6: { url: "./models/low-poly_hera_h6.glb", targetLen: 1.28, zOffset: 0.29, yOffset: 0.05, rotY: Math.PI / 2 },
  sniper_sommer_gr: { url: "./models/low-poly_sommer__ockenfuss_griffrepetierer.glb", targetLen: 1.32, zOffset: 0.30, yOffset: 0.05, rotY: Math.PI / 2 },
  smg_ruger_lc: { url: "./models/low-poly_ruger_lc_carbine.glb", targetLen: 0.86, zOffset: 0.18, yOffset: 0.04, rotY: Math.PI / 2 },
  melee_katana_cobra: { url: "./models/katana_cobra.glb", targetLen: 1.02, zOffset: 0.40, yOffset: 0.02, rotX: Math.PI / 2, rotY: 0 },
  melee_fists: { url: "./models/katana.glb", targetLen: 0.96, zOffset: 0.38, yOffset: 0.02, rotY: 0, rotX: 0.08 },
};

function loadWeaponGlbTemplate(weaponId) {
  const def = WEAPON_GLB_DEFS[weaponId];
  if (!def) return null;
  if (weaponGlbCache.has(weaponId)) return weaponGlbCache.get(weaponId);

  const p = new Promise((resolve) => {
    weaponGltfLoader.load(
      def.url,
      (gltf) => {
        try {
          const wrap = new THREE.Group();
          const inner = gltf.scene;
          inner.updateMatrixWorld(true);
          const rawBox = new THREE.Box3().setFromObject(inner);
          const rawSize = new THREE.Vector3();
          const rawCenter = new THREE.Vector3();
          rawBox.getSize(rawSize);
          rawBox.getCenter(rawCenter);

          // Center geometry at origin before orienting
          inner.position.sub(rawCenter);
          const orient = new THREE.Group();
          orient.add(inner);

          // Align longest horizontal axis with +Z barrel direction
          if (def.rotY !== undefined) orient.rotation.y = def.rotY;
          if (def.rotX !== undefined) orient.rotation.x = def.rotX;
          orient.updateMatrixWorld(true);

          const postBox = new THREE.Box3().setFromObject(orient);
          const postSize = new THREE.Vector3();
          postBox.getSize(postSize);
          if (postSize.x > postSize.z * 1.15 && postSize.x > postSize.y * 1.1) {
            orient.rotation.y += Math.PI / 2;
            orient.updateMatrixWorld(true);
            postBox.setFromObject(orient);
            postBox.getSize(postSize);
          } else if (postSize.y > postSize.z * 1.35 && postSize.y > postSize.x * 1.35) {
            orient.rotation.x += Math.PI / 2;
            orient.updateMatrixWorld(true);
            postBox.setFromObject(orient);
            postBox.getSize(postSize);
          }

          const maxDim = Math.max(postSize.x, postSize.y, postSize.z, 0.001);
          const s = def.targetLen / maxDim;
          orient.scale.setScalar(s);
          orient.position.set(0, def.yOffset || 0, def.zOffset || 0);

          wrap.add(orient);
          wrap.userData.isRealWeaponGlb = true;
          const seenImages = new Map();
          // Balanced crisp texture budget to reduce GPU memory & frame drops on mobile
          const maxTexDim = weaponSoftwareGl ? 256 : 512;
          const hslTmp = { h: 0, s: 0, l: 0 };
          wrap.traverse((c) => {
            if (!c.isMesh) return;
            c.castShadow = !weaponSoftwareGl;
            c.receiveShadow = false;
            c.frustumCulled = false;
            c.userData.isSharedGlb = true;
            if (c.material) {
              const mats = Array.isArray(c.material) ? c.material : [c.material];
              mats.forEach((m) => {
                if (!m) return;
                WEAPON_TEX_SLOTS.forEach((slot) => {
                  if (m[slot]) clampWeaponTexture(m[slot], maxTexDim, seenImages);
                });
                if (m.map && "colorSpace" in m.map) {
                  m.map.colorSpace = THREE.SRGBColorSpace;
                }
                if (m.emissiveMap && "colorSpace" in m.emissiveMap) {
                  m.emissiveMap.colorSpace = THREE.SRGBColorSpace;
                }
                if ("envMapIntensity" in m) {
                  m.envMapIntensity = m.map ? 1.48 : 1.55;
                }
                // Upgrade flat chalky low-poly weapon PBR (metallic=0, roughness=1) into crisp gunmetal / glossy tactical polymer
                if (!m.map && typeof m.metalness === "number" && typeof m.roughness === "number") {
                  if (m.metalness < 0.14 && m.roughness > 0.78) {
                    const isColored = m.color && (m.color.getHSL(hslTmp), hslTmp.s > 0.16);
                    m.metalness = isColored ? 0.30 : 0.56;
                    m.roughness = isColored ? 0.36 : 0.28;
                  } else if (m.metalness >= 0.4) {
                    m.roughness = Math.min(m.roughness, 0.34);
                  }
                } else if (m.map && typeof m.roughness === "number") {
                  m.roughness = Math.min(m.roughness, 0.60);
                  if (typeof m.metalness === "number") {
                    m.metalness = Math.max(m.metalness, 0.18);
                  }
                }
                m.needsUpdate = true;
              });
              c.userData.origWeaponMat = Array.isArray(c.material) ? c.material.slice() : c.material;
            }
          });
          resolve(wrap);
        } catch (err) {
          weaponGlbCache.delete(weaponId);
          console.warn("Weapon GLB normalize failed:", weaponId, err);
          resolve(null);
        }
      },
      undefined,
      () => {
        weaponGlbCache.delete(weaponId);
        resolve(null);
      }
    );
  });
  weaponGlbCache.set(weaponId, p);
  return p;
}

export const WEAPON_SKIN_COLORS = {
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
  skin_obsidian_gold: 0xfbbf24,
  skin_frost_diamond: 0x67e8f9,
};

/**
 * Calibrated weapon attachment metadata (local weapon space facing +Z).
 * - gripPos: shifts weapon mesh so pistol grip sits flush in right palm.
 * - leftHandOffset: foregrip / support hand target relative to weapon origin.
 * - scale: realistic proportion vs ~1.76m Battle Royale operator.
 * - profile: drives arm posture, recoil kick, reload gesture & sprint cant.
 */
export const WEAPON_ATTACHMENTS = {
  ar_valkyrie: {
    profile: "rifle",
    scale: 0.88,
    gripPos: [0, 0.06, 0.09],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.025, 0.39],
    rightArmIdle: [-1.18, -0.14, -0.06],
    rightElbowIdle: [-0.42, 0.06, 0],
    leftArmOffset: [0.16, 0.36, 0.08],
    leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.085,
    recoilRise: 0.14,
    reloadTilt: 0.42,
    reloadRoll: 0.36,
    sprintCantY: 0.46,
    sprintCantX: 0.22,
  },
  smg_pulse: {
    profile: "smg",
    scale: 0.84,
    gripPos: [0, 0.06, 0.06],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.035, 0.22],
    rightArmIdle: [-1.22, -0.16, -0.05],
    rightElbowIdle: [-0.48, 0.08, 0],
    leftArmOffset: [0.14, 0.42, 0.06],
    leftElbowIdle: [-0.62, 0.26, 0],
    recoilKick: 0.055,
    recoilRise: 0.09,
    reloadTilt: 0.38,
    reloadRoll: 0.32,
    sprintCantY: 0.52,
    sprintCantX: 0.20,
  },
  dmr_solaris: {
    profile: "sniper",
    scale: 0.90,
    gripPos: [0, 0.06, 0.10],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.015, 0.44],
    rightArmIdle: [-1.16, -0.12, -0.04],
    rightElbowIdle: [-0.38, 0.05, 0],
    leftArmOffset: [0.18, 0.34, 0.06],
    leftElbowIdle: [-0.46, 0.22, 0],
    recoilKick: 0.11,
    recoilRise: 0.18,
    reloadTilt: 0.46,
    reloadRoll: 0.40,
    sprintCantY: 0.42,
    sprintCantX: 0.24,
  },
  sniper_apex: {
    profile: "sniper",
    scale: 0.92,
    gripPos: [0, 0.055, 0.12],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.01, 0.48],
    rightArmIdle: [-1.14, -0.10, -0.04],
    rightElbowIdle: [-0.36, 0.04, 0],
    leftArmOffset: [0.18, 0.32, 0.05],
    leftElbowIdle: [-0.42, 0.20, 0],
    recoilKick: 0.14,
    recoilRise: 0.24,
    reloadTilt: 0.50,
    reloadRoll: 0.44,
    sprintCantY: 0.38,
    sprintCantX: 0.26,
  },
  sg_titan: {
    profile: "shotgun",
    scale: 0.90,
    gripPos: [0, 0.065, 0.10],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.01, 0.38],
    rightArmIdle: [-1.16, -0.14, -0.06],
    rightElbowIdle: [-0.40, 0.06, 0],
    leftArmOffset: [0.16, 0.38, 0.07],
    leftElbowIdle: [-0.50, 0.22, 0],
    recoilKick: 0.15,
    recoilRise: 0.26,
    reloadTilt: 0.48,
    reloadRoll: -0.28,
    sprintCantY: 0.44,
    sprintCantX: 0.22,
  },
  dmr_woodpecker: {
    profile: "sniper",
    scale: 0.90,
    gripPos: [0, 0.06, 0.10],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.015, 0.42],
    rightArmIdle: [-1.16, -0.12, -0.04],
    rightElbowIdle: [-0.38, 0.05, 0],
    leftArmOffset: [0.18, 0.34, 0.06],
    leftElbowIdle: [-0.46, 0.22, 0],
    recoilKick: 0.115,
    recoilRise: 0.19,
    reloadTilt: 0.46,
    reloadRoll: 0.40,
    sprintCantY: 0.42,
    sprintCantX: 0.24,
  },
  sg_m1887: {
    profile: "shotgun",
    scale: 0.88,
    gripPos: [0, 0.062, 0.09],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.01, 0.35],
    rightArmIdle: [-1.16, -0.14, -0.06],
    rightElbowIdle: [-0.40, 0.06, 0],
    leftArmOffset: [0.16, 0.38, 0.07],
    leftElbowIdle: [-0.50, 0.22, 0],
    recoilKick: 0.165,
    recoilRise: 0.28,
    reloadTilt: 0.48,
    reloadRoll: -0.32,
    sprintCantY: 0.44,
    sprintCantX: 0.22,
  },
  lmg_stoner: {
    profile: "rifle",
    scale: 0.92,
    gripPos: [0, 0.058, 0.11],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.03, 0.44],
    rightArmIdle: [-1.16, -0.13, -0.05],
    rightElbowIdle: [-0.40, 0.06, 0],
    leftArmOffset: [0.18, 0.35, 0.08],
    leftElbowIdle: [-0.48, 0.24, 0],
    recoilKick: 0.095,
    recoilRise: 0.16,
    reloadTilt: 0.52,
    reloadRoll: 0.38,
    sprintCantY: 0.40,
    sprintCantX: 0.26,
  },
  ar_scifi: {
    profile: "rifle",
    scale: 0.88,
    gripPos: [0, 0.06, 0.09],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.025, 0.38],
    rightArmIdle: [-1.18, -0.14, -0.06],
    rightElbowIdle: [-0.42, 0.06, 0],
    leftArmOffset: [0.16, 0.36, 0.08],
    leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.072,
    recoilRise: 0.12,
    reloadTilt: 0.40,
    reloadRoll: 0.34,
    sprintCantY: 0.46,
    sprintCantX: 0.22,
  },
  ar_qbz95: {
    profile: "rifle",
    scale: 0.90,
    gripPos: [0, 0.06, 0.10],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.025, 0.38],
    rightArmIdle: [-1.18, -0.14, -0.06],
    rightElbowIdle: [-0.42, 0.06, 0],
    leftArmOffset: [0.16, 0.36, 0.08],
    leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.075,
    recoilRise: 0.125,
    reloadTilt: 0.42,
    reloadRoll: 0.34,
    sprintCantY: 0.46,
    sprintCantX: 0.22,
  },
  ar_as3: {
    profile: "rifle",
    scale: 0.90,
    gripPos: [0, 0.06, 0.09],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.025, 0.37],
    rightArmIdle: [-1.18, -0.14, -0.06],
    rightElbowIdle: [-0.42, 0.06, 0],
    leftArmOffset: [0.16, 0.36, 0.08],
    leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.072,
    recoilRise: 0.118,
    reloadTilt: 0.42,
    reloadRoll: 0.34,
    sprintCantY: 0.46,
    sprintCantX: 0.22,
  },
  ar_ef88: {
    profile: "rifle",
    scale: 0.90,
    gripPos: [0, 0.06, 0.09],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.025, 0.36],
    rightArmIdle: [-1.18, -0.14, -0.06],
    rightElbowIdle: [-0.42, 0.06, 0],
    leftArmOffset: [0.16, 0.36, 0.08],
    leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.074,
    recoilRise: 0.12,
    reloadTilt: 0.42,
    reloadRoll: 0.34,
    sprintCantY: 0.46,
    sprintCantX: 0.22,
  },
  ar_fn_arka: {
    profile: "rifle",
    scale: 0.90,
    gripPos: [0, 0.06, 0.10],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.025, 0.39],
    rightArmIdle: [-1.18, -0.14, -0.06],
    rightElbowIdle: [-0.42, 0.06, 0],
    leftArmOffset: [0.16, 0.36, 0.08],
    leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.082,
    recoilRise: 0.135,
    reloadTilt: 0.44,
    reloadRoll: 0.36,
    sprintCantY: 0.45,
    sprintCantX: 0.22,
  },
  smg_msmc: {
    profile: "smg",
    scale: 0.84,
    gripPos: [0, 0.055, 0.06],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.03, 0.22],
    rightArmIdle: [-1.22, -0.16, -0.05],
    rightElbowIdle: [-0.48, 0.08, 0],
    leftArmOffset: [0.14, 0.42, 0.06],
    leftElbowIdle: [-0.60, 0.26, 0],
    recoilKick: 0.054,
    recoilRise: 0.088,
    reloadTilt: 0.38,
    reloadRoll: 0.32,
    sprintCantY: 0.50,
    sprintCantX: 0.20,
  },
  ar_sak21: {
    profile: "rifle",
    scale: 0.90,
    gripPos: [0, 0.06, 0.09],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.025, 0.38],
    rightArmIdle: [-1.18, -0.14, -0.06],
    rightElbowIdle: [-0.42, 0.06, 0],
    leftArmOffset: [0.16, 0.36, 0.08],
    leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.078,
    recoilRise: 0.13,
    reloadTilt: 0.42,
    reloadRoll: 0.34,
    sprintCantY: 0.46,
    sprintCantX: 0.22,
  },
  dmr_sks_sage: {
    profile: "sniper",
    scale: 0.92,
    gripPos: [0, 0.055, 0.10],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.015, 0.44],
    rightArmIdle: [-1.15, -0.12, -0.04],
    rightElbowIdle: [-0.38, 0.05, 0],
    leftArmOffset: [0.18, 0.34, 0.06],
    leftElbowIdle: [-0.46, 0.22, 0],
    recoilKick: 0.105,
    recoilRise: 0.175,
    reloadTilt: 0.46,
    reloadRoll: 0.38,
    sprintCantY: 0.42,
    sprintCantX: 0.24,
  },
  sniper_kar98k: {
    profile: "sniper",
    scale: 0.92,
    gripPos: [0, 0.055, 0.07],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.02, 0.46],
    rightArmIdle: [-1.14, -0.14, -0.05],
    rightElbowIdle: [-0.38, 0.06, 0],
    leftArmOffset: [0.18, 0.34, 0.10],
    leftElbowIdle: [-0.46, 0.22, 0],
    recoilKick: 0.12,
    recoilRise: 0.22,
    reloadTilt: 0.48,
    reloadRoll: 0.36,
    sprintCantY: 0.42,
    sprintCantX: 0.24,
  },
  sniper_awm_cube: {
    profile: "sniper",
    scale: 0.92,
    gripPos: [0, 0.055, 0.07],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.02, 0.46],
    rightArmIdle: [-1.14, -0.14, -0.05],
    rightElbowIdle: [-0.38, 0.06, 0],
    leftArmOffset: [0.18, 0.34, 0.10],
    leftElbowIdle: [-0.46, 0.22, 0],
    recoilKick: 0.125,
    recoilRise: 0.23,
    reloadTilt: 0.48,
    reloadRoll: 0.36,
    sprintCantY: 0.42,
    sprintCantX: 0.24,
  },
  smg_p90_cat: {
    profile: "smg",
    scale: 0.84,
    gripPos: [0, 0.055, 0.06],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.02, 0.26],
    rightArmIdle: [-1.22, -0.14, -0.06],
    rightElbowIdle: [-0.44, 0.06, 0],
    leftArmOffset: [0.15, 0.38, 0.08],
    leftElbowIdle: [-0.54, 0.26, 0],
    recoilKick: 0.052,
    recoilRise: 0.085,
    reloadTilt: 0.36,
    reloadRoll: 0.30,
    sprintCantY: 0.44,
    sprintCantX: 0.20,
  },
  smg_mac10_cat: {
    profile: "smg",
    scale: 0.80,
    gripPos: [0, 0.05, 0.04],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.03, 0.16],
    rightArmIdle: [-1.28, -0.12, -0.05],
    rightElbowIdle: [-0.34, 0.05, 0],
    leftArmOffset: [0.12, 0.42, 0.06],
    leftElbowIdle: [-0.44, 0.28, 0],
    recoilKick: 0.048,
    recoilRise: 0.095,
    reloadTilt: 0.34,
    reloadRoll: 0.28,
    sprintCantY: 0.38,
    sprintCantX: 0.18,
  },
  ar_tactical: {
    profile: "rifle",
    scale: 0.90,
    gripPos: [0, 0.06, 0.10],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.025, 0.38],
    rightArmIdle: [-1.18, -0.14, -0.06],
    rightElbowIdle: [-0.42, 0.06, 0],
    leftArmOffset: [0.16, 0.36, 0.08],
    leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.072,
    recoilRise: 0.12,
    reloadTilt: 0.40,
    reloadRoll: 0.34,
    sprintCantY: 0.46,
    sprintCantX: 0.22,
  },
  pistol_viper: {
    profile: "pistol",
    scale: 0.78,
    gripPos: [0, 0.05, 0.04],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.06, -0.02],
    rightArmIdle: [-1.34, -0.10, -0.04],
    rightElbowIdle: [-0.24, 0.04, 0],
    leftArmOffset: [0.06, 0.48, 0.04],
    leftElbowIdle: [-0.34, 0.28, 0],
    recoilKick: 0.05,
    recoilRise: 0.12,
    reloadTilt: 0.34,
    reloadRoll: 0.28,
    sprintCantY: 0.30,
    sprintCantX: 0.16,
  },
  ar_custom_mk: {
    profile: "rifle",
    scale: 0.90,
    gripPos: [0, 0.06, 0.10],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, -0.025, 0.38],
    rightArmIdle: [-1.18, -0.14, -0.06],
    rightElbowIdle: [-0.42, 0.06, 0],
    leftArmOffset: [0.16, 0.36, 0.08],
    leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.078,
    recoilRise: 0.13,
    reloadTilt: 0.42,
    reloadRoll: 0.34,
    sprintCantY: 0.46,
    sprintCantX: 0.22,
  },
  ar_m16a4: {
    profile: "rifle", scale: 0.92, gripPos: [0, 0.06, 0.10], gripRot: [0, 0, 0], leftHandOffset: [0, -0.025, 0.40],
    rightArmIdle: [-1.18, -0.14, -0.06], rightElbowIdle: [-0.42, 0.06, 0], leftArmOffset: [0.16, 0.36, 0.08], leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.075, recoilRise: 0.12, reloadTilt: 0.40, reloadRoll: 0.32, sprintCantY: 0.46, sprintCantX: 0.22,
  },
  smg_apc308: {
    profile: "smg", scale: 0.86, gripPos: [0, 0.055, 0.08], gripRot: [0, 0, 0], leftHandOffset: [0, -0.02, 0.28],
    rightArmIdle: [-1.20, -0.14, -0.06], rightElbowIdle: [-0.40, 0.06, 0], leftArmOffset: [0.14, 0.38, 0.08], leftElbowIdle: [-0.50, 0.24, 0],
    recoilKick: 0.06, recoilRise: 0.10, reloadTilt: 0.38, reloadRoll: 0.30, sprintCantY: 0.44, sprintCantX: 0.20,
  },
  sniper_l118a1: {
    profile: "sniper", scale: 0.94, gripPos: [0, 0.06, 0.12], gripRot: [0, 0, 0], leftHandOffset: [0, -0.03, 0.46],
    rightArmIdle: [-1.16, -0.14, -0.06], rightElbowIdle: [-0.44, 0.06, 0], leftArmOffset: [0.18, 0.34, 0.10], leftElbowIdle: [-0.54, 0.22, 0],
    recoilKick: 0.11, recoilRise: 0.20, reloadTilt: 0.46, reloadRoll: 0.36, sprintCantY: 0.48, sprintCantX: 0.24,
  },
  ar_vhsd: {
    profile: "rifle", scale: 0.90, gripPos: [0, 0.06, 0.10], gripRot: [0, 0, 0], leftHandOffset: [0, -0.025, 0.36],
    rightArmIdle: [-1.18, -0.14, -0.06], rightElbowIdle: [-0.42, 0.06, 0], leftArmOffset: [0.16, 0.36, 0.08], leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.072, recoilRise: 0.12, reloadTilt: 0.40, reloadRoll: 0.32, sprintCantY: 0.46, sprintCantX: 0.22,
  },
  ar_stg940: {
    profile: "rifle", scale: 0.91, gripPos: [0, 0.06, 0.10], gripRot: [0, 0, 0], leftHandOffset: [0, -0.025, 0.38],
    rightArmIdle: [-1.18, -0.14, -0.06], rightElbowIdle: [-0.42, 0.06, 0], leftArmOffset: [0.16, 0.36, 0.08], leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.076, recoilRise: 0.13, reloadTilt: 0.42, reloadRoll: 0.34, sprintCantY: 0.46, sprintCantX: 0.22,
  },
  dmr_sks_bullpup: {
    profile: "rifle", scale: 0.92, gripPos: [0, 0.06, 0.10], gripRot: [0, 0, 0], leftHandOffset: [0, -0.025, 0.40],
    rightArmIdle: [-1.18, -0.14, -0.06], rightElbowIdle: [-0.42, 0.06, 0], leftArmOffset: [0.16, 0.36, 0.08], leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.088, recoilRise: 0.15, reloadTilt: 0.42, reloadRoll: 0.34, sprintCantY: 0.46, sprintCantX: 0.22,
  },
  ar_qbz192: {
    profile: "rifle", scale: 0.90, gripPos: [0, 0.06, 0.10], gripRot: [0, 0, 0], leftHandOffset: [0, -0.025, 0.36],
    rightArmIdle: [-1.18, -0.14, -0.06], rightElbowIdle: [-0.42, 0.06, 0], leftArmOffset: [0.16, 0.36, 0.08], leftElbowIdle: [-0.52, 0.24, 0],
    recoilKick: 0.07, recoilRise: 0.11, reloadTilt: 0.40, reloadRoll: 0.32, sprintCantY: 0.46, sprintCantX: 0.22,
  },
  sniper_lee_metford: {
    profile: "sniper", scale: 0.93, gripPos: [0, 0.06, 0.11], gripRot: [0, 0, 0], leftHandOffset: [0, -0.03, 0.44],
    rightArmIdle: [-1.16, -0.14, -0.06], rightElbowIdle: [-0.44, 0.06, 0], leftArmOffset: [0.18, 0.34, 0.10], leftElbowIdle: [-0.54, 0.22, 0],
    recoilKick: 0.10, recoilRise: 0.18, reloadTilt: 0.45, reloadRoll: 0.35, sprintCantY: 0.48, sprintCantX: 0.24,
  },
  sniper_barrett_mrad: {
    profile: "sniper", scale: 0.96, gripPos: [0, 0.065, 0.12], gripRot: [0, 0, 0], leftHandOffset: [0, -0.03, 0.48],
    rightArmIdle: [-1.16, -0.14, -0.06], rightElbowIdle: [-0.44, 0.06, 0], leftArmOffset: [0.18, 0.34, 0.10], leftElbowIdle: [-0.54, 0.22, 0],
    recoilKick: 0.13, recoilRise: 0.22, reloadTilt: 0.48, reloadRoll: 0.36, sprintCantY: 0.50, sprintCantX: 0.25,
  },
  sniper_hera_h6: {
    profile: "sniper", scale: 0.92, gripPos: [0, 0.06, 0.11], gripRot: [0, 0, 0], leftHandOffset: [0, -0.03, 0.44],
    rightArmIdle: [-1.16, -0.14, -0.06], rightElbowIdle: [-0.44, 0.06, 0], leftArmOffset: [0.18, 0.34, 0.10], leftElbowIdle: [-0.54, 0.22, 0],
    recoilKick: 0.10, recoilRise: 0.17, reloadTilt: 0.44, reloadRoll: 0.34, sprintCantY: 0.48, sprintCantX: 0.24,
  },
  sniper_sommer_gr: {
    profile: "sniper", scale: 0.94, gripPos: [0, 0.06, 0.11], gripRot: [0, 0, 0], leftHandOffset: [0, -0.03, 0.44],
    rightArmIdle: [-1.16, -0.14, -0.06], rightElbowIdle: [-0.44, 0.06, 0], leftArmOffset: [0.18, 0.34, 0.10], leftElbowIdle: [-0.54, 0.22, 0],
    recoilKick: 0.105, recoilRise: 0.19, reloadTilt: 0.45, reloadRoll: 0.35, sprintCantY: 0.48, sprintCantX: 0.24,
  },
  smg_ruger_lc: {
    profile: "smg", scale: 0.87, gripPos: [0, 0.055, 0.08], gripRot: [0, 0, 0], leftHandOffset: [0, -0.02, 0.29],
    rightArmIdle: [-1.20, -0.14, -0.06], rightElbowIdle: [-0.40, 0.06, 0], leftArmOffset: [0.14, 0.38, 0.08], leftElbowIdle: [-0.50, 0.24, 0],
    recoilKick: 0.058, recoilRise: 0.10, reloadTilt: 0.38, reloadRoll: 0.30, sprintCantY: 0.44, sprintCantX: 0.20,
  },
  melee_katana_cobra: {
    profile: "melee",
    scale: 1.0,
    gripPos: [0, 0, 0],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, 0, 0],
    rightArmIdle: [-0.85, -0.12, -0.08],
    rightElbowIdle: [-0.95, 0, 0],
    leftArmOffset: [-0.05, 0.12, 0.08],
    leftElbowIdle: [-1.02, 0, 0],
    recoilKick: 0,
    recoilRise: 0.20,
    reloadTilt: 0,
    reloadRoll: 0,
    sprintCantY: 0,
    sprintCantX: 0,
  },
  melee_fists: {
    profile: "melee",
    scale: 1.0,
    gripPos: [0, 0, 0],
    gripRot: [0, 0, 0],
    leftHandOffset: [0, 0, 0],
    rightArmIdle: [-0.85, -0.12, -0.08],
    rightElbowIdle: [-0.95, 0, 0],
    leftArmOffset: [-0.05, 0.12, 0.08],
    leftElbowIdle: [-1.02, 0, 0],
    recoilKick: 0,
    recoilRise: 0.18,
    reloadTilt: 0,
    reloadRoll: 0,
    sprintCantY: 0,
    sprintCantX: 0,
  },
};

export function getWeaponAttachment(weaponId = "ar_valkyrie") {
  return WEAPON_ATTACHMENTS[weaponId] || WEAPON_ATTACHMENTS.ar_valkyrie;
}

// High-detail seamless full-wrap artwork bundled offline in app/src/main/assets/
const WEAPON_SKIN_TEX_URLS = {
  skin_plasma_magenta: "./wskin_splash_neon.jpg",
  skin_frost_diamond: "./wskin_glacial_ice.jpg",
  skin_arctic_blue: "./wskin_glacial_ice.jpg",
  skin_crimson_apex: "./wskin_inferno_lava.jpg",
  skin_obsidian_gold: "./wskin_obsidian_gold.jpg",
  skin_cyber_cyan: "./wskin_cyber_pulse.jpg",
  skin_toxic_venom: "./wskin_toxic_venom.jpg",
  skin_solar_amber: "./wskin_solar_amber.jpg",
  skin_royal_gold: "./wskin_royal_gold.jpg",
  skin_neon_violet: "./wskin_neon_violet.jpg",
  skin_emerald_ops: "./wskin_emerald_ops.jpg",
};

const WEAPON_SKIN_DEFS = {
  skin_default: {
    base: "#475569", accent: "#f59e0b", dark: "#1e293b", mid: "#334155",
    glow: 0x000000, emInt: 0, tint: 0xffffff, metal: 0.58, rough: 0.42,
    crystal: false, opacity: 1.0, pattern: "none",
  },
  skin_plasma_magenta: {
    base: "#ec4899", accent: "#facc15", dark: "#3b0764", mid: "#22d3ee",
    glow: 0xf0abfc, emInt: 0.62, tint: 0xffffff, metal: 0.36, rough: 0.24,
    crystal: false, opacity: 1.0, pattern: "splash",
  },
  skin_frost_diamond: {
    base: "#67e8f9", accent: "#f0f9ff", dark: "#0c4a6e", mid: "#38bdf8",
    glow: 0xe0f2fe, emInt: 0.78, tint: 0xecfeff, metal: 0.86, rough: 0.10,
    crystal: true, opacity: 0.86, edgeColor: 0xe0f2fe, edgeOpacity: 0.62, pattern: "facets",
  },
  skin_arctic_blue: {
    base: "#38bdf8", accent: "#e0f2fe", dark: "#082f49", mid: "#0ea5e9",
    glow: 0xbae6fd, emInt: 0.62, tint: 0xbae6fd, metal: 0.82, rough: 0.14,
    crystal: true, opacity: 0.90, edgeColor: 0x7dd3fc, edgeOpacity: 0.48, pattern: "facets",
  },
  skin_crimson_apex: {
    base: "#ef4444", accent: "#fb923c", dark: "#1a0606", mid: "#dc2626",
    glow: 0xffedd5, emInt: 0.68, tint: 0xffffff, metal: 0.62, rough: 0.26,
    crystal: false, opacity: 1.0, pattern: "lava",
  },
  skin_obsidian_gold: {
    base: "#18181b", accent: "#facc15", dark: "#09090b", mid: "#f59e0b",
    glow: 0xfef3c7, emInt: 0.58, tint: 0xffffff, metal: 0.92, rough: 0.16,
    crystal: false, opacity: 1.0, pattern: "kintsugi",
  },
  skin_cyber_cyan: {
    base: "#0284c7", accent: "#67e8f9", dark: "#04142b", mid: "#22d3ee",
    glow: 0xbae6fd, emInt: 0.66, tint: 0xffffff, metal: 0.78, rough: 0.18,
    crystal: false, opacity: 1.0, pattern: "lightning",
  },
  skin_toxic_venom: {
    base: "#65a30d", accent: "#d9f99d", dark: "#0d1a06", mid: "#a3e635",
    glow: 0xecfccb, emInt: 0.64, tint: 0xffffff, metal: 0.42, rough: 0.22,
    crystal: false, opacity: 1.0, pattern: "splash",
  },
  skin_solar_amber: {
    base: "#ea580c", accent: "#fef08a", dark: "#2a0e03", mid: "#f59e0b",
    glow: 0xffedd5, emInt: 0.58, tint: 0xffffff, metal: 0.72, rough: 0.20,
    crystal: false, opacity: 1.0, pattern: "marble",
  },
  skin_neon_violet: {
    base: "#7e22ce", accent: "#f472b6", dark: "#160728", mid: "#38bdf8",
    glow: 0xf5d0fe, emInt: 0.64, tint: 0xffffff, metal: 0.52, rough: 0.22,
    crystal: false, opacity: 1.0, pattern: "splash",
  },
  skin_emerald_ops: {
    base: "#059669", accent: "#6ee7b7", dark: "#041f15", mid: "#2dd4bf",
    glow: 0xd1fae5, emInt: 0.56, tint: 0xffffff, metal: 0.68, rough: 0.22,
    crystal: false, opacity: 1.0, pattern: "marble",
  },
  skin_royal_gold: {
    base: "#eab308", accent: "#fef9c3", dark: "#1c1917", mid: "#f59e0b",
    glow: 0xfef9c3, emInt: 0.54, tint: 0xffffff, metal: 0.94, rough: 0.14,
    crystal: false, opacity: 1.0, pattern: "kintsugi",
  },
};

const weaponTextureCache = new Map();
const fileTextureCache = new Map();
const textureLoader = new THREE.TextureLoader();

function setupTex(tex) {
  tex.wrapS = THREE.RepeatWrapping;
  tex.wrapT = THREE.RepeatWrapping;
  tex.repeat.set(1, 1);
  if ("colorSpace" in tex) tex.colorSpace = THREE.SRGBColorSpace;
  tex.needsUpdate = true;
  return tex;
}

function getFileTexture(url) {
  if (fileTextureCache.has(url)) return fileTextureCache.get(url);
  const tex = textureLoader.load(
    url,
    (loaded) => {
      setupTex(loaded);
    },
    undefined,
    () => {
      // Keep fallback empty silently if missing
    }
  );
  setupTex(tex);
  fileTextureCache.set(url, tex);
  return tex;
}

// High-detail 512x256 organic liquid-splash / marble / kintsugi texture generator
function getProceduralWeaponTexture(skinId) {
  if (skinId === "skin_default" || !WEAPON_SKIN_DEFS[skinId]) return null;
  if (weaponTextureCache.has(skinId)) return weaponTextureCache.get(skinId);
  if (typeof document === "undefined") return null;

  const def = WEAPON_SKIN_DEFS[skinId];
  const W = 512;
  const H = 256;
  const c = document.createElement("canvas");
  c.width = W;
  c.height = H;
  const ctx = c.getContext("2d");

  // Rich multi-stop liquid backdrop
  const bg = ctx.createLinearGradient(0, 0, W, H);
  bg.addColorStop(0.0, def.dark);
  bg.addColorStop(0.32, def.base);
  bg.addColorStop(0.65, def.mid);
  bg.addColorStop(1.0, def.dark);
  ctx.fillStyle = bg;
  ctx.fillRect(0, 0, W, H);

  // Deterministic pseudo-random helper so skins never flicker between builds
  let seed = 0;
  for (let i = 0; i < skinId.length; i++) seed = (seed * 31 + skinId.charCodeAt(i)) >>> 0;
  const rand = () => {
    seed = (seed * 1664525 + 1013904223) >>> 0;
    return seed / 4294967296;
  };

  if (def.pattern === "splash") {
    // Organic neon graffiti liquid paint ribbons + splatters
    for (let i = 0; i < 16; i++) {
      ctx.save();
      ctx.fillStyle = i % 3 === 0 ? def.accent : (i % 2 === 0 ? def.mid : def.base);
      ctx.globalAlpha = 0.78;
      const sx = rand() * W;
      const sy = rand() * H;
      const r = 24 + rand() * 58;
      ctx.beginPath();
      for (let s = 0; s < 10; s++) {
        const a = (s / 10) * Math.PI * 2;
        const rr = r * (0.55 + rand() * 0.75);
        const px = sx + Math.cos(a) * rr * 1.45;
        const py = sy + Math.sin(a) * rr * 0.75;
        if (s === 0) ctx.moveTo(px, py); else ctx.lineTo(px, py);
      }
      ctx.closePath();
      ctx.fill();
      ctx.restore();
    }
    // High-energy diagonal paint streaks & droplets
    for (let i = 0; i < 12; i++) {
      ctx.save();
      ctx.strokeStyle = i % 2 === 0 ? def.accent : "#ffffff";
      ctx.lineWidth = 3 + rand() * 10;
      ctx.lineCap = "round";
      ctx.globalAlpha = i % 2 === 0 ? 0.92 : 0.45;
      const y0 = rand() * H;
      ctx.beginPath();
      ctx.moveTo(-20, y0);
      ctx.bezierCurveTo(W * 0.3, y0 + (rand() - 0.5) * 140, W * 0.7, y0 + (rand() - 0.5) * 140, W + 20, rand() * H);
      ctx.stroke();
      ctx.restore();
    }
    for (let i = 0; i < 55; i++) {
      ctx.fillStyle = i % 3 === 0 ? def.accent : (i % 2 === 0 ? "#ffffff" : def.mid);
      ctx.beginPath();
      ctx.arc(rand() * W, rand() * H, 1.5 + rand() * 6.5, 0, Math.PI * 2);
      ctx.fill();
    }
  } else if (def.pattern === "kintsugi") {
    // Rich dark brushed base with jagged molten gold veins
    const baseCol = skinId === "skin_royal_gold" ? "#3b2c0a" : "#0b0b0e";
    ctx.fillStyle = baseCol;
    ctx.fillRect(0, 0, W, H);
    for (let i = 0; i < 14; i++) {
      const g = ctx.createRadialGradient(rand() * W, rand() * H, 4, rand() * W, rand() * H, 120);
      g.addColorStop(0, def.base + "88");
      g.addColorStop(1, "transparent");
      ctx.fillStyle = g;
      ctx.fillRect(0, 0, W, H);
    }
    for (let v = 0; v < 11; v++) {
      ctx.save();
      ctx.strokeStyle = v % 3 === 0 ? "#ffffff" : def.accent;
      ctx.lineWidth = 2.5 + rand() * 6;
      ctx.shadowColor = def.mid;
      ctx.shadowBlur = 10;
      let px = 0;
      let py = rand() * H;
      ctx.beginPath();
      ctx.moveTo(px, py);
      while (px < W + 40) {
        px += 26 + rand() * 44;
        py += (rand() - 0.5) * 58;
        ctx.lineTo(px, py);
      }
      ctx.stroke();
      ctx.restore();
    }
    if (skinId === "skin_royal_gold") {
      ctx.fillStyle = def.base;
      ctx.globalAlpha = 0.25;
      ctx.fillRect(0, 0, W, H);
      ctx.globalAlpha = 1;
    }
  } else {
    // Flowing liquid marble ribbons with luminous veins & sparkle dust
    for (let i = 0; i < 20; i++) {
      ctx.save();
      ctx.strokeStyle = i % 3 === 0 ? def.accent : (i % 2 === 0 ? def.mid : def.base);
      ctx.lineWidth = 10 + rand() * 28;
      ctx.globalAlpha = 0.45 + rand() * 0.4;
      const y0 = (i / 20) * H;
      ctx.beginPath();
      ctx.moveTo(-20, y0);
      ctx.bezierCurveTo(
        W * 0.30, y0 + Math.sin(i * 1.1) * 75,
        W * 0.68, y0 - Math.cos(i * 0.9) * 80,
        W + 20, y0 + (rand() - 0.5) * 90
      );
      ctx.stroke();
      ctx.restore();
    }
    for (let i = 0; i < 9; i++) {
      ctx.save();
      ctx.strokeStyle = def.accent;
      ctx.lineWidth = 2 + rand() * 4;
      ctx.shadowColor = def.accent;
      ctx.shadowBlur = 8;
      const y0 = rand() * H;
      ctx.beginPath();
      ctx.moveTo(0, y0);
      ctx.bezierCurveTo(W * 0.35, y0 + (rand() - 0.5) * 110, W * 0.65, y0 + (rand() - 0.5) * 110, W, rand() * H);
      ctx.stroke();
      ctx.restore();
    }
    for (let i = 0; i < 42; i++) {
      ctx.fillStyle = "#ffffff";
      ctx.globalAlpha = 0.35 + rand() * 0.55;
      ctx.beginPath();
      ctx.arc(rand() * W, rand() * H, 1 + rand() * 2.8, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.globalAlpha = 1;
  }

  const tex = setupTex(new THREE.CanvasTexture(c));
  weaponTextureCache.set(skinId, tex);
  return tex;
}

function getWeaponSkinMap(skinId) {
  if (skinId === "skin_default" || !WEAPON_SKIN_DEFS[skinId]) return null;
  const url = WEAPON_SKIN_TEX_URLS[skinId];
  if (url) return getFileTexture(url);
  return getProceduralWeaponTexture(skinId);
}

/**
 * Rewrites UVs across EVERY structural mesh in the weapon using continuous
 * planar projection across the whole gun bounding box so artwork flows
 * seamlessly from buttstock -> grip -> magazine -> receiver -> barrel -> muzzle!
 */
function applyPlanarWeaponWrapUVs(group) {
  group.updateMatrixWorld(true);
  const bbox = new THREE.Box3();
  const meshes = [];
  group.traverse((c) => {
    if (!c.isMesh || c.userData.isCrystalEdge) return;
    if (c.userData.skinRole === "lens") return;
    c.geometry = c.geometry.clone();
    c.updateMatrix();
    bbox.expandByObject(c);
    meshes.push(c);
  });

  if (meshes.length === 0 || bbox.isEmpty()) return;

  const spanX = Math.max(0.05, bbox.max.x - bbox.min.x);
  const spanY = Math.max(0.05, bbox.max.y - bbox.min.y);
  const spanZ = Math.max(0.05, bbox.max.z - bbox.min.z);

  const vPos = new THREE.Vector3();
  const vNorm = new THREE.Vector3();
  const normMat = new THREE.Matrix3();

  for (const mesh of meshes) {
    const pos = mesh.geometry.attributes.position;
    if (!pos) continue;
    let norm = mesh.geometry.attributes.normal;
    if (!norm) {
      mesh.geometry.computeVertexNormals();
      norm = mesh.geometry.attributes.normal;
    }

    const uvs = new Float32Array(pos.count * 2);
    normMat.getNormalMatrix(mesh.matrix);

    for (let i = 0; i < pos.count; i++) {
      vPos.fromBufferAttribute(pos, i).applyMatrix4(mesh.matrix);
      vNorm.fromBufferAttribute(norm, i).applyMatrix3(normMat).normalize();

      const ax = Math.abs(vNorm.x);
      const ay = Math.abs(vNorm.y);
      const az = Math.abs(vNorm.z);

      let u, v;
      if (ax >= ay && ax >= az) {
        // Side faces (primary profile seen in showcase & combat)
        u = (vPos.z - bbox.min.z) / spanZ;
        v = (vPos.y - bbox.min.y) / spanY;
      } else if (ay >= ax && ay >= az) {
        // Top / bottom faces (rails, receivers, grips, undersides)
        u = (vPos.z - bbox.min.z) / spanZ;
        v = 0.25 + ((vPos.x - bbox.min.x) / spanX) * 0.50;
      } else {
        // Front / back faces (buttplate, muzzle face, magazine ends)
        u = 0.22 + ((vPos.x - bbox.min.x) / spanX) * 0.56;
        v = (vPos.y - bbox.min.y) / spanY;
      }

      uvs[i * 2] = Math.max(0.01, Math.min(0.99, u));
      uvs[i * 2 + 1] = Math.max(0.01, Math.min(0.99, v));
    }

    mesh.geometry.setAttribute("uv", new THREE.BufferAttribute(uvs, 2));
    mesh.geometry.attributes.uv.needsUpdate = true;
  }
}

function makeMat(color, rough = 0.38, metal = 0.65, emissive = 0x000000, emInt = 0) {
  return new THREE.MeshStandardMaterial({
    color,
    roughness: rough,
    metalness: metal,
    emissive,
    emissiveIntensity: emInt,
  });
}

function addPart(group, geo, mat, x, y, z, rx = 0, ry = 0, rz = 0, role = "body") {
  const m = new THREE.Mesh(geo, mat);
  m.position.set(x, y, z);
  m.rotation.set(rx, ry, rz);
  m.castShadow = false;
  m.receiveShadow = true;
  m.userData.skinRole = role;
  m.userData.origWeaponMat = mat;
  group.add(m);
  return m;
}

const skinMaterialCache = new Map();

function getCachedSkinMaterials(skinId) {
  if (skinMaterialCache.has(skinId)) return skinMaterialCache.get(skinId);
  const def = WEAPON_SKIN_DEFS[skinId] || WEAPON_SKIN_DEFS.skin_default;
  const texMap = getWeaponSkinMap(skinId);
  const accentHex = new THREE.Color(def.accent).getHex();

  const crystalEdgeMat = def.crystal
    ? new THREE.LineBasicMaterial({
        color: def.edgeColor || 0xe0f2fe,
        transparent: true,
        opacity: def.edgeOpacity || 0.56,
        depthWrite: false,
      })
    : null;
  if (crystalEdgeMat) crystalEdgeMat.userData.shared = true;

  const wrapMat = texMap
    ? new THREE.MeshStandardMaterial({
        color: def.tint,
        map: texMap,
        emissive: def.glow,
        emissiveMap: texMap,
        emissiveIntensity: def.emInt,
        metalness: def.metal,
        roughness: def.rough,
        transparent: def.crystal,
        opacity: def.opacity,
        depthWrite: true,
      })
    : null;
  if (wrapMat) wrapMat.userData.shared = true;

  const lensMat = skinId === "skin_default"
    ? null
    : new THREE.MeshStandardMaterial({
        color: accentHex,
        emissive: accentHex,
        emissiveIntensity: 1.35,
        metalness: 0.9,
        roughness: 0.08,
      });
  if (lensMat) lensMat.userData.shared = true;

  const bundle = { def, wrapMat, lensMat, crystalEdgeMat };
  skinMaterialCache.set(skinId, bundle);
  return bundle;
}

export function disposeWeaponGroup(group) {
  if (!group) return;
  if (group.userData) group.userData.disposed = true;
  const disposedGeos = new Set();
  const disposedMats = new Set();
  group.traverse((c) => {
    const isShared = !!(c.userData && c.userData.isSharedGlb);
    if (!isShared && c.geometry && !disposedGeos.has(c.geometry)) {
      disposedGeos.add(c.geometry);
      try { c.geometry.dispose(); } catch (_) {}
    }
    const mats = Array.isArray(c.material) ? c.material : (c.material ? [c.material] : []);
    const orig = c.userData ? c.userData.origWeaponMat : null;
    const isOrigMat = (m) => Array.isArray(orig) ? orig.includes(m) : m === orig;
    mats.forEach((m) => {
      if (!m || (m.userData && m.userData.shared) || disposedMats.has(m)) return;
      if (isShared && isOrigMat(m)) return;
      disposedMats.add(m);
      try { m.dispose(); } catch (_) {}
    });
    if (!isShared && orig) {
      const origList = Array.isArray(orig) ? orig : [orig];
      origList.forEach((om) => {
        if (!om || (om.userData && om.userData.shared) || disposedMats.has(om)) return;
        disposedMats.add(om);
        try { om.dispose(); } catch (_) {}
      });
    }
  });
}

export function applySkinToWeaponGroup(group, skinId = "skin_default") {
  if (!group) return;
  group.userData.currentSkinId = skinId;
  const { wrapMat, lensMat, crystalEdgeMat } = getCachedSkinMaterials(skinId);

  // Remove any previously added crystalline ice wireframe edges (dispose geometry only; material is shared!)
  const staleEdges = [];
  group.traverse((c) => {
    if (c.userData && c.userData.isCrystalEdge) staleEdges.push(c);
  });
  staleEdges.forEach((e) => {
    if (e.parent) e.parent.remove(e);
    if (e.geometry) {
      try { e.geometry.dispose(); } catch (_) {}
    }
  });

  group.traverse((c) => {
    if (!c.isMesh || c.userData.isCrystalEdge) return;

    if (c.userData.skinRole === "lens") {
      if (lensMat) {
        c.material = lensMat;
      } else if (c.userData.origWeaponMat) {
        c.material = c.userData.origWeaponMat;
      }
      return;
    }

    if (wrapMat) {
      // Full-weapon wrap: stock, grip, mag, receiver, scope body, rail, handguard, barrel, muzzle!
      c.material = wrapMat;
      const posAttr = c.geometry && c.geometry.attributes ? c.geometry.attributes.position : null;
      const allowEdges = !c.userData.isSharedGlb || (posAttr && posAttr.count <= 3200);
      if (crystalEdgeMat && c.geometry && allowEdges) {
        const edgesGeo = new THREE.EdgesGeometry(c.geometry, 26);
        const edges = new THREE.LineSegments(edgesGeo, crystalEdgeMat);
        edges.userData.isCrystalEdge = true;
        c.add(edges);
      }
    } else if (c.userData.origWeaponMat) {
      c.material = c.userData.origWeaponMat;
    }
  });
}

/**
 * Builds sculpted 3D Battle Royale weapons facing +Z with seamless planar full-wrap UVs.
 * Supports: ar_valkyrie, smg_pulse, dmr_solaris, sniper_apex, sg_titan, pistol_viper, melee_fists.
 * Returns { group, muzzleZ, muzzleY }
 */
export function centerWeaponForGroundDisplay(weaponGroup, targetLen = 1.28) {
  if (!weaponGroup) return;
  try {
    weaponGroup.scale.setScalar(1);
    weaponGroup.position.set(0, 0, 0);
    weaponGroup.rotation.set(0, 0, 0);
    weaponGroup.updateMatrixWorld(true);

    const invGroup = new THREE.Matrix4().copy(weaponGroup.matrixWorld).invert();
    const relMatrix = new THREE.Matrix4();
    const localBox = new THREE.Box3();
    const corner = new THREE.Vector3();
    let found = false;

    weaponGroup.traverse((c) => {
      if (!c.isMesh || !c.visible || !c.geometry) return;
      let cur = c;
      while (cur && cur !== weaponGroup) {
        if (!cur.visible) return;
        cur = cur.parent;
      }
      if (!c.geometry.boundingBox) c.geometry.computeBoundingBox();
      const gb = c.geometry.boundingBox;
      if (!gb || gb.isEmpty()) return;

      relMatrix.multiplyMatrices(invGroup, c.matrixWorld);
      const xs = [gb.min.x, gb.max.x];
      const ys = [gb.min.y, gb.max.y];
      const zs = [gb.min.z, gb.max.z];
      for (let ix = 0; ix < 2; ix++) {
        for (let iy = 0; iy < 2; iy++) {
          for (let iz = 0; iz < 2; iz++) {
            corner.set(xs[ix], ys[iy], zs[iz]).applyMatrix4(relMatrix);
            localBox.expandByPoint(corner);
            found = true;
          }
        }
      }
    });

    if (!found || localBox.isEmpty()) return;
    const lSz = new THREE.Vector3();
    const lCtr = new THREE.Vector3();
    localBox.getSize(lSz);
    localBox.getCenter(lCtr);
    const maxDim = Math.max(lSz.x, lSz.y, lSz.z, 0.001);
    if (!Number.isFinite(maxDim) || maxDim <= 0.001) return;
    const ls = targetLen / maxDim;
    weaponGroup.scale.setScalar(ls);
    // Keep weapon centered directly above its ground loot ring (y = 0 at bottom edge)
    weaponGroup.position.set(-lCtr.x * ls, -localBox.min.y * ls, -lCtr.z * ls);
  } catch (_) {}
}

export function buildWeaponMesh(weaponId = "ar_valkyrie", skinId = "skin_default", onModelReady = null) {
  const g = new THREE.Group();
  g.name = "weapon_" + weaponId;

  const darkMetal = makeMat(0x1e2430, 0.34, 0.82);
  const paintMat = makeMat(0x475569, 0.4, 0.58);
  const gripMat = makeMat(0x141820, 0.82, 0.14);
  const accentMat = makeMat(0xf59e0b, 0.3, 0.55, 0xf59e0b, 0.22);
  const lensMat = makeMat(0x38bdf8, 0.08, 0.9, 0x0ea5e9, 0.95);
  const shellRed = makeMat(0xdc2626, 0.45, 0.2);

  let muzzleZ = 0.85;
  let muzzleY = 0.04;

  if (weaponId === "melee_fists") {
    return { group: g, muzzleZ: 0.42, muzzleY: 0.04 };
  } else if (weaponId === "pistol_viper") {
    addPart(g, new THREE.BoxGeometry(0.056, 0.072, 0.30), paintMat, 0, 0.06, 0.08);
    addPart(g, new THREE.BoxGeometry(0.05, 0.046, 0.28), darkMetal, 0, 0.015, 0.07);
    addPart(g, new THREE.BoxGeometry(0.062, 0.014, 0.22), accentMat, 0, 0.062, 0.09);
    addPart(g, new THREE.CylinderGeometry(0.014, 0.014, 0.12, 8), darkMetal, 0, 0.062, 0.26, Math.PI / 2);
    addPart(g, new THREE.BoxGeometry(0.046, 0.15, 0.065), gripMat, 0, -0.065, -0.04, -0.26);
    addPart(g, new THREE.BoxGeometry(0.04, 0.016, 0.07), accentMat, 0, -0.135, -0.055, -0.26);
    addPart(g, new THREE.BoxGeometry(0.042, 0.03, 0.048), darkMetal, 0, 0.106, 0.01);
    addPart(g, new THREE.BoxGeometry(0.03, 0.022, 0.01), lensMat, 0, 0.108, 0.034, 0, 0, 0, "lens");
    muzzleZ = 0.34;
    muzzleY = 0.062;
  } else if (weaponId === "smg_pulse") {
    addPart(g, new THREE.BoxGeometry(0.075, 0.125, 0.36), paintMat, 0, 0.04, 0.04);
    addPart(g, new THREE.BoxGeometry(0.082, 0.018, 0.30), accentMat, 0, 0.048, 0.05);
    addPart(g, new THREE.BoxGeometry(0.068, 0.032, 0.28), darkMetal, 0, 0.112, 0.06);
    addPart(g, new THREE.CylinderGeometry(0.029, 0.029, 0.28, 10), darkMetal, 0, 0.055, 0.34, Math.PI / 2);
    addPart(g, new THREE.CylinderGeometry(0.032, 0.032, 0.024, 10), accentMat, 0, 0.055, 0.44, Math.PI / 2);
    addPart(g, new THREE.BoxGeometry(0.048, 0.14, 0.065), gripMat, 0, -0.07, -0.06, -0.22);
    addPart(g, new THREE.BoxGeometry(0.04, 0.11, 0.044), gripMat, 0, -0.04, 0.18);
    addPart(g, new THREE.BoxGeometry(0.042, 0.24, 0.058), darkMetal, 0, -0.1, 0.08, 0.14);
    addPart(g, new THREE.BoxGeometry(0.048, 0.022, 0.24), darkMetal, 0, 0.055, -0.24);
    addPart(g, new THREE.BoxGeometry(0.052, 0.12, 0.035), gripMat, 0, 0.02, -0.36);
    addPart(g, new THREE.BoxGeometry(0.048, 0.048, 0.065), darkMetal, 0, 0.148, 0.02);
    addPart(g, new THREE.BoxGeometry(0.034, 0.032, 0.01), lensMat, 0, 0.15, 0.052, 0, 0, 0, "lens");
    muzzleZ = 0.50;
    muzzleY = 0.055;
  } else if (weaponId === "sniper_apex") {
    addPart(g, new THREE.BoxGeometry(0.086, 0.135, 0.58), paintMat, 0, 0.04, 0.08);
    addPart(g, new THREE.BoxGeometry(0.072, 0.095, 0.40), paintMat, 0, 0.05, 0.48);
    addPart(g, new THREE.BoxGeometry(0.092, 0.016, 0.72), accentMat, 0, 0.045, 0.28);
    addPart(g, new THREE.CylinderGeometry(0.02, 0.026, 0.80, 12), darkMetal, 0, 0.058, 0.86, Math.PI / 2);
    addPart(g, new THREE.BoxGeometry(0.06, 0.06, 0.14), accentMat, 0, 0.058, 1.24);
    addPart(g, new THREE.CylinderGeometry(0.014, 0.014, 0.09, 6), darkMetal, 0.06, 0.055, -0.02, 0, 0, Math.PI / 2);
    addPart(g, new THREE.BoxGeometry(0.032, 0.06, 0.04), darkMetal, 0, 0.14, 0.02);
    addPart(g, new THREE.BoxGeometry(0.032, 0.06, 0.04), darkMetal, 0, 0.14, 0.22);
    addPart(g, new THREE.CylinderGeometry(0.038, 0.038, 0.34, 12), darkMetal, 0, 0.19, 0.12, Math.PI / 2);
    addPart(g, new THREE.CylinderGeometry(0.041, 0.041, 0.04, 12), accentMat, 0, 0.19, 0.24, Math.PI / 2);
    addPart(g, new THREE.CylinderGeometry(0.052, 0.04, 0.12, 12), darkMetal, 0, 0.19, 0.34, Math.PI / 2);
    addPart(g, new THREE.CircleGeometry(0.046, 12), lensMat, 0, 0.19, 0.402, 0, 0, 0, "lens");
    addPart(g, new THREE.BoxGeometry(0.074, 0.135, 0.38), paintMat, 0, 0.02, -0.38);
    addPart(g, new THREE.BoxGeometry(0.062, 0.036, 0.20), accentMat, 0, 0.10, -0.35);
    addPart(g, new THREE.BoxGeometry(0.052, 0.15, 0.09), darkMetal, 0, -0.07, 0.14);
    addPart(g, new THREE.CylinderGeometry(0.01, 0.012, 0.29, 6), darkMetal, -0.05, -0.09, 0.62, 0.35, 0, 0.22);
    addPart(g, new THREE.CylinderGeometry(0.01, 0.012, 0.29, 6), darkMetal, 0.05, -0.09, 0.62, 0.35, 0, -0.22);
    muzzleZ = 1.32;
    muzzleY = 0.058;
  } else if (weaponId === "dmr_solaris") {
    addPart(g, new THREE.BoxGeometry(0.082, 0.13, 0.52), paintMat, 0, 0.04, 0.06);
    addPart(g, new THREE.BoxGeometry(0.07, 0.09, 0.34), paintMat, 0, 0.05, 0.42);
    addPart(g, new THREE.BoxGeometry(0.088, 0.016, 0.54), accentMat, 0, 0.044, 0.22);
    addPart(g, new THREE.CylinderGeometry(0.018, 0.022, 0.62, 10), darkMetal, 0, 0.055, 0.72, Math.PI / 2);
    addPart(g, new THREE.CylinderGeometry(0.032, 0.032, 0.24, 10), darkMetal, 0, 0.055, 1.04, Math.PI / 2);
    addPart(g, new THREE.BoxGeometry(0.078, 0.025, 0.34), accentMat, 0, 0.115, 0.08);
    addPart(g, new THREE.BoxGeometry(0.028, 0.055, 0.04), darkMetal, 0, 0.135, 0.02);
    addPart(g, new THREE.BoxGeometry(0.028, 0.055, 0.04), darkMetal, 0, 0.135, 0.18);
    addPart(g, new THREE.CylinderGeometry(0.034, 0.034, 0.28, 12), darkMetal, 0, 0.18, 0.1, Math.PI / 2);
    addPart(g, new THREE.CylinderGeometry(0.046, 0.036, 0.1, 12), darkMetal, 0, 0.18, 0.28, Math.PI / 2);
    addPart(g, new THREE.CircleGeometry(0.04, 12), lensMat, 0, 0.18, 0.332, 0, 0, 0, "lens");
    addPart(g, new THREE.BoxGeometry(0.068, 0.13, 0.34), paintMat, 0, 0.02, -0.34);
    addPart(g, new THREE.BoxGeometry(0.058, 0.032, 0.18), accentMat, 0, 0.095, -0.31);
    addPart(g, new THREE.BoxGeometry(0.05, 0.16, 0.08), darkMetal, 0, -0.07, 0.12);
    addPart(g, new THREE.BoxGeometry(0.05, 0.15, 0.065), gripMat, 0, -0.07, -0.1, -0.2);
    addPart(g, new THREE.CylinderGeometry(0.009, 0.011, 0.26, 6), darkMetal, -0.045, -0.08, 0.56, 0.35, 0, 0.22);
    addPart(g, new THREE.CylinderGeometry(0.009, 0.011, 0.26, 6), darkMetal, 0.045, -0.08, 0.56, 0.35, 0, -0.22);
    muzzleZ = 1.18;
    muzzleY = 0.055;
  } else if (weaponId === "sg_titan") {
    addPart(g, new THREE.BoxGeometry(0.095, 0.135, 0.42), paintMat, 0, 0.04, 0.05);
    addPart(g, new THREE.CylinderGeometry(0.029, 0.032, 0.62, 10), darkMetal, 0, 0.072, 0.48, Math.PI / 2);
    addPart(g, new THREE.CylinderGeometry(0.024, 0.024, 0.52, 10), darkMetal, 0, 0.018, 0.44, Math.PI / 2);
    addPart(g, new THREE.BoxGeometry(0.082, 0.072, 0.2), paintMat, 0, 0.008, 0.36);
    addPart(g, new THREE.BoxGeometry(0.068, 0.026, 0.34), accentMat, 0, 0.105, 0.42);
    for (let i = 0; i < 4; i++) {
      addPart(g, new THREE.CylinderGeometry(0.014, 0.014, 0.062, 8), shellRed, -0.056, 0.045, -0.03 + i * 0.042);
    }
    addPart(g, new THREE.BoxGeometry(0.056, 0.145, 0.072), gripMat, 0, -0.075, -0.1, -0.28);
    addPart(g, new THREE.BoxGeometry(0.082, 0.145, 0.32), paintMat, 0, 0.01, -0.3);
    addPart(g, new THREE.BoxGeometry(0.086, 0.16, 0.036), gripMat, 0, 0.0, -0.46);
    muzzleZ = 0.80;
    muzzleY = 0.072;
  } else {
    // ar_valkyrie — sleek tactical assault rifle with sculpted rail, angled stock & curved magazine
    addPart(g, new THREE.BoxGeometry(0.084, 0.132, 0.46), paintMat, 0, 0.042, 0.04);
    addPart(g, new THREE.BoxGeometry(0.074, 0.102, 0.36), paintMat, 0, 0.048, 0.38);
    // Sleek angled nose shroud
    addPart(g, new THREE.BoxGeometry(0.068, 0.072, 0.14), paintMat, 0, 0.045, 0.56, 0.14);
    // Integrated carry-rail / optic arch
    addPart(g, new THREE.BoxGeometry(0.052, 0.022, 0.56), darkMetal, 0, 0.132, 0.22, -0.04);
    addPart(g, new THREE.BoxGeometry(0.058, 0.048, 0.16), darkMetal, 0, 0.148, 0.02);
    addPart(g, new THREE.BoxGeometry(0.044, 0.038, 0.014), lensMat, 0, 0.148, 0.102, 0, 0, 0, "lens");
    addPart(g, new THREE.BoxGeometry(0.026, 0.052, 0.032), darkMetal, 0, 0.128, 0.48);
    // Heavy barrel + muzzle brake
    addPart(g, new THREE.CylinderGeometry(0.019, 0.022, 0.30, 10), darkMetal, 0, 0.052, 0.68, Math.PI / 2);
    addPart(g, new THREE.CylinderGeometry(0.025, 0.025, 0.08, 8), darkMetal, 0, 0.052, 0.83, Math.PI / 2);
    // Angled side trim ridge
    addPart(g, new THREE.BoxGeometry(0.090, 0.022, 0.60), accentMat, 0, 0.048, 0.20);
    // Curved segmented magazine (two angled segments for iconic silhouette)
    addPart(g, new THREE.BoxGeometry(0.052, 0.13, 0.082), darkMetal, 0, -0.06, 0.15, 0.14);
    addPart(g, new THREE.BoxGeometry(0.052, 0.14, 0.080), darkMetal, 0, -0.175, 0.195, 0.36);
    addPart(g, new THREE.BoxGeometry(0.056, 0.024, 0.088), accentMat, 0, -0.238, 0.228, 0.36);
    // Ergonomic angled pistol grip + trigger guard
    addPart(g, new THREE.BoxGeometry(0.052, 0.16, 0.072), gripMat, 0, -0.075, -0.09, -0.30);
    addPart(g, new THREE.BoxGeometry(0.036, 0.016, 0.11), darkMetal, 0, -0.038, 0.02);
    // Angled foregrip
    addPart(g, new THREE.BoxGeometry(0.046, 0.10, 0.056), gripMat, 0, -0.035, 0.38, 0.38);
    // Sculpted tactical buttstock + cheek rest + buttpad
    addPart(g, new THREE.BoxGeometry(0.058, 0.052, 0.20), darkMetal, 0, 0.052, -0.24);
    addPart(g, new THREE.BoxGeometry(0.070, 0.125, 0.26), paintMat, 0, 0.022, -0.34, 0.06);
    addPart(g, new THREE.BoxGeometry(0.074, 0.165, 0.044), gripMat, 0, 0.008, -0.47);
    muzzleZ = 0.87;
    muzzleY = 0.052;
  }

  const attach = getWeaponAttachment(weaponId);

  const rightGripNode = new THREE.Object3D();
  rightGripNode.name = "RightHandGrip";
  rightGripNode.position.set(attach.gripPos[0], attach.gripPos[1], attach.gripPos[2]);
  g.add(rightGripNode);

  const leftGripNode = new THREE.Object3D();
  leftGripNode.name = "LeftHandForegrip";
  leftGripNode.position.set(attach.leftHandOffset[0], attach.leftHandOffset[1], attach.leftHandOffset[2]);
  g.add(leftGripNode);

  const muzzleNode = new THREE.Object3D();
  muzzleNode.name = "MuzzlePoint";
  muzzleNode.position.set(0, muzzleY, muzzleZ);
  g.add(muzzleNode);

  g.userData.attach = attach;
  g.userData.rightGripNode = rightGripNode;
  g.userData.leftGripNode = leftGripNode;
  g.userData.muzzleNode = muzzleNode;
  g.userData.currentSkinId = skinId;

  // Project continuous planar UVs across the assembled procedural weapon once
  applyPlanarWeaponWrapUVs(g);
  applySkinToWeaponGroup(g, skinId);

  // Seamlessly upgrade to real 3D GitHub weapon GLB once loaded (zero blank frame!)
  const glbPromise = loadWeaponGlbTemplate(weaponId);
  if (glbPromise) {
    glbPromise.then((tpl) => {
      if (!tpl || !g.userData || g.userData.disposed) return;
      // Hide procedural fallback parts once real GLB is attached
      g.children.forEach((child) => {
        if (child.isMesh) child.visible = false;
      });
      const realModel = tpl.clone(true);
      g.add(realModel);
      applySkinToWeaponGroup(g, g.userData.currentSkinId || skinId);
      if (typeof onModelReady === "function") onModelReady(g);
    });
  }

  return { group: g, muzzleZ, muzzleY, attach, rightGripNode, leftGripNode, muzzleNode };
}
