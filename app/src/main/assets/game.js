import * as THREE from "./three/three.module.min.js";
import { buildLobbyScene, buildMatchScene, sampleTerrainHeight, getRegionNameAt } from "./world.js";
import { createOperatorRig, createTransportPlane, loadLootBoxTemplate, loadGlooWallTemplate, loadClampedGlbModel, createLobbyPetCompanion, setGlobalSoftwareGl } from "./entities.js";
import { setWeaponSoftwareGl } from "./weapons.js";
import { soundEngine } from "./audio.js";

const WEAPON_STATS = {
  ar_valkyrie:        { dmg: 24, rateMs: 112, mag: 30, reloadMs: 1500, spread: 0.017, range: 195 },
  ar_ak47:            { dmg: 32, rateMs: 118, mag: 30, reloadMs: 1580, spread: 0.019, range: 205 },
  ar_scar:            { dmg: 30, rateMs: 108, mag: 30, reloadMs: 1500, spread: 0.014, range: 214 },
  dmr_solaris:        { dmg: 31, rateMs: 110, mag: 30, reloadMs: 1520, spread: 0.015, range: 200 },
  ar_xm8:             { dmg: 29, rateMs: 102, mag: 30, reloadMs: 1460, spread: 0.015, range: 208 },
  ar_scifi:           { dmg: 27, rateMs: 98,  mag: 32, reloadMs: 1400, spread: 0.012, range: 205 },
  smg_pulse:          { dmg: 17, rateMs: 76,  mag: 36, reloadMs: 1250, spread: 0.029, range: 140 },
  smg_p90:            { dmg: 20, rateMs: 68,  mag: 50, reloadMs: 1520, spread: 0.024, range: 155 },
  smg_mac10_cat:      { dmg: 16, rateMs: 62,  mag: 32, reloadMs: 1180, spread: 0.032, range: 120 },
  dmr_woodpecker:     { dmg: 54, rateMs: 365, mag: 12, reloadMs: 1700, spread: 0.003, range: 235 },
  sniper_apex:        { dmg: 92, rateMs: 920, mag: 5,  reloadMs: 2150, spread: 0.001, range: 290 },
  sniper_kar98k:      { dmg: 88, rateMs: 960, mag: 5,  reloadMs: 2100, spread: 0.001, range: 280 },
  sg_titan:           { dmg: 64, rateMs: 650, mag: 8,  reloadMs: 1950, spread: 0.068, range: 48  },
  sg_m1887:           { dmg: 84, rateMs: 720, mag: 2,  reloadMs: 1650, spread: 0.056, range: 44  },
  lmg_stoner:         { dmg: 29, rateMs: 125, mag: 60, reloadMs: 2250, spread: 0.023, range: 185 },
  melee_katana_cobra: { dmg: 68, rateMs: 360, mag: 0,  reloadMs: 0,    spread: 0.01,  range: 4.1 },
  melee_fists:        { dmg: 42, rateMs: 380, mag: 0,  reloadMs: 0,    spread: 0.01,  range: 3.4 },
};

const BOT_NAMES = [
  "Lucas_BR", "Gabriel_Pro", "Matheus09", "PedroFF", "Rafael_X",
  "Bruno_Sniper", "Thiago_RJ", "Felipe_SP", "Davi_Gamer", "Enzo_BR",
  "Caio_Elite", "Vitor_77", "Arthur_FPS", "Gustavo_MG", "Igor_Rush", "Henrique_Z",
  "Kauã_Capa", "João_BA", "Luan_Sniper", "Nicolas_01", "Samuel_RS",
  "Murilo_PR", "Daniel_FF", "Ryan_Pro", "Eduardo_CE", "Bernardo_GO",
  "Theo_Rush", "Heitor_X", "DaviLucas_BR", "Miguel_99", "Lorenzo_SC",
  "Pietro_FPS", "Breno_PE", "Otávio_AM", "Kauan_PA", "Yuri_ES",
  "Erick_MT", "Ruan_MS", "Diego_RN", "Vinícius_DF", "Ian_TO",
  "Levi_SE", "Tiago_AL", "Caleb_PB", "Rômulo_PI", "Wesley_MA",
  "André_AC", "Fábio_RO", "Renan_RR", "Alan_AP", "Hugo_Norte", "Marcos_Sul",
];

const BOT_ACCENTS = [0xf59e0b, 0x22d3ee, 0xef4444, 0x10b981, 0xa855f7, 0xf97316, 0xec4899];
const BOT_SKINS = ["skin_default", "skin_solar_amber", "skin_cyber_cyan", "skin_crimson_apex"];
const BOT_WEAPONS = ["ar_valkyrie", "ar_ak47", "ar_scar", "dmr_solaris", "ar_xm8", "ar_scifi", "smg_pulse", "smg_p90", "smg_mac10_cat", "dmr_woodpecker", "sniper_apex", "sniper_kar98k", "sg_titan", "sg_m1887", "lmg_stoner"];

const canvas = document.getElementById("gameCanvas");
const hitFlash = document.getElementById("hitFlash");
const hitMarker = document.getElementById("hitMarker");
const labelsLayer = document.getElementById("labelsLayer");
const errBanner = document.getElementById("errBanner");

window.addEventListener("error", (ev) => {
  console.error("[Engine]", ev && ev.message ? ev.message : ev);
});
window.LBR_REPORT_ERROR = (msg) => {
  console.warn("[Engine]", String(msg));
};

let renderer;
try {
  renderer = new THREE.WebGLRenderer({ canvas, antialias: false, powerPreference: "default", failIfMajorPerformanceCaveat: false });
} catch (e) {
  console.error("[Engine] WebGL init failed:", e);
  errBanner.style.display = "block";
  errBanner.textContent = "Recursos gráficos indisponíveis neste aparelho.";
  throw e;
}

const gl = renderer.getContext();
let isSoftwareGl = false;
try {
  const dbg = gl && gl.getExtension("WEBGL_debug_renderer_info");
  const gpu = dbg ? String(gl.getParameter(dbg.UNMASKED_RENDERER_WEBGL) || "") : "";
  isSoftwareGl = /swiftshader|llvmpipe|software|mesa offscreen/i.test(gpu);
} catch (_) {}

setGlobalSoftwareGl(isSoftwareGl);
setWeaponSoftwareGl(isSoftwareGl);

function getViewportSize() {
  const vv = window.visualViewport;
  const w = Math.max(1, Math.round((vv && vv.width) ? vv.width : (window.innerWidth || 1280)));
  const h = Math.max(1, Math.round((vv && vv.height) ? vv.height : (window.innerHeight || 720)));
  return { w, h, aspect: w / h };
}

let graphicsQuality = "HIGH"; // "LOW" (Suave) | "MEDIUM" (Médio) | "HIGH" (Ultra)

function getTargetPixelRatio(w, h) {
  const dpr = window.devicePixelRatio || 1;
  if (graphicsQuality === "LOW") return isSoftwareGl ? 0.62 : Math.min(dpr, 0.78);
  if (graphicsQuality === "MEDIUM") return isSoftwareGl ? 0.78 : Math.min(dpr, 1.15);
  return isSoftwareGl ? 0.92 : Math.min(dpr, Math.max(w, h) >= 2200 ? 1.85 : 1.60);
}

function adjustFovForAspect(baseFov, aspect) {
  // Three.js PerspectiveCamera uses vertical FOV; widen gently only when narrower than 16:9
  const refAspect = 16 / 9;
  if (!Number.isFinite(aspect) || aspect >= refAspect - 0.01) return baseFov;
  const clampedAspect = Math.max(1.15, aspect);
  const halfRad = (baseFov * Math.PI) / 360;
  const vFov = (2 * Math.atan(Math.tan(halfRad) * (refAspect / clampedAspect)) * 180) / Math.PI;
  return Math.min(78, Math.max(baseFov, vFov));
}

function lerpCameraFov(baseFov, alpha) {
  const target = adjustFovForAspect(baseFov, camera.aspect);
  const next = THREE.MathUtils.lerp(camera.fov, target, alpha);
  if (Math.abs(next - camera.fov) > 0.02) {
    camera.fov = next;
    camera.updateProjectionMatrix();
  }
}

const initVp = getViewportSize();
renderer.setPixelRatio(getTargetPixelRatio(initVp.w, initVp.h));
renderer.setSize(initVp.w, initVp.h, false);
renderer.shadowMap.enabled = !isSoftwareGl;
renderer.shadowMap.type = THREE.PCFSoftShadowMap;
if ("outputColorSpace" in renderer && typeof THREE.SRGBColorSpace !== "undefined") {
  renderer.outputColorSpace = THREE.SRGBColorSpace;
}
renderer.toneMapping = isSoftwareGl ? THREE.NoToneMapping : THREE.ACESFilmicToneMapping;
renderer.toneMappingExposure = 1.10;

let glLost = false;
canvas.addEventListener("webglcontextlost", (e) => {
  e.preventDefault();
  glLost = true;
  errBanner.style.display = "block";
  errBanner.textContent = "Contexto 3D interrompido — tentando restaurar...";
});
canvas.addEventListener("webglcontextrestored", () => {
  glLost = false;
  errBanner.style.display = "none";
});

const camera = new THREE.PerspectiveCamera(adjustFovForAspect(58, initVp.aspect), initVp.aspect, 0.2, 1200);

// Shared state
let mode = "LOBBY"; // "LOBBY" | "MATCH"
let lobbySubMode = "LOBBY";
let isTraining = false; // True when playing Solo/BR with smart bots
let localUid = "";
let selectedCharId = "defiers_anthem";
let selectedWeaponId = "ar_valkyrie";
let selectedSkinId = "skin_default";
let weaponSkinsMap = {};
function getSkinForWeapon(weaponId) {
  return (weaponId && weaponSkinsMap[weaponId]) ? weaponSkinsMap[weaponId] : "skin_default";
}
let matchTeamMode = "SOLO";
let matchTargetPlayers = 50;
let virtualPlayers = [];
let nextVirtualSkirmishAt = 0;
let cachedCarSpots = [];
let cachedViewW = 1280;
let cachedViewH = 720;
let lastShadowX = 99999;
let lastShadowZ = 99999;
const _muzzleWorld = new THREE.Vector3();
const _farPoint = new THREE.Vector3();
const _shotNdc = new THREE.Vector2();
const _labelProj = new THREE.Vector3();
const _botHitScratch = [];
const _barrelHitScratch = [];
const _glooHitScratch = [];
let sensitivity = 1.0;
let autoAimEnabled = true;

// Shop & Vault live 3D preview override state
let shopPreviewType = "CHARACTER"; // "CHARACTER" | "FASHION" | "WEAPON" | "ITEM"
let shopPreviewCharId = "";
let shopPreviewWeaponId = "";
let shopPreviewSkinId = "";
let shopPreviewModelId = "";
let shopPreviewVariantId = "";
let shopPreviewFashion = null;
let selectedCarSkinId = "car_default";
let selectedPetId = "pet_chicken_default";
let vaultPreviewType = "CHARACTER"; // "CHARACTER" | "FASHION" | "BACKPACK" | "WEAPON" | "PARACHUTE" | "EMOTE" | "GLOO"
let vaultPreviewModelId = "";
let savedVaultLoadout = null;

// Full 360° tropical sky + golden sun + ocean bounce PMREM environment map
// Makes weapon skins, armor metals, sports cars, and ocean waves gleam crisply!
let sharedEnvMap = null;
if (!isSoftwareGl && typeof THREE.PMREMGenerator === "function") {
  try {
    const pmrem = new THREE.PMREMGenerator(renderer);
    pmrem.compileEquirectangularShader();
    const envScene = new THREE.Scene();
    const envDomeGeo = new THREE.SphereGeometry(20, 24, 16);
    const envDomeMat = new THREE.ShaderMaterial({
      side: THREE.BackSide,
      uniforms: {
        uTop: { value: new THREE.Color(0x0d5aa6) },
        uMid: { value: new THREE.Color(0x52b6f0) },
        uHor: { value: new THREE.Color(0xffe0b2) },
        uGnd: { value: new THREE.Color(0x28473a) },
        uSunDir: { value: new THREE.Vector3(280, 220, -340).normalize() },
      },
      vertexShader: `
        varying vec3 vDir;
        void main() {
          vDir = normalize(position);
          gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.0);
        }
      `,
      fragmentShader: `
        uniform vec3 uTop;
        uniform vec3 uMid;
        uniform vec3 uHor;
        uniform vec3 uGnd;
        uniform vec3 uSunDir;
        varying vec3 vDir;
        void main() {
          vec3 d = normalize(vDir);
          float y = d.y;
          vec3 c = y >= 0.0
            ? mix(mix(uHor, uMid, smoothstep(0.0, 0.35, y)), uTop, smoothstep(0.30, 0.90, y))
            : mix(uHor * 0.72, uGnd, smoothstep(0.0, -0.45, y));
          float s = max(dot(d, uSunDir), 0.0);
          c += vec3(1.0, 0.90, 0.65) * pow(s, 18.0) * 0.95;
          c += vec3(1.0, 0.98, 0.88) * pow(s, 160.0) * 2.2;
          gl_FragColor = vec4(c, 1.0);
        }
      `,
    });
    const envDome = new THREE.Mesh(envDomeGeo, envDomeMat);
    envScene.add(envDome);
    // Warm studio accent strip so lobby/armory weapon skins also catch golden & cyan rim glints
    const warmPanel = new THREE.Mesh(
      new THREE.PlaneGeometry(14, 5),
      new THREE.MeshBasicMaterial({ color: 0xffd28a, side: THREE.DoubleSide })
    );
    warmPanel.position.set(8, 3.5, 9);
    warmPanel.lookAt(0, 0, 0);
    envScene.add(warmPanel);
    const coolPanel = new THREE.Mesh(
      new THREE.PlaneGeometry(12, 5),
      new THREE.MeshBasicMaterial({ color: 0x38bdf8, side: THREE.DoubleSide })
    );
    coolPanel.position.set(-9, 3, -6);
    coolPanel.lookAt(0, 0, 0);
    envScene.add(coolPanel);
    sharedEnvMap = pmrem.fromScene(envScene, 0.03).texture;
    [envDome, warmPanel, coolPanel].forEach((m) => {
      m.geometry.dispose();
      m.material.dispose();
    });
    pmrem.dispose();
  } catch (_) {}
}

// Lobby world
const lobbyWorld = buildLobbyScene(isSoftwareGl);
if (sharedEnvMap) lobbyWorld.scene.environment = sharedEnvMap;
const lobbyRig = createOperatorRig(selectedCharId, selectedSkinId, isSoftwareGl, true);
lobbyRig.root.position.set(0, 0.0, 0);
lobbyWorld.scene.add(lobbyRig.root);
const lobbyPet = createLobbyPetCompanion();
lobbyPet.root.position.set(-0.88, 0.0, 0.14);
lobbyWorld.scene.add(lobbyPet.root);
let lobbyYaw = 0.25;
let lobbyYawVel = 0;
let lobbyWeaponId = "ar_valkyrie";

function syncLobbyWeaponDisplay() {
  if (!lobbyRig) return;
  const activeWep = lobbyWeaponId || "";
  if (typeof lobbyRig.setShowWeaponInLobby === "function") {
    lobbyRig.setShowWeaponInLobby(!!activeWep);
  }
  if (activeWep) {
    if (typeof lobbyRig.setWeaponSkin === "function") {
      lobbyRig.setWeaponSkin(getSkinForWeapon(activeWep));
    }
    if (typeof lobbyRig.setWeapon === "function") lobbyRig.setWeapon(activeWep);
  }
}

// Match world (created lazily on enterMatch)
let matchWorld = null;
let matchRig = null;
let planeObj = null;
const remotePlayers = new Map();
const bots = [];
const killFeed = []; // latest 3 entries { text, crit, atMs }
const tracers = [];
const particles = [];
const grenades = [];
const shockwaves = [];
const sharedSparkGeo = new THREE.BoxGeometry(0.11, 0.11, 0.11);
const sharedSmokeGeo = new THREE.SphereGeometry(0.14, 6, 6);
const sharedGrenadeGeo = new THREE.SphereGeometry(0.18, 10, 8);
const sharedShockGeo = new THREE.RingGeometry(0.4, 0.72, 24);
const sharedTracerGeo = new THREE.CylinderGeometry(0.022, 0.044, 1, 5, 1, true);
const TRACER_UP = new THREE.Vector3(0, 1, 0);
const sparkMatCache = new Map();
let MAX_PARTICLES = 64;
let MAX_TRACERS = 16;
const MAX_SHOCKWAVES = 8;

function applyGraphicsQuality(rawTier) {
  const tier = (rawTier === "LOW" || rawTier === "MEDIUM" || rawTier === "HIGH") ? rawTier : "HIGH";
  graphicsQuality = tier;
  const vp = getViewportSize();
  renderer.setPixelRatio(getTargetPixelRatio(vp.w, vp.h));
  renderer.setSize(vp.w, vp.h, false);

  if (tier === "LOW") {
    renderer.shadowMap.enabled = false;
    renderer.shadowMap.autoUpdate = false;
    renderer.toneMapping = THREE.NoToneMapping;
    renderer.toneMappingExposure = 1.0;
    camera.far = 320;
    MAX_PARTICLES = 28;
    MAX_TRACERS = 10;
    if (lobbyWorld && lobbyWorld.scene) lobbyWorld.scene.environment = null;
    if (matchWorld && matchWorld.scene) {
      matchWorld.scene.environment = null;
      if (matchWorld.scene.fog && "density" in matchWorld.scene.fog) {
        matchWorld.scene.fog.density = 0.00175;
      } else if (matchWorld.scene.fog && "near" in matchWorld.scene.fog) {
        matchWorld.scene.fog.near = 92;
        matchWorld.scene.fog.far = 250;
      }
      if (matchWorld.terrain && matchWorld.terrain.material && "bumpScale" in matchWorld.terrain.material) {
        matchWorld.terrain.material.bumpScale = 0;
      }
      if (matchWorld.water && matchWorld.water.material && "bumpScale" in matchWorld.water.material) {
        matchWorld.water.material.bumpScale = 0;
      }
      if (matchWorld.riverMesh && matchWorld.riverMesh.material && "bumpScale" in matchWorld.riverMesh.material) {
        matchWorld.riverMesh.material.bumpScale = 0;
      }
      if (matchWorld.sun) matchWorld.sun.castShadow = false;
    }
  } else if (tier === "MEDIUM") {
    renderer.shadowMap.enabled = !isSoftwareGl;
    renderer.shadowMap.autoUpdate = !isSoftwareGl;
    renderer.shadowMap.type = THREE.PCFShadowMap;
    renderer.toneMapping = isSoftwareGl ? THREE.NoToneMapping : THREE.ACESFilmicToneMapping;
    renderer.toneMappingExposure = 1.06;
    camera.far = 480;
    MAX_PARTICLES = 56;
    MAX_TRACERS = 16;
    if (lobbyWorld && lobbyWorld.scene) lobbyWorld.scene.environment = sharedEnvMap || null;
    if (matchWorld && matchWorld.scene) {
      matchWorld.scene.environment = sharedEnvMap || null;
      if (matchWorld.scene.fog && "density" in matchWorld.scene.fog) {
        matchWorld.scene.fog.density = 0.00120;
      } else if (matchWorld.scene.fog && "near" in matchWorld.scene.fog) {
        matchWorld.scene.fog.near = 145;
        matchWorld.scene.fog.far = 410;
      }
      if (matchWorld.terrain && matchWorld.terrain.material && "bumpScale" in matchWorld.terrain.material) {
        matchWorld.terrain.material.bumpScale = isSoftwareGl ? 0 : 0.14;
      }
      if (matchWorld.water && matchWorld.water.material && "bumpScale" in matchWorld.water.material) {
        matchWorld.water.material.bumpScale = isSoftwareGl ? 0 : 0.24;
      }
      if (matchWorld.riverMesh && matchWorld.riverMesh.material && "bumpScale" in matchWorld.riverMesh.material) {
        matchWorld.riverMesh.material.bumpScale = isSoftwareGl ? 0 : 0.16;
      }
      if (matchWorld.sun) {
        matchWorld.sun.castShadow = !isSoftwareGl;
        if (matchWorld.sun.shadow) {
          matchWorld.sun.shadow.mapSize.set(1024, 1024);
          if (matchWorld.sun.shadow.map) {
            matchWorld.sun.shadow.map.dispose();
            matchWorld.sun.shadow.map = null;
          }
        }
      }
    }
  } else {
    renderer.shadowMap.enabled = !isSoftwareGl;
    renderer.shadowMap.autoUpdate = !isSoftwareGl;
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;
    renderer.toneMapping = isSoftwareGl ? THREE.NoToneMapping : THREE.ACESFilmicToneMapping;
    renderer.toneMappingExposure = 1.12;
    camera.far = 820;
    MAX_PARTICLES = 96;
    MAX_TRACERS = 24;
    if (lobbyWorld && lobbyWorld.scene) lobbyWorld.scene.environment = sharedEnvMap || null;
    if (matchWorld && matchWorld.scene) {
      matchWorld.scene.environment = sharedEnvMap || null;
      if (matchWorld.scene.fog && "density" in matchWorld.scene.fog) {
        matchWorld.scene.fog.density = 0.00084;
      } else if (matchWorld.scene.fog && "near" in matchWorld.scene.fog) {
        matchWorld.scene.fog.near = 220;
        matchWorld.scene.fog.far = 680;
      }
      if (matchWorld.terrain && matchWorld.terrain.material && "bumpScale" in matchWorld.terrain.material) {
        matchWorld.terrain.material.bumpScale = isSoftwareGl ? 0 : 0.24;
      }
      if (matchWorld.water && matchWorld.water.material && "bumpScale" in matchWorld.water.material) {
        matchWorld.water.material.bumpScale = isSoftwareGl ? 0 : 0.36;
      }
      if (matchWorld.riverMesh && matchWorld.riverMesh.material && "bumpScale" in matchWorld.riverMesh.material) {
        matchWorld.riverMesh.material.bumpScale = isSoftwareGl ? 0 : 0.24;
      }
      if (matchWorld.sun) {
        matchWorld.sun.castShadow = !isSoftwareGl;
        if (matchWorld.sun.shadow) {
          matchWorld.sun.shadow.mapSize.set(2048, 2048);
          if (matchWorld.sun.shadow.map) {
            matchWorld.sun.shadow.map.dispose();
            matchWorld.sun.shadow.map = null;
          }
        }
      }
    }
  }
  camera.updateProjectionMatrix();
  lastShadowX = 99999;
  lastShadowZ = 99999;
}
let hitMarkerTimer = 0;
let animFrameSeq = 0;
let didSignalEngineReady = false;
// Pre-allocated scratch vectors to eliminate per-frame GC stutters in animate()
const _camTarget = new THREE.Vector3();
const _shoulderAnchor = new THREE.Vector3();
const _desiredEye = new THREE.Vector3();
const _camVec = new THREE.Vector3();
const _camDir = new THREE.Vector3();
const _lookTarget = new THREE.Vector3();
const _tmpVec1 = new THREE.Vector3();
const _tmpVec2 = new THREE.Vector3();
const _tmpVec3 = new THREE.Vector3();
const _tmpVec4 = new THREE.Vector3();

