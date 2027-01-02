import * as THREE from "./three/three.module.min.js";
import {
  TERRAIN_SIZE,
  WATER_LEVEL,
  OCEAN_LEVEL,
  CITIES,
  RIVER_POINTS,
  BRIDGES,
  PIERS,
  SEA_STACKS,
  ROADS,
  ROAD_JUNCTIONS,
  smoothstep,
  getShoreRadius,
  getRiverInfo,
  getRiverWidthAtT,
  sampleIslandHeight,
  isPointNearRoad,
  isPointOnBridge,
} from "./solaris_map.js";
import {
  makeHelipadDeckTexture,
  makeTerrainDetailTexture,
  makeTerrainBumpTexture,
  makeRoadTexture,
  makeStreetTexture,
  makeOceanWaveTexture,
  makeOceanBumpTexture,
  makeWoodPlankTexture,
  makeWoodBarkTexture,
  makeMilitaryConcreteTexture,
  makeCorrugatedContainerTexture,
  makeGlowSpriteTexture,
} from "./textures.js";

/**
 * Builds a lush 6-frond arched tropical palm crown in a single BufferGeometry
 * so all 70+ coastal palms render in just 2 InstancedMesh draw calls!
 */
function buildPalmCrownGeometry() {
  const fronds = 7;
  const segs = 4;
  // Build clean non-indexed triangles directly for rock-solid normals & zero indexing bugs
  const triPos = [];
  for (let f = 0; f < fronds; f++) {
    const a = (f / fronds) * Math.PI * 2;
    const dx = Math.cos(a);
    const dz = Math.sin(a);
    const rx = -dz;
    const rz = dx;
    const frondLen = f % 2 === 0 ? 3.55 : 2.95;
    const maxW = f % 2 === 0 ? 0.72 : 0.58;
    const droop = f % 2 === 0 ? 1.95 : 1.32;
    const spine = [];
    for (let s = 0; s <= segs; s++) {
      const t = s / segs;
      const dist = t * frondLen;
      const y = Math.sin(t * Math.PI * 0.75) * 0.66 - t * t * droop;
      const w = s === segs ? 0.03 : maxW * Math.sin(Math.min(1, t * 1.05 + 0.12) * Math.PI * 0.88);
      spine.push({
        l: [dx * dist - rx * w, y - 0.10 * t, dz * dist - rz * w],
        c: [dx * dist, y + 0.16 * (1 - t * 0.4), dz * dist],
        r: [dx * dist + rx * w, y - 0.10 * t, dz * dist + rz * w],
      });
    }
    for (let s = 0; s < segs; s++) {
      const p0 = spine[s];
      const p1 = spine[s + 1];
      triPos.push(...p0.l, ...p0.c, ...p1.c, ...p0.l, ...p1.c, ...p1.l);
      triPos.push(...p0.c, ...p0.r, ...p1.r, ...p0.c, ...p1.r, ...p1.c);
    }
  }
  const geo = new THREE.BufferGeometry();
  geo.setAttribute("position", new THREE.Float32BufferAttribute(triPos, 3));
  geo.computeVertexNormals();
  return geo;
}

function makeDirtTrailTexture() {
  const c = document.createElement("canvas");
  c.width = 256;
  c.height = 256;
  const ctx = c.getContext("2d");
  ctx.fillStyle = "#9b764e";
  ctx.fillRect(0, 0, 256, 256);
  for (let i = 0; i < 650; i++) {
    const x = Math.random() * 256;
    const y = Math.random() * 256;
    ctx.fillStyle = Math.random() > 0.5 ? "rgba(214,180,128,0.22)" : "rgba(74,52,32,0.24)";
    ctx.fillRect(x, y, 2 + Math.random() * 4, 2 + Math.random() * 4);
  }
  // Soft wheel ruts
  ctx.fillStyle = "rgba(86,60,36,0.22)";
  ctx.fillRect(54, 0, 32, 256);
  ctx.fillRect(170, 0, 32, 256);
  const tex = new THREE.CanvasTexture(c);
  tex.wrapS = THREE.RepeatWrapping;
  tex.wrapT = THREE.RepeatWrapping;
  tex.repeat.set(1, 1);
  if (typeof THREE.SRGBColorSpace !== "undefined") tex.colorSpace = THREE.SRGBColorSpace;
  return tex;
}

function makeRunwayTexture() {
  const c = document.createElement("canvas");
  c.width = 256;
  c.height = 512;
  const ctx = c.getContext("2d");
  ctx.fillStyle = "#3a424d";
  ctx.fillRect(0, 0, 256, 512);
  ctx.fillStyle = "rgba(255,255,255,0.08)";
  for (let i = 0; i < 400; i++) ctx.fillRect(Math.random() * 256, Math.random() * 512, 2, 2);
  // Side markings
  ctx.fillStyle = "#eab308";
  ctx.fillRect(14, 0, 6, 512);
  ctx.fillRect(236, 0, 6, 512);
  // Center dashed line
  ctx.fillStyle = "#f8fafc";
  for (let y = 20; y < 492; y += 56) {
    ctx.fillRect(123, y, 10, 32);
  }
  // Threshold zebra stripes
  for (let i = 0; i < 6; i++) {
    ctx.fillRect(36 + i * 32, 18, 16, 40);
    ctx.fillRect(36 + i * 32, 454, 16, 40);
  }
  const tex = new THREE.CanvasTexture(c);
  if (typeof THREE.SRGBColorSpace !== "undefined") tex.colorSpace = THREE.SRGBColorSpace;
  return tex;
}

/**
 * Smooths a polyline using Catmull-Rom interpolation so curves flow cleanly without pinched corners.
 */
function smoothPolyline(pts, samplesPerSeg = 6) {
  if (pts.length <= 2) return pts.slice();
  const out = [];
  const n = pts.length;
  for (let i = 0; i < n - 1; i++) {
    const p0 = pts[Math.max(0, i - 1)];
    const p1 = pts[i];
    const p2 = pts[i + 1];
    const p3 = pts[Math.min(n - 1, i + 2)];
    for (let s = 0; s < samplesPerSeg; s++) {
      const t = s / samplesPerSeg;
      const t2 = t * t;
      const t3 = t2 * t;
      const x = 0.5 * ((2 * p1[0]) + (-p0[0] + p2[0]) * t + (2 * p0[0] - 5 * p1[0] + 4 * p2[0] - p3[0]) * t2 + (-p0[0] + 3 * p1[0] - 3 * p2[0] + p3[0]) * t3);
      const z = 0.5 * ((2 * p1[1]) + (-p0[1] + p2[1]) * t + (2 * p0[1] - 5 * p1[1] + 4 * p2[1] - p3[1]) * t2 + (-p0[1] + 3 * p1[1] - 3 * p2[1] + p3[1]) * t3);
      out.push([x, z]);
    }
  }
  out.push(pts[n - 1]);
  return out;
}

/**
 * Generates an organic polyline ribbon draped flush on the finalized terrain mesh
 * with correct +Y upward normals, miter-clamped width to prevent corner folding,
 * and world-space UV scaling so dashed road lines NEVER strobe or stretch.
 */
