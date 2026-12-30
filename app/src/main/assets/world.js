import * as THREE from "./three/three.module.min.js";
import {
  loadGlbModel,
  loadClampedGlbModel,
  loadMedkitTemplate,
  loadGlooWallTemplate,
  loadSupplyCrateTemplate,
  loadLootCaseTemplate,
  loadTacticalRifleTemplate,
  loadBackpackTemplate,
  loadElectrifyBunnyBackpackTemplate,
  CUSTOM_BACKPACK_IDS,
  buildCustomBackpackMesh,
  CAR_SKIN_CONFIGS,
  applyCarSkin,
  PET_SKIN_CONFIGS,
  loadChickenPetTemplate,
} from "./entities.js";
import { createPhysicsWorld } from "./physics.js";
import { buildWeaponMesh, centerWeaponForGroundDisplay, applySkinToWeaponGroup, disposeWeaponGroup } from "./weapons.js";
import {
  sampleIslandHeight,
  getDeckSurfaceY,
  getRegionNameAt,
  isPointNearRoad,
  isPointOnBridge,
  getRiverInfo,
  getShoreRadius,
  CITIES,
} from "./solaris_map.js";
import { buildSolarisIsland } from "./map_builder.js";
import {
  makeGlowSpriteTexture,
  makeMilitaryConcreteTexture,
  makeConcreteAlphaFadeTexture,
} from "./textures.js";

export { getRegionNameAt, CITIES };

let activeMeshHeightFn = null;

export function sampleTerrainHeight(x, z) {
  return activeMeshHeightFn ? activeMeshHeightFn(x, z) : sampleIslandHeight(x, z);
}

export function createSkyDome(topHex = 0x164e87, midHex = 0x4ca1d6, horizonHex = 0xf4c48b) {
  const mat = new THREE.ShaderMaterial({
    side: THREE.BackSide,
    depthWrite: false,
    uniforms: {
      topColor: { value: new THREE.Color(topHex) },
      midColor: { value: new THREE.Color(midHex) },
      bottomColor: { value: new THREE.Color(horizonHex) },
    },
    vertexShader: `
      varying vec3 vWorldPos;
      void main() {
        vec4 wp = modelMatrix * vec4(position, 1.0);
        vWorldPos = wp.xyz;
        gl_Position = projectionMatrix * viewMatrix * wp;
      }
    `,
    fragmentShader: `
      uniform vec3 topColor;
      uniform vec3 midColor;
      uniform vec3 bottomColor;
      varying vec3 vWorldPos;
      void main() {
        float h = normalize(vWorldPos).y;
        vec3 col = mix(bottomColor, midColor, smoothstep(-0.08, 0.22, h));
        col = mix(col, topColor, smoothstep(0.20, 0.82, h));
        gl_FragColor = vec4(col, 1.0);
      }
    `,
  });
  return new THREE.Mesh(new THREE.SphereGeometry(430, 28, 18), mat);
}