function getSparkMaterial(color) {
  let mat = sparkMatCache.get(color);
  if (!mat) {
    mat = new THREE.MeshBasicMaterial({ color });
    sparkMatCache.set(color, mat);
  }
  return mat;
}

// Shared weapon reserve mags so switching feels crisp
let weaponAmmoMap = {};

// Player match physics state
const player = {
  phase: "PLANE", // PLANE | DROPPING | GROUND | ELIMINATED
  dropStage: "PARACHUTE", // FREEFALL | PARACHUTE
  altitudeM: 0,
  chuteDeploy: 0,
  chuteDeployVel: 0,
  chuteSwayX: 0,
  chuteSwayZ: 0,
  chuteSwayVelX: 0,
  chuteSwayVelZ: 0,
  windX: 0,
  windZ: 0,
  x: 0, y: 78, z: 120,
  vx: 0, vy: 0, vz: 0,
  yaw: 0,
  prevYaw: 0,
  yawVel: 0,
  pitch: -0.08,
  camHeightCur: 1.78,
  camRollCur: 0,
  camDrop: 0,
  coyoteTimer: 0,
  jumpBufferTimer: 0,
  stepDustTimer: 0,
  hp: 100, shield: 60,
  ammo: 30, reserve: 120,
  reloading: false,
  reloadTimer: 0,
  crouching: false,
  proning: false,
  aiming: false,
  firing: false,
  sprintLocked: false,
  lastShotAt: 0,
  recoil: 0,
  camShake: 0,
  kills: 0,
  hits: 0,
  onGround: false,
  wasOnGround: false,
  joyX: 0, joyY: 0,
  zoneCenterX: 0, zoneCenterZ: 0,
  zoneRadius: 245,
  zonePhase: 1,
  zonePhaseTimer: 45,
  zoneShrinking: false,
  armorLevel: 1,
  helmetLevel: 1,
  weaponSlots: {
    primary: "",
    secondary: "",
    pistol: "",
    melee: "melee_fists",
  },
  planeProgress: 0,
  planeAngle: 0.35,
  matchStartMs: 0,
  matchEnded: false,
  firedSinceSync: false,
  grenades: 3,
  glooWalls: 4,
  medkits: 2,
  healing: false,
  healTimer: 0,
  streakCount: 0,
  lastKillAt: 0,
  streakBanner: "",
  streakBannerUntil: 0,
  streakSeq: 0,
  elimVictimName: "",
  elimHeadshot: false,
  elimWeaponId: "",
  elimUntil: 0,
  elimSeq: 0,
  hitSeq: 0,
  hitHeadshot: false,
  hitCrit: false,
  damageDirDeg: -1,
  damageDirUntil: 0,
};

let lastSyncMs = 0;
let lastHudMs = 0;
let lastLabelsMs = 0;
let lastTime = performance.now();
const raycaster = new THREE.Raycaster();
const muzzleLight = new THREE.PointLight(0xffb703, 0, 12);

// Direct canvas touch drag for smooth zero-latency camera rotation
const touchState = new Map();
canvas.addEventListener("pointerdown", (e) => {
  soundEngine.unlock();
  touchState.set(e.pointerId, { x: e.clientX, y: e.clientY });
});
canvas.addEventListener("pointermove", (e) => {
  const prev = touchState.get(e.pointerId);
  if (!prev) return;
  const dx = e.clientX - prev.x;
  const dy = e.clientY - prev.y;
  prev.x = e.clientX;
  prev.y = e.clientY;
  if (mode === "LOBBY") {
    lobbyYaw += dx * 0.011;
    lobbyYawVel = dx * 0.008;
  } else if (mode === "MATCH" && !player.matchEnded) {
    const sens = 0.0049 * sensitivity * (player.aiming ? 0.5 : 1.0);
    player.yaw -= dx * sens;
    player.pitch = THREE.MathUtils.clamp(player.pitch - dy * sens * 0.78, -0.78, 0.72);
  }
});
canvas.addEventListener("pointerup", (e) => touchState.delete(e.pointerId));
canvas.addEventListener("pointercancel", (e) => touchState.delete(e.pointerId));

function handleResize() {
  const { w, h, aspect } = getViewportSize();
  cachedViewW = w;
  cachedViewH = h;
  renderer.setPixelRatio(getTargetPixelRatio(w, h));
  renderer.setSize(w, h, false);
  camera.aspect = aspect;
  camera.updateProjectionMatrix();
  if (lobbyWorld && typeof lobbyWorld.updateBgAspect === "function") {
    lobbyWorld.updateBgAspect();
  }
}

window.addEventListener("resize", handleResize);
window.addEventListener("orientationchange", () => setTimeout(handleResize, 60));
if (window.visualViewport && typeof window.visualViewport.addEventListener === "function") {
  window.visualViewport.addEventListener("resize", handleResize);
}

function callAndroid(method, ...args) {
  if (window.AndroidBridge && typeof window.AndroidBridge[method] === "function") {
    try { window.AndroidBridge[method](...args); } catch (_) {}
  }
}

function pushKillFeed(text, crit = false, meta = null) {
  const entry = {
    text,
    crit,
    killer: meta && meta.killer ? meta.killer : "",
    victim: meta && meta.victim ? meta.victim : "",
    weaponId: meta && meta.weaponId ? meta.weaponId : "",
    headshot: !!(meta && meta.headshot),
    isLocalKill: !!(meta && meta.isLocalKill),
    systemText: meta ? "" : text,
    atMs: performance.now(),
  };
  killFeed.unshift(entry);
  if (killFeed.length > 4) killFeed.pop();
}

function showHitMarker(isCrit = false, isHeadshot = false) {
  player.hitSeq = (player.hitSeq || 0) + 1;
  player.hitCrit = !!(isCrit || isHeadshot);
  player.hitHeadshot = !!isHeadshot;
  hitMarker.classList.toggle("crit", !!(isCrit || isHeadshot));
  hitMarker.classList.remove("show");
  void hitMarker.offsetWidth;
  hitMarker.classList.add("show");
  if (hitMarkerTimer) clearTimeout(hitMarkerTimer);
  hitMarkerTimer = setTimeout(() => {
    hitMarker.classList.remove("show");
    hitMarkerTimer = 0;
  }, 135);
}

function spawnDamageNumber(worldPos, dmg, kind = "body") {
  // Accept legacy boolean (true => headshot) or string "body" | "crit" | "headshot"
  const modeKind = kind === true ? "headshot" : (kind === false ? "body" : kind);
  const proj = worldPos.clone().project(camera);
  if (proj.z > 1) return;
  const x = (proj.x * 0.5 + 0.5) * window.innerWidth + (Math.random() - 0.5) * 20;
  const y = (-proj.y * 0.5 + 0.5) * window.innerHeight - 12;
  const el = document.createElement("div");
  el.className = modeKind === "headshot"
    ? "dmgPop headshot"
    : (modeKind === "crit" ? "dmgPop crit" : "dmgPop");
  el.textContent = modeKind === "headshot" ? `${dmg}` : `${dmg}`;
  el.style.left = `${x}px`;
  el.style.top = `${y}px`;
  document.body.appendChild(el);
  setTimeout(() => { if (el.parentNode) el.parentNode.removeChild(el); }, 820);
}

function spawnTracer(start, end, color = 0xfef08a) {
  if (!matchWorld) return;
  while (tracers.length >= MAX_TRACERS) {
    const old = tracers.shift();
    matchWorld.scene.remove(old.mesh);
    old.mesh.material.dispose();
  }
  const delta = new THREE.Vector3().subVectors(end, start);
  const len = delta.length();
  if (len < 0.15) return;
  const dir = delta.multiplyScalar(1 / len);
  const mat = new THREE.MeshBasicMaterial({
    color,
    transparent: true,
    opacity: 0.92,
    depthWrite: false,
    blending: THREE.AdditiveBlending,
    side: THREE.DoubleSide,
  });
  const mesh = new THREE.Mesh(sharedTracerGeo, mat);
  mesh.position.addVectors(start, end).multiplyScalar(0.5);
  mesh.scale.set(1, len, 1);
  mesh.quaternion.setFromUnitVectors(TRACER_UP, dir);
  matchWorld.scene.add(mesh);
  tracers.push({ mesh, life: 0.11, maxLife: 0.11 });
}

function trimParticlePool(needed) {
  if (!matchWorld) return;
  while (particles.length + needed > MAX_PARTICLES && particles.length > 0) {
    const old = particles.shift();
    matchWorld.scene.remove(old.mesh);
    if (old.isSmoke && old.mesh.material) {
      old.mesh.material.dispose();
    }
  }
}

function spawnSparks(pos, color = 0xf59e0b, count = 8, speed = 8) {
  if (!matchWorld) return;
  const safeCount = Math.min(count, isSoftwareGl ? 6 : 12);
  trimParticlePool(safeCount);
  const mat = getSparkMaterial(color);
  for (let i = 0; i < safeCount; i++) {
    const m = new THREE.Mesh(sharedSparkGeo, mat);
    m.position.copy(pos);
    matchWorld.scene.add(m);
    particles.push({
      mesh: m,
      vx: (Math.random() - 0.5) * speed,
      vy: 1.4 + Math.random() * (speed * 0.65),
      vz: (Math.random() - 0.5) * speed,
      life: 0.34 + Math.random() * 0.25,
    });
  }
}

function spawnMuzzleSmoke(pos, dir, count = 2, baseOpacity = 0.36) {
  if (!matchWorld) return;
  const safeCount = Math.min(count, isSoftwareGl ? 1 : 3);
  trimParticlePool(safeCount);
  const dx = dir ? dir.x : 0;
  const dy = dir ? dir.y : 0;
  const dz = dir ? dir.z : 0;
  for (let i = 0; i < safeCount; i++) {
    const mat = new THREE.MeshBasicMaterial({
      color: i === 0 ? 0xe2e8f0 : 0x94a3b8,
      transparent: true,
      opacity: baseOpacity,
      depthWrite: false,
    });
    const m = new THREE.Mesh(sharedSmokeGeo, mat);
    m.position.copy(pos);
    m.scale.setScalar(0.55 + Math.random() * 0.35);
    matchWorld.scene.add(m);
    const maxLife = 0.38 + Math.random() * 0.26;
    particles.push({
      mesh: m,
      isSmoke: true,
      vx: dx * (1.8 + Math.random() * 1.4) + (Math.random() - 0.5) * 0.9,
      vy: dy * 0.8 + 0.85 + Math.random() * 0.85,
      vz: dz * (1.8 + Math.random() * 1.4) + (Math.random() - 0.5) * 0.9,
      life: maxLife,
      maxLife,
      baseOpacity,
      startScale: m.scale.x,
    });
  }
}

function spawnShockwave(pos, color = 0xf97316) {
  if (!matchWorld) return;
  while (shockwaves.length >= MAX_SHOCKWAVES) {
    const old = shockwaves.shift();
    matchWorld.scene.remove(old.mesh);
    old.mesh.material.dispose();
  }
  const mat = new THREE.MeshBasicMaterial({ color, transparent: true, opacity: 0.9, side: THREE.DoubleSide, depthWrite: false });
  const ring = new THREE.Mesh(sharedShockGeo, mat);
  ring.rotation.x = -Math.PI / 2;
  ring.position.set(pos.x, pos.y + 0.18, pos.z);
  matchWorld.scene.add(ring);
  shockwaves.push({ mesh: ring, life: 0.45, maxLife: 0.45 });
}

let jinxGrenadeTpl = null;
let jinxGrenadeLoading = false;
let fragGrenadeTpl = null;
let fragGrenadeLoading = false;
let grenadeThrowCount = 0;
function ensureJinxGrenadeTemplate() {
  if (!jinxGrenadeTpl && !jinxGrenadeLoading) {
    jinxGrenadeLoading = true;
    loadClampedGlbModel("./models/jinx_granade.glb", {
      maxTexDim: isSoftwareGl ? 128 : 256,
      castShadow: false,
      receiveShadow: false,
      doubleSide: true,
      cacheKey: "jinx_granade_" + (isSoftwareGl ? 128 : 256),
    }).then((raw) => {
      if (!raw || raw.children.length === 0) return;
      raw.updateMatrixWorld(true);
      const b = new THREE.Box3().setFromObject(raw);
      const sz = new THREE.Vector3();
      const ctr = new THREE.Vector3();
      b.getSize(sz);
      b.getCenter(ctr);
      const sc = 0.42 / Math.max(sz.x, sz.y, sz.z, 0.01);
      raw.scale.setScalar(sc);
      raw.position.set(-ctr.x * sc, -ctr.y * sc, -ctr.z * sc);
      const holder = new THREE.Group();
      holder.add(raw);
      jinxGrenadeTpl = holder;
    });
  }
  if (!fragGrenadeTpl && !fragGrenadeLoading) {
    fragGrenadeLoading = true;
    loadClampedGlbModel("./models/low-poly_mk2_grenade.glb", {
      maxTexDim: isSoftwareGl ? 128 : 256,
      castShadow: false,
      receiveShadow: false,
      doubleSide: true,
      cacheKey: "mk2_grenade_" + (isSoftwareGl ? 128 : 256),
    }).then((raw) => {
      if (!raw || raw.children.length === 0) return;
      raw.updateMatrixWorld(true);
      const b = new THREE.Box3().setFromObject(raw);
      const sz = new THREE.Vector3();
      const ctr = new THREE.Vector3();
      b.getSize(sz);
      b.getCenter(ctr);
      const sc = 0.40 / Math.max(sz.x, sz.y, sz.z, 0.01);
      raw.scale.setScalar(sc);
      raw.position.set(-ctr.x * sc, -ctr.y * sc, -ctr.z * sc);
      const holder = new THREE.Group();
      holder.add(raw);
      fragGrenadeTpl = holder;
    });
  }
}

function throwGrenade() {
  if (mode !== "MATCH" || player.phase !== "GROUND" || player.matchEnded || player.grenades <= 0) return;
  ensureJinxGrenadeTemplate();
  player.grenades--;
  if (matchRig && typeof matchRig.triggerThrowGrenade === "function") {
    matchRig.triggerThrowGrenade();
  }
  const fwdX = -Math.sin(player.yaw);
  const fwdZ = -Math.cos(player.yaw);
  let mesh;
  let pulseMat = null;
  const pickFrag = (grenadeThrowCount++ % 2 === 1 && fragGrenadeTpl) || (!jinxGrenadeTpl && fragGrenadeTpl);
  const chosenTpl = pickFrag ? fragGrenadeTpl : jinxGrenadeTpl;
  if (chosenTpl) {
    mesh = chosenTpl.clone(true);
    mesh.userData.isGlbGrenade = true;
    pulseMat = new THREE.MeshBasicMaterial({ color: pickFrag ? 0xf59e0b : 0xef4444, transparent: true, opacity: 0.78 });
    const blinkDot = new THREE.Mesh(new THREE.SphereGeometry(0.08, 6, 6), pulseMat);
    blinkDot.position.y = 0.24;
    mesh.add(blinkDot);
  } else {
    pulseMat = new THREE.MeshStandardMaterial({ color: 0x334155, roughness: 0.45, metalness: 0.6, emissive: 0xef4444, emissiveIntensity: 0.4 });
    mesh = new THREE.Mesh(sharedGrenadeGeo, pulseMat);
  }
  mesh.position.set(player.x + fwdX * 0.8, player.y + 1.55, player.z + fwdZ * 0.8);
  matchWorld.scene.add(mesh);
  const pitchBoost = Math.max(0.1, player.pitch + 0.35);
  grenades.push({
    mesh,
    pulseMat,
    x: mesh.position.x, y: mesh.position.y, z: mesh.position.z,
    vx: fwdX * 18.5,
    vy: 8.5 + pitchBoost * 8,
    vz: fwdZ * 18.5,
    fuse: 2.1,
    bounced: false,
  });
  soundEngine.playThrow();
  pushHud();
}

function useMedkit() {
  if (mode !== "MATCH" || player.phase !== "GROUND" || player.matchEnded) return;
  if (player.healing || player.medkits <= 0 || (player.hp >= 100 && player.shield >= 100)) return;
  player.healing = true;
  player.healTimer = 1.6;
  soundEngine.playCrouch();
  pushHud();
}

let selectedGlooSkinId = "gloo_default";
let cachedGlooTpl = null;
let cachedGlooSkinKey = "";
function ensureGlooTemplate() {
  if (cachedGlooTpl && cachedGlooSkinKey === selectedGlooSkinId) return Promise.resolve(cachedGlooTpl);
  const reqSkin = selectedGlooSkinId;
  return loadGlooWallTemplate(isSoftwareGl, reqSkin).then((tpl) => {
    if (reqSkin === selectedGlooSkinId) {
      cachedGlooTpl = tpl;
      cachedGlooSkinKey = reqSkin;
    }
    return tpl;
  });
}

function damageGlooWall(gw, dmg, hitPoint = null) {
  if (!gw || gw.destroyed || !matchWorld) return;
  gw.hp -= dmg;
  const hpRatio = Math.max(0.25, gw.hp / (gw.maxHp || 220));
  if (gw.mats) {
    gw.mats.forEach((m) => {
      m.opacity = 0.48 + hpRatio * 0.42;
      if (m.emissiveIntensity !== undefined) {
        m.emissiveIntensity = 0.25 + (1 - hpRatio) * 0.55;
      }
    });
  }
  const sparkPos = hitPoint || new THREE.Vector3(gw.x, gw.y + 1.1, gw.z);
  spawnSparks(sparkPos, 0x7dd3fc, 8, 9.5);
  spawnSparks(sparkPos, 0xe0f2fe, 5, 6.5);
  if (gw.hp <= 0) {
    gw.destroyed = true;
    gw.hp = 0;
    gw.mesh.visible = false;
    gw.hitMesh.visible = false;
    if (matchWorld.physics) {
      matchWorld.physics.removeBox(gw.boxRef);
      matchWorld.physics.unregisterGlbCompound(gw.compoundRef);
    }
    spawnSparks(new THREE.Vector3(gw.x, gw.y + 1.15, gw.z), 0x38bdf8, 20, 14);
    spawnSparks(new THREE.Vector3(gw.x, gw.y + 1.15, gw.z), 0xf0f9ff, 14, 10);
    soundEngine.playGlooBreak();
  }
}

let lastGlooDeployAt = 0;
function deployGlooWall() {
  if (mode !== "MATCH" || player.phase !== "GROUND" || player.matchEnded) return;
  if (player.glooWalls <= 0 || !matchWorld || !matchWorld.registerWorldGlooWall) return;
  const now = performance.now();
  if (now - lastGlooDeployAt < 280) return;
  lastGlooDeployAt = now;
  player.glooWalls--;
  // Place curved shield 2.85m straight ahead, perpendicular to player aim (classic Free Fire Gelo slam!)
  const fwdX = -Math.sin(player.yaw);
  const fwdZ = -Math.cos(player.yaw);
  const gx = THREE.MathUtils.clamp(player.x + fwdX * 2.85, -162, 162);
  const gz = THREE.MathUtils.clamp(player.z + fwdZ * 2.85, -162, 162);
  const gy = matchWorld.physics
    ? matchWorld.physics.sampleFloor(gx, player.y + 0.6, gz, 1.2, false).y
    : sampleTerrainHeight(gx, gz);
  const rotY = player.yaw;

  ensureGlooTemplate().then((tpl) => {
    if (!tpl || !matchWorld || mode !== "MATCH") {
      if (mode === "MATCH" && !player.matchEnded) {
        player.glooWalls++;
        pushHud();
      }
      return;
    }
    const wall = tpl.clone(true);
    matchWorld.registerWorldGlooWall(wall, gx, gy, gz, rotY);
    spawnSparks(new THREE.Vector3(gx, gy + 0.9, gz), 0x7dd3fc, 16, 11);
    spawnSparks(new THREE.Vector3(gx, gy + 0.5, gz), 0xf0f9ff, 10, 7);
    soundEngine.playGlooDeploy();
    player.camShake = Math.min(0.12, player.camShake + 0.045);
  });
  pushHud();
}

function explodeAt(x, y, z, radius = 11.5, sourceLabel = "Você (Granada)") {
  const pos = new THREE.Vector3(x, y, z);
  spawnShockwave(pos, 0xf97316);
  spawnSparks(pos, 0xfacc15, 22, 16);
  spawnSparks(pos, 0xef4444, 16, 12);
  soundEngine.playExplosion();

  const distP = Math.hypot(player.x - x, player.z - z);
  player.camShake = Math.min(0.28, player.camShake + Math.max(0.05, 0.28 * (1 - distP / 35)));

  if (distP < radius && player.phase === "GROUND") {
    const falloff = 1 - distP / radius;
    damagePlayer(Math.round(48 * falloff), x, z);
  }

  bots.forEach((b) => {
    if (!b.alive || b.isAlly) return;
    const d = Math.hypot(b.x - x, b.z - z);
    if (d < radius) {
      const dmg = Math.round(135 * (1 - d / radius));
      b.hp -= dmg;
      b.rig.kickHitFlash();
      spawnDamageNumber(new THREE.Vector3(b.x, b.y + 1.5, b.z), dmg, dmg >= 80 ? "crit" : "body");
      if (b.hp <= 0) {
        showHitMarker(false);
        soundEngine.playHit(false, true);
        eliminateBot(b, sourceLabel, true, false);
      }
    }
  });

  // Chain-reaction detonation on nearby explosive red fuel barrels!
  if (matchWorld && matchWorld.explosiveBarrels) {
    matchWorld.explosiveBarrels.forEach((br) => {
      if (br.exploded) return;
      const db = Math.hypot(br.x - x, br.z - z);
      if (db < radius * 0.78) {
        br.hp -= 50;
        if (br.hp <= 0) {
          setTimeout(() => {
            if (!br.exploded && mode === "MATCH") {
              detonateBarrel(br);
            }
          }, 160);
        }
      }
    });
  }

  // Explosions crack or shatter nearby Free Fire Gloo Walls!
  if (matchWorld && matchWorld.glooWalls) {
    matchWorld.glooWalls.forEach((gw) => {
      if (gw.destroyed) return;
      const dg = Math.hypot(gw.x - x, gw.z - z);
      if (dg < radius * 0.9) {
        damageGlooWall(gw, Math.round(135 * (1 - dg / radius)));
      }
    });
  }
}

function detonateBarrel(barrel) {
  if (!barrel || barrel.exploded) return;
  barrel.exploded = true;
  barrel.hp = 0;
  barrel.mesh.visible = false;
  barrel.hitMesh.visible = false;
  if (barrel.boxRef) {
    barrel.boxRef.minY = -999;
    barrel.boxRef.maxY = -998;
    barrel.boxRef.topY = -999;
  }
  // Leave a subtle dark scorch mark on the ground where the barrel exploded
  if (matchWorld && matchWorld.scene) {
    const scorch = new THREE.Mesh(
      new THREE.CircleGeometry(1.75, 16),
      new THREE.MeshBasicMaterial({ color: 0x111827, transparent: true, opacity: 0.65, depthWrite: false })
    );
    scorch.rotation.x = -Math.PI / 2;
    scorch.position.set(barrel.x, barrel.y + 0.05, barrel.z);
    matchWorld.scene.add(scorch);
  }
  pushKillFeed("Barril explosivo detonado!", true);
  explodeAt(barrel.x, barrel.y + 0.6, barrel.z, 12.5, "Você (Barril)");
}