function buildDrapedRibbonGeometry(
  pts,
  widthOrFn,
  yOffset = 0.10,
  sampleStep = 2.8,
  heightFn = sampleIslandHeight,
  uvTileMeters = 12.0,
  smooth = false,
  skirtDrop = 0
) {
  const srcPts = smooth ? smoothPolyline(pts, 6) : pts;
  const dense = [];
  for (let i = 0; i < srcPts.length - 1; i++) {
    const [x1, z1] = srcPts[i];
    const [x2, z2] = srcPts[i + 1];
    const segLen = Math.hypot(x2 - x1, z2 - z1);
    const steps = Math.max(1, Math.ceil(segLen / sampleStep));
    for (let s = 0; s < steps; s++) {
      const t = s / steps;
      dense.push([x1 + (x2 - x1) * t, z1 + (z2 - z1) * t]);
    }
  }
  dense.push(srcPts[srcPts.length - 1]);

  const positions = [];
  const uvs = [];
  const indices = [];
  let accumDist = 0;
  const isWidthFn = typeof widthOrFn === "function";
  const hasSkirt = skirtDrop > 0;
  const stride = hasSkirt ? 4 : 2; // [leftTop, rightTop, leftSkirt, rightSkirt]

  for (let i = 0; i < dense.length; i++) {
    const u = i / Math.max(1, dense.length - 1);
    const [cx, cz] = dense[i];
    const prev = dense[Math.max(0, i - 1)];
    const next = dense[Math.min(dense.length - 1, i + 1)];

    // Segment unit tangents for accurate miter-scaled corner normal (zero pinching!)
    let t1x = cx - prev[0];
    let t1z = cz - prev[1];
    const l1 = Math.hypot(t1x, t1z);
    let t2x = next[0] - cx;
    let t2z = next[1] - cz;
    const l2 = Math.hypot(t2x, t2z);

    if (l1 > 1e-4) { t1x /= l1; t1z /= l1; } else { t1x = t2x / (l2 || 1); t1z = t2z / (l2 || 1); }
    if (l2 > 1e-4) { t2x /= l2; t2z /= l2; } else { t2x = t1x; t2z = t1z; }

    let rx = -(t1z + t2z);
    let rz = t1x + t2x;
    const rLen = Math.hypot(rx, rz);
    if (rLen > 1e-4) { rx /= rLen; rz /= rLen; } else { rx = -t1z; rz = t1x; }
    // Scale half-width by 1/dot(miter, segNormal) clamped to [1..1.45] to preserve crisp road width at corners
    const n2x = -t2z;
    const n2z = t2x;
    const miterCos = Math.max(0.68, Math.abs(rx * n2x + rz * n2z));
    const miterScale = Math.min(1.45, 1.0 / miterCos);

    if (i > 0) accumDist += l1;

    const hw = (isWidthFn ? widthOrFn(u) : widthOrFn) * 0.5 * miterScale;
    const lx = cx - rx * hw;
    const lz = cz - rz * hw;
    const rrX = cx + rx * hw;
    const rrZ = cz + rz * hw;

    // Sample center + edges so the top deck stays smooth and never dips under a triangle face
    const cy = heightFn(cx, cz, u);
    const lyRaw = heightFn(lx, lz, u);
    const ryRaw = heightFn(rrX, rrZ, u);
    const ly = Math.max(lyRaw, cy - 0.03) + yOffset;
    const ry = Math.max(ryRaw, cy - 0.03) + yOffset;

    const vCoord = accumDist / uvTileMeters;
    positions.push(lx, ly, lz, rrX, ry, rrZ);
    uvs.push(0, vCoord, 1, vCoord);
    if (hasSkirt) {
      positions.push(lx, Math.min(lyRaw, ly) - skirtDrop, lz, rrX, Math.min(ryRaw, ry) - skirtDrop, rrZ);
      uvs.push(0, vCoord, 1, vCoord);
    }

    if (i < dense.length - 1) {
      const b = i * stride;
      const n = (i + 1) * stride;
      // Top surface (+Y CCW winding)
      indices.push(b, b + 1, n, b + 1, n + 1, n);
      if (hasSkirt) {
        // Left bevel skirt tucking into terrain
        indices.push(b + 2, b, n + 2, b, n, n + 2);
        // Right bevel skirt tucking into terrain
        indices.push(b + 1, b + 3, n + 1, b + 3, n + 3, n + 1);
      }
    }
  }

  const geo = new THREE.BufferGeometry();
  geo.setAttribute("position", new THREE.Float32BufferAttribute(positions, 3));
  geo.setAttribute("uv", new THREE.Float32BufferAttribute(uvs, 2));
  geo.setIndex(indices);
  geo.computeVertexNormals();
  return geo;
}

/**
 * Generates a terrain-conformed asphalt intersection disc so junction hubs never
 * slice into slopes or float above downhill edges.
 */
function buildConformedHubGeometry(cx, cz, radius, yOffset, heightFn, segs = 20) {
  const positions = [cx, heightFn(cx, cz) + yOffset, cz];
  const indices = [];
  for (let i = 0; i <= segs; i++) {
    const a = (i / segs) * Math.PI * 2;
    const vx = cx + Math.cos(a) * radius;
    const vz = cz + Math.sin(a) * radius;
    positions.push(vx, heightFn(vx, vz) + yOffset, vz);
    if (i > 0) {
      indices.push(0, i + 1, i);
    }
  }
  const geo = new THREE.BufferGeometry();
  geo.setAttribute("position", new THREE.Float32BufferAttribute(positions, 3));
  geo.setIndex(indices);
  geo.computeVertexNormals();
  return geo;
}

/**
 * Generates a solid 3D arched concrete parapet guardrail wall resting flush on a bridge deck.
 */
function buildBridgeParapetGeometry(x1, z1, x2, z2, sideOffsetX, sideOffsetZ, thickness, height, heightAtU, steps = 10) {
  const positions = [];
  const indices = [];
  const hw = thickness * 0.5;
  const dx = x2 - x1;
  const dz = z2 - z1;
  const len = Math.hypot(dx, dz) || 1;
  const rx = -dz / len;
  const rz = dx / len;
  for (let i = 0; i <= steps; i++) {
    const u = i / steps;
    const cx = x1 + dx * u + sideOffsetX;
    const cz = z1 + dz * u + sideOffsetZ;
    const y0 = heightAtU(cx, cz, u) - 0.12;
    const y1 = heightAtU(cx, cz, u) + height;
    const lx = cx - rx * hw;
    const lz = cz - rz * hw;
    const rrX = cx + rx * hw;
    const rrZ = cz + rz * hw;
    // 0: leftBot, 1: rightBot, 2: leftTop, 3: rightTop
    positions.push(lx, y0, lz, rrX, y0, rrZ, lx, y1, lz, rrX, y1, rrZ);
    if (i < steps) {
      const b = i * 4;
      const n = (i + 1) * 4;
      // Top cap
      indices.push(b + 2, b + 3, n + 2, b + 3, n + 3, n + 2);
      // Left wall face
      indices.push(b, b + 2, n, b + 2, n + 2, n);
      // Right wall face
      indices.push(b + 3, b + 1, n + 3, b + 1, n + 1, n + 3);
    }
  }
  const geo = new THREE.BufferGeometry();
  geo.setAttribute("position", new THREE.Float32BufferAttribute(positions, 3));
  geo.setIndex(indices);
  geo.computeVertexNormals();
  return geo;
}

/**
 * Generates an organic closed shoreline ribbon following getShoreRadius(angle).
 */
function buildCoastalFoamRibbon(rOffset, bandWidth, yPos, segments = 128) {
  const positions = [];
  const indices = [];
  for (let i = 0; i <= segments; i++) {
    const a = (i / segments) * Math.PI * 2;
    const sr = getShoreRadius(a) + rOffset;
    const rIn = sr - bandWidth * 0.5;
    const rOut = sr + bandWidth * 0.5;
    positions.push(Math.cos(a) * rIn, yPos, Math.sin(a) * rIn);
    positions.push(Math.cos(a) * rOut, yPos, Math.sin(a) * rOut);
    if (i < segments) {
      const b = i * 2;
      indices.push(b, b + 2, b + 1, b + 1, b + 2, b + 3);
    }
  }
  const geo = new THREE.BufferGeometry();
  geo.setAttribute("position", new THREE.Float32BufferAttribute(positions, 3));
  geo.setIndex(indices);
  geo.computeVertexNormals();
  return geo;
}