export function buildLobbyScene(isSoftwareGl = false) {
  const scene = new THREE.Scene();
  // Keep the new rooftop helipad overlooking Solaris Island crisp and aspect-matched behind the hero!
  let lobbyBgTex = null;
  let inVaultMode = false;
  function updateBgAspect() {
    if (!lobbyBgTex || !lobbyBgTex.image) return;
    const iw = lobbyBgTex.image.width || 16;
    const ih = lobbyBgTex.image.height || 9;
    if (iw < 16 || ih < 16) return;
    const imgAspect = iw / Math.max(ih, 1);
    const vv = window.visualViewport;
    const rawW = (vv && vv.width) ? vv.width : (window.innerWidth || 0);
    const rawH = (vv && vv.height) ? vv.height : (window.innerHeight || 0);
    if (rawW < 64 || rawH < 64) return;
    const viewAspect = rawW / rawH;
    if (viewAspect > imgAspect) {
      const s = imgAspect / viewAspect;
      lobbyBgTex.repeat.set(1, s);
      // Keep coastal staging terrace, crates, bay, tower, and cargo plane framed on 18:9 - 21:9 phones
      lobbyBgTex.offset.set(0, (1 - s) * 0.40);
    } else {
      const s = viewAspect / imgAspect;
      lobbyBgTex.repeat.set(s, 1);
      lobbyBgTex.offset.set((1 - s) * 0.5, 0);
    }
    lobbyBgTex.needsUpdate = true;
  }
  const bgLoader = new THREE.TextureLoader();
  bgLoader.load("./img_lobby_bg.jpg", (tex) => {
    if (typeof THREE.SRGBColorSpace !== "undefined") {
      tex.colorSpace = THREE.SRGBColorSpace;
    }
    tex.wrapS = THREE.ClampToEdgeWrapping;
    tex.wrapT = THREE.ClampToEdgeWrapping;
    // Prevent non-power-of-two WebGL mipmap tearing/blur when updating repeat/offset on Android WebView
    tex.generateMipmaps = false;
    tex.minFilter = THREE.LinearFilter;
    tex.magFilter = THREE.LinearFilter;
    tex.anisotropy = 1;
    lobbyBgTex = tex;
    updateBgAspect();
    if (!inVaultMode) scene.background = tex;
  }, undefined, (err) => {
    console.warn("Falha ao carregar img_lobby_bg.jpg:", err);
  });
  scene.background = new THREE.Color(0x1a5fa8);

  // Vibrant blue-sky airbase daylight with warm golden sunset runway reflections
  const hemi = new THREE.HemisphereLight(0x8fd0ff, 0x7c6244, 1.25);
  scene.add(hemi);

  const keyLight = new THREE.DirectionalLight(0xfff1d6, 2.25);
  keyLight.position.set(7.5, 9.5, 6.5);
  keyLight.castShadow = !isSoftwareGl;
  keyLight.shadow.mapSize.set(isSoftwareGl ? 512 : 1024, isSoftwareGl ? 512 : 1024);
  keyLight.shadow.bias = -0.0004;
  keyLight.shadow.camera.near = 1;
  keyLight.shadow.camera.far = 28;
  keyLight.shadow.camera.left = -4.2;
  keyLight.shadow.camera.right = 4.2;
  keyLight.shadow.camera.top = 4.2;
  keyLight.shadow.camera.bottom = -4.2;
  scene.add(keyLight);

  const frontFill = new THREE.DirectionalLight(0xbbe1ff, 0.95);
  frontFill.position.set(-5.5, 6.5, 10);
  scene.add(frontFill);

  const rimBlue = new THREE.DirectionalLight(0x60b8ff, 1.05);
  rimBlue.position.set(-7.5, 5.5, -5.5);
  scene.add(rimBlue);

  const rimGold = new THREE.PointLight(0xffb84d, 0.95, 16);
  rimGold.position.set(4.8, 3.0, -2.2);
  scene.add(rimGold);

  // Subtle warm sunset tarmac bounce so boots, pants, and pet stay crisply anchored
  const lobbyBounce = new THREE.PointLight(0xffcf88, 0.78, 10);
  lobbyBounce.position.set(0.4, 0.72, 2.6);
  scene.add(lobbyBounce);

  // Dedicated studio lights for 3D weapon skin inspection (active in Vault / Weapon Showcase)
  const weaponKeyLight = new THREE.PointLight(0xf0f9ff, 0.0, 14);
  weaponKeyLight.position.set(0.4, 2.5, 3.2);
  scene.add(weaponKeyLight);

  const weaponBackRim = new THREE.PointLight(0x38bdf8, 0.0, 14);
  weaponBackRim.position.set(-1.6, 2.0, -2.4);
  scene.add(weaponBackRim);

  // Invisible shadow catcher keeps the weathered concrete airfield crisp and unobscured in Lobby mode
  const lobbyShadowFloor = new THREE.Mesh(
    new THREE.PlaneGeometry(18, 13),
    new THREE.ShadowMaterial({ opacity: 0.36, color: 0x0b0e12 })
  );
  lobbyShadowFloor.rotation.x = -Math.PI / 2;
  lobbyShadowFloor.position.set(0, 0.002, -0.5);
  lobbyShadowFloor.receiveShadow = true;
  scene.add(lobbyShadowFloor);

  // Dark studio floor shown only in Vault / Weapon inspection mode
  const concreteTex = makeMilitaryConcreteTexture();
  const concreteAlpha = makeConcreteAlphaFadeTexture();
  const lobbyFloor = new THREE.Mesh(
    new THREE.PlaneGeometry(18, 13),
    new THREE.MeshStandardMaterial({
      map: concreteTex,
      alphaMap: concreteAlpha,
      transparent: true,
      roughness: 0.62,
      metalness: 0.10,
      color: 0x132038,
    })
  );
  lobbyFloor.rotation.x = -Math.PI / 2;
  lobbyFloor.position.set(0, 0.0, -0.5);
  lobbyFloor.receiveShadow = true;
  lobbyFloor.visible = false;
  scene.add(lobbyFloor);

  // Floating weapon showcase group (visible when Arsenal tab or Shop weapon preview active)
  const weaponShowcase = new THREE.Group();
  weaponShowcase.position.set(0, 1.38, 0);
  weaponShowcase.visible = false;
  scene.add(weaponShowcase);

  let currentShowcaseWeaponId = "";
  let currentShowcaseSkinId = "";
  let showcaseToken = 0;
  function centerAndFitShowcaseWeapon(group, targetLen = 2.65, tiltZ = 0.04) {
    if (!group) return;
    group.scale.setScalar(1);
    group.position.set(0, 0, 0);
    group.rotation.set(0, Math.PI * 0.5, tiltZ);
    group.updateMatrixWorld(true);
    const wb = new THREE.Box3().setFromObject(group);
    const ws = new THREE.Vector3();
    wb.getSize(ws);
    const maxDim = Math.max(ws.x, ws.y, ws.z, 0.001);
    const s = targetLen / maxDim;
    group.scale.setScalar(s);
    group.updateMatrixWorld(true);
    const sb = new THREE.Box3().setFromObject(group);
    const wc = new THREE.Vector3();
    sb.getCenter(wc);
    group.position.set(-wc.x, -wc.y, -wc.z);
  }
  function getShowcaseTargetLen(wId) {
    if (wId === "pistol_viper") return 1.85;
    if (wId === "smg_mac10_cat") return 2.05;
    if (wId === "smg_pulse" || wId === "smg_msmc") return 2.25;
    if (wId === "smg_p90_cat") return 2.35;
    if (wId === "sg_m1887" || wId === "sg_titan") return 2.65;
    if (wId === "sniper_apex" || wId === "sniper_kar98k" || wId === "sniper_awm_cube") return 3.05;
    if (wId === "lmg_stoner") return 2.95;
    if (wId === "melee_katana_cobra" || wId === "melee_fists") return 2.60;
    if (wId === "dmr_sks_sage" || wId === "dmr_woodpecker" || wId === "dmr_solaris") return 2.82;
    return 2.68;
  }
  function setShowcaseWeapon(weaponId = "ar_valkyrie", skinId = "skin_default") {
    const wId = weaponId || "ar_valkyrie";
    const sId = skinId || "skin_default";
    if (wId === currentShowcaseWeaponId && weaponShowcase.children.length > 0) {
      if (sId !== currentShowcaseSkinId) {
        currentShowcaseSkinId = sId;
        applySkinToWeaponGroup(weaponShowcase.children[0], sId);
      }
      return;
    }
    currentShowcaseWeaponId = wId;
    currentShowcaseSkinId = sId;
    showcaseToken += 1;
    const myToken = showcaseToken;
    while (weaponShowcase.children.length > 0) {
      const old = weaponShowcase.children[0];
      weaponShowcase.remove(old);
      disposeWeaponGroup(old);
    }
    const targetLen = getShowcaseTargetLen(wId);
    const tiltZ = (wId === "melee_katana_cobra" || wId === "melee_fists") ? 0.34 : 0.05;
    const built = buildWeaponMesh(wId, sId, (readyGroup) => {
      if (myToken !== showcaseToken || !readyGroup.parent) return;
      applySkinToWeaponGroup(readyGroup, currentShowcaseSkinId);
      centerAndFitShowcaseWeapon(readyGroup, targetLen, tiltZ);
    });
    centerAndFitShowcaseWeapon(built.group, targetLen, tiltZ);
    weaponShowcase.add(built.group);
  }
  setShowcaseWeapon("ar_valkyrie", "skin_default");

  // Real 3D GLB item showcase for Shop (backpack, supply crate, loot case, medkit, gloo wall, tactical rifle)
  const itemShowcase = new THREE.Group();
  itemShowcase.position.set(0, 0.92, 0);
  itemShowcase.visible = false;
  scene.add(itemShowcase);

  let currentPreviewKey = "";
  let previewToken = 0;
  function normalizeAndAttachItem(obj, targetSize = 1.45, groundAtZero = false) {
    obj.updateMatrixWorld(true);
    const box = new THREE.Box3().setFromObject(obj);
    const size = new THREE.Vector3();
    box.getSize(size);
    const maxDim = Math.max(size.x, size.y, size.z, 0.001);
    const s = targetSize / maxDim;
    obj.scale.setScalar(s);
    obj.updateMatrixWorld(true);
    const sb = new THREE.Box3().setFromObject(obj);
    const sc = new THREE.Vector3();
    sb.getCenter(sc);
    obj.position.set(-sc.x, groundAtZero ? -sb.min.y : -sc.y, -sc.z);
    itemShowcase.add(obj);
  }

  function setPreviewItem(type = "ITEM", modelId = "", variantId = "", onReady = null) {
    const key = `${type}:${modelId}:${variantId || ""}`;
    if (key === currentPreviewKey && itemShowcase.children.length > 0) {
      if (typeof onReady === "function") onReady(modelId, variantId);
      return;
    }
    currentPreviewKey = key;
    previewToken += 1;
    const myToken = previewToken;
    while (itemShowcase.children.length > 0) {
      const old = itemShowcase.children[0];
      itemShowcase.remove(old);
      if (old.userData && old.userData.isProceduralPreview) {
        disposeWeaponGroup(old);
      }
    }
    if (!modelId) return;

    const handleLoaded = (raw, size = 1.45, ground = false) => {
      if (myToken !== previewToken || !raw) return;
      const clone = raw.clone(true);
      normalizeAndAttachItem(clone, size, ground);
      if (typeof onReady === "function") onReady(modelId, variantId);
    };

    const attachWeaponPreview = (weaponId, targetLen, skinId = "skin_default", tiltZ = 0.04) => {
      itemShowcase.position.y = 1.24;
      const fitGroup = (g) => {
        g.scale.setScalar(1);
        g.position.set(0, 0, 0);
        g.rotation.set(0, Math.PI * 0.5, tiltZ);
        g.updateMatrixWorld(true);
        const box = new THREE.Box3().setFromObject(g);
        const size = new THREE.Vector3();
        box.getSize(size);
        const maxDim = Math.max(size.x, size.y, size.z, 0.001);
        g.scale.setScalar(targetLen / maxDim);
        g.updateMatrixWorld(true);
        const sb = new THREE.Box3().setFromObject(g);
        const sc = new THREE.Vector3();
        sb.getCenter(sc);
        g.position.set(-sc.x, -sc.y, -sc.z);
      };
      const built = buildWeaponMesh(weaponId, skinId, (readyGroup) => {
        if (myToken !== previewToken || !readyGroup.parent) return;
        applySkinToWeaponGroup(readyGroup, skinId);
        fitGroup(readyGroup);
        if (typeof onReady === "function") onReady(modelId, variantId);
      });
      built.group.userData.isProceduralPreview = true;
      fitGroup(built.group);
      itemShowcase.add(built.group);
      if (typeof onReady === "function") onReady(modelId, variantId);
    };

    if (modelId === "mochila_militar") {
      itemShowcase.position.y = 1.05;
      loadBackpackTemplate(isSoftwareGl).then((tpl) => handleLoaded(tpl, 1.35, false));
    } else if (modelId === "electrify_bunny_backpack" || modelId === "pack_electrify_bunny") {
      itemShowcase.position.y = 1.05;
      loadElectrifyBunnyBackpackTemplate(isSoftwareGl).then((tpl) => handleLoaded(tpl, 1.48, false));
    } else if (modelId === "supply_crate") {
      itemShowcase.position.y = 0.02;
      loadSupplyCrateTemplate(isSoftwareGl).then((tpl) => handleLoaded(tpl, 1.45, true));
    } else if (modelId === "loot_case") {
      itemShowcase.position.y = 0.02;
      loadLootCaseTemplate(isSoftwareGl).then((tpl) => handleLoaded(tpl, 1.35, true));
    } else if (modelId === "medkit_2") {
      itemShowcase.position.y = 1.05;
      loadMedkitTemplate(isSoftwareGl).then((tpl) => handleLoaded(tpl, 1.05, false));
    } else if (modelId === "gloo_wall_free_fire") {
      itemShowcase.position.y = 0.28;
      loadGlooWallTemplate(isSoftwareGl, "gloo_default").then((tpl) => handleLoaded(tpl, 1.68, true));
    } else if (modelId === "gloo_wall_lbr_rare") {
      itemShowcase.position.y = 0.28;
      loadGlooWallTemplate(isSoftwareGl, "skin_gloo_lbr").then((tpl) => handleLoaded(tpl, 1.68, true));
    } else if (modelId === "gloo_wall_inferno_dragon") {
      itemShowcase.position.y = 0.28;
      loadGlooWallTemplate(isSoftwareGl, "skin_gloo_inferno").then((tpl) => handleLoaded(tpl, 1.68, true));
    } else if (modelId === "gloo_wall_cyber_pulse") {
      itemShowcase.position.y = 0.28;
      loadGlooWallTemplate(isSoftwareGl, "skin_gloo_cyber").then((tpl) => handleLoaded(tpl, 1.68, true));
    } else if (modelId === "gloo_wall_solar_phoenix") {
      itemShowcase.position.y = 0.28;
      loadGlooWallTemplate(isSoftwareGl, "skin_gloo_solar").then((tpl) => handleLoaded(tpl, 1.68, true));
    } else if (modelId === "gloo_wall_hex_aegis") {
      itemShowcase.position.y = 0.28;
      loadGlooWallTemplate(isSoftwareGl, "skin_gloo_hex_aegis").then((tpl) => handleLoaded(tpl, 1.68, true));
    } else if (modelId === "gloo_wall_crystal_spire") {
      itemShowcase.position.y = 0.24;
      loadGlooWallTemplate(isSoftwareGl, "skin_gloo_crystal_spire").then((tpl) => handleLoaded(tpl, 1.72, true));
    } else if (modelId === "tactical_rifle") {
      attachWeaponPreview("ar_tactical", 2.02, variantId || "skin_default");
    } else if (modelId === "awm_cube") {
      attachWeaponPreview("sniper_awm_cube", 2.15, variantId || "skin_default");
    } else if (modelId === "p90_cat_attacc") {
      attachWeaponPreview("smg_p90_cat", 1.88, variantId || "skin_default");
    } else if (modelId === "mac10_cat_attacc") {
      attachWeaponPreview("smg_mac10_cat", 1.68, variantId || "skin_default");
    } else if (modelId === "woodpecker") {
      attachWeaponPreview("dmr_woodpecker", 2.05, variantId || "skin_default");
    } else if (modelId === "m1887") {
      attachWeaponPreview("sg_m1887", 1.94, variantId || "skin_default");
    } else if (modelId === "stoner_lmg") {
      attachWeaponPreview("lmg_stoner", 2.15, variantId || "skin_default");
    } else if (modelId === "sci_fi_gun") {
      attachWeaponPreview("ar_scifi", 2.00, variantId || "skin_default");
    } else if (modelId === "qbz95") {
      attachWeaponPreview("ar_qbz95", 2.00, variantId || "skin_default");
    } else if (modelId === "as3") {
      attachWeaponPreview("ar_as3", 2.02, variantId || "skin_default");
    } else if (modelId === "ef88_austeyr") {
      attachWeaponPreview("ar_ef88", 1.98, variantId || "skin_default");
    } else if (modelId === "fn_arka") {
      attachWeaponPreview("ar_fn_arka", 2.06, variantId || "skin_default");
    } else if (modelId === "msmc") {
      attachWeaponPreview("smg_msmc", 1.82, variantId || "skin_default");
    } else if (modelId === "sak21") {
      attachWeaponPreview("ar_sak21", 2.02, variantId || "skin_default");
    } else if (modelId === "sks_sage") {
      attachWeaponPreview("dmr_sks_sage", 2.14, variantId || "skin_default");
    } else if (modelId === "kar98k") {
      attachWeaponPreview("sniper_kar98k", 2.18, variantId || "skin_default");
    } else if (modelId === "gun_mk20") {
      attachWeaponPreview("ar_custom_mk", 2.02, variantId || "skin_default");
    } else if (modelId === "m16a4") {
      attachWeaponPreview("ar_m16a4", 2.06, variantId || "skin_default");
    } else if (modelId === "apc308") {
      attachWeaponPreview("smg_apc308", 1.90, variantId || "skin_default");
    } else if (modelId === "l118a1") {
      attachWeaponPreview("sniper_l118a1", 2.18, variantId || "skin_default");
    } else if (modelId === "vhsd") {
      attachWeaponPreview("ar_vhsd", 2.00, variantId || "skin_default");
    } else if (modelId === "stg940") {
      attachWeaponPreview("ar_stg940", 2.04, variantId || "skin_default");
    } else if (modelId === "sks_bullpup") {
      attachWeaponPreview("dmr_sks_bullpup", 2.06, variantId || "skin_default");
    } else if (modelId === "qbz192") {
      attachWeaponPreview("ar_qbz192", 1.98, variantId || "skin_default");
    } else if (modelId === "lee_metford") {
      attachWeaponPreview("sniper_lee_metford", 2.14, variantId || "skin_default");
    } else if (modelId === "barrett_mrad") {
      attachWeaponPreview("sniper_barrett_mrad", 2.24, variantId || "skin_default");
    } else if (modelId === "hera_h6") {
      attachWeaponPreview("sniper_hera_h6", 2.14, variantId || "skin_default");
    } else if (modelId === "sommer_gr") {
      attachWeaponPreview("sniper_sommer_gr", 2.16, variantId || "skin_default");
    } else if (modelId === "ruger_lc") {
      attachWeaponPreview("smg_ruger_lc", 1.90, variantId || "skin_default");
    } else if (modelId === "katana_cobra") {
      attachWeaponPreview("melee_katana_cobra", 2.08, variantId || "skin_default", 0.28);
    } else if (modelId === "frag_grenade") {
      itemShowcase.position.y = 1.05;
      loadClampedGlbModel("./models/low-poly_mk2_grenade.glb", {
        maxTexDim: isSoftwareGl ? 128 : 256,
        castShadow: false,
        receiveShadow: true,
        doubleSide: true,
        cacheKey: "mk2_grenade_" + (isSoftwareGl ? 128 : 256),
      }).then((tpl) => {
        if (!tpl || myToken !== previewToken) return;
        handleLoaded(tpl, 1.05, false);
      });
    } else if (modelId === "opala_coupe") {
      const activeCarSkin = variantId || "car_default";
      const carCfg = CAR_SKIN_CONFIGS[activeCarSkin] || CAR_SKIN_CONFIGS.car_default;
      itemShowcase.position.y = 0.06;
      loadGlbModel("./models/stylized_chevrolet_opala_coupe.glb").then((tpl) => {
        if (!tpl || myToken !== previewToken) return;
        const wrap = new THREE.Group();
        const carClone = tpl.clone(true);
        applyCarSkin(carClone, activeCarSkin);
        carClone.rotation.y = Math.PI * 0.24;
        wrap.add(carClone);
        handleLoaded(wrap, 2.55, true);
        // Subtle showroom neon underbody ring matching the car skin
        const ring = new THREE.Mesh(
          new THREE.RingGeometry(0.95, 1.18, 36),
          new THREE.MeshBasicMaterial({ color: carCfg.glow, transparent: true, opacity: activeCarSkin === "car_default" ? 0.35 : 0.65, side: THREE.DoubleSide })
        );
        ring.rotation.x = -Math.PI / 2;
        ring.position.y = 0.015;
        ring.userData.isProceduralPreview = true;
        itemShowcase.add(ring);
      });
    } else if (modelId === "chicken_pet") {
      const activePetSkin = variantId || "pet_chicken_default";
      const petCfg = PET_SKIN_CONFIGS[activePetSkin] || PET_SKIN_CONFIGS.pet_chicken_default;
      itemShowcase.position.y = 0.14;
      loadChickenPetTemplate(activePetSkin).then((tpl) => {
        if (!tpl || myToken !== previewToken) return;
        tpl.rotation.y = 0.22;
        handleLoaded(tpl, 1.48, true);
        const halo = new THREE.Mesh(
          new THREE.RingGeometry(0.45, 0.58, 28),
          new THREE.MeshBasicMaterial({ color: petCfg.glow, transparent: true, opacity: 0.48, side: THREE.DoubleSide })
        );
        halo.rotation.x = -Math.PI / 2;
        halo.position.y = 0.012;
        halo.userData.isProceduralPreview = true;
        itemShowcase.add(halo);
      });
    } else if (CUSTOM_BACKPACK_IDS.includes(modelId)) {
      itemShowcase.position.y = 1.06;
      const customPack = buildCustomBackpackMesh(modelId, isSoftwareGl);
      customPack.userData.isProceduralPreview = true;
      // Orient outward face (+Z towards viewer initially) for clean Shop showcase
      customPack.rotation.y = Math.PI;
      const isWinged = modelId === "pack_dragon_wings" || modelId === "pack_shadow_dragon";
      normalizeAndAttachItem(customPack, isWinged ? 1.82 : 1.48, false);
      if (typeof onReady === "function") onReady(modelId, variantId);
    }
  }

  // Subtle warm floating golden embers matching sunset island atmosphere
  const moteCount = 56;
  const motePositions = new Float32Array(moteCount * 3);
  for (let i = 0; i < moteCount; i++) {
    motePositions[i * 3] = (Math.random() - 0.5) * 14;
    motePositions[i * 3 + 1] = 0.3 + Math.random() * 4.8;
    motePositions[i * 3 + 2] = (Math.random() - 0.5) * 8 - 2.0;
  }
  // Subtle studio dust particles (enabled only in dark Vault inspection mode)
  const moteGeo = new THREE.BufferGeometry();
  moteGeo.setAttribute("position", new THREE.BufferAttribute(motePositions, 3));
  const moteMat = new THREE.PointsMaterial({ color: 0x9fb2c6, size: 0.045, transparent: true, opacity: 0.22 });
  const motes = new THREE.Points(moteGeo, moteMat);
  motes.visible = false;
  scene.add(motes);

  const vaultBgColor = new THREE.Color(0x163158);
  function setVaultMode(enabled) {
    const flag = !!enabled;
    if (flag === inVaultMode) return;
    inVaultMode = flag;
    if (flag) {
      scene.background = vaultBgColor;
      lobbyFloor.visible = true;
      lobbyShadowFloor.visible = false;
      lobbyFloor.material.color.setHex(0x1e3f6e);
      lobbyFloor.material.roughness = 0.64;
      motes.visible = true;
      moteMat.color.setHex(0xbad6f5);
      moteMat.opacity = 0.28;
      weaponKeyLight.intensity = 3.6;
      weaponBackRim.intensity = 2.2;
    } else {
      scene.background = lobbyBgTex || new THREE.Color(0x1a5fa8);
      updateBgAspect();
      lobbyFloor.visible = false;
      lobbyShadowFloor.visible = true;
      motes.visible = false;
      weaponKeyLight.intensity = 0.0;
      weaponBackRim.intensity = 0.0;
    }
  }

  return {
    scene,
    motes,
    lobbyFloor,
    weaponShowcase,
    setShowcaseWeapon,
    itemShowcase,
    setPreviewItem,
    setVaultMode,
    updateBgAspect,
    outerRing: null,
    innerRing: null,
    arch: null,
    pedestal: null,
    lobbyPlane: null,
    radarDish: null,
    lobbyOceanTex: null,
    lighthouseBeam: null,
    towerStrobe: null,
    lobbyClouds: null,
  };
}