function spawnBotDropLoot(x, z) {
  if (!matchWorld) return;
  const y = matchWorld.physics
    ? matchWorld.physics.sampleFloor(x, sampleTerrainHeight(x, z) + 0.5, z, 1.0, false).y
    : sampleTerrainHeight(x, z);
  const wrap = new THREE.Group();
  wrap.position.set(x, y + 0.04, z);
  const halo = new THREE.Mesh(
    new THREE.RingGeometry(0.62, 0.88, 24),
    new THREE.MeshBasicMaterial({ color: 0xfacc15, transparent: true, opacity: 0.72, side: THREE.DoubleSide })
  );
  halo.rotation.x = -Math.PI / 2;
  halo.position.y = 0.05;
  wrap.add(halo);
  const fallback = new THREE.Mesh(
    new THREE.BoxGeometry(0.65, 0.45, 0.65),
    new THREE.MeshStandardMaterial({ color: 0xfacc15, emissive: 0xf59e0b, emissiveIntensity: 0.45 })
  );
  fallback.position.y = 0.24;
  wrap.add(fallback);
  matchWorld.scene.add(wrap);
  loadLootBoxTemplate(isSoftwareGl).then((tpl) => {
    if (!tpl) return;
    fallback.visible = false;
    wrap.add(tpl);
  });
  matchWorld.lootItems.push({ id: `drop_${Math.random()}`, mesh: wrap, x, z, y, active: true, kind: "MED" });
}

function clearLabels() {
  labelsLayer.innerHTML = "";
  bots.length = 0;
  killFeed.length = 0;
  remotePlayers.forEach((rp) => { rp.labelEl = null; });
}

function createPooledBotEntry(i, name, isAlly, targetX, targetZ, ejectProgress, districtAnchors) {
  const skin = BOT_SKINS[i % BOT_SKINS.length];
  const weapon = BOT_WEAPONS[i % BOT_WEAPONS.length];
  const accent = isAlly ? 0x22d3ee : BOT_ACCENTS[i % BOT_ACCENTS.length];
  const botCharIds = ["defiers_anthem", "berg_clay", "berg_masculino", "tony"];
  const rig = createOperatorRig(botCharIds[i % botCharIds.length], skin, isSoftwareGl, false);
  if (typeof rig.setWeapon === "function") {
    rig.setWeapon(weapon);
  }
  if (rig.materials && rig.materials.accentMat) {
    rig.materials.accentMat.color.setHex(accent);
    rig.materials.accentMat.emissive.setHex(accent);
  }
  rig.root.position.set(0, 82, 0);
  rig.root.visible = false;
  matchWorld.scene.add(rig.root);

  const bodyHit = new THREE.Mesh(
    new THREE.BoxGeometry(0.84, 1.28, 0.84),
    new THREE.MeshBasicMaterial({ visible: false })
  );
  bodyHit.userData = { botIndex: i, isHead: false, isAlly };
  matchWorld.scene.add(bodyHit);

  const headHit = new THREE.Mesh(
    new THREE.SphereGeometry(0.32, 8, 6),
    new THREE.MeshBasicMaterial({ visible: false })
  );
  headHit.userData = { botIndex: i, isHead: true, isAlly };
  matchWorld.scene.add(headHit);

  const el = document.createElement("div");
  el.className = isAlly ? "tag ally" : "tag bot";
  el.style.display = "none";
  if (isAlly) {
    el.style.borderColor = "#22d3ee";
    el.style.color = "#67e8f9";
  }
  const nameNode = document.createElement("span");
  nameNode.textContent = isAlly ? `[ALIADO] ${name}` : name;
  const bar = document.createElement("div");
  bar.className = "hpbar";
  const fill = document.createElement("div");
  fill.className = "hpfill";
  fill.style.width = "100%";
  if (isAlly) fill.style.background = "#22d3ee";
  bar.appendChild(fill);
  el.appendChild(nameNode);
  el.appendChild(bar);
  labelsLayer.appendChild(el);

  return {
    id: `bot_${i}`,
    name,
    isAlly: !!isAlly,
    rig,
    bodyHit,
    headHit,
    labelEl: el,
    labelNameEl: nameNode,
    hpFillEl: fill,
    lastLblDisp: "none",
    lastLblX: -9999,
    lastLblY: -9999,
    lastHpPct: 100,
    weaponId: weapon,
    x: 0, y: 82, z: 0,
    targetX,
    targetZ,
    ejectProgress,
    yaw: Math.random() * Math.PI * 2,
    hp: 100,
    maxHp: 100,
    alive: true,
    phase: "PLANE",
    goalX: targetX,
    goalZ: targetZ,
    nextGoalAt: performance.now() + 2000 + Math.random() * 4000,
    lastShotAt: 0,
    lastPingAt: 0,
    strafeDir: Math.random() > 0.5 ? 1 : -1,
    nextStrafeAt: 0,
    deathRemoveAt: 0,
    recycleAt: 0,
    districtAnchors,
  };
}

function spawnSmartBots(totalPlayers = 50, teamMode = "SOLO") {
  if (!matchWorld) return;
  const safeTotal = Math.max(12, Math.min(50, Math.round(totalPlayers || 50)));
  const teamSize = teamMode === "SQUAD" ? 4 : (teamMode === "DUO" ? 2 : 1);
  const allyCount = Math.max(0, teamSize - 1);
  const totalEnemies = Math.max(1, safeTotal - teamSize);
  // Active 3D rigged enemy bot pool capped at <= 10 for smoother mobile FPS (still 50 total match players)
  const activeEnemyCount = Math.min(10, totalEnemies);

  const districtAnchors = [
    [-106, -42], [-96, -34],          // SOLARIS CITY
    [8, -126], [22, -132],            // FORTE MILITAR
    [112, -46], [104, -36],           // VILA NOVA
    [-128, 70], [-118, 82],           // PORTO SOLARIS
    [4, 128], [-10, 134],             // VALE SOMBRIO
    [126, 76], [116, 86],             // COSTA DOURADA
  ];
  const shuffled = [...BOT_NAMES].sort(() => Math.random() - 0.5);
  let nameCursor = 0;
  let botIdx = 0;

  // Spawn Squad/Duo Allies first (0 for Solo, 1 for Duo, 3 for Squad)
  for (let a = 0; a < allyCount; a++) {
    const name = shuffled[nameCursor++ % shuffled.length];
    const [ax, az] = districtAnchors[a % districtAnchors.length];
    const ejectProgress = 0.25 + a * 0.04;
    bots.push(createPooledBotEntry(botIdx++, name, true, ax + a * 3, az + a * 2, ejectProgress, districtAnchors));
  }

  // Spawn active pooled 3D enemy bots
  for (let e = 0; e < activeEnemyCount; e++) {
    const name = shuffled[nameCursor++ % shuffled.length];
    const [ax, az] = districtAnchors[e % districtAnchors.length];
    const targetX = ax + (Math.random() - 0.5) * 16;
    const targetZ = az + (Math.random() - 0.5) * 16;
    const ejectProgress = Math.min(0.84, Math.max(0.12, 0.12 + (e / Math.max(1, activeEnemyCount - 1)) * 0.68 + (Math.random() - 0.5) * 0.05));
    bots.push(createPooledBotEntry(botIdx++, name, false, targetX, targetZ, ejectProgress, districtAnchors));
  }

  // Put remaining enemies into lightweight virtualPlayers roster so every match starts with 50 total players!
  virtualPlayers = [];
  const virtualCount = totalEnemies - activeEnemyCount;
  for (let v = 0; v < virtualCount; v++) {
    virtualPlayers.push({
      name: shuffled[nameCursor++ % shuffled.length],
      weapon: BOT_WEAPONS[v % BOT_WEAPONS.length],
    });
  }
  nextVirtualSkirmishAt = performance.now() + 3800;
}

function recycleBotFromVirtual(bot, now) {
  if (!bot || bot.isAlly || virtualPlayers.length === 0 || !matchWorld) return false;
  const vp = virtualPlayers.shift();
  const ang = Math.random() * Math.PI * 2;
  const spawnR = Math.min(Math.max(36, player.zoneRadius * 0.62), 92);
  let rx = player.zoneCenterX + Math.cos(ang) * spawnR;
  let rz = player.zoneCenterZ + Math.sin(ang) * spawnR;
  // Keep away from immediate camera view so enemies don't pop right on top of the player
  if ((rx - player.x) * (rx - player.x) + (rz - player.z) * (rz - player.z) < 34 * 34) {
    rx = player.zoneCenterX - Math.cos(ang) * spawnR;
    rz = player.zoneCenterZ - Math.sin(ang) * spawnR;
  }
  const ry = Math.max(-0.2, sampleTerrainHeight(rx, rz));
  bot.name = vp.name;
  bot.weaponId = vp.weapon;
  if (bot.labelNameEl) bot.labelNameEl.textContent = vp.name;
  if (bot.rig && typeof bot.rig.setWeapon === "function") bot.rig.setWeapon(vp.weapon);
  if (bot.rig && typeof bot.rig.setDead === "function") bot.rig.setDead(false);
  bot.x = rx; bot.y = ry; bot.z = rz;
  bot.vx = 0; bot.vz = 0; bot.vy = 0;
  bot.hp = 100;
  bot.alive = true;
  bot.phase = "GROUND";
  bot.recycleAt = 0;
  bot.deathRemoveAt = 0;
  bot.muzzleOffAt = 0;
  bot.lastAttackerWeapon = null;
  if (bot.rig && bot.rig.muzzle) bot.rig.muzzle.visible = false;
  bot.goalX = player.zoneCenterX + (Math.random() - 0.5) * Math.max(16, player.zoneRadius * 0.65);
  bot.goalZ = player.zoneCenterZ + (Math.random() - 0.5) * Math.max(16, player.zoneRadius * 0.65);
  bot.nextGoalAt = now + 2600 + Math.random() * 2500;
  bot.rig.root.position.set(rx, ry, rz);
  bot.rig.root.visible = true;
  bot.bodyHit.visible = true;
  bot.headHit.visible = true;
  bot.lastHpPct = -1;
  return true;
}

function getAliveEnemyCount() {
  let activeEnemies = 0;
  for (let i = 0; i < bots.length; i++) {
    if (bots[i].alive && !bots[i].isAlly) activeEnemies++;
  }
  return activeEnemies + virtualPlayers.length;
}

function getAliveTotalCount() {
  let activeAll = 0;
  for (let i = 0; i < bots.length; i++) {
    if (bots[i].alive) activeAll++;
  }
  return activeAll + virtualPlayers.length + (player.phase !== "ELIMINATED" ? 1 : 0);
}

function disposeMatchWorld() {
  if (!matchWorld) return;
  while (tracers.length > 0) {
    const tr = tracers.pop();
    matchWorld.scene.remove(tr.mesh);
    try { tr.mesh.material.dispose(); } catch (_) {}
  }
  while (particles.length > 0) {
    const p = particles.pop();
    matchWorld.scene.remove(p.mesh);
    if (p.isSmoke && p.mesh.material) {
      try { p.mesh.material.dispose(); } catch (_) {}
    }
  }
  while (grenades.length > 0) {
    const g = grenades.pop();
    matchWorld.scene.remove(g.mesh);
    if (g.pulseMat) {
      try { g.pulseMat.dispose(); } catch (_) {}
    } else if (g.mesh.material) {
      try { g.mesh.material.dispose(); } catch (_) {}
    }
  }
  while (shockwaves.length > 0) {
    const sw = shockwaves.pop();
    matchWorld.scene.remove(sw.mesh);
    if (sw.mesh.material) {
      try { sw.mesh.material.dispose(); } catch (_) {}
    }
  }
  bots.length = 0;
  remotePlayers.clear();
  if (matchWorld.lootItems) matchWorld.lootItems.length = 0;
  if (matchWorld.glooWalls) matchWorld.glooWalls.length = 0;
  if (matchWorld.explosiveBarrels) matchWorld.explosiveBarrels.length = 0;
  if (matchWorld.scene) {
    matchWorld.scene.clear();
  }
  try { renderer.renderLists.dispose(); } catch (_) {}
  matchWorld = null;
  matchRig = null;
  planeObj = null;
}

function enterLobby() {
  mode = "LOBBY";
  soundEngine.setPlaneAmbience(false);
  soundEngine.setWindAmbience(0);
  clearLabels();
  player.firing = false;
  player.sprintLocked = false;
  disposeMatchWorld();
  if (lobbyRig) {
    lobbyRig.root.position.set(0, 0.0, 0);
  }
}

function enterMatch(config) {
  mode = "MATCH";
  isTraining = !!config.training;
  localUid = config.uid || "";
  if (config.glooSkinId) {
    selectedGlooSkinId = config.glooSkinId;
    if (cachedGlooSkinKey !== selectedGlooSkinId) cachedGlooTpl = null;
  }
  if (config.carSkinId) {
    selectedCarSkinId = config.carSkinId;
  }
  if (config.vaultLoadout && typeof config.vaultLoadout === "object") {
    savedVaultLoadout = config.vaultLoadout;
  }
  selectedCharId = config.characterId || selectedCharId;
  selectedWeaponId = "melee_fists";
  selectedSkinId = config.weaponSkinId || selectedSkinId;
  if (config.weaponSkins && typeof config.weaponSkins === "object") {
    weaponSkinsMap = { ...config.weaponSkins };
  }
  matchTeamMode = (config.teamMode === "SQUAD" || config.teamMode === "DUO") ? config.teamMode : "SOLO";
  matchTargetPlayers = Math.max(12, Math.min(50, Number(config.targetPlayers || 50)));
  sensitivity = config.sensitivity || 1.0;
  lastShadowX = 99999;
  lastShadowZ = 99999;

  clearLabels();
  disposeMatchWorld();

  if (config.graphicsQuality) {
    graphicsQuality = config.graphicsQuality;
  }
  matchWorld = buildMatchScene(isTraining, isSoftwareGl || graphicsQuality === "LOW");
  cachedCarSpots = (matchWorld && matchWorld.parkedCarSpots)
    ? matchWorld.parkedCarSpots.map((c) => ({ x: Math.round(c.x * 10) / 10, z: Math.round(c.z * 10) / 10 }))
    : [];
  if (matchWorld && typeof matchWorld.setCarSkin === "function") {
    matchWorld.setCarSkin(selectedCarSkinId);
  }
  applyGraphicsQuality(graphicsQuality);
  matchRig = createOperatorRig(selectedCharId, selectedSkinId, isSoftwareGl, true);
  if (typeof matchRig.setWeapon === "function") {
    matchRig.setWeapon("melee_fists");
  }
  if (savedVaultLoadout && typeof matchRig.setFashionStyle === "function") {
    matchRig.setFashionStyle(savedVaultLoadout);
  }
  if (selectedCharId === "chimpanski" && typeof matchRig.claimChimpanski === "function") {
    matchRig.claimChimpanski();
  }
  matchWorld.scene.add(matchRig.root);
  matchWorld.scene.add(muzzleLight);

  planeObj = createTransportPlane();
  matchWorld.scene.add(planeObj.group);

  // Initialize empty per-weapon magazines (player must loot weapons from the ground!)
  weaponAmmoMap = {};
  Object.entries(WEAPON_STATS).forEach(([id, st]) => {
    weaponAmmoMap[id] = { ammo: st.mag, reserve: st.mag * 2 };
  });

  player.weaponSlots = {
    primary: "",
    secondary: "",
    pistol: "",
    melee: "melee_fists",
  };

  player.phase = "PLANE";
  player.planeAngle = ((config.planeAngleDeg || 25) * Math.PI) / 180;
  player.planeProgress = 0;
  player.zoneCenterX = config.zoneCenterX || 0;
  player.zoneCenterZ = config.zoneCenterZ || 0;
  player.zoneRadius = config.zoneRadius || 245;
  player.zonePhase = 1;
  player.zonePhaseTimer = 45;
  player.zoneShrinking = false;
  player.armorLevel = 0;
  player.helmetLevel = 0;
  player.hp = 100;
  player.shield = 0;
  player.ammo = 0;
  player.reserve = 0;
  player.reloading = false;
  player.reloadTimer = 0;
  player.crouching = false;
  player.proning = false;
  player.aiming = false;
  player.firing = false;
  player.sprintLocked = false;
  player.kills = 0;
  player.hits = 0;
  player.recoil = 0;
  player.camShake = 0;
  player.matchEnded = false;
  player.matchStartMs = performance.now();
  player.vx = 0;
  player.vy = 0;
  player.vz = 0;
  player.yaw = 0;
  player.prevYaw = 0;
  player.yawVel = 0;
  player.pitch = -0.18;
  player.camHeightCur = 1.78;
  player.camRollCur = 0;
  player.camDrop = 0;
  player.coyoteTimer = 0;
  player.jumpBufferTimer = 0;
  player.wasOnGround = false;
  player.grenades = 3;
  player.glooWalls = 4;
  player.medkits = 2;
  ensureGlooTemplate();
  ensureJinxGrenadeTemplate();
  player.healing = false;
  player.healTimer = 0;
  player.streakCount = 0;
  player.lastKillAt = 0;
  player.streakBanner = "";
  player.streakBannerUntil = 0;
  player.streakSeq = 0;
  player.elimVictimName = "";
  player.elimHeadshot = false;
  player.elimWeaponId = "";
  player.elimUntil = 0;
  player.elimSeq = 0;
  player.hitSeq = 0;
  player.hitHeadshot = false;
  player.hitCrit = false;
  player.damageDirDeg = -1;
  player.damageDirUntil = 0;

  // Populate 50-player match (Solo / Duo / Squad) with lag-free pooled 3D rigs + virtual skirmish roster!
  virtualPlayers = [];
  if (isTraining) {
    spawnSmartBots(matchTargetPlayers, matchTeamMode);
  }

  soundEngine.setPlaneAmbience(true);
  soundEngine.setWindAmbience(0);
  pushHud();
}

function ejectFromPlane() {
  if (mode !== "MATCH" || player.phase !== "PLANE") return;
  player.phase = "DROPPING";
  player.dropStage = "FREEFALL";
  player.chuteDeploy = 0;
  player.chuteDeployVel = 0;
  player.chuteSwayX = 0;
  player.chuteSwayZ = 0;
  player.chuteSwayVelX = 0;
  player.chuteSwayVelZ = 0;
  const windAng = Math.random() * Math.PI * 2;
  const windSpd = 1.4 + Math.random() * 1.4;
  player.windX = Math.cos(windAng) * windSpd;
  player.windZ = Math.sin(windAng) * windSpd;
  player.vy = -8.5;
  player.pitch = -0.26;
  if (matchRig && typeof matchRig.setChuteDeploy === "function") {
    matchRig.setChuteDeploy(0, 0, 0);
  }
  soundEngine.setPlaneAmbience(false);
  soundEngine.playJumpPlane();
  soundEngine.setWindAmbience(0.95);
  pushHud();
}

function deployParachute() {
  if (mode !== "MATCH" || player.phase !== "DROPPING" || player.dropStage === "PARACHUTE") return;
  player.dropStage = "PARACHUTE";
  player.chuteDeploy = 0.08;
  player.chuteDeployVel = 4.8; // crisp opening snap with slight spring overshoot
  player.camDrop = -0.20;
  player.chuteSwayVelX += (Math.random() - 0.5) * 0.4;
  player.chuteSwayVelZ += 0.35;
  soundEngine.playJumpPlane();
  soundEngine.setWindAmbience(0.45);
  pushHud();
}

function startReload() {
  if (mode !== "MATCH" || player.phase !== "GROUND" || player.reloading) return;
  const stats = WEAPON_STATS[selectedWeaponId] || WEAPON_STATS.ar_valkyrie;
  if (stats.mag <= 0 || player.ammo >= stats.mag || player.reserve <= 0) return;
  player.reloading = true;
  player.reloadTimer = stats.reloadMs / 1000;
  soundEngine.playReload(selectedWeaponId);
  pushHud();
}

function switchWeapon(nextWeaponId) {
  if (!nextWeaponId || !WEAPON_STATS[nextWeaponId] || nextWeaponId === selectedWeaponId) return;
  const ownedSlots = [player.weaponSlots.primary, player.weaponSlots.secondary, player.weaponSlots.pistol, player.weaponSlots.melee, "melee_fists"];
  if (!ownedSlots.includes(nextWeaponId)) return;
  // Save current ammo state
  if (selectedWeaponId !== "melee_fists" && selectedWeaponId !== "melee_katana_cobra") {
    weaponAmmoMap[selectedWeaponId] = { ammo: player.ammo, reserve: player.reserve };
  }
  selectedWeaponId = nextWeaponId;
  const saved = weaponAmmoMap[nextWeaponId] || { ammo: WEAPON_STATS[nextWeaponId].mag, reserve: WEAPON_STATS[nextWeaponId].mag * 2 };
  player.ammo = (nextWeaponId === "melee_fists" || nextWeaponId === "melee_katana_cobra") ? 0 : saved.ammo;
  player.reserve = saved.reserve;
  player.reloading = false;
  player.reloadTimer = 0;
  if (matchRig && typeof matchRig.setWeapon === "function") {
    if (typeof matchRig.setWeaponSkin === "function") {
      matchRig.setWeaponSkin(getSkinForWeapon(nextWeaponId));
    }
    matchRig.setWeapon(nextWeaponId);
  }
  soundEngine.playWeaponSwitch();
  pushHud();
}

function damagePlayer(amount, srcX = null, srcZ = null) {
  if (player.matchEnded || player.phase === "ELIMINATED") return;
  let rem = amount;
  let hitShield = false;
  if (player.shield > 0) {
    hitShield = true;
    const absorb = Math.min(player.shield, rem * 0.7);
    player.shield = Math.max(0, player.shield - absorb);
    rem -= absorb;
  }
  player.hp = Math.max(0, player.hp - rem);
  player.camShake = Math.min(0.18, player.camShake + 0.08);
  if (srcX !== null && srcZ !== null) {
    const targetYaw = Math.atan2(-(srcX - player.x), -(srcZ - player.z));
    let rel = targetYaw - player.yaw;
    while (rel > Math.PI) rel -= Math.PI * 2;
    while (rel < -Math.PI) rel += Math.PI * 2;
    player.damageDirDeg = ((-rel * 180) / Math.PI + 360) % 360;
    player.damageDirUntil = performance.now() + 950;
    if (matchRig) {
      matchRig.kickHitFlash(Math.sin(rel), Math.cos(rel));
    }
  } else if (matchRig) {
    matchRig.kickHitFlash(0, -1);
  }
  soundEngine.playDamage(hitShield);
  hitFlash.style.opacity = "0.72";
  setTimeout(() => { hitFlash.style.opacity = "0"; }, 160);

  if (player.hp <= 0) {
    player.phase = "ELIMINATED";
    player.matchEnded = true;
    matchRig.setDead(true);
    soundEngine.playDefeat();
    soundEngine.setWindAmbience(0);
    callAndroid("onMatchEnded", false, player.kills);
    pushHud();
  }
}