export function buildSolarisIsland(scene, physics, isSoftwareGl = false) {
  const lodEntries = []; // { obj, maxDist } for lightweight Android distance culling
  const registerLod = (obj, maxDist) => {
    lodEntries.push({ obj, maxDistSq: maxDist * maxDist });
  };

  // ---- 1. DETAILED 580m TROPICAL TERRAIN WITH ROAD BED LEVELING & SMOOTH BIOMES ----
  const segs = isSoftwareGl ? 104 : 128;
  const terrainGeo = new THREE.PlaneGeometry(TERRAIN_SIZE, TERRAIN_SIZE, segs, segs);
  terrainGeo.rotateX(-Math.PI / 2);
  const posAttr = terrainGeo.attributes.position;
  const rowStride = segs + 1;
  const halfSize = TERRAIN_SIZE * 0.5;
  const cellSize = TERRAIN_SIZE / segs;

  // Precompute smoothed road polylines ONCE so both leveling & ribbons match 1:1
  const preparedRoads = ROADS.map((road) => ({
    ...road,
    densePts: road.smooth ? smoothPolyline(road.pts, 6) : road.pts,
  }));

  // First pass: base heightfield + carve sand slightly lower under coastal piers so planks stay clean
  for (let i = 0; i < posAttr.count; i++) {
    const x = posAttr.getX(i);
    const z = posAttr.getZ(i);
    let y = sampleIslandHeight(x, z);

    // Gently depress beach beneath the oceanward section of piers so sand never pokes through
    for (let p = 0; p < PIERS.length; p++) {
      const pier = PIERS[p];
      const dx = x - pier.x;
      const dz = z - pier.z;
      const cosA = Math.cos(-pier.rotY);
      const sinA = Math.sin(-pier.rotY);
      const lx = dx * cosA - dz * sinA;
      const lz = dx * sinA + dz * cosA;
      if (Math.abs(lx) < pier.width * 0.9 && Math.abs(lz) < pier.len * 0.6) {
        const edge = 1.0 - smoothstep(pier.width * 0.55, pier.width * 0.9, Math.abs(lx));
        y = Math.min(y, Math.max(-1.4, (pier.y - 0.85) * edge + y * (1 - edge)));
      }
    }
    posAttr.setY(i, y);
  }

  // Second pass: weighted smooth roadbed leveling so roads sit flat with zero intersection ridges!
  const flattenTargetSum = new Float32Array(posAttr.count);
  const flattenWeightSum = new Float32Array(posAttr.count);
  const flattenMaxWeight = new Float32Array(posAttr.count);
  for (let r = 0; r < preparedRoads.length; r++) {
    const road = preparedRoads[r];
    if (road.kind === "dirt") continue;
    const pts = road.densePts;
    const halfW = road.w * 0.5;
    const padOuter = halfW + 5.2;
    for (let s = 0; s < pts.length - 1; s++) {
      const [x1, z1] = pts[s];
      const [x2, z2] = pts[s + 1];
      const minX = Math.min(x1, x2) - padOuter;
      const maxX = Math.max(x1, x2) + padOuter;
      const minZ = Math.min(z1, z2) - padOuter;
      const maxZ = Math.max(z1, z2) + padOuter;
      const ix0 = Math.max(0, Math.floor((minX + halfSize) / cellSize));
      const ix1 = Math.min(segs, Math.ceil((maxX + halfSize) / cellSize));
      const iz0 = Math.max(0, Math.floor((minZ + halfSize) / cellSize));
      const iz1 = Math.min(segs, Math.ceil((maxZ + halfSize) / cellSize));
      const dx = x2 - x1;
      const dz = z2 - z1;
      const lenSq = dx * dx + dz * dz || 1;
      for (let iz = iz0; iz <= iz1; iz++) {
        const vz = -halfSize + iz * cellSize;
        for (let ix = ix0; ix <= ix1; ix++) {
          const vx = -halfSize + ix * cellSize;
          const t = Math.max(0, Math.min(1, ((vx - x1) * dx + (vz - z1) * dz) / lenSq));
          const cx = x1 + t * dx;
          const cz = z1 + t * dz;
          const dist = Math.hypot(vx - cx, vz - cz);
          if (dist < padOuter) {
            const centerH = sampleIslandHeight(cx, cz);
            if (centerH < 0.25) continue; // skip river beds
            const w = 1.0 - smoothstep(halfW * 0.9, padOuter, dist);
            const idx = iz * rowStride + ix;
            flattenTargetSum[idx] += centerH * w;
            flattenWeightSum[idx] += w;
            if (w > flattenMaxWeight[idx]) flattenMaxWeight[idx] = w;
          }
        }
      }
    }
  }
  const flattenWeight = flattenMaxWeight;
  for (let i = 0; i < posAttr.count; i++) {
    if (flattenWeightSum[i] > 0.001) {
      const avgTarget = flattenTargetSum[i] / flattenWeightSum[i];
      const yCur = posAttr.getY(i);
      posAttr.setY(i, yCur + (avgTarget - yCur) * Math.min(0.96, flattenMaxWeight[i] * 0.96));
    }
  }

  // Exact O(1) barycentric height lookup on the FINALIZED terrain mesh triangles
  // Guarantees ZERO roads sinking below coarse terrain triangle faces!
  function sampleTerrainMeshHeight(x, z) {
    const gx = Math.max(0, Math.min(segs - 0.0001, (x + halfSize) / cellSize));
    const gz = Math.max(0, Math.min(segs - 0.0001, (z + halfSize) / cellSize));
    const ix = Math.floor(gx);
    const iz = Math.floor(gz);
    const fx = gx - ix;
    const fz = gz - iz;
    const y00 = posAttr.getY(iz * rowStride + ix);
    const y10 = posAttr.getY(iz * rowStride + ix + 1);
    const y01 = posAttr.getY((iz + 1) * rowStride + ix);
    const y11 = posAttr.getY((iz + 1) * rowStride + ix + 1);
    // Match PlaneGeometry standard diagonal split (fx + fz <= 1)
    if (fx + fz <= 1.0) {
      return y00 + fx * (y10 - y00) + fz * (y01 - y00);
    }
    return y11 + (1.0 - fx) * (y01 - y11) + (1.0 - fz) * (y10 - y11);
  }

  // Smooth organic biome vertex colors (zero harsh staircase squares!)
  const colors = new Float32Array(posAttr.count * 3);
  const col = new THREE.Color();
  const cSeabed = new THREE.Color(0x9a916c);
  const cWetSand = new THREE.Color(0xe3cb92);
  const cBeach = new THREE.Color(0xf3dba0);
  const cCostaBeach = new THREE.Color(0xfbe8b8);
  const cGrassMid = new THREE.Color(0x458b35);
  const cGrassSun = new THREE.Color(0x5ba83e);
  const cForest = new THREE.Color(0x326a2a);
  const cSlope = new THREE.Color(0x697865);
  const cRock = new THREE.Color(0x7e8791);
  const cRiverbed = new THREE.Color(0x8a795b);
  const cSolaris = new THREE.Color(0x74818e);
  const cForte = new THREE.Color(0x5e666e);
  const cPorto = new THREE.Color(0x69737e);
  const cVila = new THREE.Color(0x68a645);
  const cValeLow = new THREE.Color(0x645b51);
  const cValeRim = new THREE.Color(0x4c4a46);
  const cRoadShoulder = new THREE.Color(0x5f645e);

  for (let i = 0; i < posAttr.count; i++) {
    const x = posAttr.getX(i);
    const z = posAttr.getZ(i);
    const y = posAttr.getY(i);

    // Base grass variation
    const patch = Math.sin(x * 0.042) * Math.cos(z * 0.039);
    const lush = Math.cos((x + z) * 0.024);
    col.copy(cGrassMid);
    col.lerp(cGrassSun, smoothstep(0.05, 0.55, lush) * 0.72);
    col.lerp(cForest, smoothstep(0.05, 0.55, patch) * 0.72);

    // Blend elevation biomes smoothly
    col.lerp(cSlope, smoothstep(5.4, 8.2, y));
    col.lerp(cRock, smoothstep(8.2, 11.8, y));

    const costaDist = Math.hypot(x - 126, z - 76);
    const beachTarget = costaDist < 48 ? cCostaBeach : cBeach;
    col.lerp(beachTarget, 1.0 - smoothstep(0.75, 2.05, y));
    col.lerp(cWetSand, 1.0 - smoothstep(-0.15, 0.7, y));
    col.lerp(cSeabed, 1.0 - smoothstep(-1.2, -0.25, y));

    // Smooth city ground blends (no pixelated square edges!)
    col.lerp(cSolaris, (1.0 - smoothstep(24, 38, Math.hypot(x + 106, z + 42))) * 0.88);
    col.lerp(cForte, (1.0 - smoothstep(24, 38, Math.hypot(x - 8, z + 126))) * 0.90);
    col.lerp(cPorto, (1.0 - smoothstep(24, 38, Math.hypot(x + 128, z - 70))) * 0.88);
    col.lerp(cVila, (1.0 - smoothstep(22, 36, Math.hypot(x - 112, z + 46))) * 0.65);

    const valeDist = Math.hypot(x - 4, z - 128);
    const valeColor = valeDist > 26 && y > 3.6 ? cValeRim : cValeLow;
    col.lerp(valeColor, (1.0 - smoothstep(28, 44, valeDist)) * 0.92);

    // Soft gravel shoulder halo right beside paved roads so asphalt merges naturally
    if (flattenWeight[i] > 0.1) {
      col.lerp(cRoadShoulder, flattenWeight[i] * 0.35);
    }

    // Riverbed sandy tint
    const river = getRiverInfo(x, z);
    if (river.dist < river.width + 2) {
      const rt = 1.0 - smoothstep(river.width * 0.45, river.width + 1.5, river.dist);
      col.lerp(cRiverbed, rt * (1.0 - smoothstep(-0.1, 0.8, y)));
    }

    colors[i * 3] = col.r;
    colors[i * 3 + 1] = col.g;
    colors[i * 3 + 2] = col.b;
  }
  terrainGeo.setAttribute("color", new THREE.BufferAttribute(colors, 3));
  terrainGeo.computeVertexNormals();

  const terrainBumpTex = makeTerrainBumpTexture();
  const terrain = new THREE.Mesh(
    terrainGeo,
    new THREE.MeshStandardMaterial({
      map: makeTerrainDetailTexture(),
      bumpMap: isSoftwareGl ? null : terrainBumpTex,
      bumpScale: isSoftwareGl ? 0 : 0.22,
      vertexColors: true,
      roughness: 0.90,
      metalness: 0.02,
      envMapIntensity: 0.45,
    })
  );
  terrain.receiveShadow = true;
  terrain.frustumCulled = false;
  scene.add(terrain);
  physics.setTerrainMesh(terrain);
  if (physics.setTerrainHeightFn) physics.setTerrainHeightFn(sampleTerrainMeshHeight);

  // ---- 2. ANIMATED SPECULAR TURQUOISE OCEAN + SHALLOW COVE + ORGANIC SHORE FOAM ----
  const matchOceanTex = makeOceanWaveTexture();
  matchOceanTex.repeat.set(34, 34);
  const matchOceanBumpTex = makeOceanBumpTexture();
  matchOceanBumpTex.repeat.set(42, 42);
  const water = new THREE.Mesh(
    new THREE.PlaneGeometry(1800, 1800),
    isSoftwareGl
      ? new THREE.MeshLambertMaterial({
          map: matchOceanTex,
          color: 0x0b7ec2,
          transparent: true,
          opacity: 0.92,
        })
      : new THREE.MeshStandardMaterial({
          map: matchOceanTex,
          bumpMap: matchOceanBumpTex,
          bumpScale: 0.34,
          color: 0x0b78a6,
          roughness: 0.16,
          metalness: 0.40,
          transparent: true,
          opacity: 0.91,
          envMapIntensity: 1.45,
        })
  );
  water.rotation.x = -Math.PI / 2;
  water.position.y = OCEAN_LEVEL;
  scene.add(water);

  // Bright turquoise shallow-water halo tracing the actual coastline!
  const shallowRing = new THREE.Mesh(
    buildCoastalFoamRibbon(10, 34, OCEAN_LEVEL + 0.06, 128),
    new THREE.MeshBasicMaterial({ color: 0x22d3ee, transparent: true, opacity: 0.36, depthWrite: false })
  );
  scene.add(shallowRing);

  const foamRing = new THREE.Mesh(
    buildCoastalFoamRibbon(-2, 5.4, OCEAN_LEVEL + 0.12, 128),
    new THREE.MeshBasicMaterial({ color: 0xf0f9ff, transparent: true, opacity: 0.68, depthWrite: false })
  );
  scene.add(foamRing);

  // ---- 3. VARIABLE-WIDTH ANIMATED SPECULAR TURQUOISE RIVER MESH ----
  const matchRiverTex = makeOceanWaveTexture();
  matchRiverTex.repeat.set(1, 2);
  const matchRiverBumpTex = makeOceanBumpTexture();
  matchRiverBumpTex.repeat.set(1, 3);
  const riverGeo = buildDrapedRibbonGeometry(
    RIVER_POINTS,
    (u) => getRiverWidthAtT(u) * 1.18,
    0,
    3.6,
    () => WATER_LEVEL,
    22.0,
    true
  );
  const riverMesh = new THREE.Mesh(
    riverGeo,
    isSoftwareGl
      ? new THREE.MeshLambertMaterial({
          map: matchRiverTex,
          color: 0x38bdf8,
          transparent: true,
          opacity: 0.90,
          side: THREE.DoubleSide,
        })
      : new THREE.MeshStandardMaterial({
          map: matchRiverTex,
          bumpMap: matchRiverBumpTex,
          bumpScale: 0.22,
          color: 0x1eaed4,
          roughness: 0.18,
          metalness: 0.36,
          transparent: true,
          opacity: 0.90,
          side: THREE.DoubleSide,
          envMapIntensity: 1.35,
        })
  );
  scene.add(riverMesh);

  // ---- 4. 3-TIER SMOOTH GROUNDED ROAD NETWORK + CONFORMED INTERSECTION HUBS ----
  const highwayMat = new THREE.MeshStandardMaterial({
    map: makeRoadTexture(),
    roughness: 0.86,
    metalness: 0.04,
    polygonOffset: true,
    polygonOffsetFactor: -4,
    polygonOffsetUnits: -4,
  });
  const streetMat = new THREE.MeshStandardMaterial({
    map: makeStreetTexture(),
    roughness: 0.89,
    metalness: 0.03,
    polygonOffset: true,
    polygonOffsetFactor: -3,
    polygonOffsetUnits: -3,
  });
  const dirtMat = new THREE.MeshLambertMaterial({
    map: makeDirtTrailTexture(),
    polygonOffset: true,
    polygonOffsetFactor: -2,
    polygonOffsetUnits: -2,
  });

  // Terrain-conformed asphalt intersection hubs (never slice into hills or float!)
  const hubMat = new THREE.MeshStandardMaterial({
    color: 0x3a4351,
    roughness: 0.88,
    polygonOffset: true,
    polygonOffsetFactor: -2,
    polygonOffsetUnits: -2,
  });
  ROAD_JUNCTIONS.forEach((j) => {
    const hub = new THREE.Mesh(
      buildConformedHubGeometry(j.x, j.z, j.r, 0.11, sampleTerrainMeshHeight, 20),
      hubMat
    );
    hub.receiveShadow = true;
    hub.renderOrder = 2;
    scene.add(hub);
  });

  preparedRoads.forEach((road) => {
    const isHwy = road.kind === "highway";
    const isStreet = road.kind === "street";
    const mat = isHwy ? highwayMat : (isStreet ? streetMat : dirtMat);
    const yOff = isHwy ? 0.13 : (isStreet ? 0.10 : 0.08);
    const uvTile = isHwy ? 14.0 : (isStreet ? 11.0 : 8.5);
    const geo = buildDrapedRibbonGeometry(
      road.densePts,
      road.w,
      yOff,
      2.6,
      sampleTerrainMeshHeight,
      uvTile,
      false,
      0.34 // solid edge skirt tucking seamlessly into terrain!
    );
    const mesh = new THREE.Mesh(geo, mat);
    mesh.receiveShadow = true;
    mesh.renderOrder = isHwy ? 3 : (isStreet ? 2 : 1);
    scene.add(mesh);
  });

  // ---- 5. 4 SOLID WALKABLE ARCHED BRIDGES WITH REAL 3D PARAPET WALLS ----
  const bridgeDeckMat = new THREE.MeshStandardMaterial({ color: 0x64748b, roughness: 0.78, side: THREE.DoubleSide });
  const bridgeRailMat = new THREE.MeshStandardMaterial({ color: 0xe2e8f0, roughness: 0.72, side: THREE.DoubleSide });
  const bridgePillarMat = new THREE.MeshLambertMaterial({ color: 0x475569 });

  BRIDGES.forEach((b) => {
    const dx = b.x2 - b.x1;
    const dz = b.z2 - b.z1;
    const angle = Math.atan2(dx, dz);
    // Align bridge deck ends cleanly with the finalized road hub height so there is ZERO lip!
    const y1 = Math.max(0.8, sampleTerrainMeshHeight(b.x1, b.z1) + 0.13);
    const y2 = Math.max(0.8, sampleTerrainMeshHeight(b.x2, b.z2) + 0.13);
    const archRise = Math.max(1.2, Math.min(2.6, Math.max(y1, y2, b.deckY) - (y1 + y2) * 0.5 + 1.0));
    const bridgeHeightAtU = (_wx, _wz, u) => (y1 + (y2 - y1) * u) + Math.sin(u * Math.PI) * archRise;

    const bridgeGroup = new THREE.Group();
    const deckGeo = buildDrapedRibbonGeometry([[b.x1, b.z1], [b.x2, b.z2]], b.width, 0, 2.0, bridgeHeightAtU, 10.0, false, 0.52);
    const deck = new THREE.Mesh(deckGeo, bridgeDeckMat);
    deck.receiveShadow = true;
    deck.castShadow = !isSoftwareGl;
    bridgeGroup.add(deck);

    // Real SOLID vertical concrete parapet guardrails + riverbed support pillars
    const sideX = Math.cos(angle);
    const sideZ = -Math.sin(angle);
    for (const s of [-1, 1]) {
      const offX = sideX * s * (b.width * 0.5 - 0.30);
      const offZ = sideZ * s * (b.width * 0.5 - 0.30);
      const railGeo = buildBridgeParapetGeometry(b.x1, b.z1, b.x2, b.z2, offX, offZ, 0.56, 1.05, bridgeHeightAtU, 14);
      const rail = new THREE.Mesh(railGeo, bridgeRailMat);
      rail.receiveShadow = true;
      rail.castShadow = !isSoftwareGl;
      bridgeGroup.add(rail);

      for (const pu of [0.33, 0.67]) {
        const px = b.x1 + dx * pu + sideX * s * (b.width * 0.38);
        const pz = b.z1 + dz * pu + sideZ * s * (b.width * 0.38);
        const topY = bridgeHeightAtU(px, pz, pu) - 0.1;
        const pH = topY + 2.6;
        const pillar = new THREE.Mesh(new THREE.CylinderGeometry(0.62, 0.78, pH, 8), bridgePillarMat);
        pillar.position.set(px, topY - pH * 0.5, pz);
        bridgeGroup.add(pillar);
      }
    }

    scene.add(bridgeGroup);
    physics.registerGlbCompound(bridgeGroup, b.id, { doubleSideWalls: true, addPropBoxes: false });
  });

  // ---- 6. DISTINCT PHASE-1 GEOGRAPHIC LANDMARKS FOR ALL 6 CITIES ----
  const woodMat = new THREE.MeshStandardMaterial({ map: makeWoodPlankTexture(), roughness: 0.85 });
  const concreteMat = new THREE.MeshStandardMaterial({ map: makeMilitaryConcreteTexture(), roughness: 0.82 });
  const darkMetalMat = new THREE.MeshStandardMaterial({ color: 0x334155, roughness: 0.45, metalness: 0.62 });
  const radarWhiteMat = new THREE.MeshStandardMaterial({ color: 0xf1f5f9, roughness: 0.38, metalness: 0.25 });
  const beaconRedMat = new THREE.MeshBasicMaterial({ color: 0xef4444 });

  // 6a. SOLARIS CITY — Iconic Oval Stadium with Tiered Grandstands & 4 Floodlight Towers
  let radarRing = null;
  {
    const c = CITIES[0];
    const cy = c.elevation;
    const stadiumGroup = new THREE.Group();
    stadiumGroup.position.set(c.x + 8, cy + 0.08, c.z + 10);
    const track = new THREE.Mesh(
      new THREE.RingGeometry(11.5, 16.5, 36),
      new THREE.MeshLambertMaterial({ color: 0xc2410c, side: THREE.DoubleSide })
    );
    track.rotation.x = -Math.PI / 2;
    track.scale.set(1.28, 0.92, 1);
    stadiumGroup.add(track);
    const pitch = new THREE.Mesh(
      new THREE.CircleGeometry(11.5, 32),
      new THREE.MeshLambertMaterial({ color: 0x22c55e, side: THREE.DoubleSide })
    );
    pitch.rotation.x = -Math.PI / 2;
    pitch.position.y = 0.03;
    pitch.scale.set(1.28, 0.92, 1);
    stadiumGroup.add(pitch);
    // Crisp white pitch center circle & halfway line
    const centerLine = new THREE.Mesh(
      new THREE.PlaneGeometry(0.35, 20.5),
      new THREE.MeshBasicMaterial({ color: 0xf8fafc, side: THREE.DoubleSide })
    );
    centerLine.rotation.x = -Math.PI / 2;
    centerLine.position.y = 0.06;
    stadiumGroup.add(centerLine);
    const centerCircle = new THREE.Mesh(
      new THREE.RingGeometry(2.6, 2.95, 24),
      new THREE.MeshBasicMaterial({ color: 0xf8fafc, side: THREE.DoubleSide })
    );
    centerCircle.rotation.x = -Math.PI / 2;
    centerCircle.position.y = 0.06;
    stadiumGroup.add(centerCircle);

    // 4 curved open-sided concrete grandstands with royal-blue canopy roofs
    const standMat = new THREE.MeshStandardMaterial({ color: 0xe2e8f0, roughness: 0.72 });
    const canopyMat = new THREE.MeshStandardMaterial({ color: 0x0284c7, roughness: 0.45, metalness: 0.25 });
    for (let s = 0; s < 4; s++) {
      const sa = (s * Math.PI) / 2;
      const sx = Math.cos(sa) * 22.8;
      const sz = Math.sin(sa) * 16.4;
      const stand = new THREE.Mesh(new THREE.BoxGeometry(s % 2 === 0 ? 3.8 : 18.0, 3.8, s % 2 === 0 ? 12.0 : 3.8), standMat);
      stand.position.set(sx, 1.9, sz);
      stand.castShadow = !isSoftwareGl;
      stand.receiveShadow = true;
      stadiumGroup.add(stand);
      const roof = new THREE.Mesh(new THREE.BoxGeometry(s % 2 === 0 ? 5.2 : 19.2, 0.45, s % 2 === 0 ? 13.0 : 5.2), canopyMat);
      roof.position.set(sx * 0.96, 4.15, sz * 0.96);
      roof.castShadow = !isSoftwareGl;
      stadiumGroup.add(roof);
      physics.addCenteredBox(c.x + 8 + sx, cy, c.z + 10 + sz, s % 2 === 0 ? 4.0 : 18.2, 4.2, s % 2 === 0 ? 12.2 : 4.0, "stadium_stand");
    }
    // 4 corner floodlight towers
    const lampGlowMat = new THREE.MeshBasicMaterial({ color: 0xfef9c3 });
    for (const [fx, fz] of [[-19, -13], [19, -13], [-19, 13], [19, 13]]) {
      const pole = new THREE.Mesh(new THREE.CylinderGeometry(0.28, 0.45, 13.5, 6), darkMetalMat);
      pole.position.set(fx, 6.75, fz);
      stadiumGroup.add(pole);
      const head = new THREE.Mesh(new THREE.BoxGeometry(2.6, 1.1, 0.7), lampGlowMat);
      head.position.set(fx, 13.6, fz);
      head.lookAt(0, 0, 0);
      stadiumGroup.add(head);
    }
    scene.add(stadiumGroup);
    registerLod(stadiumGroup, 380);
  }

  // 6b. FORTE MILITAR — Tarmac Runway + Edge Lights, Control Tower, Helipad & Spinning Radar Dome
  {
    const c = CITIES[1];
    const runway = new THREE.Mesh(
      new THREE.PlaneGeometry(14, 58),
      new THREE.MeshStandardMaterial({ map: makeRunwayTexture(), roughness: 0.85, polygonOffset: true, polygonOffsetFactor: -3 })
    );
    runway.rotation.x = -Math.PI / 2;
    runway.rotation.z = Math.PI / 2;
    runway.position.set(c.x + 2, c.elevation + 0.17, c.z - 2);
    runway.receiveShadow = true;
    scene.add(runway);

    // Amber runway edge lights lining both sides
    const rwyBulbGeo = new THREE.SphereGeometry(0.26, 6, 5);
    const rwyBulbMat = new THREE.MeshBasicMaterial({ color: 0xfbbf24 });
    const rwyBulbs = new THREE.InstancedMesh(rwyBulbGeo, rwyBulbMat, 14);
    const rwyDummy = new THREE.Object3D();
    let rb = 0;
    for (let i = -24; i <= 24; i += 8) {
      for (const s of [-7.3, 7.3]) {
        rwyDummy.position.set(c.x + 2 + i, c.elevation + 0.36, c.z - 2 + s);
        rwyDummy.updateMatrix();
        rwyBulbs.setMatrixAt(rb++, rwyDummy.matrix);
      }
    }
    rwyBulbs.instanceMatrix.needsUpdate = true;
    scene.add(rwyBulbs);
    registerLod(rwyBulbs, 280);

    // Tall Air Traffic Control Tower north of runway
    const ctX = c.x + 22;
    const ctZ = c.z - 15;
    const ctGroup = new THREE.Group();
    ctGroup.position.set(ctX, c.elevation, ctZ);
    const ctShaft = new THREE.Mesh(new THREE.BoxGeometry(4.4, 15.0, 4.4), concreteMat);
    ctShaft.position.y = 7.5;
    ctShaft.castShadow = !isSoftwareGl;
    ctGroup.add(ctShaft);
    const ctCab = new THREE.Mesh(new THREE.CylinderGeometry(3.8, 2.8, 3.2, 8), new THREE.MeshStandardMaterial({ color: 0x0ea5e9, roughness: 0.18, metalness: 0.72 }));
    ctCab.position.y = 16.4;
    ctGroup.add(ctCab);
    const ctRoof = new THREE.Mesh(new THREE.CylinderGeometry(4.2, 4.2, 0.55, 8), radarWhiteMat);
    ctRoof.position.y = 18.2;
    ctGroup.add(ctRoof);
    scene.add(ctGroup);
    physics.addCenteredBox(ctX, c.elevation, ctZ, 4.6, 15.0, 4.6, "control_tower");

    const heli = new THREE.Mesh(
      new THREE.CylinderGeometry(6.8, 7.0, 0.18, 28),
      new THREE.MeshStandardMaterial({ map: makeHelipadDeckTexture(), roughness: 0.68, metalness: 0.22 })
    );
    heli.position.set(c.x - 10, c.elevation + 0.14, c.z + 12);
    heli.receiveShadow = true;
    scene.add(heli);

    // Radar Dome Landmark perched on Morro do Radar peak (-46, -158) + rotating radar array ring!
    const ry = sampleIslandHeight(-46, -158);
    const radarGroup = new THREE.Group();
    radarGroup.position.set(-46, ry, -158);
    const base = new THREE.Mesh(new THREE.CylinderGeometry(4.6, 5.4, 7.5, 10), concreteMat);
    base.position.y = 3.75;
    base.castShadow = !isSoftwareGl;
    radarGroup.add(base);
    const dome = new THREE.Mesh(new THREE.SphereGeometry(5.6, 16, 12), radarWhiteMat);
    dome.position.y = 11.2;
    dome.castShadow = !isSoftwareGl;
    radarGroup.add(dome);
    radarRing = new THREE.Mesh(new THREE.TorusGeometry(6.4, 0.25, 6, 20), new THREE.MeshBasicMaterial({ color: 0x38bdf8 }));
    radarRing.rotation.x = Math.PI / 2;
    radarRing.position.y = 11.2;
    radarGroup.add(radarRing);
    scene.add(radarGroup);
    physics.addCenteredBox(-46, ry, -158, 9.5, 8.0, 9.5, "radar_base");
  }

  // 6c. VILA NOVA — Cobblestone Plaza, Tiered Stone Fountain & Warm Plaza Lamps
  {
    const c = CITIES[2];
    const plaza = new THREE.Mesh(
      new THREE.CircleGeometry(10.5, 28),
      new THREE.MeshLambertMaterial({ color: 0xd6c7ad, side: THREE.DoubleSide })
    );
    plaza.rotation.x = -Math.PI / 2;
    plaza.position.set(c.x, c.elevation + 0.17, c.z);
    scene.add(plaza);
    const fRim = new THREE.Mesh(new THREE.TorusGeometry(3.2, 0.35, 6, 20), new THREE.MeshLambertMaterial({ color: 0x94a3b8 }));
    fRim.rotation.x = Math.PI / 2;
    fRim.position.set(c.x, c.elevation + 0.42, c.z);
    scene.add(fRim);
    const fWater = new THREE.Mesh(new THREE.CircleGeometry(3.0, 20), new THREE.MeshBasicMaterial({ color: 0x38bdf8 }));
    fWater.rotation.x = -Math.PI / 2;
    fWater.position.set(c.x, c.elevation + 0.40, c.z);
    scene.add(fWater);
    // Tiered central stone pedestal & shimmering water plume
    const fCol = new THREE.Mesh(new THREE.CylinderGeometry(0.45, 0.72, 2.2, 8), new THREE.MeshLambertMaterial({ color: 0xcbd5e1 }));
    fCol.position.set(c.x, c.elevation + 1.15, c.z);
    scene.add(fCol);
    const fBowl = new THREE.Mesh(new THREE.CylinderGeometry(1.35, 0.65, 0.42, 12), new THREE.MeshLambertMaterial({ color: 0xe2e8f0 }));
    fBowl.position.set(c.x, c.elevation + 2.1, c.z);
    scene.add(fBowl);
    const fJet = new THREE.Mesh(new THREE.ConeGeometry(0.45, 1.4, 8), new THREE.MeshBasicMaterial({ color: 0xbae6fd, transparent: true, opacity: 0.78 }));
    fJet.position.set(c.x, c.elevation + 2.85, c.z);
    scene.add(fJet);
    physics.addCenteredBox(c.x, c.elevation, c.z, 6.2, 1.6, 6.2, "village_fountain");
  }

  // 6d. PORTO SOLARIS & 6f. COSTA DOURADA — Walkable Coastal Piers, Gantry Cranes & Cargo Containers!
  PIERS.forEach((p) => {
    const mat = p.kind === "wood" ? woodMat : concreteMat;
    const deck = new THREE.Mesh(new THREE.BoxGeometry(p.width, 0.45, p.len), mat);
    deck.position.set(p.x, p.y - 0.1, p.z);
    deck.rotation.y = p.rotY;
    deck.receiveShadow = true;
    deck.castShadow = !isSoftwareGl;
    scene.add(deck);
    physics.registerGlbCompound(deck, p.id, { doubleSideWalls: true, addPropBoxes: false });
    const cosA = Math.cos(p.rotY);
    const sinA = Math.sin(p.rotY);
    for (const s of [-0.4, 0.4]) {
      for (const l of [-0.36, 0, 0.36]) {
        const px = p.x + cosA * (s * p.width) + sinA * (l * p.len);
        const pz = p.z - sinA * (s * p.width) + cosA * (l * p.len);
        const pil = new THREE.Mesh(new THREE.CylinderGeometry(0.28, 0.34, 4.8, 6), darkMetalMat);
        pil.position.set(px, p.y - 2.4, pz);
        scene.add(pil);
      }
    }
  });

  // 2 iconic yellow-and-blue harbor gantry cranes + colorful cargo containers at Porto Solaris
  {
    const craneMat = new THREE.MeshStandardMaterial({ color: 0xf59e0b, roughness: 0.48, metalness: 0.42 });
    [[-158, 54], [-156, 86]].forEach(([gx, gz]) => {
      const crane = new THREE.Group();
      crane.position.set(gx, 1.5, gz);
      for (const lz of [-3.6, 3.6]) {
        const leg = new THREE.Mesh(new THREE.BoxGeometry(0.95, 16.5, 0.95), craneMat);
        leg.position.set(0, 8.25, lz);
        leg.castShadow = !isSoftwareGl;
        crane.add(leg);
        physics.addCenteredBox(gx, 1.5, gz + lz, 1.0, 12.0, 1.0, "crane_leg");
      }
      const boom = new THREE.Mesh(new THREE.BoxGeometry(22.0, 1.1, 1.6), craneMat);
      boom.position.set(-6.0, 15.6, 0);
      boom.castShadow = !isSoftwareGl;
      crane.add(boom);
      const cab = new THREE.Mesh(new THREE.BoxGeometry(2.6, 2.2, 2.8), darkMetalMat);
      cab.position.set(0, 14.2, 0);
      crane.add(cab);
      scene.add(crane);
      registerLod(crane, 360);
    });

    const texOrange = makeCorrugatedContainerTexture("#ea580c", "#9a3412", "SOLARIS");
    const texBlue = makeCorrugatedContainerTexture("#0284c7", "#075985", "CARGO");
    const texRed = makeCorrugatedContainerTexture("#dc2626", "#991b1b", "APEX");
    const cMats = [
      new THREE.MeshStandardMaterial({ map: texOrange, roughness: 0.65, metalness: 0.32 }),
      new THREE.MeshStandardMaterial({ map: texBlue, roughness: 0.65, metalness: 0.32 }),
      new THREE.MeshStandardMaterial({ map: texRed, roughness: 0.65, metalness: 0.32 }),
    ];
    const contSpecs = [
      [-138, 62, 0, 0], [-116, 62, 1, 0], [-138, 78, 2, 0],
      [-116, 78, 0, 0], [-138, 62, 1, 2.8], [-116, 78, 2, 2.8],
    ];
    contSpecs.forEach(([cx, cz, mIdx, yOff]) => {
      const box = new THREE.Mesh(new THREE.BoxGeometry(6.8, 2.8, 2.8), cMats[mIdx]);
      box.position.set(cx, 1.5 + yOff + 1.4, cz);
      box.castShadow = !isSoftwareGl;
      box.receiveShadow = true;
      scene.add(box);
      if (yOff === 0) physics.addCenteredBox(cx, 1.5, cz, 6.8, 2.9, 2.8, "cargo_container");
    });
  }

  // Costa Dourada turquoise resort pool + colorful beach umbrellas & wooden sun loungers!
  {
    const c = CITIES[5];
    const deck = new THREE.Mesh(
      new THREE.BoxGeometry(16, 0.32, 12),
      new THREE.MeshLambertMaterial({ color: 0xf1f5f9 })
    );
    deck.position.set(c.x - 4, c.elevation + 0.08, c.z + 2);
    scene.add(deck);
    const pool = new THREE.Mesh(
      new THREE.PlaneGeometry(11.6, 7.6),
      new THREE.MeshBasicMaterial({ color: 0x06b6d4 })
    );
    pool.rotation.x = -Math.PI / 2;
    pool.position.set(c.x - 4, c.elevation + 0.27, c.z + 2);
    scene.add(pool);

    // Colorful beach umbrellas framing the pool deck and crescent beach
    const umbPositions = [
      [c.x - 10, c.z - 5], [c.x - 3, c.z - 6], [c.x + 4, c.z - 5],
      [c.x - 10, c.z + 9], [c.x + 4, c.z + 9], [c.x + 12, c.z + 4],
      [c.x + 16, c.z + 12], [c.x + 10, c.z + 17],
    ];
    const uPoleInst = new THREE.InstancedMesh(new THREE.CylinderGeometry(0.08, 0.09, 2.5, 5), woodMat, umbPositions.length);
    const uTopInst = new THREE.InstancedMesh(new THREE.ConeGeometry(2.0, 0.72, 8), new THREE.MeshLambertMaterial({ color: 0xffffff }), umbPositions.length);
    const umbPalette = [0xf43f5e, 0x0ea5e9, 0xfacc15, 0x10b981, 0xf97316];
    const uDummy = new THREE.Object3D();
    const uCol = new THREE.Color();
    umbPositions.forEach(([ux, uz], idx) => {
      const uy = sampleTerrainMeshHeight(ux, uz);
      uDummy.position.set(ux, uy + 1.25, uz);
      uDummy.rotation.set(0, idx * 0.7, 0);
      uDummy.scale.set(1, 1, 1);
      uDummy.updateMatrix();
      uPoleInst.setMatrixAt(idx, uDummy.matrix);
      uDummy.position.set(ux, uy + 2.45, uz);
      uDummy.updateMatrix();
      uTopInst.setMatrixAt(idx, uDummy.matrix);
      uCol.setHex(umbPalette[idx % umbPalette.length]);
      uTopInst.setColorAt(idx, uCol);
    });
    uPoleInst.instanceMatrix.needsUpdate = true;
    uTopInst.instanceMatrix.needsUpdate = true;
    if (uTopInst.instanceColor) uTopInst.instanceColor.needsUpdate = true;
    scene.add(uPoleInst, uTopInst);
    registerLod(uTopInst, 240);
  }

  // 6e. VALE SOMBRIO — Industrial Quarry Pad, Steel Crusher Frame & Hazard Rim Beacons
  {
    const c = CITIES[4];
    const quarryPad = new THREE.Mesh(
      new THREE.CircleGeometry(14, 24),
      new THREE.MeshLambertMaterial({ color: 0x4b4744, side: THREE.DoubleSide })
    );
    quarryPad.rotation.x = -Math.PI / 2;
    quarryPad.position.set(c.x, c.elevation + 0.12, c.z);
    scene.add(quarryPad);

    // Tall quarry steel hopper & conveyor silhouette
    const qGroup = new THREE.Group();
    qGroup.position.set(c.x + 8, c.elevation, c.z + 6);
    const frameMat = new THREE.MeshStandardMaterial({ color: 0x475569, roughness: 0.62, metalness: 0.55 });
    const hopper = new THREE.Mesh(new THREE.CylinderGeometry(3.8, 1.4, 4.2, 6), frameMat);
    hopper.position.y = 4.6;
    hopper.castShadow = !isSoftwareGl;
    qGroup.add(hopper);
    for (const [lx, lz] of [[-2.4, -2.4], [2.4, -2.4], [-2.4, 2.4], [2.4, 2.4]]) {
      const leg = new THREE.Mesh(new THREE.BoxGeometry(0.55, 6.2, 0.55), frameMat);
      leg.position.set(lx, 3.1, lz);
      qGroup.add(leg);
    }
    const conveyor = new THREE.Mesh(new THREE.BoxGeometry(14.5, 0.65, 1.4), new THREE.MeshStandardMaterial({ color: 0xd97706, roughness: 0.58 }));
    conveyor.position.set(-6.5, 4.2, 0);
    conveyor.rotation.z = -0.34;
    qGroup.add(conveyor);
    scene.add(qGroup);
    physics.addCenteredBox(c.x + 8, c.elevation, c.z + 6, 5.4, 6.0, 5.4, "quarry_crusher");
    registerLod(qGroup, 340);
  }

  // ---- 7. CENTRAL ICONIC LANDMARK: PICO DO RÁDIO TELECOM TOWER + GLOW BEACON ----
  let towerStrobe = null;
  {
    const ty = sampleIslandHeight(-16, 14);
    const tower = new THREE.Group();
    tower.position.set(-16, ty, 14);
    const redMat = new THREE.MeshLambertMaterial({ color: 0xdc2626 });
    const whiteMat = new THREE.MeshLambertMaterial({ color: 0xf8fafc });
    for (let tier = 0; tier < 6; tier++) {
      const rBot = 3.2 - tier * 0.42;
      const rTop = 3.2 - (tier + 1) * 0.42;
      const seg = new THREE.Mesh(
        new THREE.CylinderGeometry(rTop, rBot, 4.4, 4, 1, true),
        tier % 2 === 0 ? redMat : whiteMat
      );
      seg.position.y = tier * 4.4 + 2.2;
      seg.material.side = THREE.DoubleSide;
      tower.add(seg);
    }
    const spire = new THREE.Mesh(new THREE.CylinderGeometry(0.12, 0.28, 7.0, 6), whiteMat);
    spire.position.y = 6 * 4.4 + 3.5;
    tower.add(spire);
    towerStrobe = new THREE.Mesh(new THREE.SphereGeometry(0.65, 8, 6), beaconRedMat);
    towerStrobe.position.y = 6 * 4.4 + 7.2;
    tower.add(towerStrobe);
    const halo = new THREE.Sprite(new THREE.SpriteMaterial({
      map: makeGlowSpriteTexture("rgba(255,100,100,0.95)", "rgba(239,68,68,0.28)"),
      transparent: true,
      depthWrite: false,
      fog: false,
    }));
    halo.scale.set(9.5, 9.5, 1);
    halo.position.y = 6 * 4.4 + 7.2;
    tower.add(halo);
    scene.add(tower);
    physics.addCenteredBox(-16, ty, 14, 5.2, 6.0, 5.2, "radio_tower");
  }

  // ---- 8. OFFSHORE ROCKY SEA STACKS ----
  const stackGeo = new THREE.DodecahedronGeometry(1, 0);
  const stackMat = new THREE.MeshLambertMaterial({ color: 0x64748b });
  const stackInst = new THREE.InstancedMesh(stackGeo, stackMat, SEA_STACKS.length);
  const dummy = new THREE.Object3D();
  SEA_STACKS.forEach(([sx, sz, rad, h], idx) => {
    dummy.position.set(sx, OCEAN_LEVEL + h * 0.25, sz);
    dummy.rotation.set(idx * 0.4, idx * 1.1, 0);
    dummy.scale.set(rad * 0.9, h * 0.72, rad * 0.8);
    dummy.updateMatrix();
    stackInst.setMatrixAt(idx, dummy.matrix);
    // Subtle white foam halo around each rocky sea stack
    const f = new THREE.Mesh(
      new THREE.RingGeometry(rad * 0.75, rad * 1.05, 18),
      new THREE.MeshBasicMaterial({ color: 0xe0f2fe, transparent: true, opacity: 0.45, depthWrite: false, side: THREE.DoubleSide })
    );
    f.rotation.x = -Math.PI / 2;
    f.position.set(sx, OCEAN_LEVEL + 0.10, sz);
    scene.add(f);
    registerLod(f, 380);
  });
  stackInst.instanceMatrix.needsUpdate = true;
  scene.add(stackInst);

  // ---- 9. INSTANCED TROPICAL VEGETATION (MASSIVE ANDROID FPS BOOST!) ----
  const barkMat = new THREE.MeshLambertMaterial({ map: makeWoodBarkTexture(), color: 0x7c5a3c });
  const canopyDarkMat = new THREE.MeshLambertMaterial({ color: 0x266c36 });
  const canopyLightMat = new THREE.MeshLambertMaterial({ color: 0x419645 });
  const bushMat = new THREE.MeshLambertMaterial({ color: 0x357c3a });
  const rockMat = new THREE.MeshLambertMaterial({ color: 0x737d87 });

  const treeSpots = [];
  const palmSpots = [];
  const rockSpots = [];
  const bushSpots = [];

  const isInsideCity = (x, z, extra = 0) => {
    for (let i = 0; i < CITIES.length; i++) {
      const c = CITIES[i];
      if (Math.hypot(x - c.x, z - c.z) < c.radius - 2 + extra) return true;
    }
    return false;
  };

  // Golden-angle deterministic scatter covering the entire 520m island cleanly!
  const scatterTotal = isSoftwareGl ? 320 : 460;
  for (let i = 0; i < scatterTotal; i++) {
    const angle = (i * 2.399963) % (Math.PI * 2);
    const radius = 16 + Math.sqrt(i / scatterTotal) * 204;
    const x = Math.cos(angle) * radius;
    const z = Math.sin(angle) * radius;
    const shoreR = getShoreRadius(angle);
    if (radius > shoreR - 6) continue;

    const river = getRiverInfo(x, z);
    if (river.dist < river.width + 3.8) continue;
    if (isPointNearRoad(x, z, 5.0)) continue;
    if (isPointOnBridge(x, z, 4.5)) continue;
    // Keep radio tower, radar dome, Costa Dourada pool deck & coastal piers clear
    if (Math.hypot(x + 16, z - 14) < 11) continue;
    if (Math.hypot(x + 46, z + 158) < 12) continue;
    if (Math.hypot(x - 122, z - 78) < 14) continue;
    let onPier = false;
    for (let p = 0; p < PIERS.length; p++) {
      const pier = PIERS[p];
      if (Math.hypot(x - pier.x, z - pier.z) < pier.len * 0.62) { onPier = true; break; }
    }
    if (onPier) continue;

    const y = sampleTerrainMeshHeight(x, z);
    if (y < 0.28) continue;

    if (y < 1.75 && radius > shoreR - 36 && !isInsideCity(x, z, -12)) {
      // Beach coastal palm trees (extra lush near Costa Dourada beach outside pool/roads!)
      palmSpots.push([x, y, z, 0.85 + (i % 4) * 0.14, (i * 0.8) % (Math.PI * 2)]);
      continue;
    }
    if (isInsideCity(x, z, -1)) continue;

    if (i % 5 === 0) {
      rockSpots.push([x, y, z, 1.3 + (i % 4) * 0.55, (i * 0.7) % (Math.PI * 2)]);
    } else if (i % 3 === 0) {
      bushSpots.push([x, y, z, 0.9 + (i % 3) * 0.35, (i * 0.9) % (Math.PI * 2)]);
    } else {
      treeSpots.push([x, y, z, 0.9 + (i % 5) * 0.16, (i * 1.1) % (Math.PI * 2)]);
    }
  }

  // Extra coastal palms framing Costa Dourada golden crescent beach!
  for (let i = 0; i < 16; i++) {
    const a = 0.2 + (i / 15) * 0.85;
    const r = getShoreRadius(a) - 18 - (i % 3) * 7;
    const px = Math.cos(a) * r;
    const pz = Math.sin(a) * r;
    const py = sampleTerrainMeshHeight(px, pz);
    if (py > 0.35 && Math.hypot(px - 122, pz - 78) > 14 && !isPointNearRoad(px, pz, 4.5)) {
      palmSpots.push([px, py, pz, 1.0 + (i % 3) * 0.14, i * 0.9]);
    }
  }

  // Tropical Broadleaf Forest (3 instanced draw calls with lush per-instance color variation!)
  const instColor = new THREE.Color();
  if (treeSpots.length > 0) {
    const tTrunkGeo = new THREE.CylinderGeometry(0.28, 0.42, 4.4, 6);
    const tCrown1Geo = new THREE.DodecahedronGeometry(2.6, 0);
    const tCrown2Geo = new THREE.DodecahedronGeometry(1.9, 0);
    const trunkInst = new THREE.InstancedMesh(tTrunkGeo, barkMat, treeSpots.length);
    const crown1Inst = new THREE.InstancedMesh(tCrown1Geo, new THREE.MeshLambertMaterial({ color: 0xffffff }), treeSpots.length);
    const crown2Inst = new THREE.InstancedMesh(tCrown2Geo, new THREE.MeshLambertMaterial({ color: 0xffffff }), treeSpots.length);
    const darkPalette = [0x1b5e2e, 0x216b35, 0x267537, 0x1e562c];
    const lightPalette = [0x3d9f43, 0x4fb546, 0x62be47, 0x33873a];

    treeSpots.forEach(([x, y, z, s, ry], idx) => {
      dummy.position.set(x, y + 2.2 * s, z);
      dummy.rotation.set(0, ry, 0);
      dummy.scale.set(s, s, s);
      dummy.updateMatrix();
      trunkInst.setMatrixAt(idx, dummy.matrix);

      dummy.position.set(x, y + 4.8 * s, z);
      dummy.scale.set(1.15 * s, 0.82 * s, 1.1 * s);
      dummy.updateMatrix();
      crown1Inst.setMatrixAt(idx, dummy.matrix);
      instColor.setHex(darkPalette[idx % darkPalette.length]);
      crown1Inst.setColorAt(idx, instColor);

      dummy.position.set(x + Math.sin(ry) * 0.7 * s, y + 6.1 * s, z + Math.cos(ry) * 0.7 * s);
      dummy.scale.set(0.95 * s, 0.78 * s, 0.95 * s);
      dummy.updateMatrix();
      crown2Inst.setMatrixAt(idx, dummy.matrix);
      instColor.setHex(lightPalette[(idx + 1) % lightPalette.length]);
      crown2Inst.setColorAt(idx, instColor);

      physics.addCenteredBox(x, y, z, 0.85 * s, 4.0 * s, 0.85 * s, "tree_trunk");
    });
    trunkInst.instanceMatrix.needsUpdate = true;
    crown1Inst.instanceMatrix.needsUpdate = true;
    crown2Inst.instanceMatrix.needsUpdate = true;
    if (crown1Inst.instanceColor) crown1Inst.instanceColor.needsUpdate = true;
    if (crown2Inst.instanceColor) crown2Inst.instanceColor.needsUpdate = true;
    scene.add(trunkInst, crown1Inst, crown2Inst);
  }

  // Coastal Palms with REAL 7-frond arched crowns (still just 2 instanced draw calls!)
  if (palmSpots.length > 0) {
    const pTrunkGeo = new THREE.CylinderGeometry(0.16, 0.34, 6.4, 6);
    const pCrownGeo = buildPalmCrownGeometry();
    const pTrunkInst = new THREE.InstancedMesh(pTrunkGeo, barkMat, palmSpots.length);
    const pCrownInst = new THREE.InstancedMesh(
      pCrownGeo,
      new THREE.MeshLambertMaterial({ color: 0xffffff, side: THREE.DoubleSide }),
      palmSpots.length
    );
    const palmPalette = [0x3ca342, 0x4db847, 0x35963e, 0x5dc249];
    palmSpots.forEach(([x, y, z, s, ry], idx) => {
      const lean = 0.16;
      dummy.position.set(x, y + 3.1 * s, z);
      dummy.rotation.set(Math.sin(ry) * lean, ry, Math.cos(ry) * lean);
      dummy.scale.set(s, s, s);
      dummy.updateMatrix();
      pTrunkInst.setMatrixAt(idx, dummy.matrix);

      // Place frond crown squarely atop the leaning trunk tip
      const topX = x + Math.cos(ry) * Math.sin(lean) * -3.1 * s;
      const topZ = z + Math.sin(ry) * Math.sin(lean) * 3.1 * s;
      dummy.position.set(topX, y + 6.15 * s, topZ);
      dummy.rotation.set(0, ry * 1.7, 0);
      dummy.scale.set(s, s, s);
      dummy.updateMatrix();
      pCrownInst.setMatrixAt(idx, dummy.matrix);
      instColor.setHex(palmPalette[idx % palmPalette.length]);
      pCrownInst.setColorAt(idx, instColor);

      physics.addCenteredBox(x, y, z, 0.7, 5.2 * s, 0.7, "palm_trunk");
    });
    pTrunkInst.instanceMatrix.needsUpdate = true;
    pCrownInst.instanceMatrix.needsUpdate = true;
    if (pCrownInst.instanceColor) pCrownInst.instanceColor.needsUpdate = true;
    scene.add(pTrunkInst, pCrownInst);
  }

  // Rocky Boulders (1 instanced draw call with subtle slate-granite tinting!)
  if (rockSpots.length > 0) {
    const rGeo = new THREE.DodecahedronGeometry(1.0, 0);
    const rInst = new THREE.InstancedMesh(rGeo, new THREE.MeshLambertMaterial({ color: 0xffffff }), rockSpots.length);
    const rockPalette = [0x6b7280, 0x737d87, 0x808892, 0x5c636d];
    rockSpots.forEach(([x, y, z, s, ry], idx) => {
      dummy.position.set(x, y + s * 0.4, z);
      dummy.rotation.set(idx * 0.25, ry, idx * 0.18);
      dummy.scale.set(s * 1.15, s * 0.78, s * 0.98);
      dummy.updateMatrix();
      rInst.setMatrixAt(idx, dummy.matrix);
      instColor.setHex(rockPalette[idx % rockPalette.length]);
      rInst.setColorAt(idx, instColor);
      physics.addCenteredBox(x, y, z, s * 1.6, s * 1.15, s * 1.4, "rock");
    });
    rInst.instanceMatrix.needsUpdate = true;
    if (rInst.instanceColor) rInst.instanceColor.needsUpdate = true;
    scene.add(rInst);
  }

  // Cover Bushes (1 instanced draw call with olive/emerald color variation!)
  if (bushSpots.length > 0) {
    const bGeo = new THREE.DodecahedronGeometry(1.0, 0);
    const bInst = new THREE.InstancedMesh(bGeo, new THREE.MeshLambertMaterial({ color: 0xffffff }), bushSpots.length);
    const bushPalette = [0x2f7435, 0x3b843a, 0x45923e, 0x2b6830];
    bushSpots.forEach(([x, y, z, s, ry], idx) => {
      dummy.position.set(x, y + 0.42 * s, z);
      dummy.rotation.set(0, ry, 0);
      dummy.scale.set(1.35 * s, 0.72 * s, 1.2 * s);
      dummy.updateMatrix();
      bInst.setMatrixAt(idx, dummy.matrix);
      instColor.setHex(bushPalette[idx % bushPalette.length]);
      bInst.setColorAt(idx, instColor);
    });
    bInst.instanceMatrix.needsUpdate = true;
    if (bInst.instanceColor) bInst.instanceColor.needsUpdate = true;
    scene.add(bInst);
  }

  // Distance-based LOD / occlusion culling updater called sparsely (~200ms) from game.js
  function updateLod(camX, camZ) {
    for (let i = 0; i < lodEntries.length; i++) {
      const e = lodEntries[i];
      const dx = e.obj.position.x - camX;
      const dz = e.obj.position.z - camZ;
      e.obj.visible = dx * dx + dz * dz <= e.maxDistSq;
    }
  }

  return {
    terrain,
    water,
    matchOceanTex,
    matchOceanBumpTex,
    matchRiverTex,
    matchRiverBumpTex,
    foamRing,
    shallowRing,
    riverMesh,
    radarRing,
    towerStrobe,
    updateLod,
    registerLod,
    sampleTerrainMeshHeight,
  };
}
