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
    const imgAspect = iw / Math.max(ih, 1);
    const vv = window.visualViewport;
    const vw = (vv && vv.width) ? vv.width : (window.innerWidth || 16);
    const vh = (vv && vv.height) ? vv.height : (window.innerHeight || 9);
    const viewAspect = vw / Math.max(vh, 1);
    if (viewAspect > imgAspect) {
      const s = imgAspect / viewAspect;
      lobbyBgTex.repeat.set(1, s);
      // Keep runway tarmac, fighter jet, and control tower framed on 18:9 - 21:9 phones
      lobbyBgTex.offset.set(0, (1 - s) * 0.44);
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
    lobbyBgTex = tex;
    updateBgAspect();
    if (!inVaultMode) scene.background = tex;
  });
  scene.background = new THREE.Color(0x0b1220);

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
    while (weaponShowcase.children.length > 0) {
      const old = weaponShowcase.children[0];
      weaponShowcase.remove(old);
      disposeWeaponGroup(old);
    }
    const built = buildWeaponMesh(wId, sId);
    let scale = 2.82;
    if (wId === "dmr_solaris") scale = 2.38;
    else if (wId === "sniper_apex") scale = 2.15;
    else if (wId === "smg_pulse") scale = 3.15;
    else if (wId === "pistol_viper") scale = 4.10;
    else if (wId === "sg_titan") scale = 2.65;
    else if (wId === "dmr_woodpecker") scale = 2.55;
    else if (wId === "sg_m1887") scale = 2.85;
    else if (wId === "lmg_stoner") scale = 2.25;
    else if (wId === "ar_scifi") scale = 2.62;
    else if (wId === "ar_qbz95") scale = 2.68;
    else if (wId === "ar_as3") scale = 2.64;
    else if (wId === "ar_ef88") scale = 2.68;
    else if (wId === "ar_fn_arka") scale = 2.58;
    else if (wId === "smg_msmc") scale = 3.12;
    else if (wId === "ar_sak21") scale = 2.66;
    else if (wId === "dmr_sks_sage") scale = 2.38;
    else if (wId === "sniper_kar98k") scale = 2.22;
    else if (wId === "sniper_awm_cube") scale = 2.18;
    else if (wId === "smg_p90_cat") scale = 3.05;
    else if (wId === "smg_mac10_cat") scale = 3.45;
    else if (wId === "ar_tactical") scale = 2.66;
    else if (wId === "ar_custom_mk") scale = 2.62;
    else if (wId === "melee_katana_cobra") scale = 2.55;
    built.group.scale.setScalar(scale);
    built.group.rotation.y = Math.PI * 0.5;
    built.group.updateMatrixWorld(true);
    const wb = new THREE.Box3().setFromObject(built.group);
    const wc = new THREE.Vector3();
    wb.getCenter(wc);
    built.group.position.set(-wc.x, -wc.y, -wc.z);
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
      itemShowcase.position.y = 1.24;
      loadTacticalRifleTemplate(isSoftwareGl).then((tpl) => handleLoaded(tpl, 1.95, false));
    } else if (modelId === "awm_cube") {
      itemShowcase.position.y = 1.26;
      loadGlbModel("./models/awm_cube.glb").then((tpl) => {
        if (!tpl) return;
        const wrap = new THREE.Group();
        tpl.rotation.set(Math.PI / 2, 0, Math.PI / 2);
        wrap.add(tpl);
        handleLoaded(wrap, 2.05, false);
      });
    } else if (modelId === "p90_cat_attacc") {
      itemShowcase.position.y = 1.24;
      loadGlbModel("./models/p90__cat_attacc.glb").then((tpl) => {
        if (!tpl) return;
        const wrap = new THREE.Group();
        tpl.rotation.set(Math.PI / 2, 0, Math.PI / 2);
        wrap.add(tpl);
        handleLoaded(wrap, 1.85, false);
      });
    } else if (modelId === "mac10_cat_attacc") {
      itemShowcase.position.y = 1.24;
      loadGlbModel("./models/mac-10__cat_attacc.glb").then((tpl) => {
        if (!tpl) return;
        const wrap = new THREE.Group();
        tpl.rotation.set(Math.PI / 2, 0, Math.PI / 2);
        wrap.add(tpl);
        handleLoaded(wrap, 1.65, false);
      });
    } else if (modelId === "woodpecker") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("dmr_woodpecker", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 2.05, false);
    } else if (modelId === "m1887") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("sg_m1887", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 1.92, false);
    } else if (modelId === "stoner_lmg") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("lmg_stoner", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 2.15, false);
    } else if (modelId === "sci_fi_gun") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("ar_scifi", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 1.98, false);
    } else if (modelId === "qbz95") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("ar_qbz95", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 2.0, false);
    } else if (modelId === "as3") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("ar_as3", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 2.02, false);
    } else if (modelId === "ef88_austeyr") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("ar_ef88", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 1.98, false);
    } else if (modelId === "fn_arka") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("ar_fn_arka", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 2.06, false);
    } else if (modelId === "msmc") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("smg_msmc", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 1.82, false);
    } else if (modelId === "sak21") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("ar_sak21", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 2.02, false);
    } else if (modelId === "sks_sage") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("dmr_sks_sage", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 2.14, false);
    } else if (modelId === "kar98k") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("sniper_kar98k", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 2.18, false);
    } else if (modelId === "gun_mk20") {
      itemShowcase.position.y = 1.24;
      const built = buildWeaponMesh("ar_custom_mk", "skin_default");
      built.group.rotation.y = Math.PI * 0.5;
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 2.02, false);
    } else if (modelId === "katana_cobra") {
      itemShowcase.position.y = 1.22;
      const built = buildWeaponMesh("melee_katana_cobra", "skin_default");
      built.group.rotation.set(0, Math.PI * 0.5, 0.24);
      built.group.userData.isProceduralPreview = true;
      handleLoaded(built.group, 2.05, false);
    } else if (modelId === "frag_grenade") {
      itemShowcase.position.y = 1.05;
      loadClampedGlbModel("./models/fragmentation_grenade__game_ready_3d_model.glb", {
        maxTexDim: isSoftwareGl ? 128 : 256,
        castShadow: false,
        receiveShadow: true,
        doubleSide: true,
        cacheKey: "frag_grenade_" + (isSoftwareGl ? 128 : 256),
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
      normalizeAndAttachItem(customPack, modelId === "pack_dragon_wings" ? 1.82 : 1.48, false);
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

  const vaultBgColor = new THREE.Color(0x0c1118);
  function setVaultMode(enabled) {
    const flag = !!enabled;
    if (flag === inVaultMode) return;
    inVaultMode = flag;
    if (flag) {
      scene.background = vaultBgColor;
      lobbyFloor.visible = true;
      lobbyShadowFloor.visible = false;
      lobbyFloor.material.color.setHex(0x161d26);
      lobbyFloor.material.roughness = 0.72;
      motes.visible = true;
      moteMat.color.setHex(0x9fb2c6);
      moteMat.opacity = 0.22;
      weaponKeyLight.intensity = 3.2;
      weaponBackRim.intensity = 1.9;
    } else {
      scene.background = lobbyBgTex || new THREE.Color(0x1c222a);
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
    chiselShowcase: null,
    chiselTurntable: null,
    chiselRing: null,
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

  // Rich sunlit tropical Battle Royale lighting with crisp player-following shadow frustum
  const hemi = new THREE.HemisphereLight(0xd2f1ff, 0x4c6838, 1.28);
  scene.add(hemi);

  const sun = new THREE.DirectionalLight(0xfff4d6, 2.45);
  sun.position.set(85, 130, 62);
  sun.castShadow = !isSoftwareGl;
  sun.shadow.mapSize.set(isSoftwareGl ? 512 : 2048, isSoftwareGl ? 512 : 2048);
  sun.shadow.bias = -0.00045;
  sun.shadow.normalBias = 0.03;
  sun.shadow.camera.near = 20;
  sun.shadow.camera.far = 300;
  const shadowSpan = 72;
  sun.shadow.camera.left = -shadowSpan;
  sun.shadow.camera.right = shadowSpan;
  sun.shadow.camera.top = shadowSpan;
  sun.shadow.camera.bottom = -shadowSpan;
  scene.add(sun);
  scene.add(sun.target);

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

  loadClampedGlbModel("./models/projeto_estrutural_-_bahia_construcao.glb", {
    maxTexDim: isSoftwareGl ? 128 : 256,
    castShadow: !isSoftwareGl,
    receiveShadow: true,
    doubleSide: true,
    cacheKey: "bahia_site_" + (isSoftwareGl ? 128 : 256),
  }).then((siteRaw) => {
    if (!siteRaw || siteRaw.children.length === 0) return;
    siteRaw.updateMatrixWorld(true);
    const b = new THREE.Box3().setFromObject(siteRaw);
    const sz = new THREE.Vector3();
    const ctr = new THREE.Vector3();
    b.getSize(sz);
    b.getCenter(ctr);
    const maxDim = Math.max(sz.x, sz.y, sz.z, 0.01);
    const s = 14.5 / maxDim;
    const wrap = new THREE.Group();
    const inner = siteRaw.clone(true);
    inner.scale.setScalar(s);
    inner.position.set(-ctr.x * s, -b.min.y * s, -ctr.z * s);
    wrap.add(inner);
    const sx = 96, szPos = -64; // Vila Nova construction yard
    const gy = getGroundedY(sx, szPos);
    wrap.position.set(sx, gy - 0.15, szPos);
    wrap.rotation.y = 0.25;
    scene.add(wrap);
    wrap.updateMatrixWorld(true);
    const wb = new THREE.Box3().setFromObject(wrap);
    physics.addBox(wb.min.x, wb.max.x, wb.min.y, wb.max.y, wb.min.z, wb.max.z, "bahia_construcao");
    island.registerLod(wrap, 240);
  });

  // ---- Favela houses & Brazilian São João bunting flags in Vila Nova ----
  loadClampedGlbModel("./models/favela_house.glb", {
    maxTexDim: isSoftwareGl ? 128 : 256,
    castShadow: !isSoftwareGl,
    receiveShadow: true,
    doubleSide: true,
    cacheKey: "favela_house_" + (isSoftwareGl ? 128 : 256),
  }).then((houseRaw) => {
    if (!houseRaw || houseRaw.children.length === 0) return;
    houseRaw.updateMatrixWorld(true);
    const hb = new THREE.Box3().setFromObject(houseRaw);
    const hsz = new THREE.Vector3();
    const hctr = new THREE.Vector3();
    hb.getSize(hsz);
    hb.getCenter(hctr);
    const hs = 9.5 / Math.max(hsz.x, hsz.y, hsz.z, 0.01);
    [
      { x: 84, z: -84, ry: 0.38 },
      { x: 114, z: -92, ry: -0.45 },
    ].forEach(({ x, z, ry }) => {
      const wrap = new THREE.Group();
      const inner = houseRaw.clone(true);
      inner.scale.setScalar(hs);
      inner.position.set(-hctr.x * hs, -hb.min.y * hs, -hctr.z * hs);
      wrap.add(inner);
      const gy = getGroundedY(x, z);
      wrap.position.set(x, gy - 0.12, z);
      wrap.rotation.y = ry;
      scene.add(wrap);
      wrap.updateMatrixWorld(true);
      const wb = new THREE.Box3().setFromObject(wrap);
      physics.addBox(wb.min.x, wb.max.x, wb.min.y, wb.max.y, wb.min.z, wb.max.z, "favela_house");
      island.registerLod(wrap, 260);
    });
  });

  loadClampedGlbModel("./models/bandeirolas_de_sao_joao_-_gratis.glb", {
    maxTexDim: isSoftwareGl ? 128 : 256,
    castShadow: false,
    receiveShadow: false,
    doubleSide: true,
    cacheKey: "bandeirolas_" + (isSoftwareGl ? 128 : 256),
  }).then((flagRaw) => {
    if (!flagRaw || flagRaw.children.length === 0) return;
    flagRaw.updateMatrixWorld(true);
    const fb = new THREE.Box3().setFromObject(flagRaw);
    const fsz = new THREE.Vector3();
    const fctr = new THREE.Vector3();
    fb.getSize(fsz);
    fb.getCenter(fctr);
    const fs = 13.0 / Math.max(fsz.x, fsz.z, 0.01);
    [
      { x: 98, z: -68, ry: 0.18 },
      { x: 112, z: -52, ry: -0.35 },
    ].forEach(({ x, z, ry }) => {
      const wrap = new THREE.Group();
      const inner = flagRaw.clone(true);
      inner.scale.setScalar(fs);
      inner.position.set(-fctr.x * fs, -fctr.y * fs, -fctr.z * fs);
      wrap.add(inner);
      const gy = getGroundedY(x, z);
      wrap.position.set(x, gy + 4.8, z);
      wrap.rotation.y = ry;
      scene.add(wrap);
      island.registerLod(wrap, 220);
    });
  });

  loadClampedGlbModel("./models/free_fire_building.glb", {
    maxTexDim: isSoftwareGl ? 128 : 256,
    castShadow: !isSoftwareGl,
    receiveShadow: true,
    doubleSide: true,
    cacheKey: "ff_building_" + (isSoftwareGl ? 128 : 256),
  }).then((bRaw) => {
    if (!bRaw || bRaw.children.length === 0) return;
    bRaw.updateMatrixWorld(true);
    const bb = new THREE.Box3().setFromObject(bRaw);
    const bsz = new THREE.Vector3();
    const bctr = new THREE.Vector3();
    bb.getSize(bsz);
    bb.getCenter(bctr);
    const bs = 15.0 / Math.max(bsz.x, bsz.y, bsz.z, 0.01);
    [
      { x: -92, z: -52, ry: 0.25 },
      { x: -142, z: 72, ry: 1.45 },
    ].forEach(({ x, z, ry }) => {
      const wrap = new THREE.Group();
      const inner = bRaw.clone(true);
      inner.scale.setScalar(bs);
      inner.position.set(-bctr.x * bs, -bb.min.y * bs, -bctr.z * bs);
      wrap.add(inner);
      const gy = getGroundedY(x, z);
      wrap.position.set(x, gy - 0.14, z);
      wrap.rotation.y = ry;
      scene.add(wrap);
      wrap.updateMatrixWorld(true);
      const wb = new THREE.Box3().setFromObject(wrap);
      physics.addBox(wb.min.x, wb.max.x, wb.min.y, wb.max.y, wb.min.z, wb.max.z, "free_fire_building");
      island.registerLod(wrap, 260);
    });
  });

  loadClampedGlbModel("./models/beacon_tower.glb", {
    maxTexDim: isSoftwareGl ? 128 : 256,
    castShadow: !isSoftwareGl,
    receiveShadow: false,
    doubleSide: true,
    cacheKey: "beacon_tower_" + (isSoftwareGl ? 128 : 256),
  }).then((tRaw) => {
    if (!tRaw || tRaw.children.length === 0) return;
    tRaw.updateMatrixWorld(true);
    const tb = new THREE.Box3().setFromObject(tRaw);
    const tsz = new THREE.Vector3();
    const tctr = new THREE.Vector3();
    tb.getSize(tsz);
    tb.getCenter(tctr);
    const ts = 14.0 / Math.max(tsz.y, 0.01);
    [
      { x: 32, z: -118, ry: 0.2 },
      { x: 138, z: 62, ry: -0.4 },
    ].forEach(({ x, z, ry }) => {
      const wrap = new THREE.Group();
      const inner = tRaw.clone(true);
      inner.scale.setScalar(ts);
      inner.position.set(-tctr.x * ts, -tb.min.y * ts, -tctr.z * ts);
      wrap.add(inner);
      const gy = getGroundedY(x, z);
      wrap.position.set(x, gy - 0.1, z);
      wrap.rotation.y = ry;
      scene.add(wrap);
      wrap.updateMatrixWorld(true);
      const wb = new THREE.Box3().setFromObject(wrap);
      physics.addBox(wb.min.x, wb.max.x, wb.min.y, wb.max.y, wb.min.z, wb.max.z, "beacon_tower");
      island.registerLod(wrap, 290);
    });
  });

  loadClampedGlbModel("./models/choto_ghar_free_fire.glb", {
    maxTexDim: isSoftwareGl ? 128 : 256,
    castShadow: !isSoftwareGl,
    receiveShadow: true,
    doubleSide: true,
    cacheKey: "choto_ghar_" + (isSoftwareGl ? 128 : 256),
  }).then((cRaw) => {
    if (!cRaw || cRaw.children.length === 0) return;
    cRaw.updateMatrixWorld(true);
    const cb = new THREE.Box3().setFromObject(cRaw);
    const csz = new THREE.Vector3();
    const cctr = new THREE.Vector3();
    cb.getSize(csz);
    cb.getCenter(cctr);
    const cs = 10.5 / Math.max(csz.x, csz.y, csz.z, 0.01);
    [
      { x: 118, z: -60, ry: -0.35 },
      { x: 108, z: 74, ry: 0.45 },
    ].forEach(({ x, z, ry }) => {
      const wrap = new THREE.Group();
      const inner = cRaw.clone(true);
      inner.scale.setScalar(cs);
      inner.position.set(-cctr.x * cs, -cb.min.y * cs, -cctr.z * cs);
      wrap.add(inner);
      const gy = getGroundedY(x, z);
      wrap.position.set(x, gy - 0.12, z);
      wrap.rotation.y = ry;
      scene.add(wrap);
      wrap.updateMatrixWorld(true);
      const wb = new THREE.Box3().setFromObject(wrap);
      physics.addBox(wb.min.x, wb.max.x, wb.min.y, wb.max.y, wb.min.z, wb.max.z, "choto_ghar");
      island.registerLod(wrap, 250);
    });
  });

  loadClampedGlbModel("./models/favela_brasileira.glb", {
    maxTexDim: isSoftwareGl ? 128 : 256,
    castShadow: !isSoftwareGl,
    receiveShadow: true,
    doubleSide: true,
    cacheKey: "favela_brasileira_" + (isSoftwareGl ? 128 : 256),
  }).then((fbRaw) => {
    if (!fbRaw || fbRaw.children.length === 0) return;
    fbRaw.updateMatrixWorld(true);
    const fb = new THREE.Box3().setFromObject(fbRaw);
    const fsz = new THREE.Vector3();
    const fctr = new THREE.Vector3();
    fb.getSize(fsz);
    fb.getCenter(fctr);
    const fs = 18.0 / Math.max(fsz.x, fsz.y, fsz.z, 0.01);
    const wrap = new THREE.Group();
    const inner = fbRaw.clone(true);
    inner.scale.setScalar(fs);
    inner.position.set(-fctr.x * fs, -fb.min.y * fs, -fctr.z * fs);
    wrap.add(inner);
    const fx = 128, fz = -56;
    const gy = getGroundedY(fx, fz);
    wrap.position.set(fx, gy - 0.15, fz);
    wrap.rotation.y = -0.25;
    scene.add(wrap);
    wrap.updateMatrixWorld(true);
    const wb = new THREE.Box3().setFromObject(wrap);
    physics.addBox(wb.min.x, wb.max.x, wb.min.y, wb.max.y, wb.min.z, wb.max.z, "favela_brasileira");
    island.registerLod(wrap, 260);
  });

  // ---- New scenery GLB models extracted from so-alterados.zip (clamped textures, road-safe placement) ----
  const placeSoAlteradosScenery = (fileName, targetSize, byHeight, baseRadius, turnOffset, maxSlope = 0.75) => {
    const cacheTag = fileName.replace(/[^a-z0-9]/gi, "_");
    loadClampedGlbModel("./models/" + fileName, {
      maxTexDim: isSoftwareGl ? 256 : 512,
      castShadow: !isSoftwareGl,
      receiveShadow: true,
      doubleSide: true,
      cacheKey: `${cacheTag}_${isSoftwareGl ? 256 : 512}`,
    }).then((raw) => {
      if (!raw || raw.children.length === 0) return;
      raw.updateMatrixWorld(true);
      CITIES.forEach((city, ci) => {
        const obj = raw.clone(true);
        obj.rotation.y = turnOffset + (ci % 4) * (Math.PI * 0.5);
        obj.updateMatrixWorld(true);
        let box = new THREE.Box3().setFromObject(obj);
        const dim = new THREE.Vector3();
        box.getSize(dim);
        const ref = byHeight ? dim.y : Math.max(dim.x, dim.z);
        if (!Number.isFinite(ref) || ref <= 0.01) return;
        obj.scale.multiplyScalar(targetSize / ref);
        obj.updateMatrixWorld(true);
        box = new THREE.Box3().setFromObject(obj);
        const half = box.getSize(new THREE.Vector3()).multiplyScalar(0.5);
        const mid = box.getCenter(new THREE.Vector3());
        let placed = false;
        for (let pass = 0; pass < 2 && !placed; pass++) {
          const roadPad = pass === 0 ? 2.2 : 0.8;
          const slopeLim = pass === 0 ? maxSlope : maxSlope + 1.1;
          for (let i = 0; i < 96; i++) {
            const ang = i * 2.39996 + ci * 1.1;
            const r = baseRadius + (i % 10) * 3.4;
            const x = city.x + Math.cos(ang) * r;
            const z = city.z + Math.sin(ang) * r;
            const y = getGroundedY(x, z);
            if (y < 0.9) continue;
            const checks = [[-half.x, -half.z], [half.x, -half.z], [-half.x, half.z], [half.x, half.z], [0, 0]];
            if (checks.some(([dx, dz]) => isPointNearRoad(x + dx, z + dz, roadPad) || Math.abs(getGroundedY(x + dx, z + dz) - y) > slopeLim)) continue;
            const shrink = pass === 0 ? 1.0 : 0.6;
            if (physics.colliders.some((c) => x + half.x * shrink > c.minX && x - half.x * shrink < c.maxX && z + half.z * shrink > c.minZ && z - half.z * shrink < c.maxZ)) continue;
            obj.position.set(x - mid.x, y - box.min.y - 0.12, z - mid.z);
            scene.add(obj);
            physics.addBox(x - half.x, x + half.x, y - 0.1, y + half.y * 2, z - half.z, z + half.z, cacheTag);
            island.registerLod(obj, 260);
            placed = true;
            break;
          }
        }
      });
    });
  };
  placeSoAlteradosScenery("free_fire_building__-_home.glb", 13.5, false, 16, 0, 1.1);
  placeSoAlteradosScenery("free_fire_house.glb", 11.0, false, 20, 0.4, 1.1);
  placeSoAlteradosScenery("free_fire_solo_house_by_no_rules_yt.glb", 10.5, false, 24, Math.PI * 0.5, 1.1);
  placeSoAlteradosScenery("casa_a.glb", 12.5, false, 18, 0.2, 1.2);
  placeSoAlteradosScenery("casa_b.glb", 11.5, false, 22, -0.35, 1.2);
  placeSoAlteradosScenery("casa_fazenda.glb", 12.0, false, 26, Math.PI * 0.25, 1.3);
  placeSoAlteradosScenery("free_fire_rock.glb", 2.4, true, 32, 0, 1.6);
  placeSoAlteradosScenery("free-fire-smoke-drum.glb", 1.25, true, 10, 0, 1.1);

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
    ar_custom_mk:   { name: "MK-20 TÁTICO",   color: 0x38bdf8, beam: 0x7dd3fc },
    melee_katana_cobra: { name: "KATANA COBRA", color: 0xef4444, beam: 0xf87171 },
    AMMO:           { name: "Caixa Tática (Munição + Gelo)", color: 0xfacc15, beam: 0xfacc15 },
    MED:            { name: "Kit Médico + Colete",           color: 0x10b981, beam: 0x34d399 },
  };
  const lootSpawns = [
    // SOLARIS CITY
    [-106, -34, "ar_valkyrie"], [-98, -40, "sg_titan"], [-114, -46, "smg_pulse"],
    [-102, -52, "pistol_viper"], [-112, -26, "AMMO"], [-96, -28, "MED"], [-109, -39, "dmr_woodpecker"],
    [-94, -46, "ar_qbz95"], [-100, -32, "smg_p90_cat"], [-104, -44, "ar_custom_mk"], [-110, -49, "ar_as3"],
    // FORTE MILITAR
    [6, -118, "ar_valkyrie"], [18, -122, "sniper_apex"], [-12, -130, "dmr_solaris"],
    [22, -114, "sg_titan"], [0, -126, "AMMO"], [-6, -114, "MED"], [12, -128, "lmg_stoner"],
    [28, -120, "sniper_kar98k"], [10, -112, "sniper_awm_cube"], [14, -120, "melee_katana_cobra"], [-4, -122, "ar_fn_arka"],
    // VILA NOVA (now featuring Favela houses, Choto Ghar & São João flags!)
    [108, -40, "ar_valkyrie"], [118, -48, "smg_pulse"], [102, -52, "sg_m1887"],
    [122, -34, "pistol_viper"], [112, -54, "AMMO"], [106, -32, "MED"], [94, -76, "ar_scifi"],
    [102, -62, "ar_qbz95"], [116, -38, "smg_mac10_cat"], [120, -56, "melee_katana_cobra"], [110, -46, "ar_ef88"],
    // PORTO SOLARIS
    [-122, 66, "ar_valkyrie"], [-134, 58, "sg_m1887"], [-118, 82, "smg_pulse"],
    [-136, 76, "dmr_solaris"], [-126, 60, "AMMO"], [-114, 70, "MED"], [-130, 68, "lmg_stoner"],
    [-138, 66, "sniper_kar98k"], [-124, 76, "ar_tactical"], [-118, 64, "ar_custom_mk"], [-128, 72, "smg_msmc"],
    // VALE SOMBRIO
    [2, 120, "ar_valkyrie"], [14, 128, "sniper_apex"], [-10, 132, "sg_titan"],
    [6, 138, "smg_pulse"], [-4, 114, "AMMO"], [12, 116, "MED"], [10, 120, "dmr_woodpecker"],
    [-12, 122, "ar_qbz95"], [20, 124, "smg_p90_cat"], [8, 128, "ar_sak21"],
    // COSTA DOURADA
    [120, 68, "ar_valkyrie"], [132, 78, "smg_pulse"], [114, 86, "dmr_solaris"],
    [128, 90, "pistol_viper"], [124, 62, "AMMO"], [112, 74, "MED"], [122, 80, "ar_scifi"],
    [134, 66, "sniper_kar98k"], [118, 76, "smg_mac10_cat"], [126, 72, "dmr_sks_sage"],
    // Central island crossroads & peaks (easy early pickup right after drop!)
    [-16, 18, "sniper_apex"], [-22, 54, "ar_valkyrie"], [28, 14, "sg_m1887"],
    [34, 58, "smg_pulse"], [-54, 4, "ar_scifi"], [0, 0, "dmr_woodpecker"],
    [14, 8, "sniper_awm_cube"], [-12, -10, "ar_tactical"],
    [8, -6, "MED"], [-6, -4, "AMMO"],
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