function eliminateBot(bot, killerName, isPlayerKiller, isHeadshot) {
  if (!bot.alive) return;
  bot.alive = false;
  bot.hp = 0;
  bot.phase = "ELIMINATED";
  bot.rig.setDead(true);
  bot.bodyHit.visible = false;
  bot.headHit.visible = false;
  bot.deathRemoveAt = performance.now() + 2600;
  bot.recycleAt = (!bot.isAlly && virtualPlayers.length > 0) ? performance.now() + 3400 : 0;
  if (bot.labelEl) {
    bot.labelEl.style.display = "none";
    bot.lastLblDisp = "none";
  }

  spawnBotDropLoot(bot.x, bot.z);
  const usedWeaponId = isPlayerKiller ? selectedWeaponId : (bot.lastAttackerWeapon || "ar_valkyrie");
  pushKillFeed(
    `${killerName} eliminou ${bot.name}${isHeadshot ? " [HS]" : ""}`,
    isHeadshot,
    {
      killer: killerName,
      victim: bot.name,
      weaponId: usedWeaponId,
      headshot: !!isHeadshot,
      isLocalKill: !!isPlayerKiller,
    }
  );
  if (isPlayerKiller && !bot.isAlly) {
    player.kills++;
    const nowMs = performance.now();
    if (nowMs - player.lastKillAt < 11000) {
      player.streakCount++;
    } else {
      player.streakCount = 1;
    }
    player.lastKillAt = nowMs;
    player.elimVictimName = bot.name;
    player.elimHeadshot = !!isHeadshot;
    player.elimWeaponId = selectedWeaponId;
    player.elimSeq = (player.elimSeq || 0) + 1;
    player.elimUntil = nowMs + 2600;

    const streakLabels = [
      "1 ABATE",
      "DOUBLE KILL",
      "TRIPLE KILL",
      "QUADRA KILL",
      "PENTA KILL",
      "MONSTER KILL",
      "GODLIKE",
      "LEGENDARY",
    ];
    const sIdx = Math.min(streakLabels.length - 1, Math.max(0, player.streakCount - 1));
    player.streakBanner = streakLabels[sIdx];
    player.streakBannerUntil = nowMs + 2900;
    player.streakSeq = (player.streakSeq || 0) + 1;
    soundEngine.playKillStreak(player.streakCount);
  }
  pushHud();
  checkBotMatchVictory();
}

function checkBotMatchVictory() {
  if (!isTraining || player.matchEnded) return;
  if (getAliveEnemyCount() === 0 && player.hp > 0) {
    player.matchEnded = true;
    soundEngine.playVictory();
    soundEngine.setWindAmbience(0);
    callAndroid("onMatchEnded", true, player.kills);
    pushHud();
  }
}

function applyAimAssist() {
  if (!autoAimEnabled || !isTraining || bots.length === 0) return;
  let bestAngleDiff = 0.09; // gentle ~5 degree magnetism cone
  let bestTargetYaw = null;
  for (let i = 0; i < bots.length; i++) {
    const b = bots[i];
    if (!b.alive || b.isAlly || b.phase === "PLANE" || b.phase === "DROPPING") continue;
    const dx = b.x - player.x;
    const dz = b.z - player.z;
    const distSq = dx * dx + dz * dz;
    if (distSq > 65 * 65 || distSq < 2.25) continue;
    const targetYaw = Math.atan2(-dx, -dz);
    let diff = targetYaw - player.yaw;
    while (diff > Math.PI) diff -= Math.PI * 2;
    while (diff < -Math.PI) diff += Math.PI * 2;
    if (Math.abs(diff) < bestAngleDiff) {
      bestAngleDiff = Math.abs(diff);
      bestTargetYaw = player.yaw + diff * 0.22;
    }
  }
  if (bestTargetYaw !== null) player.yaw = bestTargetYaw;
}

function fireWeapon() {
  if (mode !== "MATCH" || player.phase !== "GROUND" || player.reloading || player.matchEnded) return;
  const now = performance.now();
  const stats = WEAPON_STATS[selectedWeaponId] || WEAPON_STATS.ar_valkyrie;
  const isMelee = selectedWeaponId === "melee_fists" || selectedWeaponId === "melee_katana_cobra";
  if (now - player.lastShotAt < stats.rateMs) return;
  if (!isMelee && player.ammo <= 0) {
    startReload();
    return;
  }

  applyAimAssist();
  player.lastShotAt = now;
  if (!isMelee) {
    player.ammo--;
  }
  player.recoil = Math.min(1.0, player.recoil + (isMelee ? 0.35 : 0.65));
  player.camShake = Math.min(0.14, player.camShake + (selectedWeaponId === "sg_titan" || selectedWeaponId === "sg_m1887" || selectedWeaponId === "sniper_apex" || selectedWeaponId === "sniper_kar98k" ? 0.09 : (isMelee ? 0.02 : 0.025)));
  player.firedSinceSync = true;
  if (!isMelee) {
    player.pitch = Math.min(0.72, player.pitch + (selectedWeaponId === "sg_titan" || selectedWeaponId === "sg_m1887" || selectedWeaponId === "sniper_apex" || selectedWeaponId === "sniper_kar98k" ? 0.024 : 0.0075));
  }

  soundEngine.playShot(selectedWeaponId, 1.0);

  if (!isMelee) {
    matchRig.muzzle.visible = true;
    player.muzzleOffAt = now + 45;
    muzzleLight.position.set(player.x, player.y + 1.6, player.z);
    muzzleLight.intensity = 4.6;
  }

  // Raycast from screen center with posture-aware weapon spread (reusing scratch vectors!)
  const postureMult = player.proning ? 0.45 : (player.crouching ? 0.72 : 1.0);
  const spread = stats.spread * postureMult * (player.aiming ? 0.28 : 1.0);
  _shotNdc.set((Math.random() - 0.5) * spread, (Math.random() - 0.5) * spread);
  raycaster.setFromCamera(_shotNdc, camera);

  matchRig.muzzle.getWorldPosition(_muzzleWorld);
  const muzzleWorld = _muzzleWorld;
  if (!isMelee) {
    spawnMuzzleSmoke(muzzleWorld, raycaster.ray.direction, (selectedWeaponId === "sg_titan" || selectedWeaponId === "sg_m1887") ? 4 : 2, (selectedWeaponId === "sniper_apex" || selectedWeaponId === "sniper_kar98k") ? 0.42 : 0.32);
  }

  const maxRange = stats.range || 195;
  let wallDist = maxRange;
  let wallHit = null;
  if (matchWorld && matchWorld.physics) {
    wallHit = matchWorld.physics.raycastWorld(raycaster.ray.origin, raycaster.ray.direction, maxRange, true, true);
    if (wallHit) {
      wallDist = wallHit.distance;
    }
  }

  let hitDone = false;

  // Determine nearest enemy bot hit and nearest explosive barrel hit (zero array allocs, no friendly fire!)
  let nearestBotHit = null;
  if (isTraining && bots.length > 0) {
    _botHitScratch.length = 0;
    const maxSq = wallDist * wallDist + 9;
    for (let i = 0; i < bots.length; i++) {
      const b = bots[i];
      if (!b.alive || b.isAlly || b.phase === "PLANE") continue;
      const dx = b.x - player.x;
      const dz = b.z - player.z;
      if (dx * dx + dz * dz <= maxSq) {
        _botHitScratch.push(b.headHit, b.bodyHit);
      }
    }
    if (_botHitScratch.length > 0) {
      const hits = raycaster.intersectObjects(_botHitScratch, false);
      if (hits.length > 0 && hits[0].distance < wallDist) {
        nearestBotHit = hits[0];
      }
    }
  }

  let nearestBarrelHit = null;
  if (matchWorld && matchWorld.explosiveBarrels && matchWorld.explosiveBarrels.length > 0) {
    _barrelHitScratch.length = 0;
    const barrels = matchWorld.explosiveBarrels;
    for (let i = 0; i < barrels.length; i++) {
      if (!barrels[i].exploded) _barrelHitScratch.push(barrels[i].hitMesh);
    }
    if (_barrelHitScratch.length > 0) {
      const bHits = raycaster.intersectObjects(_barrelHitScratch, false);
      if (bHits.length > 0 && bHits[0].distance < wallDist) {
        nearestBarrelHit = bHits[0];
      }
    }
  }

  // Detect shots striking icy Free Fire Gloo Walls so players can crack/break enemy shields!
  let nearestGlooHit = null;
  if (matchWorld && matchWorld.glooWalls && matchWorld.glooWalls.length > 0) {
    _glooHitScratch.length = 0;
    const gloos = matchWorld.glooWalls;
    for (let i = 0; i < gloos.length; i++) {
      if (!gloos[i].destroyed) _glooHitScratch.push(gloos[i].hitMesh);
    }
    if (_glooHitScratch.length > 0) {
      const gHits = raycaster.intersectObjects(_glooHitScratch, false);
      if (gHits.length > 0 && gHits[0].distance <= wallDist + 0.65) {
        nearestGlooHit = gHits[0];
      }
    }
  }

  if (
    nearestGlooHit &&
    (!nearestBotHit || nearestGlooHit.distance < nearestBotHit.distance) &&
    (!nearestBarrelHit || nearestGlooHit.distance < nearestBarrelHit.distance)
  ) {
    const gw = matchWorld.glooWalls[nearestGlooHit.object.userData.glooIndex];
    if (gw && !gw.destroyed) {
      hitDone = true;
      spawnTracer(muzzleWorld, nearestGlooHit.point, 0x7dd3fc);
      showHitMarker(false);
      damageGlooWall(gw, stats.dmg, nearestGlooHit.point);
    }
  }

  // Shoot explosive red fuel barrel if it's closer than any bot!
  if (!hitDone && nearestBarrelHit && (!nearestBotHit || nearestBarrelHit.distance < nearestBotHit.distance)) {
    const br = matchWorld.explosiveBarrels[nearestBarrelHit.object.userData.barrelIndex];
    if (br && !br.exploded) {
      hitDone = true;
      br.hp -= stats.dmg;
      spawnTracer(muzzleWorld, nearestBarrelHit.point, 0xfbbf24);
      spawnSparks(nearestBarrelHit.point, 0xf97316, 12, 10);
      spawnDamageNumber(nearestBarrelHit.point, stats.dmg, false);
      showHitMarker(br.hp <= 0);
      soundEngine.playHit(br.hp <= 0, false);
      if (br.hp <= 0) {
        detonateBarrel(br);
      }
    }
  }

  // Check hits on smart AI bots (only if closer than solid wall cover!)
  if (!hitDone && nearestBotHit) {
    const h = nearestBotHit;
    const bot = bots[h.object.userData.botIndex];
    if (bot && bot.alive) {
      hitDone = true;
      const isHead = !!h.object.userData.isHead;
      const isCrit = !isHead && (Math.random() < 0.22);
      const dmg = isHead ? stats.dmg * 2 : (isCrit ? Math.round(stats.dmg * 1.35) : stats.dmg);
      bot.hp -= dmg;
      // Physical knockback impulse away from shot direction!
      bot.vx = (bot.vx || 0) + raycaster.ray.direction.x * 3.8;
      bot.vz = (bot.vz || 0) + raycaster.ray.direction.z * 3.8;
      bot.rig.kickHitFlash(raycaster.ray.direction.x, raycaster.ray.direction.z);
      player.hits++;
      spawnTracer(muzzleWorld, h.point, isHead ? 0xf87171 : (isCrit ? 0xfacc15 : 0xfef08a));
      spawnSparks(h.point, isHead ? 0xef4444 : (isCrit ? 0xfacc15 : 0xf59e0b), isHead ? 16 : 9, isHead ? 12 : 8);
      if (isHead) spawnSparks(h.point, 0xfef08a, 8, 14);
      spawnDamageNumber(h.point, dmg, isHead ? "headshot" : (isCrit ? "crit" : "body"));

      if (bot.hp <= 0) {
        player.camShake = Math.min(0.18, player.camShake + (isHead ? 0.085 : 0.055));
        spawnSparks(h.point, 0xfacc15, 14, 15);
        showHitMarker(true, isHead);
        soundEngine.playHit(true, isHead);
        eliminateBot(bot, "Você", true, isHead);
      } else {
        if (isHead) player.camShake = Math.min(0.14, player.camShake + 0.032);
        showHitMarker(isCrit, isHead);
        soundEngine.playHit(false, isHead);
      }
    }
  }

  // Check hits on REAL multiplayer players synced from Firestore (blocked by walls!)
  if (!hitDone && !isTraining && remotePlayers.size > 0) {
    const remoteRoots = [];
    remotePlayers.forEach((rp, uid) => {
      if (rp.data.phase === "GROUND") {
        rp.hitBox.userData = { remoteUid: uid };
        remoteRoots.push(rp.hitBox);
      }
    });
    const hits = raycaster.intersectObjects(remoteRoots, false);
    if (hits.length > 0 && hits[0].distance < wallDist) {
      hitDone = true;
      const h = hits[0];
      const targetUid = h.object.userData.remoteUid;
      const isCrit = Math.random() < 0.2;
      const outDmg = isCrit ? Math.round(stats.dmg * 1.35) : stats.dmg;
      spawnTracer(muzzleWorld, h.point, isCrit ? 0xfacc15 : 0x22d3ee);
      spawnSparks(h.point, 0xef4444, 12);
      spawnDamageNumber(h.point, outDmg, isCrit ? "crit" : "body");
      showHitMarker(isCrit, false);
      soundEngine.playHit(false, false);
      player.hits++;
      callAndroid("onRemoteHit", targetUid, outDmg);
    }
  }

  if (!hitDone && !isMelee) {
    if (wallHit) {
      spawnTracer(muzzleWorld, wallHit.point, 0xfde68a);
      spawnSparks(wallHit.point, wallHit.isTerrain ? 0xd4b685 : 0xe2e8f0, 6, 6.5);
      spawnMuzzleSmoke(wallHit.point, { x: -raycaster.ray.direction.x, y: 0.5, z: -raycaster.ray.direction.z }, 1, 0.26);
    } else {
      _farPoint.copy(raycaster.ray.origin).addScaledVector(raycaster.ray.direction, 140);
      spawnTracer(muzzleWorld, _farPoint, 0xfde68a);
    }
  }

  if (!isMelee && player.ammo === 0) startReload();
  pushHud();
}

function resolveHorizontalCollisions(nx, nz, y, radius = 0.56, allowExact = true) {
  if (matchWorld && matchWorld.physics) {
    return matchWorld.physics.resolveHorizontal(nx, y, nz, radius, 1.85, 0.85, allowExact);
  }
  return { x: nx, z: nz };
}

function updateBots(dt, now, t) {
  if (!isTraining || !matchWorld) return;
  const phys = matchWorld.physics;

  // Organic off-screen skirmishes keep the 50-player match alive down to final circle!
  if (virtualPlayers.length > 0 && player.phase === "GROUND" && now >= nextVirtualSkirmishAt) {
    nextVirtualSkirmishAt = now + 2400 + Math.random() * 1900;
    const victim = virtualPlayers.pop();
    const killerName = virtualPlayers.length > 0
      ? virtualPlayers[Math.floor(Math.random() * virtualPlayers.length)].name
      : (bots.find((x) => x.alive && !x.isAlly)?.name || "Zona Segura");
    const isHs = Math.random() < 0.22;
    const wId = BOT_WEAPONS[Math.floor(Math.random() * BOT_WEAPONS.length)];
    pushKillFeed(`${killerName} eliminou ${victim.name}`, isHs, {
      killer: killerName,
      victim: victim.name,
      weaponId: wId,
      headshot: isHs,
      isLocalKill: false,
    });
    checkBotMatchVictory();
  }

  for (let i = 0; i < bots.length; i++) {
    const b = bots[i];
    if (!b.alive) {
      if (now < b.deathRemoveAt) {
        b.rig.updateAnim(dt);
        b.rig.poseMatch(t, 0, false, false, 0, false, dt, 0, 0);
      } else if (b.rig.root.visible) {
        b.rig.root.visible = false;
      }
      if (b.recycleAt && now >= b.recycleAt) {
        recycleBotFromVirtual(b, now);
      }
      continue;
    }

    if (b.vx === undefined) { b.vx = 0; b.vz = 0; b.vy = 0; b.yawVel = 0; b.onGround = true; b.animDtAccum = 0; }

    // Bot rides inside the transport plane until its staggered jump moment (skip floor raycast!)
    if (b.phase === "PLANE") {
      const planeTravel = -265 + player.planeProgress * 530;
      const pDirX = Math.sin(player.planeAngle);
      const pDirZ = Math.cos(player.planeAngle);
      const px = pDirX * planeTravel;
      const pz = pDirZ * planeTravel;
      b.x = px;
      b.y = 106;
      b.z = pz;
      b.rig.root.visible = false;
      b.bodyHit.position.set(0, -100, 0);
      b.headHit.position.set(0, -100, 0);
      if (player.planeProgress >= b.ejectProgress) {
        b.phase = "DROPPING";
        b.dropStage = "FREEFALL";
        b.chuteDeploy = 0;
        b.vy = -9.0;
        b.x = px - pDirX * 8.5 + (Math.random() - 0.5) * 2.5;
        b.z = pz - pDirZ * 8.5 + (Math.random() - 0.5) * 2.5;
        b.y = 104.5;
        b.rig.root.visible = true;
        b.yaw = Math.atan2(-(b.targetX - b.x), -(b.targetZ - b.z));
      }
      continue;
    }

    // Freefall -> Parachute drop physics for bots
    if (b.phase === "DROPPING") {
      const toX = b.targetX - b.x;
      const toZ = b.targetZ - b.z;
      const distT = Math.hypot(toX, toZ);
      const dropFloor = phys ? phys.sampleFloor(b.x, b.y, b.z, 0.9, true) : { y: Math.max(-0.2, sampleTerrainHeight(b.x, b.z)) };
      const alt = b.y - dropFloor.y;
      if (b.dropStage !== "PARACHUTE" && alt <= 46) {
        b.dropStage = "PARACHUTE";
        b.chuteDeploy = 0.08;
      }
      const isChute = b.dropStage === "PARACHUTE";
      const glideSpeed = isChute
        ? Math.min(13.5, Math.max(3.5, distT * 0.34))
        : Math.min(22.0, Math.max(6.0, distT * 0.5));
      if (distT > 1.2) {
        b.x += (toX / distT) * glideSpeed * dt;
        b.z += (toZ / distT) * glideSpeed * dt;
        b.yaw = Math.atan2(-toX, -toZ);
      }
      const targetVy = isChute ? (distT > 22 ? -7.2 : -5.6) : -24.0;
      b.vy = THREE.MathUtils.lerp(b.vy || targetVy, targetVy, Math.min(1, dt * (isChute ? 3.5 : 2.5)));
      b.y += b.vy * dt;
      if (isChute) {
        b.chuteDeploy = THREE.MathUtils.lerp(b.chuteDeploy || 0.1, 1.0, Math.min(1, dt * 4.5));
        if (typeof b.rig.setChuteDeploy === "function") {
          b.rig.setChuteDeploy(b.chuteDeploy, Math.sin(t * 1.9 + i) * 0.05 + 0.06, Math.cos(t * 1.5 + i) * 0.06);
        }
      } else if (typeof b.rig.setChuteDeploy === "function") {
        b.rig.setChuteDeploy(0, 0, 0);
      }
      if (b.y <= dropFloor.y + 0.05) {
        b.y = dropFloor.y;
        b.vy = 0;
        b.onGround = true;
        b.phase = "GROUND";
        if (typeof b.rig.setChuteDeploy === "function") b.rig.setChuteDeploy(0, 0, 0);
        b.rig.kickLand(0.85);
      }
      b.rig.root.visible = true;
      b.rig.root.position.set(b.x, b.y, b.z);
      b.rig.root.rotation.y = b.yaw + Math.PI;
      const dropDistSq = (b.x - player.x) * (b.x - player.x) + (b.z - player.z) * (b.z - player.z);
      b.animDtAccum = (b.animDtAccum || 0) + dt;
      if (dropDistSq < 3600 || ((animFrameSeq + i) & 1) === 0) {
        b.rig.updateAnim(b.animDtAccum);
        b.rig.poseMatch(t, Math.min(8, glideSpeed), false, false, 0, true, b.animDtAccum, 0, 0.45, 0, b.vy, false, false, false, 0, isChute ? "PARACHUTE" : "FREEFALL");
        b.animDtAccum = 0;
      }
      b.bodyHit.position.set(b.x, b.y + 0.72, b.z);
      b.headHit.position.set(b.x, b.y + 1.54, b.z);
      continue;
    }

    // Safe zone damage on bots
    const distZone = Math.hypot(b.x - player.zoneCenterX, b.z - player.zoneCenterZ);
    if (distZone > player.zoneRadius) {
      b.hp -= dt * 3.8;
      if (b.hp <= 0) {
        eliminateBot(b, "Zona Segura", false, false);
        continue;
      }
    }

    // Find closest enemy (allies never target the player or fellow allies!)
    let target = null;
    let bestDistSq = 56 * 56;

    if (!b.isAlly && player.phase === "GROUND" && !player.matchEnded) {
      const dxp = player.x - b.x;
      const dzp = player.z - b.z;
      const pdSq = dxp * dxp + dzp * dzp;
      if (pdSq < bestDistSq) {
        bestDistSq = pdSq;
        target = { isPlayer: true, x: player.x, y: player.y, z: player.z, name: "Você" };
      }
    }
    for (let j = 0; j < bots.length; j++) {
      if (i === j || !bots[j].alive || bots[j].phase !== "GROUND") continue;
      if (b.isAlly && bots[j].isAlly) continue; // No friendly fire among teammates!
      const dxb = bots[j].x - b.x;
      const dzb = bots[j].z - b.z;
      const bdSq = dxb * dxb + dzb * dzb;
      if (bdSq < bestDistSq) {
        bestDistSq = bdSq;
        target = { isPlayer: false, bot: bots[j], x: bots[j].x, y: bots[j].y, z: bots[j].z, name: bots[j].name };
      }
    }
    const bestDist = Math.sqrt(bestDistSq);

    let targetYaw = b.yaw;
    let wishVx = 0;
    let wishVz = 0;
    let strafeInput = 0;
    let aiming = false;
    const moveSpeed = 5.6;

    if (target) {
      aiming = true;
      const dx = target.x - b.x;
      const dz = target.z - b.z;
      targetYaw = Math.atan2(-dx, -dz);

      // Tactical strafing + keep comfortable combat range
      if (now > b.nextStrafeAt) {
        b.strafeDir = Math.random() > 0.5 ? 1 : -1;
        b.nextStrafeAt = now + 900 + Math.random() * 1400;
      }
      const rx = Math.cos(b.yaw) * b.strafeDir;
      const rz = -Math.sin(b.yaw) * b.strafeDir;
      strafeInput = b.strafeDir * 0.7;

      let dirX = rx * 0.85;
      let dirZ = rz * 0.85;
      if (bestDist > 26) {
        dirX += (dx / bestDist) * 0.8;
        dirZ += (dz / bestDist) * 0.8;
      } else if (bestDist < 10) {
        dirX -= (dx / bestDist) * 0.6;
        dirZ -= (dz / bestDist) * 0.6;
      }
      const len = Math.hypot(dirX, dirZ) || 1;
      wishVx = (dirX / len) * moveSpeed;
      wishVz = (dirZ / len) * moveSpeed;

      // Fire realistic bursts — RESPECTING WALLS & COVER (cannot shoot through buildings!)
      const fireCooldown = target.isPlayer ? 920 + Math.random() * 680 : 620 + Math.random() * 520;
      if (now - b.lastShotAt > fireCooldown) {
        const hasLos = !phys || phys.hasLineOfSight(b.x, b.y + 1.35, b.z, target.x, target.y + 1.25, target.z);
        b.lastShotAt = now;
        if (hasLos) {
          b.lastPingAt = now;
          if (b.rig && b.rig.muzzle) {
            b.rig.muzzle.getWorldPosition(_tmpVec1);
          } else {
            _tmpVec1.set(b.x, b.y + 1.35, b.z);
          }
          _tmpVec2.set(
            target.x + (Math.random() - 0.5) * 1.4,
            target.y + 1.2 + (Math.random() - 0.5) * 0.5,
            target.z + (Math.random() - 0.5) * 1.4
          );
          spawnTracer(_tmpVec1, _tmpVec2, 0xfb923c);
          b.rig.muzzle.visible = true;
          b.muzzleOffAt = now + 55;
          b.recoil = 0.72;

          // Distance-attenuated gunshot audio!
          const distPlayer = Math.hypot(b.x - player.x, b.z - player.z);
          const atten = THREE.MathUtils.clamp(1.0 - distPlayer / 90, 0.0, 0.58);
          soundEngine.playShot(b.weaponId, atten);

          if (target.isPlayer) {
            if (Math.random() < 0.36) {
              damagePlayer(6 + Math.floor(Math.random() * 5), b.x, b.z);
            }
          } else {
            if (Math.random() < 0.55) {
              target.bot.hp -= 18 + Math.floor(Math.random() * 14);
              target.bot.lastAttackerWeapon = b.weaponId || "ar_valkyrie";
              target.bot.vx = (target.bot.vx || 0) + (dx / bestDist) * 2.8;
              target.bot.vz = (target.bot.vz || 0) + (dz / bestDist) * 2.8;
              target.bot.rig.kickHitFlash(dx / bestDist, dz / bestDist);
              if (target.bot.hp <= 0) {
                eliminateBot(target.bot, b.name, false, Math.random() < 0.2);
              }
            }
          }
        } else {
          // Blocked by wall -> flip strafe to flank around cover!
          b.strafeDir = -b.strafeDir;
        }
      }
    } else {
      // Roam toward safe zone center
      if (now > b.nextGoalAt || Math.hypot(b.goalX - b.x, b.goalZ - b.z) < 4) {
        const roamR = Math.max(8, player.zoneRadius * 0.72);
        const ang = Math.random() * Math.PI * 2;
        b.goalX = player.zoneCenterX + Math.cos(ang) * Math.random() * roamR;
        b.goalZ = player.zoneCenterZ + Math.sin(ang) * Math.random() * roamR;
        b.nextGoalAt = now + 4000 + Math.random() * 5000;
      }
      const dx = b.goalX - b.x;
      const dz = b.goalZ - b.z;
      const dist = Math.hypot(dx, dz) || 1;
      targetYaw = Math.atan2(-dx, -dz);
      wishVx = (dx / dist) * moveSpeed;
      wishVz = (dz / dist) * moveSpeed;
    }

    // Smooth yaw rotation (no instant robotic snap!)
    let yawDiff = targetYaw - b.yaw;
    while (yawDiff > Math.PI) yawDiff -= Math.PI * 2;
    while (yawDiff < -Math.PI) yawDiff += Math.PI * 2;
    const stepYaw = yawDiff * Math.min(1, dt * 8);
    b.yaw += stepYaw;
    b.yawVel = THREE.MathUtils.lerp(b.yawVel, stepYaw / Math.max(0.008, dt), Math.min(1, dt * 10));

    // Real momentum/inertia + swept wall sliding against buildings, trees, rocks, Mill & Circuit!
    b.vx = THREE.MathUtils.lerp(b.vx, wishVx, Math.min(1, dt * 9));
    b.vz = THREE.MathUtils.lerp(b.vz, wishVz, Math.min(1, dt * 9));

    if (phys) {
      const botNearPlayer = Math.hypot(b.x - player.x, b.z - player.z) < 42;
      const moved = phys.moveHorizontalSwept(b.x, b.y, b.z, b.vx, b.vz, dt, 0.50, 1.76, 0.85, botNearPlayer);
      b.x = moved.x;
      b.z = moved.z;
      b.vx = moved.vx;
      b.vz = moved.vz;
      // Pick a new direction smoothly if blocked by a wall while roaming
      if (moved.collided && !target) {
        b.goalX = b.x + (Math.random() - 0.5) * 32;
        b.goalZ = b.z + (Math.random() - 0.5) * 32;
        b.nextGoalAt = now + 2200;
      }
      // Solid separation from player so enemies cannot walk through you!
      if (player.phase === "GROUND") {
        phys.separateActors(player, b, 1.02, 0.35);
      }
      // Solid separation between bots (cheap squared-distance guard before calling separateActors!)
      for (let j = i + 1; j < bots.length; j++) {
        const bj = bots[j];
        if (!bj.alive || bj.phase !== "GROUND") continue;
        const sdx = b.x - bj.x;
        const sdz = b.z - bj.z;
        if (sdx * sdx + sdz * sdz < 2.25) {
          phys.separateActors(b, bj, 0.96, 0.5);
        }
      }
    }

    // Real vertical gravity + floor/roof/stair grounding for bots (exact mesh rays only when near player!)
    const pdx = b.x - player.x;
    const pdz = b.z - player.z;
    const botDistSq = pdx * pdx + pdz * pdz;
    const botDistPlayer = Math.sqrt(botDistSq);
    const groundY = Math.max(-0.2, sampleTerrainHeight(b.x, b.z));
    const nextFloor = phys ? phys.sampleFloor(b.x, b.y, b.z, 0.85, botDistSq < 1600) : { y: groundY };
    b.vy -= 24.0 * dt;
    b.y += b.vy * dt;
    if (b.y <= nextFloor.y) {
      b.y = nextFloor.y;
      b.vy = 0;
      b.onGround = true;
    } else {
      b.onGround = false;
    }

    if (b.muzzleOffAt && now >= b.muzzleOffAt) {
      b.rig.muzzle.visible = false;
      b.muzzleOffAt = 0;
    }
    b.recoil = Math.max(0, (b.recoil || 0) - dt * 4.5);
    const botSpeed = Math.hypot(b.vx, b.vz);
    b.rig.root.position.set(b.x, b.y, b.z);
    b.rig.root.rotation.y = b.yaw + Math.PI;
    // Distance-based animation throttling keeps combat smooth even with 18+ bots active on mobile!
    b.animDtAccum = (b.animDtAccum || 0) + dt;
    const animStride = botDistPlayer > 110 ? 4 : (botDistPlayer > 58 ? 2 : 1);
    if (animStride === 1 || ((animFrameSeq + i) % animStride) === 0) {
      b.rig.updateAnim(b.animDtAccum);
      b.rig.poseMatch(t, botSpeed, false, aiming, b.recoil, false, b.animDtAccum, strafeInput, 1, b.yawVel, b.vy, b.onGround);
      b.animDtAccum = 0;
    }
    b.bodyHit.position.set(b.x, b.y + 0.72, b.z);
    b.headHit.position.set(b.x, b.y + 1.54, b.z);
  }
}