export function buildMatchScene(isTraining = false, isSoftwareGl = false) {
  const scene = new THREE.Scene();
  const physics = createPhysicsWorld(sampleTerrainHeight);
  scene.background = new THREE.Color(0x4ea7ea);
  scene.fog = new THREE.FogExp2(0xa8daf8, 0.00118);
  scene.add(createSkyDome(0x0b4b92, 0x4ca9e6, 0xfad7a0));

  // Crisp golden tropical sun orb + halo
  const matchSunOrb = new THREE.Mesh(
    new THREE.CircleGeometry(30, 20),
    new THREE.MeshBasicMaterial({ color: 0xfffbeb, fog: false })
  );
  matchSunOrb.position.set(280, 220, -340);
  matchSunOrb.lookAt(0, 0, 0);
  scene.add(matchSunOrb);

  const matchSunHalo = new THREE.Sprite(
    new THREE.SpriteMaterial({
      map: makeGlowSpriteTexture("rgba(255,255,230,0.9)", "rgba(255,212,115,0.32)"),
      transparent: true,
      depthWrite: false,
      fog: false,
    })
  );
  matchSunHalo.scale.set(175, 175, 1);
  matchSunHalo.position.set(274, 215, -346);
  scene.add(matchSunHalo);

  // Rich sunlit tropical Battle Royale lighting with crisp player-following shadow frustum + sky rim fill
  const hemi = new THREE.HemisphereLight(0xd9f4ff, 0x567242, 1.38);
  scene.add(hemi);

  const sun = new THREE.DirectionalLight(0xfff4d6, 2.45);
  sun.position.set(85, 130, 62);
  sun.castShadow = !isSoftwareGl;
  sun.shadow.mapSize.set(isSoftwareGl ? 512 : 1024, isSoftwareGl ? 512 : 1024);
  sun.shadow.bias = -0.0005;
  sun.shadow.normalBias = 0.035;
  sun.shadow.camera.near = 20;
  sun.shadow.camera.far = 260;
  const shadowSpan = 54;
  sun.shadow.camera.left = -shadowSpan;
  sun.shadow.camera.right = shadowSpan;
  sun.shadow.camera.top = shadowSpan;
  sun.shadow.camera.bottom = -shadowSpan;
  scene.add(sun);
  scene.add(sun.target);

  const rimLight = new THREE.DirectionalLight(0x8cd0ff, 0.72);
  rimLight.position.set(-70, 52, -80);
  scene.add(rimLight);

  // Build complete 520m tropical island (terrain, ocean, river, 4 bridges, roads, 6 cities, instanced vegetation, LOD)
  const island = buildSolarisIsland(scene, physics, isSoftwareGl);
  activeMeshHeightFn = island.sampleTerrainMeshHeight || null;

  const colliders = [];
  const glooWalls = [];
  const lootItems = [];
  const explosiveBarrels = [];

  // Accurate ground/deck Y using finalized leveled terrain mesh (fixes floating/sinking props on roads!)
  const getGroundedY = (x, z) => {
    const deck = getDeckSurfaceY(x, z);
    const meshY = sampleTerrainHeight(x, z);
    const rawY = sampleIslandHeight(x, z);
    // If deck differs noticeably from raw island height, it's a bridge or pier deck — keep deck height!
    return Math.abs(deck - rawY) > 0.35 ? deck : meshY;
  };

  // ---- Supply crates grounded across all 6 main cities ----
  loadGlbModel("./models/supply_crate.glb").then((crate) => {
    if (!crate) return;
    [
      [-106, -42], [-118, -32],   // SOLARIS CITY
      [8, -126], [24, -132],      // FORTE MILITAR
      [112, -56], [122, -36],     // VILA NOVA
      [-128, 60], [-140, 82],     // PORTO SOLARIS
      [4, 128], [-12, 136],       // VALE SOMBRIO
      [126, 72], [118, 92],       // COSTA DOURADA
    ].forEach(([x, z]) => {
      const cy = getGroundedY(x, z);
      const c = crate.clone(true);
      c.position.set(x, cy, z);
      c.scale.set(1.65, 1.65, 1.65);
      scene.add(c);
      physics.addCenteredBox(x, cy, z, 1.55, 1.25, 1.55, "supply_crate");
      island.registerLod(c, 220);
    });
  });

  // ---- Parked sports cars (always spawned on hardware AND Android emulator!) ----
  const parkedCars = [];
  const parkedCarSpots = [
    { x: -102, z: -28, yaw: 0.42 },   // SOLARIS CITY
    { x: -10, z: -108, yaw: 1.55 },   // FORTE MILITAR
    { x: 112, z: -28, yaw: -0.55 },   // VILA NOVA
    { x: -108, z: 74, yaw: 0.12 },    // PORTO SOLARIS
    { x: 18, z: 102, yaw: 2.35 },     // VALE SOMBRIO
    { x: 116, z: 82, yaw: 1.15 },     // COSTA DOURADA
  ];
  let activeMatchCarSkin = "car_default";
  const carRingMats = [];
  const carPlaceholders = [];
  const carGlowGeo = new THREE.RingGeometry(2.3, 2.75, 28);

  function buildCarPlaceholder(colorHex) {
    const ph = new THREE.Group();
    const mat = new THREE.MeshStandardMaterial({ color: colorHex, roughness: 0.25, metalness: 0.55 });
    const darkMat = new THREE.MeshStandardMaterial({ color: 0x111827, roughness: 0.4 });
    const body = new THREE.Mesh(new THREE.BoxGeometry(1.95, 0.72, 4.35), mat);
    body.position.y = 0.68;
    ph.add(body);
    const cabin = new THREE.Mesh(new THREE.BoxGeometry(1.62, 0.56, 2.05), darkMat);
    cabin.position.set(0, 1.22, -0.18);
    ph.add(cabin);
    [[-0.95, -1.35], [0.95, -1.35], [-0.95, 1.35], [0.95, 1.35]].forEach(([wx, wz]) => {
      const wheel = new THREE.Mesh(new THREE.CylinderGeometry(0.36, 0.36, 0.24, 12), darkMat);
      wheel.rotation.z = Math.PI / 2;
      wheel.position.set(wx, 0.36, wz);
      ph.add(wheel);
    });
    return { group: ph, bodyMat: mat };
  }

  function setCarSkin(skinId) {
    activeMatchCarSkin = CAR_SKIN_CONFIGS[skinId] ? skinId : "car_default";
    const cfg = CAR_SKIN_CONFIGS[activeMatchCarSkin];
    parkedCars.forEach((car) => applyCarSkin(car, activeMatchCarSkin));
    carRingMats.forEach((m) => m.color.setHex(cfg.glow));
    carPlaceholders.forEach((ph) => ph.bodyMat.color.setHex(cfg.color === 0xffffff ? 0x2563eb : cfg.color));
  }

  const carGroups = parkedCarSpots.map(({ x, z, yaw }) => {
    const gy = getGroundedY(x, z);
    const g = new THREE.Group();
    g.position.set(x, gy, z);
    g.rotation.y = yaw;
    const initCfg = CAR_SKIN_CONFIGS[activeMatchCarSkin] || CAR_SKIN_CONFIGS.car_default;
    const ph = buildCarPlaceholder(initCfg.color === 0xffffff ? 0x2563eb : initCfg.color);
    carPlaceholders.push(ph);
    g.add(ph.group);
    const ringMat = new THREE.MeshBasicMaterial({
      color: (CAR_SKIN_CONFIGS[activeMatchCarSkin] || CAR_SKIN_CONFIGS.car_default).glow,
      transparent: true,
      opacity: 0.42,
      side: THREE.DoubleSide,
      depthWrite: false,
    });
    carRingMats.push(ringMat);
    const ring = new THREE.Mesh(carGlowGeo, ringMat);
    ring.rotation.x = -Math.PI / 2;
    ring.position.y = 0.14;
    g.add(ring);
    scene.add(g);
    const sideways = Math.abs(Math.sin(yaw)) > 0.7;
    physics.addCenteredBox(x, gy, z, sideways ? 4.4 : 2.2, 1.55, sideways ? 2.2 : 4.4, "opala_car");
    island.registerLod(g, 280);
    return { g, ph };
  });

  loadGlbModel("./models/stylized_chevrolet_opala_coupe.glb").then((carRaw) => {
    if (!carRaw || carRaw.children.length === 0) return;
    carRaw.updateMatrixWorld(true);
    const b = new THREE.Box3().setFromObject(carRaw);
    const sz = new THREE.Vector3();
    const ctr = new THREE.Vector3();
    b.getSize(sz);
    b.getCenter(ctr);
    const targetLen = 4.65;
    const s = targetLen / Math.max(sz.x, sz.z, 0.01);
    carGroups.forEach(({ g, ph }) => {
      const car = carRaw.clone(true);
      car.scale.setScalar(s);
      car.position.set(-ctr.x * s, -b.min.y * s, -ctr.z * s);
      applyCarSkin(car, activeMatchCarSkin);
      parkedCars.push(car);
      ph.group.visible = false;
      g.add(car);
    });
  });

  // ---- Organized zero-overlap city lot allocator (respects ALL landmarks, roads, bridges, river & shoreline!) ----
  const BUILDING_EXCLUSIONS = [
    { name: "solaris_stadium", minX: -128, maxX: -68, minZ: -55, maxZ: -9 },
    { name: "forte_runway", minX: -24, maxX: 44, minZ: -140, maxZ: -116 },
    { name: "forte_helipad", minX: -13, maxX: 9, minZ: -125, maxZ: -103 },
    { name: "forte_tower", minX: 23, maxX: 37, minZ: -148, maxZ: -134 },
    { name: "vila_plaza", minX: 97, maxX: 127, minZ: -61, maxZ: -31 },
    { name: "porto_docks", minX: -166, maxX: -108, minZ: 48, maxZ: 92 },
    { name: "costa_pool", minX: 108, maxX: 137, minZ: 66, maxZ: 90 },
    { name: "vale_pad", minX: -12, maxX: 22, minZ: 112, maxZ: 144 },
    { name: "radio_tower", minX: -27, maxX: -5, minZ: 3, maxZ: 25 },
    { name: "radar_dome", minX: -58, maxX: -34, minZ: -170, maxZ: -146 },
  ];
  const reservedLots = [];
  // Pre-reserve parked cars so no house spawns on top of a vehicle
  parkedCarSpots.forEach(({ x, z }) => {
    reservedLots.push({ minX: x - 4.0, maxX: x + 4.0, minZ: z - 4.0, maxZ: z + 4.0, tag: "car_spot" });
  });
  const sharedPlinthMat = new THREE.MeshLambertMaterial({ color: 0x64748b });
  const sharedPlinthGeo = new THREE.BoxGeometry(1, 1, 1);

  const cityById = Object.fromEntries(CITIES.map((c) => [c.id, c]));

  function canOccupyBuildingLot(x, z, halfW, halfD, margin = 3.2, roadPad = 2.6, maxSlope = 1.6) {
    const minX = x - halfW - margin;
    const maxX = x + halfW + margin;
    const minZ = z - halfD - margin;
    const maxZ = z + halfD + margin;
    // Check city landmarks & pre-reserved car spots
    for (let i = 0; i < BUILDING_EXCLUSIONS.length; i++) {
      const e = BUILDING_EXCLUSIONS[i];
      if (maxX > e.minX && minX < e.maxX && maxZ > e.minZ && minZ < e.maxZ) return false;
    }
    for (let i = 0; i < reservedLots.length; i++) {
      const r = reservedLots[i];
      if (maxX > r.minX && minX < r.maxX && maxZ > r.minZ && minZ < r.maxZ) return false;
    }
    // Check shoreline, river, roads, bridges, and terrain slope across center + 4 corners + 4 edge midpoints
    const samples = [
      [0, 0],
      [-halfW, -halfD], [halfW, -halfD], [-halfW, halfD], [halfW, halfD],
      [0, -halfD], [0, halfD], [-halfW, 0], [halfW, 0],
    ];
    let minY = Infinity;
    let maxY = -Infinity;
    for (let i = 0; i < samples.length; i++) {
      const sx = x + samples[i][0];
      const sz = z + samples[i][1];
      const shore = getShoreRadius(Math.atan2(sz, sx));
      if (Math.hypot(sx, sz) > shore - 9.0) return false;
      const riv = getRiverInfo(sx, sz);
      if (riv.dist < riv.width + 4.5) return false;
      if (isPointNearRoad(sx, sz, roadPad)) return false;
      if (isPointOnBridge(sx, sz, 4.5)) return false;
      const sy = getGroundedY(sx, sz);
      if (sy < 0.85) return false;
      if (sy < minY) minY = sy;
      if (sy > maxY) maxY = sy;
    }
    if (maxY - minY > maxSlope) return false;
    return { minY, maxY, midY: (minY + maxY) * 0.5 };
  }

  function findOrganizedLot(city, halfW, halfD, opts = {}) {
    const {
      minR = 16,
      maxR = 64,
      step = 6,
      margin = 3.2,
      roadPad = 2.6,
      maxSlope = 1.85,
      preferAngle = null,
    } = opts;
    let best = null;
    let bestScore = Infinity;
    for (let gx = -maxR; gx <= maxR; gx += step) {
      for (let gz = -maxR; gz <= maxR; gz += step) {
        const d = Math.hypot(gx, gz);
        if (d < minR || d > maxR) continue;
        const x = city.x + gx;
        const z = city.z + gz;
        const fit = canOccupyBuildingLot(x, z, halfW, halfD, margin, roadPad, maxSlope);
        if (!fit) continue;
        // Prefer clean grid alignment close to city hub and optional sector angle
        let score = d + (fit.maxY - fit.minY) * 8.0;
        if (preferAngle !== null) {
          const ang = Math.atan2(gz, gx);
          const diff = Math.abs(Math.atan2(Math.sin(ang - preferAngle), Math.cos(ang - preferAngle)));
          score += diff * 18.0;
        }
        if (score < bestScore) {
          bestScore = score;
          best = { x, z, minY: fit.minY, maxY: fit.maxY };
        }
      }
    }
    return best;
  }

  function snapFacingAngleToCity(x, z, city) {
    // Face orthogonally toward the city street grid / plaza center so blocks look neatly organized
    const dx = city.x - x;
    const dz = city.z - z;
    if (Math.abs(dx) > Math.abs(dz)) {
      return dx >= 0 ? Math.PI * 0.5 : -Math.PI * 0.5;
    }
    return dz >= 0 ? 0 : Math.PI;
  }

  function mountBuildingOnLot(raw, city, {
    tag,
    targetSize,
    byHeight = false,
    rotOffset = 0,
    minR = 16,
    maxR = 66,
    margin = 3.2,
    preferAngle = null,
    lodDist = 250,
    addFoundation = true,
  }) {
    if (!raw || raw.children.length === 0 || !city) return null;
    raw.updateMatrixWorld(true);
    const baseBox = new THREE.Box3().setFromObject(raw);
    const baseSz = new THREE.Vector3();
    baseBox.getSize(baseSz);
    const ref = byHeight ? baseSz.y : Math.max(baseSz.x, baseSz.z);
    if (!Number.isFinite(ref) || ref <= 0.01) return null;
    const s = targetSize / ref;

    // Test both 0° and 90° orthogonal orientations with exact rotated footprint against roads & neighbors
    const roughHalfX = Math.max(1.5, (baseSz.x * s) * 0.5);
    const roughHalfZ = Math.max(1.5, (baseSz.z * s) * 0.5);
    let lot = findOrganizedLot(city, roughHalfX, roughHalfZ, { minR, maxR, margin, preferAngle });
    let ry = lot ? snapFacingAngleToCity(lot.x, lot.z, city) + rotOffset : rotOffset;
    if (lot) {
      const rot90 = Math.abs(Math.sin(ry)) > 0.7;
      const checkW = rot90 ? roughHalfZ : roughHalfX;
      const checkD = rot90 ? roughHalfX : roughHalfZ;
      if (!canOccupyBuildingLot(lot.x, lot.z, checkW, checkD, margin, 2.6, 1.85)) {
        ry += Math.PI * 0.5;
      }
    }

    if (!lot) {
      // Try rotated 90° footprint for narrow/rectangular buildings
      lot = findOrganizedLot(city, roughHalfZ, roughHalfX, { minR, maxR: maxR + 12, margin: 2.6, roadPad: 2.0, maxSlope: 2.2, preferAngle });
      if (lot) ry = snapFacingAngleToCity(lot.x, lot.z, city) + Math.PI * 0.5 + rotOffset;
    }
    if (!lot) return null;

    const wrap = new THREE.Group();
    const inner = raw.clone(true);
    inner.scale.setScalar(s);
    inner.position.set(
      -(baseBox.min.x + baseBox.max.x) * 0.5 * s,
      -baseBox.min.y * s,
      -(baseBox.min.z + baseBox.max.z) * 0.5 * s
    );
    wrap.add(inner);
    wrap.rotation.y = ry;
    wrap.position.set(lot.x, 0, lot.z);
    wrap.updateMatrixWorld(true);

    const wb = new THREE.Box3().setFromObject(wrap);
    const halfW = (wb.max.x - wb.min.x) * 0.5;
    const halfD = (wb.max.z - wb.min.z) * 0.5;
    // Sample exact terrain corners at final rotated footprint to guarantee ZERO floating corners
    const cornerSamples = [
      getGroundedY(lot.x, lot.z),
      getGroundedY(lot.x - halfW, lot.z - halfD),
      getGroundedY(lot.x + halfW, lot.z - halfD),
      getGroundedY(lot.x - halfW, lot.z + halfD),
      getGroundedY(lot.x + halfW, lot.z + halfD),
    ];
    const minCornerY = Math.min(...cornerSamples);
    const maxCornerY = Math.max(...cornerSamples);
    const slope = maxCornerY - minCornerY;

    // Concrete foundation plinth underneath sloped buildings so walls stay grounded cleanly
    if (addFoundation && slope > 0.22) {
      const plinthH = slope + 0.45;
      const plinth = new THREE.Mesh(sharedPlinthGeo, sharedPlinthMat);
      plinth.scale.set(halfW * 2.02, plinthH, halfD * 2.02);
      plinth.position.set(0, -plinthH * 0.5 + 0.14, 0);
      plinth.receiveShadow = true;
      wrap.add(plinth);
      wrap.position.y = maxCornerY - 0.12;
    } else {
      wrap.position.y = minCornerY - 0.14;
    }

    scene.add(wrap);
    wrap.updateMatrixWorld(true);
    const finalBox = new THREE.Box3().setFromObject(wrap);
    reservedLots.push({ minX: finalBox.min.x, maxX: finalBox.max.x, minZ: finalBox.min.z, maxZ: finalBox.max.z, tag });
    physics.addBox(finalBox.min.x, finalBox.max.x, finalBox.min.y, finalBox.max.y, finalBox.min.z, finalBox.max.z, tag);
    island.registerLod(wrap, lodDist);
    return wrap;
  }

  // ---- Curated, themed district placement across all 6 cities (zero stacked/duplicate chaos, every GLB kept!) ----
  const loadHouse = (fileName, maxDimHardware = 256, castSh = true) =>
    loadClampedGlbModel("./models/" + fileName, {
      maxTexDim: isSoftwareGl ? 128 : maxDimHardware,
      castShadow: castSh && !isSoftwareGl,
      receiveShadow: true,
      doubleSide: true,
      cacheKey: fileName.replace(/[^a-z0-9]/gi, "_") + "_" + (isSoftwareGl ? 128 : maxDimHardware),
    });

  // Helper to serialize async placement cleanly so lots reserve deterministically without race conditions!
  const buildingPlan = [
    // SOLARIS CITY — Modern urban apartment blocks surrounding the stadium (never blocking pitch!)
    { file: "free_fire_building.glb", city: "solaris_city", tag: "ff_building", targetSize: 15.0, minR: 30, maxR: 68, preferAngle: Math.PI, tex: 256 },
    { file: "free_fire_building__-_home.glb", city: "solaris_city", tag: "ff_building_home", targetSize: 13.0, minR: 30, maxR: 68, preferAngle: -Math.PI * 0.72, tex: 256 },
    { file: "casa_a.glb", city: "solaris_city", tag: "casa_a", targetSize: 13.0, minR: 28, maxR: 66, preferAngle: Math.PI * 0.72, tex: 256 },
    // FORTE MILITAR — Guard towers, command building & barracks clear of runway/helipad
    { file: "beacon_tower.glb", city: "forte_militar", tag: "beacon_tower", targetSize: 14.0, byHeight: true, minR: 22, maxR: 58, preferAngle: 0.4, tex: 256, addFoundation: false },
    { file: "free_fire_building__-_home.glb", city: "forte_militar", tag: "ff_building_home", targetSize: 13.0, minR: 28, maxR: 62, preferAngle: -Math.PI * 0.85, tex: 256 },
    { file: "casa_b.glb", city: "forte_militar", tag: "casa_b", targetSize: 15.0, minR: 28, maxR: 60, preferAngle: Math.PI * 0.55, tex: 256 },
    { file: "free_fire_house.glb", city: "forte_militar", tag: "ff_house", targetSize: 11.5, minR: 28, maxR: 60, preferAngle: -Math.PI * 0.4, tex: 256 },
    // VILA NOVA — Authentic Brazilian neighborhood around the cobblestone fountain plaza (ZERO overlap!)
    { file: "favela_brasileira.glb", city: "vila_nova", tag: "favela_brasileira", targetSize: 14.5, minR: 24, maxR: 64, preferAngle: -Math.PI * 0.2, tex: 256 },
    { file: "favela_house.glb", city: "vila_nova", tag: "favela_house", targetSize: 10.5, minR: 24, maxR: 62, preferAngle: -Math.PI * 0.75, tex: 256 },
    { file: "favela_house.glb", city: "vila_nova", tag: "favela_house", targetSize: 10.0, minR: 26, maxR: 64, preferAngle: Math.PI * 0.8, tex: 256 },
    { file: "choto_ghar_free_fire.glb", city: "vila_nova", tag: "choto_ghar", targetSize: 10.5, minR: 24, maxR: 60, preferAngle: 0.35, tex: 256 },
    { file: "projeto_estrutural_-_bahia_construcao.glb", city: "vila_nova", tag: "bahia_construcao", targetSize: 16.5, byHeight: true, minR: 26, maxR: 62, preferAngle: -Math.PI * 0.52, tex: 256, addFoundation: false },
    { file: "free_fire_solo_house_by_no_rules_yt.glb", city: "vila_nova", tag: "ff_solo_house", targetSize: 10.5, minR: 26, maxR: 62, preferAngle: Math.PI * 0.45, tex: 256 },
    // PORTO SOLARIS — Harbor warehouse & dockside houses clear of piers, cranes & containers
    { file: "free_fire_building.glb", city: "porto_solaris", tag: "ff_building", targetSize: 15.0, minR: 28, maxR: 66, preferAngle: Math.PI * 0.45, tex: 256 },
    { file: "casa_a.glb", city: "porto_solaris", tag: "casa_a", targetSize: 12.5, minR: 28, maxR: 64, preferAngle: -Math.PI * 0.45, tex: 256 },
    { file: "free_fire_house.glb", city: "porto_solaris", tag: "ff_house", targetSize: 11.0, minR: 28, maxR: 62, preferAngle: 0.0, tex: 256 },
    // VALE SOMBRIO — Quarry rim farmhouse & crew shelters keeping central excavation pit open
    { file: "casa_fazenda.glb", city: "vale_sombrio", tag: "casa_fazenda", targetSize: 12.5, minR: 28, maxR: 64, preferAngle: -Math.PI * 0.85, tex: 256 },
    { file: "casa_b.glb", city: "vale_sombrio", tag: "casa_b", targetSize: 14.5, minR: 28, maxR: 64, preferAngle: Math.PI * 0.78, tex: 256 },
    { file: "free_fire_solo_house_by_no_rules_yt.glb", city: "vale_sombrio", tag: "ff_solo_house", targetSize: 10.8, minR: 28, maxR: 64, preferAngle: -0.35, tex: 256 },
    // COSTA DOURADA — Coastal lookout tower, beachfront villas & resort cottage clear of pool deck
    { file: "beacon_tower.glb", city: "costa_dourada", tag: "beacon_tower", targetSize: 14.0, byHeight: true, minR: 22, maxR: 58, preferAngle: -0.75, tex: 256, addFoundation: false },
    { file: "choto_ghar_free_fire.glb", city: "costa_dourada", tag: "choto_ghar", targetSize: 10.5, minR: 24, maxR: 60, preferAngle: Math.PI * 0.85, tex: 256 },
    { file: "casa_fazenda.glb", city: "costa_dourada", tag: "casa_fazenda", targetSize: 12.0, minR: 26, maxR: 62, preferAngle: -Math.PI * 0.6, tex: 256 },
    { file: "free_fire_house.glb", city: "costa_dourada", tag: "ff_house", targetSize: 10.8, minR: 26, maxR: 62, preferAngle: Math.PI * 0.52, tex: 256 },
  ];

  // Load unique building GLBs in parallel, then mount strictly in deterministic order (0 race overlaps!)
  const uniqueFiles = [...new Set(buildingPlan.map((p) => p.file))];
  Promise.all(uniqueFiles.map((f) => loadHouse(f, 256, true).then((raw) => [f, raw]))).then((entries) => {
    const byFile = Object.fromEntries(entries);
    for (let i = 0; i < buildingPlan.length; i++) {
      const spec = buildingPlan[i];
      mountBuildingOnLot(byFile[spec.file], cityById[spec.city], spec);
    }
  });

  // Brazilian São João bunting flags suspended cleanly above Vila Nova plaza approach
  loadHouse("bandeirolas_de_sao_joao_-_gratis.glb", 256, false).then((flagRaw) => {
    if (!flagRaw || flagRaw.children.length === 0) return;
    flagRaw.updateMatrixWorld(true);
    const fb = new THREE.Box3().setFromObject(flagRaw);
    const fsz = new THREE.Vector3();
    const fctr = new THREE.Vector3();
    fb.getSize(fsz);
    fb.getCenter(fctr);
    const fs = 11.5 / Math.max(fsz.x, fsz.z, 0.01);
    [
      { x: 112, z: -56, ry: 0.0 },
      { x: 102, z: -46, ry: Math.PI * 0.5 },
    ].forEach(({ x, z, ry }) => {
      const wrap = new THREE.Group();
      const inner = flagRaw.clone(true);
      inner.scale.setScalar(fs);
      inner.position.set(-fctr.x * fs, -fctr.y * fs, -fctr.z * fs);
      wrap.add(inner);
      wrap.position.set(x, getGroundedY(x, z) + 4.8, z);
      wrap.rotation.y = ry;
      scene.add(wrap);
      island.registerLod(wrap, 200);
    });
  });

  // Small non-overlapping cover props (rocks & smoke drums) placed cleanly around city flanks
  Promise.all([
    loadHouse("free_fire_rock.glb", 256, false),
    loadHouse("free-fire-smoke-drum.glb", 256, false),
  ]).then(([rockRaw, drumRaw]) => {
    CITIES.forEach((city, ci) => {
      if (rockRaw && rockRaw.children.length > 0) {
        mountBuildingOnLot(rockRaw, city, {
          tag: "ff_rock", targetSize: 2.8, byHeight: true,
          minR: 32, maxR: 58, margin: 2.0, preferAngle: ci * 1.1, lodDist: 190, addFoundation: false,
        });
      }
      if (drumRaw && drumRaw.children.length > 0) {
        mountBuildingOnLot(drumRaw, city, {
          tag: "ff_drum", targetSize: 1.25, byHeight: true,
          minR: 16, maxR: 38, margin: 1.8, preferAngle: ci * 1.7 + 0.8, lodDist: 160, addFoundation: false,
        });
      }
    });
  });

  // ---- Highly visible GROUND LOOT (Weapons + Ammo + Medkits) across ALL 6 cities & crossroads ----
  const LOOT_META = {
    ar_valkyrie:    { name: "VX-47 VALKYRIE", color: 0x38bdf8, beam: 0x38bdf8 },
    smg_pulse:      { name: "K-9 PULSO",      color: 0x22c55e, beam: 0x4ade80 },
    sg_titan:       { name: "T-8 TITÃ",       color: 0xf97316, beam: 0xfb923c },
    dmr_solaris:    { name: "S-12 SOLARIS",   color: 0xa855f7, beam: 0xc084fc },
    sniper_apex:    { name: "AWM-X APEX",     color: 0xfacc15, beam: 0xfde047 },
    pistol_viper:   { name: "VP-15 VÍBORA",   color: 0xe2e8f0, beam: 0xcbd5e1 },
    dmr_woodpecker: { name: "WOODPECKER",     color: 0xf59e0b, beam: 0xfbbf24 },
    sg_m1887:       { name: "M1887",          color: 0xef4444, beam: 0xf87171 },
    lmg_stoner:     { name: "STONER LMG",     color: 0x84cc16, beam: 0xa3e635 },
    ar_scifi:       { name: "PULSE SCI-FI",   color: 0x22d3ee, beam: 0x67e8f9 },
    ar_qbz95:       { name: "QBZ-95",         color: 0x34d399, beam: 0x6ee7b7 },
    ar_as3:         { name: "AS-3",           color: 0x38bdf8, beam: 0x7dd3fc },
    ar_ef88:        { name: "EF88 AUSTEYR",   color: 0x10b981, beam: 0x34d399 },
    ar_fn_arka:     { name: "FN ARKA",        color: 0xf59e0b, beam: 0xfbbf24 },
    smg_msmc:       { name: "MSMC",           color: 0x22d3ee, beam: 0x67e8f9 },
    ar_sak21:       { name: "SAK-21",         color: 0xa855f7, beam: 0xc084fc },
    dmr_sks_sage:   { name: "SKS SAGE",       color: 0x84cc16, beam: 0xa3e635 },
    sniper_kar98k:  { name: "KAR98K",         color: 0xfbbf24, beam: 0xfde68a },
    sniper_awm_cube:{ name: "AWM CUBE",       color: 0xf59e0b, beam: 0xfcd34d },
    smg_p90_cat:    { name: "P90 CAT ATTACC", color: 0xec4899, beam: 0xf472b6 },
    smg_mac10_cat:  { name: "MAC-10 CAT",     color: 0xa855f7, beam: 0xc084fc },
    ar_tactical:    { name: "FUZIL TÁTICO",   color: 0x0ea5e9, beam: 0x38bdf8 },
    ar_custom_mk:       { name: "MK-20 TÁTICO",   color: 0x38bdf8, beam: 0x7dd3fc },
    ar_m16a4:           { name: "M16A4",          color: 0x38bdf8, beam: 0x7dd3fc },
    smg_apc308:         { name: "B&T APC-308",    color: 0x94a3b8, beam: 0xcbd5e1 },
    sniper_l118a1:      { name: "L118A1",         color: 0x22c55e, beam: 0x4ade80 },
    ar_vhsd:            { name: "VHS-D2",         color: 0x60a5fa, beam: 0x93c5fd },
    ar_stg940:          { name: "STG-940",        color: 0xf59e0b, beam: 0xfbbf24 },
    dmr_sks_bullpup:    { name: "SKS BULLPUP",    color: 0x10b981, beam: 0x34d399 },
    ar_qbz192:          { name: "QBZ-192",        color: 0x22d3ee, beam: 0x67e8f9 },
    sniper_lee_metford: { name: "LEE-METFORD",    color: 0xd97706, beam: 0xfbbf24 },
    sniper_barrett_mrad:{ name: "BARRETT MRAD",   color: 0xfacc15, beam: 0xfde047 },
    sniper_hera_h6:     { name: "HERA H6",        color: 0xa855f7, beam: 0xc084fc },
    sniper_sommer_gr:   { name: "SOMMER GR",      color: 0xfb7185, beam: 0xfda4af },
    smg_ruger_lc:       { name: "RUGER LC",       color: 0x84cc16, beam: 0xa3e635 },
    melee_katana_cobra: { name: "KATANA COBRA", color: 0xef4444, beam: 0xf87171 },
    AMMO:           { name: "Caixa Tática (Munição + Gelo)", color: 0xfacc15, beam: 0xfacc15 },
    MED:            { name: "Kit Médico + Colete",           color: 0x10b981, beam: 0x34d399 },
  };
  const lootSpawns = [
    // SOLARIS CITY
    [-106, -34, "ar_valkyrie"], [-98, -40, "sg_titan"], [-114, -46, "smg_pulse"],
    [-102, -52, "pistol_viper"], [-112, -26, "AMMO"], [-96, -28, "MED"], [-109, -39, "dmr_woodpecker"],
    [-94, -46, "ar_qbz95"], [-100, -32, "smg_p90_cat"], [-104, -44, "ar_custom_mk"], [-110, -49, "ar_as3"],
    [-118, -36, "smg_msmc"], [-92, -38, "ar_sak21"],
    // FORTE MILITAR
    [6, -118, "ar_valkyrie"], [18, -122, "sniper_apex"], [-12, -130, "dmr_solaris"],
    [22, -114, "sg_titan"], [0, -126, "AMMO"], [-6, -114, "MED"], [12, -128, "lmg_stoner"],
    [28, -120, "sniper_kar98k"], [10, -112, "sniper_awm_cube"], [14, -120, "melee_katana_cobra"], [-4, -122, "ar_fn_arka"],
    [-16, -118, "ar_ef88"], [24, -128, "dmr_sks_sage"],
    // VILA NOVA (now featuring Favela houses, Choto Ghar & São João flags!)
    [108, -40, "ar_valkyrie"], [118, -48, "smg_pulse"], [102, -52, "sg_m1887"],
    [122, -34, "pistol_viper"], [112, -54, "AMMO"], [106, -32, "MED"], [94, -76, "ar_scifi"],
    [102, -62, "ar_qbz95"], [116, -38, "smg_mac10_cat"], [120, -56, "melee_katana_cobra"], [110, -46, "ar_ef88"],
    [126, -46, "ar_as3"], [98, -44, "ar_sak21"],
    // PORTO SOLARIS
    [-122, 66, "ar_valkyrie"], [-134, 58, "sg_m1887"], [-118, 82, "smg_pulse"],
    [-136, 76, "dmr_solaris"], [-126, 60, "AMMO"], [-114, 70, "MED"], [-130, 68, "lmg_stoner"],
    [-138, 66, "sniper_kar98k"], [-124, 76, "ar_tactical"], [-118, 64, "ar_custom_mk"], [-128, 72, "smg_msmc"],
    [-112, 80, "ar_fn_arka"], [-136, 52, "dmr_sks_sage"],
    // VALE SOMBRIO
    [2, 120, "ar_valkyrie"], [14, 128, "sniper_apex"], [-10, 132, "sg_titan"],
    [6, 138, "smg_pulse"], [-4, 114, "AMMO"], [12, 116, "MED"], [10, 120, "dmr_woodpecker"],
    [-12, 122, "ar_qbz95"], [20, 124, "smg_p90_cat"], [8, 128, "ar_sak21"],
    [-16, 116, "ar_as3"], [18, 114, "ar_fn_arka"],
    // COSTA DOURADA
    [120, 68, "ar_valkyrie"], [132, 78, "smg_pulse"], [114, 86, "dmr_solaris"],
    [128, 90, "pistol_viper"], [124, 62, "AMMO"], [112, 74, "MED"], [122, 80, "ar_scifi"],
    [134, 66, "sniper_kar98k"], [118, 76, "smg_mac10_cat"], [126, 72, "dmr_sks_sage"],
    [136, 76, "ar_ef88"], [114, 68, "smg_msmc"],
    // Central island crossroads & peaks (easy early pickup right after drop!)
    [-16, 18, "sniper_apex"], [-22, 54, "ar_valkyrie"], [28, 14, "sg_m1887"],
    [34, 58, "smg_pulse"], [-54, 4, "ar_scifi"], [0, 0, "dmr_woodpecker"],
    [14, 8, "sniper_awm_cube"], [-12, -10, "ar_tactical"],
    [8, -6, "MED"], [-6, -4, "AMMO"],
    // New GitHub Arsenal district drops
    [-108, -28, "ar_m16a4"], [-90, -44, "smg_apc308"],
    [20, -134, "sniper_l118a1"], [-8, -110, "sniper_barrett_mrad"],
    [124, -42, "ar_vhsd"], [104, -56, "ar_qbz192"],
    [-132, 62, "ar_stg940"], [-116, 74, "dmr_sks_bullpup"],
    [0, 134, "sniper_lee_metford"], [16, 118, "sniper_hera_h6"],
    [130, 82, "sniper_sommer_gr"], [118, 62, "smg_ruger_lc"],
  ];

  const haloGeo = new THREE.RingGeometry(0.68, 0.96, 20);
  const beamGeo = new THREE.CylinderGeometry(0.10, 0.42, 4.6, 10, 1, true);
  const lootBoxFallbackGeo = new THREE.BoxGeometry(0.62, 0.34, 0.48);

  lootSpawns.forEach(([x, z, lootType], idx) => {
    const isWeapon = lootType !== "AMMO" && lootType !== "MED";
    const meta = LOOT_META[lootType] || LOOT_META.MED;
    const y = getGroundedY(x, z);
    const wrap = new THREE.Group();
    wrap.position.set(x, y + 0.08, z);

    // Bright colored ground halo ring + soft vertical beam so loot pops clearly from far away
    const halo = new THREE.Mesh(
      haloGeo,
      new THREE.MeshBasicMaterial({ color: meta.color, transparent: true, opacity: 0.78, side: THREE.DoubleSide, depthWrite: false })
    );
    halo.rotation.x = -Math.PI / 2;
    halo.position.y = 0.08;
    wrap.add(halo);

    const beam = new THREE.Mesh(
      beamGeo,
      new THREE.MeshBasicMaterial({ color: meta.beam, transparent: true, opacity: isWeapon ? 0.22 : 0.14, side: THREE.DoubleSide, depthWrite: false })
    );
    beam.position.y = 2.3;
    wrap.add(beam);

    const GROUND_WEAPON_LEN = {
      pistol_viper: 0.78,
      smg_mac10_cat: 0.92,
      smg_pulse: 1.02,
      smg_p90_cat: 1.06,
      sg_m1887: 1.26,
      sg_titan: 1.34,
      ar_valkyrie: 1.32,
      ar_qbz95: 1.28,
      ar_as3: 1.30,
      ar_ef88: 1.28,
      ar_fn_arka: 1.34,
      smg_msmc: 1.02,
      ar_sak21: 1.30,
      dmr_sks_sage: 1.46,
      ar_scifi: 1.30,
      ar_tactical: 1.32,
      ar_custom_mk: 1.30,
      dmr_solaris: 1.34,
      dmr_woodpecker: 1.40,
      lmg_stoner: 1.48,
      sniper_kar98k: 1.56,
      sniper_awm_cube: 1.58,
      sniper_apex: 1.62,
      ar_m16a4: 1.34,
      smg_apc308: 1.12,
      sniper_l118a1: 1.60,
      ar_vhsd: 1.28,
      ar_stg940: 1.32,
      dmr_sks_bullpup: 1.36,
      ar_qbz192: 1.26,
      sniper_lee_metford: 1.54,
      sniper_barrett_mrad: 1.68,
      sniper_hera_h6: 1.54,
      sniper_sommer_gr: 1.56,
      smg_ruger_lc: 1.14,
      melee_katana_cobra: 1.34,
    };

    let itemVisual = null;
    if (isWeapon) {
      const targetLen = GROUND_WEAPON_LEN[lootType] || 1.30;
      const pivot = new THREE.Group();
      pivot.position.y = 0.44;
      pivot.rotation.set(0.06, idx * 0.7, 0);
      const built = buildWeaponMesh(lootType, "skin_default", (readyGroup) => {
        centerWeaponForGroundDisplay(readyGroup, targetLen);
      });
      const wGroup = built.group;
      pivot.add(wGroup);
      centerWeaponForGroundDisplay(wGroup, targetLen);
      itemVisual = pivot;
      wrap.add(pivot);
    } else {
      const fb = new THREE.Mesh(
        lootBoxFallbackGeo,
        new THREE.MeshStandardMaterial({ color: meta.color, emissive: meta.color, emissiveIntensity: 0.35, roughness: 0.38 })
      );
      fb.position.y = 0.42;
      itemVisual = fb;
      wrap.add(fb);
    }

    scene.add(wrap);
    island.registerLod(wrap, 175);
    lootItems.push({
      id: `loot_${idx}`,
      mesh: wrap,
      floatObj: itemVisual,
      baseFloatY: isWeapon ? 0.44 : 0.42,
      x,
      z,
      y,
      active: true,
      kind: isWeapon ? "WEAPON" : lootType,
      weaponId: isWeapon ? lootType : "",
      name: meta.name,
      phase: idx * 0.9,
    });
  });

  // Upgrade Ammo/Medkit placeholders asynchronously once GLB templates arrive
  Promise.all([
    loadGlbModel("./models/loot_case.glb"),
    loadMedkitTemplate(isSoftwareGl),
  ]).then(([caseMesh, medMesh]) => {
    lootItems.forEach((entry) => {
      if (!entry.active || entry.kind === "WEAPON") return;
      if (entry.kind === "AMMO" && caseMesh && caseMesh.children.length > 0) {
        if (entry.floatObj) entry.floatObj.visible = false;
        const item = caseMesh.clone(true);
        item.scale.set(1.85, 1.85, 1.85);
        item.position.y = 0.25;
        entry.mesh.add(item);
        entry.floatObj = item;
        entry.baseFloatY = 0.25;
      } else if (entry.kind === "MED" && medMesh && medMesh.children.length > 0) {
        if (entry.floatObj) entry.floatObj.visible = false;
        const item = medMesh.clone(true);
        item.position.y = 0.42;
        entry.mesh.add(item);
        entry.floatObj = item;
        entry.baseFloatY = 0.42;
      }
    });
  });

  // ---- Explosive fuel barrels placed cleanly in city exploration hubs ----
  const barrelRedMat = new THREE.MeshLambertMaterial({ color: 0xdc2626 });
  const barrelStripeMat = new THREE.MeshLambertMaterial({ color: 0xfacc15 });
  const barrelBodyGeo = new THREE.CylinderGeometry(0.42, 0.42, 1.18, 10);
  const barrelStripeGeo = new THREE.CylinderGeometry(0.435, 0.435, 0.22, 10);
  const barrelHitGeo = new THREE.CylinderGeometry(0.48, 0.48, 1.28, 8);
  const barrelHitMat = new THREE.MeshBasicMaterial({ visible: false });
  [
    [-112, -36], [-94, -46],
    [14, -134], [-6, -118],
    [108, -38], [-126, 74],
    [-142, 64], [12, 122],
    [-8, 132], [130, 68],
  ].forEach(([bx, bz]) => {
    const gy = getGroundedY(bx, bz);
    const idx = explosiveBarrels.length;
    const g = new THREE.Group();
    g.position.set(bx, gy, bz);
    const body = new THREE.Mesh(barrelBodyGeo, barrelRedMat);
    body.position.y = 0.59;
    g.add(body);
    const stripe = new THREE.Mesh(barrelStripeGeo, barrelStripeMat);
    stripe.position.y = 0.62;
    g.add(stripe);
    const hitMesh = new THREE.Mesh(barrelHitGeo, barrelHitMat);
    hitMesh.position.set(bx, gy + 0.64, bz);
    hitMesh.userData = { barrelIndex: idx };
    scene.add(hitMesh, g);
    const boxRef = physics.addCenteredBox(bx, gy, bz, 0.88, 1.22, 0.88, "explosive_barrel");
    colliders.push(boxRef);
    island.registerLod(g, 160);
    explosiveBarrels.push({ id: `barrel_${idx}`, mesh: g, hitMesh, boxRef, x: bx, y: gy, z: bz, hp: 40, exploded: false });
  });

  // ---- Shrinking tactical safe zone dome ----
  const zoneWall = new THREE.Mesh(
    new THREE.CylinderGeometry(1, 1, 210, 64, 1, true),
    new THREE.MeshBasicMaterial({ color: 0x22d3ee, transparent: true, opacity: 0.22, side: THREE.DoubleSide, depthWrite: false })
  );
  zoneWall.position.y = 75;
  scene.add(zoneWall);

  const zoneRing = new THREE.Mesh(
    new THREE.TorusGeometry(1, 0.012, 6, 80),
    new THREE.MeshBasicMaterial({ color: 0x22d3ee, transparent: true, opacity: 0.85 })
  );
  zoneRing.rotation.x = Math.PI / 2;
  zoneRing.position.y = 2.0;
  scene.add(zoneRing);

  // ---- Drifting sunlit tropical clouds ----
  const clouds = [];
  const cloudMat = new THREE.MeshBasicMaterial({ color: 0xffffff, transparent: true, opacity: 0.74 });
  const puffGeo = new THREE.SphereGeometry(6.8, 7, 5);
  for (let i = 0; i < 16; i++) {
    const cGroup = new THREE.Group();
    const puffs = 2 + (i % 3);
    for (let p = 0; p < puffs; p++) {
      const m = new THREE.Mesh(puffGeo, cloudMat);
      m.scale.set(1.8 + (p % 2) * 0.4, 0.48, 1.25);
      m.position.set(p * 6.5 - 4.0, (p % 2) * 1.1, ((i + p) % 3 - 1) * 3.2);
      cGroup.add(m);
    }
    cGroup.position.set((Math.random() - 0.5) * 520, 128 + Math.random() * 34, (Math.random() - 0.5) * 520);
    scene.add(cGroup);
    clouds.push({ group: cGroup, speed: 2.0 + Math.random() * 2.1 });
  }

  // ---- Circling seagulls above the coastlines ----
  const birds = [];
  const birdMat = new THREE.MeshBasicMaterial({ color: 0xf8fafc, side: THREE.DoubleSide });
  const wingGeo = new THREE.PlaneGeometry(1.1, 0.28);
  for (let i = 0; i < 8; i++) {
    const bGroup = new THREE.Group();
    const lw = new THREE.Mesh(wingGeo, birdMat);
    lw.position.x = -0.52;
    lw.rotation.x = Math.PI / 2;
    const rw = new THREE.Mesh(wingGeo, birdMat);
    rw.position.x = 0.52;
    rw.rotation.x = Math.PI / 2;
    bGroup.add(lw, rw);
    scene.add(bGroup);
    birds.push({
      group: bGroup, lw, rw,
      radius: 75 + i * 20,
      height: 58 + (i % 3) * 12,
      speed: 0.16 + (i % 4) * 0.035,
      phase: i * 1.1,
    });
  }

  // ---- Golden parachute Airdrop crate over central crossroads ----
  const airdropGroup = new THREE.Group();
  const dropBox = new THREE.Mesh(
    new THREE.BoxGeometry(2.3, 2.1, 2.3),
    new THREE.MeshLambertMaterial({ color: 0xef4444 })
  );
  airdropGroup.add(dropBox);
  const dropStripe = new THREE.Mesh(
    new THREE.BoxGeometry(2.4, 0.48, 2.4),
    new THREE.MeshBasicMaterial({ color: 0xfacc15 })
  );
  airdropGroup.add(dropStripe);
  const dropChute = new THREE.Mesh(
    new THREE.SphereGeometry(3.2, 12, 7, 0, Math.PI * 2, 0, Math.PI * 0.48),
    new THREE.MeshLambertMaterial({ color: 0xfacc15, side: THREE.DoubleSide })
  );
  dropChute.position.y = 3.5;
  dropChute.scale.set(1.3, 0.65, 1.0);
  airdropGroup.add(dropChute);
  const dropBeacon = new THREE.Mesh(
    new THREE.CylinderGeometry(0.32, 1.05, 125, 8, 1, true),
    new THREE.MeshBasicMaterial({ color: 0xfacc15, transparent: true, opacity: 0.28, side: THREE.DoubleSide, depthWrite: false })
  );
  dropBeacon.position.y = 62;
  airdropGroup.add(dropBeacon);

  const dropX = 24;
  const dropZ = 42;
  const dropGroundY = sampleTerrainHeight(dropX, dropZ) + 1.0;
  airdropGroup.position.set(dropX, 112, dropZ);
  scene.add(airdropGroup);

  const airdrop = {
    group: airdropGroup,
    chute: dropChute,
    beacon: dropBeacon,
    x: dropX,
    z: dropZ,
    y: 112,
    groundY: dropGroundY,
    landed: false,
    looted: false,
  };

  loadGlbModel("./models/air_drop.glb").then((adMesh) => {
    if (!adMesh || adMesh.children.length === 0) return;
    const box = new THREE.Box3().setFromObject(adMesh);
    const sz = new THREE.Vector3();
    const ctr = new THREE.Vector3();
    box.getSize(sz);
    box.getCenter(ctr);
    const sc = 2.35 / Math.max(sz.x, sz.y, sz.z, 0.01);
    adMesh.scale.setScalar(sc);
    adMesh.position.set(-ctr.x * sc, -ctr.y * sc, -ctr.z * sc);
    dropBox.visible = false;
    dropStripe.visible = false;
    airdropGroup.add(adMesh);
  });

  // ---- Quarry Excavator landmark in Vale Sombrio (reusing bundled GLB) ----
  loadGlbModel("./models/escavadeira_tractor.glb").then((excMesh) => {
    if (!excMesh || excMesh.children.length === 0) return;
    const box = new THREE.Box3().setFromObject(excMesh);
    const sz = new THREE.Vector3();
    const ctr = new THREE.Vector3();
    box.getSize(sz);
    box.getCenter(ctr);
    const maxDim = Math.max(sz.x, sz.y, sz.z, 0.01);
    const sc = 7.2 / maxDim;
    excMesh.scale.setScalar(sc);
    excMesh.position.set(-ctr.x * sc, -box.min.y * sc + 0.04, -ctr.z * sc);
    const excPivot = new THREE.Group();
    const ex = -4.0;
    const ez = 124.0;
    const ey = sampleTerrainHeight(ex, ez);
    excPivot.position.set(ex, ey, ez);
    excPivot.rotation.y = 0.65;
    excPivot.add(excMesh);
    scene.add(excPivot);
    excPivot.updateMatrixWorld(true);
    const wb = new THREE.Box3().setFromObject(excPivot);
    physics.addBox(wb.min.x, wb.max.x, wb.min.y, wb.max.y, wb.min.z, wb.max.z, "quarry_excavator");
    if (island.registerLod) island.registerLod(excPivot, 260);
  });

  // ---- Breakable crystalline Gloo Wall registration ----
  const glooHitGeo = new THREE.BoxGeometry(3.75, 2.3, 0.75);
  const glooHitMat = new THREE.MeshBasicMaterial({ visible: false });

  function registerWorldGlooWall(wall, gx, gy, gz, ry) {
    wall.position.set(gx, gy, gz);
    wall.rotation.y = ry;
    scene.add(wall);
    wall.updateMatrixWorld(true);
    const wb = new THREE.Box3().setFromObject(wall);
    const boxRef = physics.addBox(wb.min.x, wb.max.x, wb.min.y, wb.max.y, wb.min.z, wb.max.z, "gloo_wall");
    const compoundRef = physics.registerGlbCompound(wall, "gloo_wall", { doubleSideWalls: true, addPropBoxes: false });
    const idx = glooWalls.length;
    const hitMesh = new THREE.Mesh(glooHitGeo, glooHitMat);
    hitMesh.position.set(gx, gy + 1.15, gz);
    hitMesh.rotation.y = ry;
    hitMesh.userData = { glooIndex: idx };
    scene.add(hitMesh);
    const mats = [];
    wall.traverse((c) => {
      if (c.isMesh && c.material && c.material.transparent) {
        c.material = c.material.clone();
        mats.push(c.material);
      }
    });
    const entry = {
      id: `gloo_${idx}`,
      mesh: wall,
      hitMesh,
      boxRef,
      compoundRef,
      mats,
      x: gx,
      y: gy,
      z: gz,
      hp: 220,
      maxHp: 220,
      destroyed: false,
    };
    glooWalls.push(entry);
    return entry;
  }

  return {
    scene,
    physics,
    colliders,
    lootItems,
    explosiveBarrels,
    glooWalls,
    registerWorldGlooWall,
    targets: [],
    zoneWall,
    zoneRing,
    water: island.water,
    matchOceanTex: island.matchOceanTex,
    matchRiverTex: island.matchRiverTex || null,
    foamRing: island.foamRing,
    radarRing: island.radarRing || null,
    clouds,
    airdrop,
    palms: [],
    birds,
    sun,
    towerStrobe: island.towerStrobe,
    updateLod: island.updateLod,
    setCarSkin,
    parkedCarSpots,
  };
}