function applyLootItem(l) {
  if (!l || !l.active) return;
  l.active = false;
  if (l.mesh) l.mesh.visible = false;
  if (l.kind === "WEAPON" && l.weaponId && WEAPON_STATS[l.weaponId]) {
    const wId = l.weaponId;
    const st = WEAPON_STATS[wId];
    if (wId === "sg_titan" || wId === "sg_m1887" || wId === "melee_katana_cobra") {
      if (!player.weaponSlots.secondary) player.weaponSlots.secondary = wId;
      else player.weaponSlots.primary = wId;
    } else {
      if (!player.weaponSlots.primary) player.weaponSlots.primary = wId;
      else if (!player.weaponSlots.secondary) player.weaponSlots.secondary = wId;
      else player.weaponSlots.primary = wId;
    }
    weaponAmmoMap[wId] = { ammo: st.mag, reserve: st.mag * 3 };
    // Auto-equip firearm if player is currently unarmed (fists) or picking up a primary upgrade
    if (selectedWeaponId === "melee_fists" || selectedWeaponId === wId) {
      selectedWeaponId = wId;
      player.ammo = st.mag;
      player.reserve = st.mag * 3;
      player.reloading = false;
      player.reloadTimer = 0;
      if (matchRig && typeof matchRig.setWeapon === "function") {
        if (typeof matchRig.setWeaponSkin === "function") {
          matchRig.setWeaponSkin(getSkinForWeapon(wId));
        }
        matchRig.setWeapon(wId);
      }
    }
    pushKillFeed(`Arma coletada: ${l.name || wId}!`, false);
  } else if (l.kind === "AMMO") {
    player.reserve = Math.min(280, player.reserve + 50);
    player.grenades = Math.min(5, player.grenades + 1);
    player.glooWalls = Math.min(8, player.glooWalls + 1);
    pushKillFeed("Munição +50, +1 granada, +1 gelo!", false);
  } else {
    player.hp = Math.min(100, player.hp + 30);
    player.shield = Math.min(100, player.shield + 30);
    player.medkits = Math.min(4, player.medkits + 1);
    if (player.armorLevel < 3) player.armorLevel++;
    if (player.helmetLevel < 3) player.helmetLevel++;
    pushKillFeed("Kit coletado! Colete/Capacete reforçados.", false);
  }
  soundEngine.playPickup();
}

function getNearbyLootList() {
  if (!matchWorld || !matchWorld.lootItems || player.phase !== "GROUND") return [];
  const list = [];
  matchWorld.lootItems.forEach((l) => {
    if (!l.active) return;
    const dist = Math.hypot(player.x - l.x, player.z - l.z);
    if (dist <= 6.5) {
      list.push({
        id: l.id,
        kind: l.kind || "MED",
        name: l.name || (l.kind === "AMMO" ? "Caixa Tática (Munição + Gelo)" : "Kit Médico + Colete"),
        weaponId: l.weaponId || "",
        dist: Math.round(dist * 10) / 10,
      });
    }
  });
  list.sort((a, b) => a.dist - b.dist);
  return list.slice(0, 6);
}

function interactNearestLoot() {
  if (mode !== "MATCH" || player.phase !== "GROUND" || !matchWorld) return;
  const near = getNearbyLootList();
  if (near.length === 0) return;
  const target = matchWorld.lootItems.find((l) => l.id === near[0].id && l.active);
  if (target) {
    applyLootItem(target);
    pushHud();
  }
}

function pickupLootById(id) {
  if (mode !== "MATCH" || player.phase !== "GROUND" || !matchWorld) return;
  const target = matchWorld.lootItems.find((l) => l.id === id && l.active);
  if (target && Math.hypot(player.x - target.x, player.z - target.z) <= 8.5) {
    applyLootItem(target);
    pushHud();
  }
}

function pushHud() {
  const stats = WEAPON_STATS[selectedWeaponId] || WEAPON_STATS.ar_valkyrie;
  const distZone = Math.hypot(player.x - player.zoneCenterX, player.z - player.zoneCenterZ);
  const inZone = distZone <= player.zoneRadius;
  const aliveTargets = isTraining
    ? getAliveTotalCount()
    : remotePlayers.size + (player.phase !== "ELIMINATED" ? 1 : 0);

  const now = performance.now();
  while (killFeed.length > 0 && now - killFeed[killFeed.length - 1].atMs > 6000) {
    killFeed.pop();
  }

  // Radar blips (enemies firing recently or within 42m radar range)
  const radarBlips = [];
  if (isTraining) {
    bots.forEach((b) => {
      if (!b.alive) return;
      const d = Math.hypot(b.x - player.x, b.z - player.z);
      if (d < 46 || now - b.lastPingAt < 2400) {
        radarBlips.push({
          x: Math.round(b.x * 10) / 10,
          z: Math.round(b.z * 10) / 10,
          firing: now - b.lastPingAt < 1800,
        });
      }
    });
  } else {
    remotePlayers.forEach((rp) => {
      if (rp.data.phase === "GROUND") {
        radarBlips.push({
          x: Math.round((rp.data.posX || 0) * 10) / 10,
          z: Math.round((rp.data.posZ || 0) * 10) / 10,
          firing: false,
        });
      }
    });
  }

  const slotAmmo = {};
  Object.entries(player.weaponSlots).forEach(([, wId]) => {
    if (wId === selectedWeaponId) {
      slotAmmo[wId] = player.ammo;
    } else {
      const saved = weaponAmmoMap[wId];
      slotAmmo[wId] = saved ? saved.ammo : (WEAPON_STATS[wId] ? WEAPON_STATS[wId].mag : 0);
    }
  });

  callAndroid("onHudUpdate", JSON.stringify({
    hp: Math.round(player.hp),
    shield: Math.round(player.shield),
    ammo: player.ammo,
    magSize: stats.mag,
    reserveAmmo: player.reserve,
    reloading: player.reloading,
    phase: player.phase,
    dropStage: player.dropStage || "PARACHUTE",
    altitudeM: Math.max(0, Math.round(player.altitudeM || 0)),
    zoneDistance: Math.round(Math.max(0, distZone - player.zoneRadius)),
    zoneRadius: Math.round(player.zoneRadius),
    zonePhase: player.zonePhase,
    zoneTimerSec: Math.max(0, Math.ceil(player.zonePhaseTimer)),
    zoneShrinking: player.zoneShrinking,
    inZone,
    kills: player.kills,
    hits: player.hits,
    aliveTargets,
    matchTimerSec: mode === "MATCH" ? Math.floor((now - player.matchStartMs) / 1000) : 0,
    muted: soundEngine.muted,
    aiming: player.aiming,
    firing: !!player.firing,
    recoilSpread: Math.round(Math.min(1, player.recoil || 0) * 100) / 100,
    crouching: player.crouching,
    proning: player.proning,
    sprintLocked: player.sprintLocked,
    selectedWeaponId,
    primaryWeaponId: player.weaponSlots.primary,
    secondaryWeaponId: player.weaponSlots.secondary,
    pistolWeaponId: player.weaponSlots.pistol,
    armorLevel: player.armorLevel,
    helmetLevel: player.helmetLevel,
    slotAmmo,
    nearbyLoot: getNearbyLootList(),
    playerX: Math.round(player.x * 10) / 10,
    playerZ: Math.round(player.z * 10) / 10,
    playerYaw: Math.round(player.yaw * 100) / 100,
    zoneCenterX: Math.round(player.zoneCenterX * 10) / 10,
    zoneCenterZ: Math.round(player.zoneCenterZ * 10) / 10,
    radarBlips,
    killFeedText: killFeed.length > 0 ? killFeed[0].text : "",
    killFeedCrit: killFeed.length > 0 ? killFeed[0].crit : false,
    killFeedItems: killFeed.slice(0, 4).map((e) => ({
      killer: e.killer || "",
      victim: e.victim || "",
      weaponId: e.weaponId || "",
      headshot: !!e.headshot,
      isLocalKill: !!e.isLocalKill,
      systemText: e.systemText || "",
    })),
    grenades: player.grenades,
    glooWalls: player.glooWalls,
    medkits: player.medkits,
    healing: player.healing,
    healProgress: player.healing ? Math.min(1, 1 - player.healTimer / 1.6) : 0,
    streakCount: now < player.streakBannerUntil ? player.streakCount : 0,
    streakBanner: now < player.streakBannerUntil ? player.streakBanner : "",
    streakSeq: player.streakSeq || 0,
    elimVictimName: now < (player.elimUntil || 0) ? (player.elimVictimName || "") : "",
    elimHeadshot: now < (player.elimUntil || 0) ? !!player.elimHeadshot : false,
    elimWeaponId: now < (player.elimUntil || 0) ? (player.elimWeaponId || "") : "",
    elimSeq: player.elimSeq || 0,
    hitSeq: player.hitSeq || 0,
    hitHeadshot: !!player.hitHeadshot,
    hitCrit: !!player.hitCrit,
    damageDirDeg: now < player.damageDirUntil ? player.damageDirDeg : -1,
    airdropActive: !!(matchWorld && matchWorld.airdrop && !matchWorld.airdrop.looted),
    airdropX: matchWorld && matchWorld.airdrop ? Math.round(matchWorld.airdrop.x * 10) / 10 : 0,
    airdropZ: matchWorld && matchWorld.airdrop ? Math.round(matchWorld.airdrop.z * 10) / 10 : 0,
    carSpots: cachedCarSpots,
    regionName: getRegionNameAt(player.x, player.z),
    planeAngleDeg: Math.round((player.planeAngle * 180) / Math.PI),
    planeProgress: Math.round(player.planeProgress * 1000) / 1000,
    matchEnded: player.matchEnded,
    victory: player.hp > 0 && player.matchEnded,
  }));
}

function updateLabels() {
  if (mode !== "MATCH" || !matchWorld) return;
  const maxDistSq = 56 * 56;
  const cx = camera.position.x;
  const cy = camera.position.y;
  const cz = camera.position.z;

  for (let i = 0; i < bots.length; i++) {
    const b = bots[i];
    const el = b.labelEl;
    if (!el) continue;
    if (!b.alive || b.phase === "PLANE") {
      if (b.lastLblDisp !== "none") { el.style.display = "none"; b.lastLblDisp = "none"; }
      continue;
    }
    const dx = b.x - cx;
    const dy = b.y - cy;
    const dz = b.z - cz;
    if (dx * dx + dy * dy + dz * dz > maxDistSq) {
      if (b.lastLblDisp !== "none") { el.style.display = "none"; b.lastLblDisp = "none"; }
      continue;
    }
    _labelProj.set(b.x, b.y + 2.02, b.z).project(camera);
    if (_labelProj.z > 1) {
      if (b.lastLblDisp !== "none") { el.style.display = "none"; b.lastLblDisp = "none"; }
      continue;
    }
    if (b.lastLblDisp !== "block") { el.style.display = "block"; b.lastLblDisp = "block"; }
    const sx = (_labelProj.x * 0.5 + 0.5) * cachedViewW;
    const sy = (-_labelProj.y * 0.5 + 0.5) * cachedViewH;
    if (Math.abs(sx - b.lastLblX) > 0.6 || Math.abs(sy - b.lastLblY) > 0.6) {
      b.lastLblX = sx;
      b.lastLblY = sy;
      el.style.left = `${sx.toFixed(1)}px`;
      el.style.top = `${sy.toFixed(1)}px`;
    }
    const hpPct = Math.max(0, Math.round((b.hp / b.maxHp) * 100));
    if (b.hpFillEl && hpPct !== b.lastHpPct) {
      b.lastHpPct = hpPct;
      b.hpFillEl.style.width = `${hpPct}%`;
    }
  }

  remotePlayers.forEach((rp) => {
    const el = rp.labelEl;
    if (!el) return;
    if (rp.data.phase === "ELIMINATED" || rp.data.phase === "LOBBY") {
      el.style.display = "none";
      return;
    }
    _labelProj.set(rp.rig.root.position.x, rp.rig.root.position.y + 2.02, rp.rig.root.position.z).project(camera);
    if (_labelProj.z > 1) { el.style.display = "none"; return; }
    el.style.display = "block";
    el.style.left = `${((_labelProj.x * 0.5 + 0.5) * cachedViewW).toFixed(1)}px`;
    el.style.top = `${((-_labelProj.y * 0.5 + 0.5) * cachedViewH).toFixed(1)}px`;
    if (!rp.hpFillEl) rp.hpFillEl = el.querySelector(".hpfill");
    if (rp.hpFillEl) rp.hpFillEl.style.width = `${Math.max(0, rp.data.hp)}%`;
  });
}

function animate(now) {
  requestAnimationFrame(animate);
  if (document.hidden) {
    lastTime = now;
    return;
  }
  const dt = Math.min(0.05, (now - lastTime) / 1000);
  lastTime = now;
  const t = now * 0.001;

  if (mode === "LOBBY") {
    const isShop = lobbySubMode === "SHOP";
    const isVault = lobbySubMode === "INVENTORY";
    const isProfile = lobbySubMode === "PROFILE";
    lobbyYaw += lobbyYawVel;
    lobbyYawVel *= 0.9;
    if (touchState.size === 0 && Math.abs(lobbyYawVel) < 0.0005 && !isShop && !isVault && !isProfile) {
      lobbyYaw += dt * 0.14;
    }

    const showWeaponOnly = lobbySubMode === "ARSENAL" || (isShop && shopPreviewType === "WEAPON") || (isVault && vaultPreviewType === "WEAPON");
    const showItemOnly = (isShop && shopPreviewType === "ITEM") || (isVault && vaultPreviewType === "GLOO");
    const activeItemModelId = isVault ? vaultPreviewModelId : shopPreviewModelId;
    const isGlooPreview = showItemOnly && typeof activeItemModelId === "string" && activeItemModelId.startsWith("gloo_wall_");
    const isCarPreview = showItemOnly && activeItemModelId === "opala_coupe";
    const isPetPreview = showItemOnly && activeItemModelId === "chicken_pet";

    const isArmory = lobbySubMode === "ARSENAL" && !isShop && !isVault;
    if (typeof lobbyWorld.setBackdropMode === "function") {
      lobbyWorld.setBackdropMode(isArmory ? "ARMORY" : (isVault || showWeaponOnly ? "VAULT" : "LOBBY"));
    } else if (typeof lobbyWorld.setVaultMode === "function") {
      lobbyWorld.setVaultMode(isVault || showWeaponOnly);
    }
    if (lobbyWorld.outerRing) lobbyWorld.outerRing.rotation.z = t * 0.38;
    if (lobbyWorld.innerRing) lobbyWorld.innerRing.rotation.z = -t * 0.54;
    if (lobbyWorld.motes) lobbyWorld.motes.rotation.y = t * 0.032;

    lobbyRig.root.visible = !showWeaponOnly && !showItemOnly;
    lobbyPet.root.visible = !showWeaponOnly && !showItemOnly && !isShop && !isVault && !isProfile && lobbySubMode !== "CHARACTERS";
    if (lobbyPet.root.visible) lobbyPet.update(dt, t);
    lobbyWorld.weaponShowcase.visible = showWeaponOnly;
    if (lobbyWorld.itemShowcase) {
      lobbyWorld.itemShowcase.visible = showItemOnly;
    }

    // Adaptive camera shifting:
    // - Shop keeps hero/item slightly LEFT (right side has product grid)
    // - Vault & Armory shift hero/weapon/gloo/chute squarely into the open RIGHT showcase stage (~73% screen width)!
    const ultraWideShift = camera.aspect > 1.95 ? Math.min(1.18, camera.aspect / 1.85) : 1.0;
    const focusX = (isShop ? 0.85 : 0.0) * ultraWideShift;
    const vaultShift = (zDist) => {
      const halfW = zDist * Math.tan(THREE.MathUtils.degToRad(camera.fov * 0.5)) * camera.aspect;
      return halfW * 0.46;
    };

    if (showWeaponOnly) {
      if (isArmory) {
        const wLen = typeof lobbyWorld.getShowcaseWeaponLen === "function"
          ? lobbyWorld.getShowcaseWeaponLen() : 2.68;
        const safeAspect = Math.max(camera.aspect || 1.77, 0.42);
        const isPortrait = safeAspect < 1.05;
        const tanHalfFov = Math.tan(THREE.MathUtils.degToRad(44 * 0.5));
        const availFrac = isPortrait ? 0.72 : 0.42;
        const wz = THREE.MathUtils.clamp((wLen * 0.5) / (availFrac * tanHalfFov * safeAspect), 4.0, 10.2);
        const camX = isPortrait ? 0.0 : -vaultShift(wz);
        // Weapon sits centered in the open stage above the bottom info bar & glowing hex floor
        const stageY = isPortrait ? 1.42 : 1.48;
        const lookY = isPortrait ? 1.38 : 1.44;
        const camY = isPortrait ? 1.44 : 1.50;
        lobbyWorld.weaponShowcase.rotation.y = lobbyYaw * 1.15;
        lobbyWorld.weaponShowcase.position.set(0, stageY + Math.sin(t * 2.0) * 0.032, 0);
        lerpCameraFov(44, 0.16);
        _camTarget.set(camX, camY, wz);
        camera.position.lerp(_camTarget, 0.22);
        camera.lookAt(camX, lookY, 0);
      } else {
        const wz = isShop ? 3.55 : (isVault ? 3.35 : 3.65);
        lobbyWorld.weaponShowcase.rotation.y = lobbyYaw * 1.15;
        lobbyWorld.weaponShowcase.position.set(isShop ? -0.14 : 0, 1.42 + Math.sin(t * 2.0) * 0.045, 0);
        lerpCameraFov(isShop ? 48 : (isVault ? 45 : 50), 0.14);
        const vx = isVault ? -vaultShift(wz) : (isShop ? 0.68 * ultraWideShift : 0.0);
        _camTarget.set(vx, 1.48, wz);
        camera.position.lerp(_camTarget, 0.14);
        camera.lookAt(isVault ? vx : (isShop ? 0.58 * ultraWideShift : 0), 1.40, 0);
      }
    } else if (showItemOnly && lobbyWorld.itemShowcase) {
      lobbyWorld.itemShowcase.rotation.y = lobbyYaw * 1.25;
      if (isGlooPreview) {
        const gz = isShop ? 5.15 : 4.65;
        lobbyWorld.itemShowcase.position.x = isShop ? -0.22 : 0;
        lerpCameraFov(45, 0.14);
        const vx = isVault ? -vaultShift(gz) : (isShop ? 0.42 * ultraWideShift : 0.0);
        _camTarget.set(vx, 1.42, gz);
        camera.position.lerp(_camTarget, 0.14);
        camera.lookAt(isVault ? vx : (isShop ? 0.38 * ultraWideShift : 0.0), 0.94, 0);
      } else if (isCarPreview) {
        lobbyWorld.itemShowcase.position.x = isShop ? -0.18 : 0;
        lerpCameraFov(43, 0.14);
        _camTarget.set((isShop ? 0.62 : 0.0) * ultraWideShift, 1.32, isShop ? 4.45 : 4.10);
        camera.position.lerp(_camTarget, 0.14);
        camera.lookAt((isShop ? 0.44 : 0.0) * ultraWideShift, 0.65, 0);
      } else if (isPetPreview) {
        lobbyWorld.itemShowcase.position.x = isShop ? -0.14 : 0;
        lerpCameraFov(42, 0.14);
        _camTarget.set((isShop ? 0.48 : 0.0) * ultraWideShift, 1.18, isShop ? 3.45 : 3.20);
        camera.position.lerp(_camTarget, 0.14);
        camera.lookAt((isShop ? 0.34 : 0.0) * ultraWideShift, 0.78, 0);
      } else {
        lobbyWorld.itemShowcase.position.x = isShop ? -0.08 : 0;
        lerpCameraFov(48, 0.14);
        _camTarget.set(0.68 * ultraWideShift, 1.28, 3.85);
        camera.position.lerp(_camTarget, 0.14);
        camera.lookAt(0.55 * ultraWideShift, 0.92, 0);
      }
    } else {
      lobbyRig.root.position.set(0, 0.0, 0);
      lobbyRig.root.rotation.y = lobbyYaw;
      lobbyRig.updateAnim(dt);
      lobbyRig.poseLobby(t);
      const isClose = lobbySubMode === "CHARACTERS";
      const isChuteVault = isVault && vaultPreviewType === "PARACHUTE";
      lerpCameraFov(isChuteVault ? 50 : (isShop ? 42 : 41), 0.12);
      let targetLookX;
      let targetLookY;
      if (isChuteVault) {
        const cz = 7.25;
        const vx = -vaultShift(cz);
        _camTarget.set(vx, 2.52, cz);
        targetLookX = vx;
        targetLookY = 2.30;
      } else if (isShop) {
        _camTarget.set(focusX, 1.26, 3.55);
        targetLookX = 0.66 * ultraWideShift;
        targetLookY = 0.94;
      } else if (isVault) {
        const vz = 3.55;
        const vx = -vaultShift(vz);
        _camTarget.set(vx, 1.22, vz);
        targetLookX = vx;
        targetLookY = 0.93;
      } else if (isProfile) {
        const pz = 3.88;
        const halfW = pz * Math.tan(THREE.MathUtils.degToRad(camera.fov * 0.5)) * camera.aspect;
        const px = halfW * 0.28;
        _camTarget.set(px, 1.18, pz);
        targetLookX = px;
        targetLookY = 0.88;
      } else if (isClose) {
        _camTarget.set(0.42, 1.22, 2.88);
        targetLookX = -0.14;
        targetLookY = 0.96;
      } else {
        _camTarget.set(0.04, 1.24, 3.78);
        targetLookX = 0.0;
        targetLookY = 0.86;
      }
      camera.position.lerp(_camTarget, 0.12);
      camera.lookAt(targetLookX, targetLookY, 0);
    }

    if (!glLost) {
      renderer.render(lobbyWorld.scene, camera);
      if (!didSignalEngineReady) {
        didSignalEngineReady = true;
        callAndroid("onEngineReady");
      }
    }
    return;
  }

  // ---- MATCH 3D LOOP ----
  if (!matchWorld || !matchRig) return;

  // Drift clouds, circle seagulls & sway nearby palms (throttled every other frame for smooth mobile FPS!)
  const envTick = (animFrameSeq & 1) === 0;
  if (envTick && matchWorld.clouds) {
    const cDt = dt * 2;
    const clouds = matchWorld.clouds;
    for (let i = 0; i < clouds.length; i++) {
      const c = clouds[i];
      c.group.position.x += c.speed * cDt;
      if (c.group.position.x > 280) c.group.position.x = -280;
    }
  }
  if (envTick && matchWorld.palms) {
    const palms = matchWorld.palms;
    const px = player.x;
    const pz = player.z;
    for (let i = 0; i < palms.length; i++) {
      const p = palms[i];
      const pos = p.crown.parent ? p.crown.parent.position : p.crown.position;
      const dx = pos.x - px;
      const dz = pos.z - pz;
      if (dx * dx + dz * dz > 95 * 95) continue;
      p.crown.rotation.z = Math.sin(t * 1.4 + p.phase) * 0.08;
      p.crown.rotation.x = Math.cos(t * 1.1 + p.phase) * 0.05;
    }
  }
  if (envTick && matchWorld.birds) {
    const birds = matchWorld.birds;
    for (let i = 0; i < birds.length; i++) {
      const b = birds[i];
      const a = t * b.speed + b.phase;
      b.group.position.set(Math.cos(a) * b.radius, b.height + Math.sin(t * 0.8 + b.phase) * 1.4, Math.sin(a) * b.radius);
      b.group.rotation.y = -a;
      const flap = Math.sin(t * 7.5 + b.phase) * 0.42;
      b.lw.rotation.z = flap;
      b.rw.rotation.z = -flap;
    }
  }
  if (matchWorld.water) {
    matchWorld.water.position.y = -0.55 + Math.sin(t * 1.1) * 0.07;
  }
  if (matchWorld.matchOceanTex) {
    matchWorld.matchOceanTex.offset.x = (t * 0.020) % 1;
    matchWorld.matchOceanTex.offset.y = (t * 0.013) % 1;
  }
  if (matchWorld.matchOceanBumpTex) {
    matchWorld.matchOceanBumpTex.offset.x = -((t * 0.016) % 1);
    matchWorld.matchOceanBumpTex.offset.y = (t * 0.022) % 1;
  }
  if (matchWorld.matchRiverTex) {
    matchWorld.matchRiverTex.offset.y = -((t * 0.14) % 1);
  }
  if (matchWorld.matchRiverBumpTex) {
    matchWorld.matchRiverBumpTex.offset.x = (t * 0.03) % 1;
    matchWorld.matchRiverBumpTex.offset.y = -((t * 0.19) % 1);
  }
  if (matchWorld.foamRing) {
    const fScale = 1.0 + Math.sin(t * 1.4) * 0.012;
    matchWorld.foamRing.scale.set(fScale, 1, fScale);
    matchWorld.foamRing.material.opacity = 0.48 + Math.sin(t * 1.4) * 0.18;
  }
  if (matchWorld.radarRing) {
    matchWorld.radarRing.rotation.set(Math.PI / 2, 0, t * 1.1);
  }
  if (matchWorld.towerStrobe) {
    matchWorld.towerStrobe.visible = Math.floor(t * 2.5) % 2 === 0;
  }
  if (renderer.shadowMap.enabled && matchWorld.sun && matchWorld.sun.target) {
    const sdx = player.x - lastShadowX;
    const sdz = player.z - lastShadowZ;
    if (sdx * sdx + sdz * sdz > 3.25) {
      lastShadowX = player.x;
      lastShadowZ = player.z;
      matchWorld.sun.target.position.set(player.x, 0, player.z);
      matchWorld.sun.position.set(player.x + 92, 118, player.z - 112);
      matchWorld.sun.target.updateMatrixWorld();
    }
  }
  const lodIntervalMs = graphicsQuality === "LOW" ? 160 : (graphicsQuality === "MEDIUM" ? 210 : 280);
  if (matchWorld.updateLod && (!window.__lbrLodAt || now - window.__lbrLodAt > lodIntervalMs)) {
    window.__lbrLodAt = now;
    matchWorld.updateLod(player.x, player.z);
  }
  if (matchWorld.airdrop && !matchWorld.airdrop.looted) {
    const ad = matchWorld.airdrop;
    if (!ad.landed) {
      ad.y -= 3.8 * dt;
      const dropFloor = matchWorld.physics
        ? matchWorld.physics.sampleFloor(ad.x, ad.y + 0.5, ad.z, 1.0, true).y + 0.95
        : ad.groundY;
      if (ad.y <= dropFloor) {
        ad.y = dropFloor;
        ad.landed = true;
        ad.chute.visible = false;
        spawnSparks(new THREE.Vector3(ad.x, ad.y, ad.z), 0xfacc15, 16, 11);
        soundEngine.playAirdropHorn();
        pushKillFeed("Airdrop pousou na ilha! Corra para coletar!", true);
      }
      ad.group.position.set(ad.x, ad.y, ad.z);
    }
    ad.beacon.material.opacity = 0.16 + Math.abs(Math.sin(t * 2.4)) * 0.22;
    if (player.phase === "GROUND" && Math.hypot(player.x - ad.x, player.z - ad.z) < 2.9) {
      ad.looted = true;
      ad.group.visible = false;
      player.hp = 100;
      player.shield = 100;
      player.reserve = Math.min(300, player.reserve + 90);
      player.grenades = Math.min(5, player.grenades + 2);
      player.glooWalls = Math.min(8, player.glooWalls + 2);
      player.medkits = Math.min(4, player.medkits + 1);
      soundEngine.playPickup();
      pushKillFeed("Airdrop! Vida, escudo, +2 gelos, +2 granadas e +1 kit!", true);
    }
  }

  // Animate sleek Solaris C-170 Valkyrie cargo jet across full 520m tropical island
  if (planeObj) {
    planeObj.props.forEach((p, idx) => { p.rotation.z += dt * (idx % 2 === 0 ? 34 : -34); });
    if (planeObj.rotors) {
      planeObj.rotors.forEach((r) => { r.obj.rotation[r.axis] += dt * r.speed; });
    }
    if (planeObj.strobes) {
      const navBlink = Math.floor(t * 3.5) % 4 === 0;
      const tailBlink = Math.floor(t * 5.0) % 5 === 0;
      planeObj.strobes.forEach((s, idx) => { s.visible = idx === 2 ? tailBlink : (idx < 2 ? true : navBlink); });
    }
    if (planeObj.afterburners) {
      planeObj.afterburners.forEach((cone, idx) => {
        const pulse = 0.86 + Math.sin(t * 26 + idx * 1.7) * 0.18;
        cone.scale.set(0.95 + Math.sin(t * 18 + idx) * 0.06, pulse, 0.95 + Math.cos(t * 18 + idx) * 0.06);
        if (cone.material) cone.material.opacity = 0.62 + pulse * 0.24;
      });
    }

    player.planeProgress += dt * 0.022;
    const travelDist = -265 + player.planeProgress * 530;
    const dirX = Math.sin(player.planeAngle);
    const dirZ = Math.cos(player.planeAngle);
    const rightX = Math.cos(player.planeAngle);
    const rightZ = -Math.sin(player.planeAngle);
    const px = dirX * travelDist;
    const pz = dirZ * travelDist;
    const hoverY = 108 + Math.sin(t * 1.35) * 0.85;
    planeObj.group.position.set(px, hoverY, pz);
    planeObj.group.rotation.y = player.planeAngle;
    planeObj.group.rotation.z = Math.sin(t * 0.9) * 0.032;
    planeObj.group.rotation.x = Math.cos(t * 1.1) * 0.015;
    planeObj.group.visible = player.planeProgress <= 1.28;

    if (player.phase === "PLANE") {
      player.x = px;
      player.y = hoverY - 2;
      player.z = pz;
      if (player.planeProgress >= 0.86) {
        ejectFromPlane();
      }
      // Dramatic rear-quarter elevated chase camera framing jet + open glowing drop ramp + Solaris Island below
      const camBack = 36;
      const camSide = 14 + Math.sin(t * 0.35) * 2.5;
      _camTarget.set(px - dirX * camBack + rightX * camSide, hoverY + 12, pz - dirZ * camBack + rightZ * camSide);
      camera.position.lerp(_camTarget, 0.12);
      camera.lookAt(px + dirX * 14, hoverY - 12, pz + dirZ * 14);
      lerpCameraFov(56, 0.08);
      matchRig.root.visible = false;
    }
  }

  // Track smooth yaw angular velocity for Free Fire flick-turn twist & backpack swing
  let dYaw = player.yaw - player.prevYaw;
  while (dYaw > Math.PI) dYaw -= Math.PI * 2;
  while (dYaw < -Math.PI) dYaw += Math.PI * 2;
  player.prevYaw = player.yaw;
  player.yawVel = THREE.MathUtils.lerp(player.yawVel, dYaw / Math.max(0.008, dt), Math.min(1, dt * 16));

  // Realistic Skydiving (FREEFALL) -> Parachute inflation, pendulum sway, wind drift & flare physics
  if (player.phase === "DROPPING") {
    matchRig.root.visible = true;
    const fwdX = -Math.sin(player.yaw);
    const fwdZ = -Math.cos(player.yaw);
    const rightX = Math.cos(player.yaw);
    const rightZ = -Math.sin(player.yaw);
    const diveInput = THREE.MathUtils.clamp(-player.joyY, -1, 1);
    const strafeInput = THREE.MathUtils.clamp(player.joyX, -1, 1);
    const diving = diveInput > 0.35;
    const flaring = diveInput < -0.25;

    const floorDrop = matchWorld.physics
      ? matchWorld.physics.sampleFloor(player.x, player.y, player.z, 1.0, true)
      : { y: sampleTerrainHeight(player.x, player.z) };
    const groundY = floorDrop.y;
    const alt = Math.max(0, player.y - groundY);
    player.altitudeM = alt;

    // Auto-deploy safety parachute at 42m altitude if player didn't open manually
    if (player.dropStage === "FREEFALL" && alt <= 42) {
      deployParachute();
    }

    const isChute = player.dropStage === "PARACHUTE";
    const prevVx = player.vx;
    const prevVz = player.vz;

    if (!isChute) {
      // Belly-to-earth FREEFALL physics
      const steerSpeed = diving ? 23.0 : (flaring ? 13.5 : 18.0);
      const targetVx = (fwdX * diveInput + rightX * strafeInput) * steerSpeed + player.windX * 0.45;
      const targetVz = (fwdZ * diveInput + rightZ * strafeInput) * steerSpeed + player.windZ * 0.45;
      player.vx = THREE.MathUtils.lerp(player.vx, targetVx, Math.min(1, dt * 4.2));
      player.vz = THREE.MathUtils.lerp(player.vz, targetVz, Math.min(1, dt * 4.2));
      const termFall = diving ? -34.0 : (flaring ? -15.5 : -22.5);
      player.vy = Math.max(termFall, player.vy - 22.0 * dt);
      if (player.vy < termFall) player.vy = THREE.MathUtils.lerp(player.vy, termFall, Math.min(1, dt * 5.0));
      if (typeof matchRig.setChuteDeploy === "function") matchRig.setChuteDeploy(0, 0, 0);
    } else {
      // Ram-air canopy spring inflation (overshoots slightly then settles at 1.0)
      const infForce = (1.0 - player.chuteDeploy) * 34.0 - player.chuteDeployVel * 5.8;
      player.chuteDeployVel += infForce * dt;
      player.chuteDeploy = THREE.MathUtils.clamp(player.chuteDeploy + player.chuteDeployVel * dt, 0.05, 1.15);

      const canopyDrag = THREE.MathUtils.clamp(player.chuteDeploy, 0.15, 1.0);
      const steerSpeed = diving ? 15.5 : (flaring ? 7.8 : 11.6);
      const gust = Math.sin(t * 0.85) * 0.7;
      const targetVx = (fwdX * diveInput + rightX * strafeInput) * steerSpeed + player.windX + gust * 0.4;
      const targetVz = (fwdZ * diveInput + rightZ * strafeInput) * steerSpeed + player.windZ - gust * 0.3;
      player.vx = THREE.MathUtils.lerp(player.vx, targetVx, Math.min(1, dt * 3.4));
      player.vz = THREE.MathUtils.lerp(player.vz, targetVz, Math.min(1, dt * 3.4));

      const targetFall = THREE.MathUtils.lerp(-20.0, diving ? -10.2 : (flaring ? -4.3 : -6.6), canopyDrag);
      player.vy = THREE.MathUtils.lerp(player.vy, targetFall, Math.min(1, dt * 4.4));

      // Damped harmonic pendulum sway driven by steering acceleration & light breeze (clamped tidy!)
      const ax = (player.vx - prevVx) / Math.max(0.016, dt);
      const az = (player.vz - prevVz) / Math.max(0.016, dt);
      const localAx = ax * rightX + az * rightZ;
      const localAz = ax * fwdX + az * fwdZ;
      const targetTiltX = THREE.MathUtils.clamp(diveInput * 0.14 - localAz * 0.010, -0.18, 0.20) + Math.sin(t * 1.8) * 0.025;
      const targetTiltZ = THREE.MathUtils.clamp(-strafeInput * 0.16 - localAx * 0.010, -0.18, 0.18) + Math.cos(t * 1.4) * 0.025;
      player.chuteSwayVelX += ((targetTiltX - player.chuteSwayX) * 28.0 - player.chuteSwayVelX * 6.0) * dt;
      player.chuteSwayVelZ += ((targetTiltZ - player.chuteSwayZ) * 28.0 - player.chuteSwayVelZ * 6.0) * dt;
      player.chuteSwayX += player.chuteSwayVelX * dt;
      player.chuteSwayZ += player.chuteSwayVelZ * dt;

      if (typeof matchRig.setChuteDeploy === "function") {
        matchRig.setChuteDeploy(player.chuteDeploy, player.chuteSwayX, player.chuteSwayZ);
      }
    }

    player.x = THREE.MathUtils.clamp(player.x + player.vx * dt, -245, 245);
    player.z = THREE.MathUtils.clamp(player.z + player.vz * dt, -245, 245);
    player.y += player.vy * dt;

    if (player.y <= groundY + 0.05) {
      player.y = groundY;
      player.phase = "GROUND";
      player.dropStage = "PARACHUTE";
      player.altitudeM = 0;
      player.chuteDeploy = 0;
      player.chuteDeployVel = 0;
      player.vy = 0;
      player.onGround = true;
      player.wasOnGround = true;
      player.camDrop = 0.28;
      if (typeof matchRig.setChuteDeploy === "function") matchRig.setChuteDeploy(0, 0, 0);
      matchRig.kickLand(isChute ? 1.05 : 1.4);
      soundEngine.setWindAmbience(0);
      soundEngine.playLand(isChute ? 0.85 : 1.0);
      spawnSparks(new THREE.Vector3(player.x, player.y + 0.1, player.z), 0xd4b685, 14, 7);
    }

    matchRig.root.position.set(player.x, player.y, player.z);
    matchRig.root.rotation.y = player.yaw + Math.PI;
    matchRig.updateAnim(dt);
    matchRig.poseMatch(
      t, Math.hypot(player.vx, player.vz), false, false, 0, true, dt,
      strafeInput, diveInput, player.yawVel, player.vy, false, false, false, 0,
      isChute ? "PARACHUTE" : "FREEFALL"
    );

    const dropFov = isChute ? (diving ? 60 : 56) : (diving ? 72 : 65);
    lerpCameraFov(dropFov, 0.1);
    const camBack = isChute ? 11.4 : 9.4;
    const camUp = isChute ? 4.8 : 7.8;
    const lookY = isChute ? 2.9 : 0.9;
    _camTarget.set(
      player.x - fwdX * camBack,
      player.y + camUp,
      player.z - fwdZ * camBack
    );
    camera.position.lerp(_camTarget, 0.11);
    camera.lookAt(player.x, player.y + lookY, player.z);
  }

  // Ground combat exploration — Real swept wall-sliding, roof/floor raycasting & Free Fire feel!
  if (player.phase === "GROUND") {
    matchRig.root.visible = true;
    const fwdX = -Math.sin(player.yaw);
    const fwdZ = -Math.cos(player.yaw);
    const rightX = Math.cos(player.yaw);
    const rightZ = -Math.sin(player.yaw);

    const effectiveJoyY = player.sprintLocked ? -1.0 : player.joyY;
    const inputLen = Math.min(1, Math.hypot(player.joyX, effectiveJoyY));
    const running = inputLen > 0.72 && !player.crouching && !player.proning && !player.aiming;
    const maxSpeed = player.proning ? 3.1 : (player.crouching ? 5.2 : (player.aiming ? 6.5 : (running ? 11.8 : 9.4)));

    let wishX = fwdX * (-effectiveJoyY) + rightX * player.joyX;
    let wishZ = fwdZ * (-effectiveJoyY) + rightZ * player.joyX;
    const wishMag = Math.hypot(wishX, wishZ);
    if (wishMag > 1) {
      wishX /= wishMag;
      wishZ /= wishMag;
    }

    // Crisp Free Fire acceleration + snappy stopping friction + responsive air control
    const accel = player.onGround ? 58.0 : 22.0;
    const drag = player.onGround ? (wishMag > 0.05 ? 6.8 : 13.5) : 1.4;
    if (wishMag > 0.05) {
      const targetVx = wishX * maxSpeed;
      const targetVz = wishZ * maxSpeed;
      player.vx = THREE.MathUtils.lerp(player.vx, targetVx, Math.min(1, (accel / maxSpeed) * dt));
      player.vz = THREE.MathUtils.lerp(player.vz, targetVz, Math.min(1, (accel / maxSpeed) * dt));
    } else {
      const damp = Math.max(0, 1 - drag * dt);
      player.vx *= damp;
      player.vz *= damp;
      if (Math.hypot(player.vx, player.vz) < 0.08) {
        player.vx = 0;
        player.vz = 0;
      }
    }

    // Real anti-tunneling swept collision against ALL walls, buildings, rocks, trees, Mill & Circuit!
    if (matchWorld.physics) {
      const bodyH = player.proning ? 0.72 : (player.crouching ? 1.22 : 1.76);
      const moved = matchWorld.physics.moveHorizontalSwept(
        player.x, player.y, player.z, player.vx, player.vz, dt, 0.50, bodyH, 0.88, true
      );
      player.x = moved.x;
      player.z = moved.z;
      player.vx = moved.vx;
      player.vz = moved.vz;
    } else {
      player.x = THREE.MathUtils.clamp(player.x + player.vx * dt, -245, 245);
      player.z = THREE.MathUtils.clamp(player.z + player.vz * dt, -245, 245);
    }

    const speedMag = Math.hypot(player.vx, player.vz);
    // Real floor/stair/roof/deck raycasting so you walk solidly on EVERYTHING!
    const floorInfo = matchWorld.physics
      ? matchWorld.physics.sampleFloor(player.x, player.y, player.z, 0.92, true)
      : { y: Math.max(-0.2, sampleTerrainHeight(player.x, player.z)) };
    const groundY = floorInfo.y;

    player.vy -= 24.8 * dt; // Athletic Free Fire gravity arc
    player.y += player.vy * dt;
    player.wasOnGround = player.onGround;
    if (player.y <= groundY) {
      if (!player.wasOnGround && player.vy < -4.5) {
        const impact = Math.min(1.35, Math.abs(player.vy) / 13.5);
        player.camDrop = Math.min(0.28, impact * 0.16);
        matchRig.kickLand(impact);
        soundEngine.playLand(impact);
        spawnSparks(new THREE.Vector3(player.x, groundY + 0.1, player.z), 0xd4b685, 8, 5.5);
      }
      player.y = groundY;
      player.vy = 0;
      player.onGround = true;
      player.coyoteTimer = 0.13;
    } else {
      player.onGround = false;
      player.coyoteTimer = Math.max(0, player.coyoteTimer - dt);
    }

    // Execute buffered jump instantaneously upon landing or during coyote time
    if (player.jumpBufferTimer > 0) {
      player.jumpBufferTimer = Math.max(0, player.jumpBufferTimer - dt);
      if (player.coyoteTimer > 0) {
        player.vy = 10.6;
        player.onGround = false;
        player.coyoteTimer = 0;
        player.jumpBufferTimer = 0;
        player.crouching = false;
        player.proning = false;
        matchRig.kickJump();
        soundEngine.playJump();
        spawnSparks(new THREE.Vector3(player.x, groundY + 0.08, player.z), 0xd4b685, 5, 4);
      }
    }

    if (speedMag > 2.0 && player.onGround) {
      soundEngine.playStep(player.crouching, running);
      if (running) {
        player.stepDustTimer -= dt;
        if (player.stepDustTimer <= 0) {
          player.stepDustTimer = 0.22;
          spawnSparks(new THREE.Vector3(player.x - fwdX * 0.25, groundY + 0.08, player.z - fwdZ * 0.25), 0xd6c39c, 2, 2.2);
        }
      }
    }

    // Reload timer
    if (player.reloading) {
      player.reloadTimer -= dt;
      if (player.reloadTimer <= 0) {
        const stats = WEAPON_STATS[selectedWeaponId] || WEAPON_STATS.ar_valkyrie;
        const need = stats.mag - player.ammo;
        const take = Math.min(need, player.reserve);
        player.ammo += take;
        player.reserve -= take;
        player.reloading = false;
      }
    }

    if (player.firing) {
      fireWeapon();
    }

    player.recoil = Math.max(0, player.recoil - dt * 5.8);
    player.camShake = Math.max(0, player.camShake - dt * 1.4);
    muzzleLight.intensity = Math.max(0, muzzleLight.intensity - dt * 36);

    // Quick medkit healing timer
    if (player.healing) {
      player.healTimer -= dt;
      if (Math.random() < 0.25) {
        spawnSparks(new THREE.Vector3(player.x + (Math.random() - 0.5) * 0.7, player.y + 0.5, player.z + (Math.random() - 0.5) * 0.7), 0x10b981, 1, 2.5);
      }
      if (player.healTimer <= 0) {
        player.healing = false;
        player.medkits = Math.max(0, player.medkits - 1);
        player.hp = Math.min(100, player.hp + 55);
        player.shield = Math.min(100, player.shield + 35);
        soundEngine.playHeal();
        pushKillFeed("Kit médico usado! +55 HP / +35 Escudo", false);
      }
    }

    if (player.muzzleOffAt && now >= player.muzzleOffAt) {
      if (matchRig && matchRig.muzzle) matchRig.muzzle.visible = false;
      player.muzzleOffAt = 0;
    }

    // Loot pickups (distance-cull animation to 45m so ~95 items don't burn mobile CPU!)
    if (matchWorld.lootItems) {
      const lootArr = matchWorld.lootItems;
      const px = player.x;
      const pz = player.z;
      for (let i = 0; i < lootArr.length; i++) {
        const l = lootArr[i];
        if (!l.active) continue;
        const dx = px - l.x;
        const dz = pz - l.z;
        const dSq = dx * dx + dz * dz;
        if (dSq < 45 * 45) {
          if (l.floatObj) {
            l.floatObj.rotation.y += dt * 1.9;
            l.floatObj.position.y = (l.baseFloatY || 0.55) + Math.sin(t * 2.5 + (l.phase || 0)) * 0.10;
          } else {
            l.mesh.rotation.y += dt * 1.6;
          }
          if (dSq < 2.5 * 2.5) {
            applyLootItem(l);
          }
        }
      }
    }

    // Safe zone phase countdown & shrink cycle
    player.zonePhaseTimer -= dt;
    if (player.zonePhaseTimer <= 0) {
      if (!player.zoneShrinking) {
        player.zoneShrinking = true;
        player.zonePhaseTimer = 30;
        pushKillFeed(`A zona segura (Fase ${player.zonePhase}) começou a diminuir!`, true);
      } else {
        player.zoneShrinking = false;
        player.zonePhase = Math.min(5, player.zonePhase + 1);
        player.zonePhaseTimer = 35;
      }
    }
    if (player.zoneShrinking && player.zoneRadius > 14) {
      player.zoneRadius = Math.max(14, player.zoneRadius - dt * 1.55);
    }
    const distZone = Math.hypot(player.x - player.zoneCenterX, player.z - player.zoneCenterZ);
    if (distZone > player.zoneRadius && !player.matchEnded) {
      player.hp = Math.max(0, player.hp - dt * 4.5);
      hitFlash.style.opacity = "0.55";
      soundEngine.playZoneWarning();
      if (player.hp <= 0) {
        player.phase = "ELIMINATED";
        player.matchEnded = true;
        matchRig.setDead(true);
        soundEngine.playDefeat();
        callAndroid("onMatchEnded", false, player.kills);
      }
    } else if (player.camShake < 0.02) {
      hitFlash.style.opacity = "0";
    }

    // Update character rig & over-the-shoulder Free Fire tactical camera
    matchRig.root.position.set(player.x, player.y, player.z);
    matchRig.root.rotation.y = player.yaw + Math.PI;
    matchRig.updateAnim(dt);
    matchRig.poseMatch(
      t, speedMag, player.crouching, player.aiming, player.recoil,
      false, dt, player.joyX, -effectiveJoyY, player.yawVel, player.vy, player.onGround,
      player.proning, player.reloading, player.pitch
    );

    // Tight over-the-shoulder TPS camera respecting standing, crouch & prone
    const camBackDist = player.aiming ? 2.05 : (running ? 4.10 : (player.proning ? 3.2 : 3.72));
    const camSide = player.aiming ? 0.78 : 0.62;
    const targetCamHeight = player.proning ? 0.80 : (player.crouching ? 1.26 : (player.aiming ? 1.62 : 1.78));
    player.camHeightCur = THREE.MathUtils.lerp(player.camHeightCur, targetCamHeight, Math.min(1, dt * 11));
    player.camDrop = THREE.MathUtils.lerp(player.camDrop, 0, Math.min(1, dt * 10));

    const isSniper = selectedWeaponId === "sniper_apex" || selectedWeaponId === "sniper_kar98k";
    const isDmr = selectedWeaponId === "dmr_solaris" || selectedWeaponId === "dmr_woodpecker";
    const targetFov = player.aiming ? (isSniper ? 22 : (isDmr ? 30 : 38)) : (running ? 65 : 58);
    lerpCameraFov(targetFov, 0.16);

    const shakeX = (Math.random() - 0.5) * player.camShake;
    const shakeY = (Math.random() - 0.5) * player.camShake;

    _shoulderAnchor.set(
      player.x + rightX * (camSide * 0.45),
      player.y + player.camHeightCur - player.camDrop - 0.15,
      player.z + rightZ * (camSide * 0.45)
    );
    _desiredEye.set(
      player.x - fwdX * camBackDist + rightX * camSide + shakeX,
      player.y + player.camHeightCur - player.camDrop - Math.sin(player.pitch) * camBackDist * 0.52 + shakeY,
      player.z - fwdZ * camBackDist + rightZ * camSide
    );

    // Real third-person camera anti-clipping (pulls forward cleanly when backing up against walls!)
    _camVec.subVectors(_desiredEye, _shoulderAnchor);
    const camDist = _camVec.length();
    if (matchWorld.physics && camDist > 0.2) {
      _camDir.copy(_camVec).divideScalar(camDist);
      const camHit = matchWorld.physics.raycastWorld(_shoulderAnchor, _camDir, camDist, true, true);
      if (camHit && camHit.distance < camDist) {
        const pull = Math.max(0.55, camHit.distance - 0.38);
        _desiredEye.copy(_shoulderAnchor).addScaledVector(_camDir, pull);
      }
    }
    const camGround = Math.max(-0.1, sampleTerrainHeight(_desiredEye.x, _desiredEye.z)) + 0.42;
    if (_desiredEye.y < camGround) _desiredEye.y = camGround;

    _lookTarget.set(
      player.x + fwdX * 18 + rightX * 0.30,
      player.y + (player.crouching ? 1.05 : 1.38) - player.camDrop * 0.5 + Math.sin(player.pitch) * 18,
      player.z + fwdZ * 18 + rightZ * 0.30
    );
    camera.position.lerp(_desiredEye, 0.36);
    camera.lookAt(_lookTarget);
    // Subtle athletic strafe camera roll
    const targetRoll = -player.joyX * (running ? 0.03 : 0.018);
    player.camRollCur = THREE.MathUtils.lerp(player.camRollCur, targetRoll, Math.min(1, dt * 10));
    camera.rotation.z += player.camRollCur;
  } else if (player.phase === "ELIMINATED") {
    matchRig.updateAnim(dt);
    matchRig.poseMatch(t, 0, false, false, 0, false, dt, 0, 0);
  }

  // Update zone dome visual
  matchWorld.zoneWall.position.set(player.zoneCenterX, 45, player.zoneCenterZ);
  matchWorld.zoneWall.scale.set(player.zoneRadius, 1, player.zoneRadius);
  matchWorld.zoneRing.position.set(player.zoneCenterX, 1.5, player.zoneCenterZ);
  matchWorld.zoneRing.scale.set(player.zoneRadius, player.zoneRadius, 1);

  // Update smart AI bots
  animFrameSeq = (animFrameSeq + 1) & 0x7fffffff;
  updateBots(dt, now, t);

  // Interpolate remote REAL players from Firestore
  remotePlayers.forEach((rp) => {
    const d = rp.data;
    _tmpVec1.set(d.posX || 0, d.posY || 0, d.posZ || 0);
    rp.rig.root.position.lerp(_tmpVec1, 0.2);
    rp.rig.root.rotation.y = (d.yaw || 0) + Math.PI;
    rp.hitBox.position.set(rp.rig.root.position.x, rp.rig.root.position.y + 1.0, rp.rig.root.position.z);
    const vis = d.phase !== "ELIMINATED" && d.phase !== "LOBBY";
    rp.rig.root.visible = vis;
    if (vis) {
      rp.rig.updateAnim(dt);
      rp.rig.poseMatch(t, 3, false, false, 0, d.phase === "DROPPING", dt, 0, 1);
    }
  });

  // Update bullet tracers & spark particles
  for (let i = tracers.length - 1; i >= 0; i--) {
    const tr = tracers[i];
    tr.life -= dt;
    const ratio = Math.max(0, tr.life / (tr.maxLife || 0.11));
    tr.mesh.material.opacity = ratio * 0.92;
    if (tr.life <= 0) {
      matchWorld.scene.remove(tr.mesh);
      tr.mesh.material.dispose();
      tracers.splice(i, 1);
    }
  }
  // Update thrown grenades with real 3D wall/roof/floor bounce physics!
  for (let i = grenades.length - 1; i >= 0; i--) {
    const g = grenades[i];
    g.fuse -= dt;
    _tmpVec1.set(g.x, g.y, g.z);
    g.vy -= 21 * dt;
    const nextX = g.x + g.vx * dt;
    const nextY = g.y + g.vy * dt;
    const nextZ = g.z + g.vz * dt;
    _tmpVec2.set(nextX - _tmpVec1.x, nextY - _tmpVec1.y, nextZ - _tmpVec1.z);
    const stepLen = _tmpVec2.length();

    let bouncedThisStep = false;
    if (matchWorld.physics && stepLen > 0.01) {
      _tmpVec3.copy(_tmpVec2).divideScalar(stepLen);
      const hit = matchWorld.physics.raycastWorld(_tmpVec1, _tmpVec3, stepLen + 0.16, true, true);
      if (hit) {
        g.x = hit.point.x + hit.normal.x * 0.2;
        g.y = hit.point.y + hit.normal.y * 0.2;
        g.z = hit.point.z + hit.normal.z * 0.2;
        _tmpVec4.set(g.vx, g.vy, g.vz);
        const vn = _tmpVec4.dot(hit.normal);
        _tmpVec4.addScaledVector(hit.normal, -2 * vn);
        _tmpVec4.multiplyScalar(0.48);
        g.vx = _tmpVec4.x;
        g.vy = _tmpVec4.y;
        g.vz = _tmpVec4.z;
        bouncedThisStep = true;
      }
    }

    if (!bouncedThisStep) {
      g.x = nextX;
      g.y = nextY;
      g.z = nextZ;
      const gy = sampleTerrainHeight(g.x, g.z) + 0.18;
      if (g.y <= gy) {
        g.y = gy;
        g.vy = -g.vy * 0.42;
        g.vx *= 0.65;
        g.vz *= 0.65;
        bouncedThisStep = true;
      }
    }
    if (bouncedThisStep && !g.bounced) {
      g.bounced = true;
      soundEngine.playLand(0.35);
    }

    g.mesh.position.set(g.x, g.y, g.z);
    g.mesh.rotation.x += dt * 8;
    if (g.mesh.userData && g.mesh.userData.isGlbGrenade) {
      if (g.pulseMat) g.pulseMat.opacity = Math.sin(t * 24) > 0 ? 0.95 : 0.15;
    } else if (g.mesh.material && g.mesh.material.emissiveIntensity !== undefined) {
      g.mesh.material.emissiveIntensity = Math.sin(t * 24) > 0 ? 1.8 : 0.25;
    }
    if (g.fuse <= 0) {
      matchWorld.scene.remove(g.mesh);
      if (g.pulseMat) {
        try { g.pulseMat.dispose(); } catch (_) {}
      } else if (g.mesh.material) {
        try { g.mesh.material.dispose(); } catch (_) {}
      }
      grenades.splice(i, 1);
      explodeAt(g.x, g.y, g.z);
    }
  }
  // Update explosion shockwave rings
  for (let i = shockwaves.length - 1; i >= 0; i--) {
    const sw = shockwaves[i];
    sw.life -= dt;
    const p = 1 - sw.life / sw.maxLife;
    sw.mesh.scale.setScalar(1 + p * 18);
    sw.mesh.material.opacity = Math.max(0, 0.85 * (1 - p));
    if (sw.life <= 0) {
      matchWorld.scene.remove(sw.mesh);
      sw.mesh.material.dispose();
      shockwaves.splice(i, 1);
    }
  }
  for (let i = particles.length - 1; i >= 0; i--) {
    const p = particles[i];
    p.life -= dt;
    if (p.isSmoke) {
      const drag = Math.max(0, 1 - dt * 3.4);
      p.vx *= drag;
      p.vz *= drag;
      p.vy += 0.9 * dt;
      p.mesh.position.x += p.vx * dt;
      p.mesh.position.y += p.vy * dt;
      p.mesh.position.z += p.vz * dt;
      const frac = 1 - Math.max(0, p.life) / p.maxLife;
      p.mesh.scale.setScalar(p.startScale + frac * 2.25);
      p.mesh.material.opacity = Math.max(0, p.baseOpacity * (1 - frac));
      if (p.life <= 0) {
        matchWorld.scene.remove(p.mesh);
        p.mesh.material.dispose();
        particles.splice(i, 1);
      }
      continue;
    }
    p.vy -= 14 * dt;
    p.mesh.position.x += p.vx * dt;
    p.mesh.position.y += p.vy * dt;
    p.mesh.position.z += p.vz * dt;
    const py = sampleTerrainHeight(p.mesh.position.x, p.mesh.position.z) + 0.06;
    if (p.mesh.position.y < py) {
      p.mesh.position.y = py;
      p.vy = -p.vy * 0.35;
      p.vx *= 0.7;
      p.vz *= 0.7;
    }
    p.mesh.scale.setScalar(Math.max(0.01, p.life * 2));
    if (p.life <= 0) {
      matchWorld.scene.remove(p.mesh);
      particles.splice(i, 1);
    }
  }

  if (now - lastLabelsMs > 50) {
    lastLabelsMs = now;
    updateLabels();
  }

  // Push HUD back to Compose ~5.5x/sec (reduces JSON + Compose recomposition pressure!)
  if (now - lastHudMs > 180) {
    lastHudMs = now;
    pushHud();
  }

  // Sync local transform to Firestore ~6x/sec in real multiplayer rooms
  if (!isTraining && now - lastSyncMs > 165) {
    lastSyncMs = now;
    callAndroid(
      "onLocalTransform",
      player.phase,
      player.x,
      player.y,
      player.z,
      player.yaw,
      Math.round(player.hp),
      player.ammo,
      player.kills,
      player.firedSinceSync
    );
    player.firedSinceSync = false;
  }

  if (!glLost) renderer.render(matchWorld.scene, camera);
}

// Reusable single-context offscreen thumbnail renderer for accurate Shop & Vault 3D card icons
const THUMB_W = 280;
const THUMB_H = 220;
let thumbTarget = null;
let thumbPixels = null;
let thumbCanvas = null;
let thumbCtx = null;
const thumbCam = new THREE.PerspectiveCamera(40, THUMB_W / THUMB_H, 0.1, 40);
// Fast linear-to-sRGB LUT so WebGLRenderTarget captures match the exact vivid brightness of the live showroom!
const LINEAR_TO_SRGB = new Uint8Array(256);
for (let i = 0; i < 256; i++) {
  const lin = i / 255;
  const srgb = lin <= 0.0031308 ? lin * 12.92 : 1.055 * Math.pow(lin, 1 / 2.4) - 0.055;
  LINEAR_TO_SRGB[i] = Math.min(255, Math.max(0, Math.round(srgb * 255)));
}
let thumbTimers = [];
let activeThumbKey = "";
const capturedThumbKeys = new Set();

function ensureThumbResources() {
  if (isSoftwareGl || thumbTarget) return;
  thumbTarget = new THREE.WebGLRenderTarget(THUMB_W, THUMB_H, {
    minFilter: THREE.LinearFilter,
    magFilter: THREE.LinearFilter,
    format: THREE.RGBAFormat,
  });
  thumbPixels = new Uint8Array(THUMB_W * THUMB_H * 4);
  thumbCanvas = document.createElement("canvas");
  thumbCanvas.width = THUMB_W;
  thumbCanvas.height = THUMB_H;
  thumbCtx = thumbCanvas.getContext("2d");
}

function captureLobbyThumb(key, kind, explicitModelId = "") {
  if (isSoftwareGl || !key || glLost || mode !== "LOBBY" || !lobbyWorld) return;
  ensureThumbResources();
  if (!thumbTarget || !thumbCtx || !thumbPixels) return;
  const prevTarget = renderer.getRenderTarget();
  const prevRigRotY = lobbyRig.root.rotation.y;
  const prevWepPos = lobbyWorld.weaponShowcase ? lobbyWorld.weaponShowcase.position.clone() : null;
  const prevWepRotY = lobbyWorld.weaponShowcase ? lobbyWorld.weaponShowcase.rotation.y : 0;
  const prevItemPos = lobbyWorld.itemShowcase ? lobbyWorld.itemShowcase.position.clone() : null;
  const prevItemRotY = lobbyWorld.itemShowcase ? lobbyWorld.itemShowcase.rotation.y : 0;
  const prevPetVis = lobbyPet.root.visible;

  try {
    lobbyPet.root.visible = false;
    if (kind === "WEAPON" && lobbyWorld.weaponShowcase) {
      lobbyRig.root.visible = false;
      lobbyWorld.weaponShowcase.visible = true;
      if (lobbyWorld.itemShowcase) lobbyWorld.itemShowcase.visible = false;
      lobbyWorld.weaponShowcase.position.set(0, 1.42, 0);
      lobbyWorld.weaponShowcase.rotation.y = 0.08;
      thumbCam.fov = 40;
      thumbCam.updateProjectionMatrix();
      thumbCam.position.set(0.05, 1.46, 3.35);
      thumbCam.lookAt(0, 1.42, 0);
    } else if ((kind === "ITEM" || kind === "GLOO") && lobbyWorld.itemShowcase) {
      lobbyRig.root.visible = false;
      lobbyWorld.weaponShowcase.visible = false;
      lobbyWorld.itemShowcase.visible = true;
      lobbyWorld.itemShowcase.position.x = 0;
      lobbyWorld.itemShowcase.rotation.y = 0.14;
      const activeId = explicitModelId || shopPreviewModelId || vaultPreviewModelId || "";
      const isGloo = kind === "GLOO" || activeId.startsWith("gloo_wall_");
      const isCar = activeId === "opala_coupe";
      const isPet = activeId === "chicken_pet";
      const isGunGlb = activeId === "awm_cube" || activeId === "p90_cat_attacc" || activeId === "mac10_cat_attacc" || activeId === "tactical_rifle" || activeId === "woodpecker" || activeId === "m1887" || activeId === "stoner_lmg" || activeId === "sci_fi_gun" || activeId === "qbz95" || activeId === "as3" || activeId === "ef88_austeyr" || activeId === "fn_arka" || activeId === "msmc" || activeId === "sak21" || activeId === "sks_sage" || activeId === "kar98k" || activeId === "gun_mk20" || activeId === "m16a4" || activeId === "apc308" || activeId === "l118a1" || activeId === "vhsd" || activeId === "stg940" || activeId === "sks_bullpup" || activeId === "qbz192" || activeId === "lee_metford" || activeId === "barrett_mrad" || activeId === "hera_h6" || activeId === "sommer_gr" || activeId === "ruger_lc" || activeId === "katana_cobra";
      thumbCam.fov = isCar ? 38 : (isPet ? 36 : (isGunGlb ? 35 : 38));
      thumbCam.updateProjectionMatrix();
      if (isGloo) {
        thumbCam.position.set(0.18, 1.25, 3.65);
        thumbCam.lookAt(0, 1.0, 0);
      } else if (isCar) {
        lobbyWorld.itemShowcase.rotation.y = 0.12;
        thumbCam.position.set(0.24, 1.15, 3.38);
        thumbCam.lookAt(0, 0.56, 0);
      } else if (isPet) {
        lobbyWorld.itemShowcase.rotation.y = 0.08;
        thumbCam.position.set(0.14, 0.96, 2.45);
        thumbCam.lookAt(0, 0.72, 0);
      } else if (isGunGlb) {
        lobbyWorld.itemShowcase.rotation.y = 0.06;
        thumbCam.position.set(0.04, 1.26, 2.55);
        thumbCam.lookAt(0, 1.24, 0);
      } else {
        thumbCam.position.set(0.15, 1.15, 2.45);
        thumbCam.lookAt(0, 0.9, 0);
      }
    } else if (kind === "PARACHUTE") {
      lobbyRig.root.visible = true;
      lobbyWorld.weaponShowcase.visible = false;
      if (lobbyWorld.itemShowcase) lobbyWorld.itemShowcase.visible = false;
      lobbyRig.root.rotation.y = 0.22;
      thumbCam.fov = 46;
      thumbCam.updateProjectionMatrix();
      thumbCam.position.set(0.25, 2.65, 6.85);
      thumbCam.lookAt(0, 2.35, 0);
    } else if (kind === "BACKPACK") {
      lobbyRig.root.visible = true;
      lobbyWorld.weaponShowcase.visible = false;
      if (lobbyWorld.itemShowcase) lobbyWorld.itemShowcase.visible = false;
      lobbyRig.root.rotation.y = Math.PI - 0.36;
      thumbCam.fov = 38;
      thumbCam.updateProjectionMatrix();
      thumbCam.position.set(0.0, 1.16, 2.15);
      thumbCam.lookAt(0, 1.08, 0);
    } else {
      lobbyRig.root.visible = true;
      lobbyWorld.weaponShowcase.visible = false;
      if (lobbyWorld.itemShowcase) lobbyWorld.itemShowcase.visible = false;
      lobbyRig.root.rotation.y = 0.22;
      thumbCam.fov = 38;
      thumbCam.updateProjectionMatrix();
      thumbCam.position.set(0.0, 1.14, 2.55);
      thumbCam.lookAt(0, 0.98, 0);
    }

    renderer.setRenderTarget(thumbTarget);
    renderer.clear();
    renderer.render(lobbyWorld.scene, thumbCam);
    renderer.readRenderTargetPixels(thumbTarget, 0, 0, THUMB_W, THUMB_H, thumbPixels);

    const imgData = thumbCtx.createImageData(THUMB_W, THUMB_H);
    const dst = imgData.data;
    for (let y = 0; y < THUMB_H; y++) {
      const srcRow = (THUMB_H - 1 - y) * THUMB_W * 4;
      const dstRow = y * THUMB_W * 4;
      for (let x = 0; x < THUMB_W * 4; x += 4) {
        dst[dstRow + x] = LINEAR_TO_SRGB[thumbPixels[srcRow + x]];
        dst[dstRow + x + 1] = LINEAR_TO_SRGB[thumbPixels[srcRow + x + 1]];
        dst[dstRow + x + 2] = LINEAR_TO_SRGB[thumbPixels[srcRow + x + 2]];
        dst[dstRow + x + 3] = 255;
      }
    }
    thumbCtx.putImageData(imgData, 0, 0);
    const url = thumbCanvas.toDataURL("image/png");
    if (url && url.length > 200) {
      capturedThumbKeys.add(key);
      callAndroid("onThumbnailReady", key, url);
    }
  } catch (_) {
    // Ignore transient GL readback errors safely
  } finally {
    renderer.setRenderTarget(prevTarget);
    lobbyRig.root.rotation.y = prevRigRotY;
    lobbyPet.root.visible = prevPetVis;
    if (lobbyWorld.weaponShowcase && prevWepPos) {
      lobbyWorld.weaponShowcase.position.copy(prevWepPos);
      lobbyWorld.weaponShowcase.rotation.y = prevWepRotY;
    }
    if (lobbyWorld.itemShowcase && prevItemPos) {
      lobbyWorld.itemShowcase.position.copy(prevItemPos);
      lobbyWorld.itemShowcase.rotation.y = prevItemRotY;
    }
  }
}

function scheduleThumbCapture(key, kind, forceRefresh = false, explicitModelId = "") {
  if (isSoftwareGl || !key) return;
  if (!forceRefresh && capturedThumbKeys.has(key)) return;
  thumbTimers.forEach((id) => clearTimeout(id));
  thumbTimers = [];
  activeThumbKey = key;
  // Crisp fast pass + follow-up pass once async GLB models finish decoding
  thumbTimers.push(setTimeout(() => {
    if (activeThumbKey === key) captureLobbyThumb(key, kind, explicitModelId);
  }, 240));
  thumbTimers.push(setTimeout(() => {
    if (activeThumbKey === key) captureLobbyThumb(key, kind, explicitModelId);
  }, 950));
}

// Public API invoked from Android Compose WebView bridge
window.LBR = {
  setGraphicsQuality(tier) {
    applyGraphicsQuality(tier);
  },
  setLobbyState(charId, weaponId, skinId, subMode, vol, muted, sens, gfxTier) {
    if (gfxTier && gfxTier !== graphicsQuality) {
      applyGraphicsQuality(gfxTier);
    }
    selectedCharId = charId || selectedCharId;
    selectedWeaponId = weaponId || selectedWeaponId;
    selectedSkinId = skinId || selectedSkinId;
    lobbySubMode = subMode || "LOBBY";
    sensitivity = sens || 1.0;
    soundEngine.setVolume(vol ?? 0.85, !!muted);
    if (lobbySubMode !== "SHOP" && lobbySubMode !== "INVENTORY") {
      shopPreviewType = "CHARACTER";
      vaultPreviewType = "CHARACTER";
      vaultPreviewModelId = "";
      if (typeof lobbyRig.setChutePreview === "function") lobbyRig.setChutePreview(false);
      lobbyRig.setCharacter(selectedCharId);
      syncLobbyWeaponDisplay();
      if (savedVaultLoadout && typeof lobbyRig.setFashionStyle === "function") {
        lobbyRig.setFashionStyle(savedVaultLoadout);
      }
      if (typeof lobbyWorld.setShowcaseWeapon === "function") {
        const showSkin = lobbySubMode === "ARSENAL" ? getSkinForWeapon(selectedWeaponId) : selectedSkinId;
        lobbyWorld.setShowcaseWeapon(selectedWeaponId, showSkin);
      }
    }
    if (mode !== "LOBBY") enterLobby();
  },
  setLobbyWeapon(weaponId) {
    lobbyWeaponId = typeof weaponId === "string" ? weaponId.trim() : "";
    syncLobbyWeaponDisplay();
  },
  previewShowcaseWeapon(weaponId, skinId) {
    const wId = weaponId || selectedWeaponId || "ar_valkyrie";
    const sId = skinId || getSkinForWeapon(wId);
    if (typeof lobbyWorld.setShowcaseWeapon === "function") {
      lobbyWorld.setShowcaseWeapon(wId, sId);
    }
    lobbyYaw = 0.06;
    lobbyYawVel = 0;
  },
  setWeaponSkins(json) {
    try {
      const parsed = typeof json === "string" ? JSON.parse(json) : json;
      if (parsed && typeof parsed === "object") {
        weaponSkinsMap = { ...parsed };
      }
    } catch (_) {}
    if (mode === "LOBBY") syncLobbyWeaponDisplay();
    if (mode === "MATCH" && matchRig && typeof matchRig.setWeaponSkin === "function") {
      matchRig.setWeaponSkin(getSkinForWeapon(selectedWeaponId));
    }
  },
  previewShopItem(json) {
    let p = null;
    try { p = typeof json === "string" ? JSON.parse(json) : json; } catch (_) { return; }
    if (!p) return;
    if (typeof lobbyRig.setChutePreview === "function") lobbyRig.setChutePreview(false);
    shopPreviewType = p.previewType || "CHARACTER";
    shopPreviewCharId = p.charId || selectedCharId;
    shopPreviewWeaponId = p.weaponId || selectedWeaponId;
    shopPreviewSkinId = p.skinId || selectedSkinId;
    shopPreviewModelId = p.modelId || "";
    shopPreviewVariantId = p.variantId || "";
    shopPreviewFashion = p.fashionStyle || null;

    if (shopPreviewType === "WEAPON") {
      if (typeof lobbyWorld.setShowcaseWeapon === "function") {
        lobbyWorld.setShowcaseWeapon(shopPreviewWeaponId, shopPreviewSkinId);
      }
    } else if (shopPreviewType === "ITEM") {
      if (typeof lobbyWorld.setPreviewItem === "function") {
        const capKey = p.thumbKey || "";
        const capModel = shopPreviewModelId;
        lobbyWorld.setPreviewItem("ITEM", capModel, shopPreviewVariantId, () => {
          if (capKey && activeThumbKey === capKey) {
            setTimeout(() => {
              if (activeThumbKey === capKey) captureLobbyThumb(capKey, "ITEM", capModel);
            }, 90);
          }
        });
      }
    } else if (shopPreviewType === "FASHION") {
      if (typeof lobbyRig.stopEmote === "function") lobbyRig.stopEmote();
      lobbyRig.setCharacter(shopPreviewCharId || selectedCharId);
      if (typeof lobbyRig.setFashionStyle === "function" && shopPreviewFashion) {
        lobbyRig.setFashionStyle(shopPreviewFashion);
      }
      if (typeof lobbyRig.setWeapon === "function") {
        lobbyRig.setWeapon(selectedWeaponId);
      }
      lobbyRig.setWeaponSkin(selectedSkinId);
    } else {
      if (typeof lobbyRig.stopEmote === "function") lobbyRig.stopEmote();
      lobbyRig.setCharacter(shopPreviewCharId);
      if (savedVaultLoadout && savedVaultLoadout.backpackId && typeof lobbyRig.setBackpackStyle === "function") {
        lobbyRig.setBackpackStyle(savedVaultLoadout.backpackId);
      }
      if (typeof lobbyRig.setWeapon === "function") {
        lobbyRig.setWeapon(selectedWeaponId);
      }
      lobbyRig.setWeaponSkin(shopPreviewSkinId);
    }
    lobbyYaw = 0.28;
    lobbyYawVel = 0;
    if (p.thumbKey) {
      scheduleThumbCapture(p.thumbKey, shopPreviewType, false, shopPreviewModelId);
    }
  },
  previewVaultItem(json) {
    let p = null;
    try { p = typeof json === "string" ? JSON.parse(json) : json; } catch (_) { return; }
    if (!p) return;
    vaultPreviewType = p.previewType || "CHARACTER";
    vaultPreviewModelId = p.modelId || "";
    const showChute = vaultPreviewType === "PARACHUTE";
    if (typeof lobbyRig.setChutePreview === "function") {
      lobbyRig.setChutePreview(showChute, p.chuteHex || null, p.chuteAccentHex || null, p.chuteId || "");
    }
    if (vaultPreviewType === "WEAPON") {
      if (typeof lobbyWorld.setShowcaseWeapon === "function") {
        lobbyWorld.setShowcaseWeapon(p.weaponId || selectedWeaponId, p.skinId || selectedSkinId);
      }
      lobbyYaw = 0.08;
      lobbyYawVel = 0;
      if (p.thumbKey) scheduleThumbCapture(p.thumbKey, "WEAPON");
      return;
    }
    if (vaultPreviewType === "GLOO") {
      if (typeof lobbyWorld.setPreviewItem === "function") {
        lobbyWorld.setPreviewItem("ITEM", vaultPreviewModelId);
      }
      lobbyYaw = 0.22;
      lobbyYawVel = 0;
      if (p.thumbKey) scheduleThumbCapture(p.thumbKey, "GLOO");
      return;
    }
    if (vaultPreviewType !== "EMOTE" && typeof lobbyRig.stopEmote === "function") {
      lobbyRig.stopEmote();
    }
    if (vaultPreviewType === "CHARACTER") {
      lobbyRig.setCharacter(p.charId || selectedCharId);
      if (typeof lobbyRig.setFashionStyle === "function" && p.fashionStyle) {
        lobbyRig.setFashionStyle(p.fashionStyle);
      }
      lobbyYaw = 0.16;
    } else if (vaultPreviewType === "BACKPACK") {
      lobbyRig.setCharacter(selectedCharId);
      if (typeof lobbyRig.setFashionStyle === "function" && p.fashionStyle) {
        lobbyRig.setFashionStyle(p.fashionStyle);
      }
      // Smoothly turn operator to show their back so the backpack is immediately visible!
      lobbyYaw = Math.PI - 0.34;
    } else if (vaultPreviewType === "EMOTE") {
      lobbyRig.setCharacter(p.charId || selectedCharId);
      if (savedVaultLoadout && typeof lobbyRig.setFashionStyle === "function") {
        lobbyRig.setFashionStyle(savedVaultLoadout);
      }
      if (typeof lobbyRig.playEmote === "function") {
        lobbyRig.playEmote(p.emoteId || "emote_provocar", 0);
      }
      lobbyYaw = 0.12;
    } else if (vaultPreviewType === "PARACHUTE") {
      lobbyRig.setCharacter(p.charId || selectedCharId);
      if (savedVaultLoadout && typeof lobbyRig.setFashionStyle === "function") {
        lobbyRig.setFashionStyle(savedVaultLoadout);
      }
      lobbyYaw = 0.24;
    } else {
      // FASHION slot rendered live on active real GLB character
      lobbyRig.setCharacter(p.charId || selectedCharId);
      if (typeof lobbyRig.setFashionStyle === "function" && p.fashionStyle) {
        lobbyRig.setFashionStyle(p.fashionStyle);
      }
      lobbyYaw = 0.16;
    }
    lobbyYawVel = 0;
    if (p.thumbKey) scheduleThumbCapture(p.thumbKey, vaultPreviewType);
  },
  applyVaultLoadout(json) {
    let style = null;
    try { style = typeof json === "string" ? JSON.parse(json) : json; } catch (_) { return; }
    if (!style) return;
    savedVaultLoadout = style;
    if (lobbyRig && typeof lobbyRig.setFashionStyle === "function") {
      lobbyRig.setFashionStyle(style);
    }
    if (matchRig && typeof matchRig.setFashionStyle === "function") {
      matchRig.setFashionStyle(style);
    }
  },
  playEmote(emoteId) {
    if (lobbyRig && typeof lobbyRig.playEmote === "function") {
      lobbyRig.playEmote(emoteId || "emote_provocar", 0);
    }
  },
  playMatchEmote(emoteId) {
    if (matchRig && player.phase === "GROUND" && typeof matchRig.playEmote === "function") {
      player.sprintLocked = false;
      player.aiming = false;
      player.crouching = false;
      player.proning = false;
      matchRig.playEmote(emoteId || "emote_provocar", 0);
    }
  },
  setFashionStyle(json) {
    let style = null;
    try { style = typeof json === "string" ? JSON.parse(json) : json; } catch (_) { return; }
    if (lobbyRig && typeof lobbyRig.setFashionStyle === "function") {
      lobbyRig.setFashionStyle(style);
    }
  },
  setGlooSkin(skinId) {
    selectedGlooSkinId = skinId || "gloo_default";
    if (cachedGlooSkinKey !== selectedGlooSkinId) cachedGlooTpl = null;
  },
  setCarSkin(skinId) {
    selectedCarSkinId = skinId || "car_default";
    if (matchWorld && typeof matchWorld.setCarSkin === "function") {
      matchWorld.setCarSkin(selectedCarSkinId);
    }
  },
  setPetSkin(_skinId) {
    selectedPetId = "pet_chicken_default";
    if (lobbyPet && typeof lobbyPet.setPetSkin === "function") {
      lobbyPet.setPetSkin("pet_chicken_default");
    }
  },
  resetPreviewRotation() {
    lobbyYaw = (lobbySubMode === "INVENTORY" && vaultPreviewType === "BACKPACK") ? (Math.PI - 0.36) : 0.2;
    lobbyYawVel = 0;
  },
  enterLobby,
  enterMatch,
  switchWeapon,
  setSprintLock(active) {
    player.sprintLocked = !!active;
    if (active) {
      player.proning = false;
      player.crouching = false;
    }
    soundEngine.playUiClick();
    pushHud();
  },
  setJoystick(jx, jy) {
    player.joyX = Math.max(-1, Math.min(1, jx));
    player.joyY = Math.max(-1, Math.min(1, jy));
    if (jy > 0.35 && player.sprintLocked) {
      player.sprintLocked = false;
    }
  },
  setFiring(active) {
    player.firing = !!active;
    if (active) fireWeapon();
  },
  toggleAim() {
    player.aiming = !player.aiming;
    soundEngine.playUiClick();
    pushHud();
  },
  toggleCrouch() {
    player.crouching = !player.crouching;
    if (player.crouching) player.proning = false;
    soundEngine.playCrouch();
    pushHud();
  },
  toggleProne() {
    player.proning = !player.proning;
    if (player.proning) {
      player.crouching = false;
      player.sprintLocked = false;
    }
    soundEngine.playCrouch();
    pushHud();
  },
  interact: interactNearestLoot,
  pickupLoot: pickupLootById,
  jump() {
    if (mode !== "MATCH") return;
    if (player.phase === "DROPPING" && player.dropStage === "FREEFALL") {
      deployParachute();
      return;
    }
    if (player.phase === "GROUND") {
      player.jumpBufferTimer = 0.14;
    }
  },
  reload: startReload,
  eject: ejectFromPlane,
  deployParachute,
  throwGrenade,
  deployGlooWall,
  useMedkit,
  playUiClick: () => soundEngine.playUiClick(),
  setAudio(vol, muted) {
    soundEngine.setVolume(vol, muted);
  },
  syncRemotePlayers(listJson) {
    if (mode !== "MATCH" || !matchWorld || isTraining) return;
    let list = [];
    try { list = JSON.parse(listJson); } catch (_) { return; }
    const seen = new Set();
    list.forEach((p) => {
      if (!p.playerId || p.playerId === localUid) {
        if (p.playerId === localUid && typeof p.hp === "number" && p.hp < player.hp) {
          damagePlayer(player.hp - p.hp);
        }
        return;
      }
      seen.add(p.playerId);
      let rp = remotePlayers.get(p.playerId);
      if (!rp) {
        const rig = createOperatorRig(p.characterId || "defiers_anthem", p.weaponSkinId || "skin_default", isSoftwareGl);
        const hitBox = new THREE.Mesh(
          new THREE.BoxGeometry(0.9, 1.9, 0.9),
          new THREE.MeshBasicMaterial({ visible: false })
        );
        matchWorld.scene.add(rig.root);
        matchWorld.scene.add(hitBox);
        const labelEl = document.createElement("div");
        labelEl.className = "tag";
        const nameSpan = document.createElement("span");
        nameSpan.textContent = p.displayName || "Jogador";
        const hpBar = document.createElement("div");
        hpBar.className = "hpbar";
        const hpFill = document.createElement("div");
        hpFill.className = "hpfill";
        hpFill.style.width = "100%";
        hpBar.appendChild(hpFill);
        labelEl.appendChild(nameSpan);
        labelEl.appendChild(hpBar);
        labelsLayer.appendChild(labelEl);
        rp = { rig, hitBox, data: p, labelEl, lastFireSeq: p.fireSeq || 0 };
        remotePlayers.set(p.playerId, rp);
      } else {
        if ((p.fireSeq || 0) > rp.lastFireSeq) {
          rp.lastFireSeq = p.fireSeq;
          rp.rig.muzzle.visible = true;
          setTimeout(() => { rp.rig.muzzle.visible = false; }, 60);
        }
        rp.data = p;
      }
    });
    remotePlayers.forEach((rp, uid) => {
      if (!seen.has(uid)) {
        matchWorld.scene.remove(rp.rig.root);
        matchWorld.scene.remove(rp.hitBox);
        if (rp.labelEl && rp.labelEl.parentNode) rp.labelEl.parentNode.removeChild(rp.labelEl);
        remotePlayers.delete(uid);
      }
    });
  },
};

window.LBR_ANIM_DEBUG = function getAnimDebug() {
  const lobbyState = lobbyRig && typeof lobbyRig.getAnimDebugState === "function" ? lobbyRig.getAnimDebugState() : null;
  const matchState = matchRig && typeof matchRig.getAnimDebugState === "function" ? matchRig.getAnimDebugState() : null;
  return {
    mode: typeof mode !== "undefined" ? mode : "unknown",
    lobby: lobbyState,
    match: matchState,
    botCount: bots ? bots.length : 0,
  };
};

requestAnimationFrame(animate);
