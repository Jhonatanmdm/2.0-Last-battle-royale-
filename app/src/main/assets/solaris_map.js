/**
 * Single source of truth for the original 520m tropical Battle Royale island geography.
 * Contains exact coastline contour, elevation field, winding turquoise river, 4 arched
 * bridges, 3-tier road network (highways, city streets, dirt trails), piers, offshore
 * sea stacks, and the 6 distinct main cities:
 *   1. SOLARIS CITY   (-106, -42)
 *   2. VILA NOVA      ( 112, -46)
 *   3. PORTO SOLARIS  (-128,  70)
 *   4. FORTE MILITAR  (   8,-126)
 *   5. COSTA DOURADA  ( 126,  76)
 *   6. VALE SOMBRIO   (   4, 128)
 */

export const MAP_HALF_SIZE = 260;
export const TERRAIN_SIZE = 580;
export const WATER_LEVEL = -0.35;
export const OCEAN_LEVEL = -0.55;

export function smoothstep(edge0, edge1, x) {
  const t = Math.max(0, Math.min(1, (x - edge0) / (edge1 - edge0)));
  return t * t * (3 - 2 * t);
}

function lerp(a, b, t) {
  return a + (b - a) * t;
}

export const CITIES = [
  {
    id: "solaris_city",
    name: "SOLARIS CITY",
    x: -106,
    z: -42,
    radius: 44,
    flatRadius: 34,
    elevation: 4.2,
    theme: "urban",
    groundHex: 0x6f7c8c,
    accentHex: 0x38bdf8,
  },
  {
    id: "forte_militar",
    name: "FORTE MILITAR",
    x: 8,
    z: -126,
    radius: 44,
    flatRadius: 34,
    elevation: 5.6,
    theme: "military",
    groundHex: 0x5c646c,
    accentHex: 0xf59e0b,
  },
  {
    id: "vila_nova",
    name: "VILA NOVA",
    x: 112,
    z: -46,
    radius: 42,
    flatRadius: 30,
    elevation: 4.8,
    theme: "village",
    groundHex: 0x6ea64d,
    accentHex: 0xea580c,
  },
  {
    id: "porto_solaris",
    name: "PORTO SOLARIS",
    x: -128,
    z: 70,
    radius: 42,
    flatRadius: 34,
    elevation: 1.5,
    theme: "port",
    groundHex: 0x67727e,
    accentHex: 0x0284c7,
  },
  {
    id: "vale_sombrio",
    name: "VALE SOMBRIO",
    x: 4,
    z: 128,
    radius: 46,
    flatRadius: 24,
    elevation: 0.9,
    theme: "quarry",
    groundHex: 0x5a5652,
    accentHex: 0xa8a29e,
  },
  {
    id: "costa_dourada",
    name: "COSTA DOURADA",
    x: 126,
    z: 76,
    radius: 42,
    flatRadius: 28,
    elevation: 1.6,
    theme: "resort",
    groundHex: 0xe6cb92,
    accentHex: 0x22d3ee,
  },
];

export const REGIONS = [
  { id: "pico_radio", name: "PICO DO RÁDIO", x: -16, z: 14, radius: 26 },
  { id: "pico_radar", name: "MORRO DO RADAR", x: -46, z: -158, radius: 24 },
  { id: "vila_rio", name: "VILA DO RIO", x: -58, z: -4, radius: 20 },
  { id: "bosque_sul", name: "BOSQUE SUL", x: 66, z: 96, radius: 26 },
  { id: "enseada_oeste", name: "ENSEADA OESTE", x: -178, z: 16, radius: 26 },
  { id: "planalto_leste", name: "PLANALTO LESTE", x: 74, z: -102, radius: 26 },
];

// Winding turquoise river spline from NW cove -> center -> SE bay (never cuts through a city!)
export const RIVER_POINTS = [
  [-245, -138],
  [-184, -118],
  [-136, -104],
  [-86, -86],
  [-36, -60],
  [14, -28],
  [54, 6],
  [98, 22],
  [148, 8],
  [196, -14],
  [255, -34],
];

// 4 solid walkable arched bridges spanning the river cleanly
export const BRIDGES = [
  { id: "ponte_noroeste", name: "Ponte Noroeste", x1: -116, z1: -76, x2: -102, z2: -118, width: 8.0, deckY: 5.2 },
  { id: "ponte_norte", name: "Ponte Norte", x1: -44, z1: -44, x2: -28, z2: -82, width: 8.4, deckY: 5.4 },
  { id: "ponte_central", name: "Ponte Central", x1: 28, z1: 8, x2: 56, z2: -26, width: 8.6, deckY: 5.4 },
  { id: "ponte_leste", name: "Ponte Leste", x1: 112, z1: 42, x2: 124, z2: -4, width: 8.0, deckY: 5.0 },
];

// Concrete & wooden coastal piers extending cleanly from shore roads into ocean
export const PIERS = [
  { id: "porto_pier_1", x: -168, z: 54, len: 38, width: 8.5, rotY: Math.PI / 2, y: 1.65, kind: "concrete" },
  { id: "porto_pier_2", x: -168, z: 86, len: 42, width: 9.0, rotY: Math.PI / 2, y: 1.65, kind: "concrete" },
  { id: "costa_pier", x: 164, z: 99, len: 34, width: 6.4, rotY: Math.PI * 0.34, y: 1.75, kind: "wood" },
];

// Small rocky coastal islets & sea stacks framing the tropical island
export const SEA_STACKS = [
  [-210, -68, 12, 10],
  [-216, 46, 15, 13],
  [-188, 156, 14, 11],
  [-92, 198, 13, 12],
  [78, 206, 12, 9],
  [212, 134, 11, 10],
  [222, 46, 13, 11],
  [196, -138, 15, 14],
  [-128, -198, 14, 12],
  [54, -214, 12, 10],
];

/**
 * Exact river half-to-full width curve along normalized river parameter t in [0..1].
 * Matches both sampleIslandHeight() riverbed carving and riverMesh ribbon geometry.
 */
export function getRiverWidthAtT(t) {
  const mouthFactor = Math.pow(Math.max(0, Math.abs(t - 0.5) * 2 - 0.55) / 0.45, 2);
  return 11.5 + Math.sin(t * Math.PI * 3.0) * 2.2 + mouthFactor * 10.5;
}

// Major road junction pads rendered smoothly as asphalt intersections to eliminate hard seams
export const ROAD_JUNCTIONS = [
  { x: -116, z: -76, r: 5.2 },   // Ponte Noroeste sul
  { x: -102, z: -118, r: 5.2 },  // Ponte Noroeste norte
  { x: -44, z: -44, r: 5.0 },    // Ponte Norte sul
  { x: -28, z: -82, r: 5.0 },    // Ponte Norte norte
  { x: 28, z: 8, r: 5.4 },       // Ponte Central sul
  { x: 56, z: -26, r: 5.2 },     // Ponte Central norte
  { x: 112, z: 42, r: 5.0 },     // Ponte Leste sul
  { x: 124, z: -4, r: 5.0 },     // Ponte Leste norte
  { x: -136, z: -42, r: 5.0 },   // Solaris oeste
  { x: -72, z: -42, r: 5.2 },    // Solaris leste
  { x: -106, z: -10, r: 4.8 },   // Solaris sul
  { x: -26, z: -126, r: 4.8 },   // Forte oeste
  { x: 46, z: -126, r: 5.0 },    // Forte leste
  { x: 86, z: -50, r: 5.0 },     // Vila Nova oeste
  { x: 112, z: -72, r: 4.8 },    // Vila Nova norte
  { x: 112, z: -22, r: 4.8 },    // Vila Nova sul
  { x: -102, z: 70, r: 5.0 },    // Porto leste
  { x: -128, z: 40, r: 4.8 },    // Porto norte
  { x: 4, z: 96, r: 5.2 },       // Vale Sombrio entrada norte
  { x: 34, z: 62, r: 5.2 },      // Entroncamento central sul
  { x: -22, z: 54, r: 5.0 },     // Entroncamento Pico sul
  { x: 102, z: 66, r: 5.0 },     // Costa Dourada entrada
];

// Clean, fully-connected 3-tier road network (zero floating stubs, zero crossing landmarks!)
export const ROADS = [
  // ---- 1. MAIN RING HIGHWAY (flows cleanly around all 6 cities & exact bridge ends!) ----
  // Solaris City (NW corner) -> Ponte Noroeste -> Forte Militar (west edge)
  { kind: "highway", w: 7.4, smooth: true, pts: [[-136, -42], [-134, -66], [-116, -76]] },
  { kind: "highway", w: 7.4, smooth: true, pts: [[-102, -118], [-78, -126], [-48, -128], [-26, -126]] },
  // Forte Militar perimeter north bypass (keeps runway & helipad 100% clear!)
  { kind: "highway", w: 7.4, smooth: true, pts: [[-26, -126], [-20, -148], [8, -152], [38, -148], [46, -126]] },
  // Forte Militar (east edge) -> Vila Nova (north edge)
  { kind: "highway", w: 7.4, smooth: true, pts: [[46, -126], [76, -118], [98, -96], [112, -72]] },
  // Vila Nova (east curve) -> Ponte Leste -> Costa Dourada (west entrance)
  { kind: "highway", w: 7.4, smooth: true, pts: [[112, -22], [120, -12], [124, -4]] },
  { kind: "highway", w: 7.4, smooth: true, pts: [[112, 42], [106, 54], [102, 66]] },
  // Costa Dourada (behind pool!) -> Vale Sombrio (east rim)
  { kind: "highway", w: 7.4, smooth: true, pts: [[102, 66], [90, 96], [68, 120], [34, 134]] },
  // Vale Sombrio (west rim) -> Porto Solaris (east entrance)
  { kind: "highway", w: 7.4, smooth: true, pts: [[-26, 134], [-58, 126], [-88, 108], [-102, 92], [-102, 70]] },
  // Porto Solaris (north) -> Solaris City (west edge)
  { kind: "highway", w: 7.4, smooth: true, pts: [[-128, 40], [-136, 14], [-138, -14], [-136, -42]] },

  // ---- 2. CROSS-ISLAND HIGHWAYS (via Ponte Norte & Ponte Central) ----
  // Solaris east -> Ponte Norte -> Forte Militar west
  { kind: "highway", w: 7.0, smooth: true, pts: [[-72, -42], [-58, -44], [-44, -44]] },
  { kind: "highway", w: 7.0, smooth: true, pts: [[-28, -82], [-26, -106], [-26, -126]] },
  // Solaris east -> south of river -> Ponte Central -> Vila Nova west
  { kind: "highway", w: 7.0, smooth: true, pts: [[-72, -42], [-66, -12], [-56, 20], [-22, 54], [10, 32], [28, 8]] },
  { kind: "highway", w: 7.0, smooth: true, pts: [[56, -26], [70, -40], [86, -50]] },
  // Central N-S connector: Ponte Central -> Vale Sombrio north ramp
  { kind: "highway", w: 6.8, smooth: true, pts: [[28, 8], [36, 36], [34, 62], [18, 82], [4, 96]] },
  // Central E-W connector: Porto Solaris east -> entroncamento -> Costa Dourada
  { kind: "highway", w: 6.8, smooth: true, pts: [[-102, 70], [-66, 62], [-22, 54], [34, 62], [72, 64], [102, 66]] },

  // ---- 3. CITY SECONDARY STREETS (snapped cleanly to highway, avoiding landmarks!) ----
  // 1. SOLARIS CITY — clean urban boulevard & outer stadium ring (never crosses pitch!)
  { kind: "street", w: 5.4, smooth: false, pts: [[-136, -42], [-122, -42], [-122, -62], [-72, -62], [-72, -42]] },
  { kind: "street", w: 5.4, smooth: false, pts: [[-136, -42], [-122, -42], [-122, -14], [-106, -10], [-72, -12], [-72, -42]] },
  { kind: "street", w: 5.0, smooth: false, pts: [[-116, -76], [-106, -62]] },
  { kind: "street", w: 5.0, smooth: false, pts: [[-106, -10], [-106, 2], [-66, -12]] },

  // 2. FORTE MILITAR — clean perimeter apron around tarmac runway & helipad (never crosses runway!)
  { kind: "street", w: 5.6, smooth: false, pts: [[-26, -126], [-22, -104], [40, -104], [46, -126]] },
  { kind: "street", w: 5.0, smooth: false, pts: [[38, -148], [38, -104]] },
  { kind: "street", w: 4.8, smooth: false, pts: [[-20, -148], [-22, -104]] },

  // 3. VILA NOVA — smooth circular village loop keeping central cobblestone plaza & fountain clear!
  { kind: "street", w: 5.0, smooth: true, pts: [[112, -72], [134, -64], [140, -46], [132, -26], [112, -22]] },
  { kind: "street", w: 5.0, smooth: true, pts: [[112, -22], [92, -30], [86, -50], [94, -66], [112, -72]] },
  // Four short spokes stopping cleanly at the cobblestone plaza rim (r=10.5)
  { kind: "street", w: 4.4, smooth: false, pts: [[86, -50], [102, -47]] },
  { kind: "street", w: 4.4, smooth: false, pts: [[140, -46], [122, -46]] },
  { kind: "street", w: 4.4, smooth: false, pts: [[112, -72], [112, -56]] },
  { kind: "street", w: 4.4, smooth: false, pts: [[112, -22], [112, -36]] },

  // 4. PORTO SOLARIS — neat parallel concrete dock lanes linking directly to both piers & south loop!
  { kind: "street", w: 5.4, smooth: false, pts: [[-150, 48], [-150, 94], [-128, 94], [-102, 92]] },
  { kind: "street", w: 5.2, smooth: false, pts: [[-150, 54], [-102, 54]] },
  { kind: "street", w: 5.2, smooth: false, pts: [[-150, 70], [-102, 70]] },
  { kind: "street", w: 5.2, smooth: false, pts: [[-150, 86], [-102, 86]] },
  { kind: "street", w: 5.0, smooth: false, pts: [[-128, 40], [-128, 94]] },
  { kind: "street", w: 5.0, smooth: false, pts: [[-102, 54], [-102, 92]] },

  // 5. VALE SOMBRIO — curved quarry perimeter rim + smooth north ramp into the flat pit
  { kind: "street", w: 5.4, smooth: true, pts: [[4, 96], [28, 108], [34, 134], [18, 154], [-10, 154], [-26, 134], [-20, 108], [4, 96]] },
  { kind: "street", w: 5.2, smooth: false, pts: [[4, 96], [4, 122]] },

  // 6. COSTA DOURADA — crescent beach boardwalk curving gracefully behind resort pool to wooden pier!
  { kind: "street", w: 5.0, smooth: true, pts: [[102, 66], [114, 52], [136, 56], [150, 72], [152, 92], [138, 106], [110, 104], [90, 96]] },

  // ---- 4. DIRT TRAILS (forests, rural clearings & peak climbs!) ----
  // Gentle winding climb up Pico do Rádio (-16, 14)
  { kind: "dirt", w: 4.2, smooth: true, pts: [[-22, 54], [-38, 38], [-38, 16], [-26, 2], [-16, 14]] },
  // Service dirt road climbing Morro do Radar (-46, -158)
  { kind: "dirt", w: 4.2, smooth: true, pts: [[-20, -148], [-34, -152], [-46, -158]] },
  // West forest dirt trail (Enseada Oeste)
  { kind: "dirt", w: 3.8, smooth: true, pts: [[-138, -14], [-160, 4], [-166, 26], [-150, 48]] },
  // South forest trail (Bosque Sul)
  { kind: "dirt", w: 3.8, smooth: true, pts: [[34, 134], [62, 108], [90, 96]] },
  // North-east overlook trail (Planalto Leste)
  { kind: "dirt", w: 3.8, smooth: true, pts: [[46, -126], [70, -102], [98, -96]] },
];

/**
 * Irregular organic coastline radius at polar angle theta (radians).
 * Produces natural tropical peninsulas, crescent coves & headlands.
 */
export function getShoreRadius(angle) {
  let r = 212
    + Math.sin(angle * 3 + 0.5) * 14
    + Math.cos(angle * 5 - 1.1) * 9
    + Math.sin(angle * 7 + 2.2) * 5;

  // Crescent indentation for Costa Dourada beach bay (SE, angle ~ +0.56 rad)
  const bayDiff = Math.atan2(Math.sin(angle - 0.58), Math.cos(angle - 0.58));
  r -= Math.exp(-(bayDiff * bayDiff) / 0.14) * 26;

  // Coastal peninsula protruding slightly at Porto Solaris (SW, angle ~ +2.64 rad)
  const portDiff = Math.atan2(Math.sin(angle - 2.66), Math.cos(angle - 2.66));
  r += Math.exp(-(portDiff * portDiff) / 0.18) * 14;

  // Northern cliff headland behind Forte Militar (angle ~ -1.52 rad)
  const northDiff = Math.atan2(Math.sin(angle + 1.54), Math.cos(angle + 1.54));
  r += Math.exp(-(northDiff * northDiff) / 0.22) * 10;

  return r;
}

/**
 * Closest point distance to the winding turquoise river spline.
 */
export function getRiverInfo(x, z) {
  let bestDist = Infinity;
  let bestSegT = 0;
  const n = RIVER_POINTS.length - 1;
  for (let i = 0; i < n; i++) {
    const [x1, z1] = RIVER_POINTS[i];
    const [x2, z2] = RIVER_POINTS[i + 1];
    const dx = x2 - x1;
    const dz = z2 - z1;
    const lenSq = dx * dx + dz * dz || 1;
    const u = Math.max(0, Math.min(1, ((x - x1) * dx + (z - z1) * dz) / lenSq));
    const px = x1 + u * dx;
    const pz = z1 + u * dz;
    const d = Math.hypot(x - px, z - pz);
    if (d < bestDist) {
      bestDist = d;
      bestSegT = (i + u) / n;
    }
  }
  const width = getRiverWidthAtT(bestSegT);
  return { dist: bestDist, width, t: bestSegT };
}

/**
 * Exact deterministic heightfield for the entire 520m tropical island.
 */
export function sampleIslandHeight(x, z) {
  const angle = Math.atan2(z, x);
  const dist = Math.hypot(x, z);
  const shoreR = getShoreRadius(angle);

  // Island mask: solid landmass up to shoreR - 18, smooth sandy slope into seabed
  const coastT = 1.0 - smoothstep(shoreR - 26, shoreR + 18, dist);

  // Natural rolling tropical terrain hills (kept safely above sea level inland!)
  const hills =
    Math.sin(x * 0.017 + 0.4) * Math.cos(z * 0.016 - 0.3) * 2.4 +
    Math.sin((x - z) * 0.013 + 1.2) * 1.6 +
    Math.cos(x * 0.036 + z * 0.028) * 0.72;

  const inlandBase = Math.max(1.85, 3.6 + hills);
  let h = lerp(-4.2, inlandBase, coastT);

  // Iconic central peak: PICO DO RÁDIO (-16, 14) rising smoothly to ~15.8m
  const radioDist = Math.hypot(x + 16, z - 14);
  const radioPeak = Math.pow(1.0 - smoothstep(0, 42, radioDist), 1.45) * 12.6;
  h += radioPeak * coastT;

  // Flat hilltop cap for radio tower landmark
  const radioCap = 1.0 - smoothstep(4.5, 11.5, radioDist);
  h = lerp(h, 15.8, radioCap);

  // Northern rocky radar peak behind Forte Militar (-46, -158) rising smoothly to ~14.6m
  const radarDist = Math.hypot(x + 46, z + 158);
  const radarPeak = Math.pow(1.0 - smoothstep(0, 38, radarDist), 1.4) * 11.2;
  h += radarPeak * coastT;
  const radarCap = 1.0 - smoothstep(5.0, 12.5, radarDist);
  h = lerp(h, 14.6, radarCap);

  // Rocky coastal cliffs along north & west capes (avoid Costa Dourada crescent bay)
  const cliffFactor = smoothstep(shoreR - 36, shoreR - 12, dist) * (1.0 - smoothstep(shoreR - 12, shoreR + 2, dist));
  const bayMask = Math.exp(-Math.pow(Math.atan2(Math.sin(angle - 0.58), Math.cos(angle - 0.58)), 2) / 0.22);
  const portMask = Math.exp(-Math.pow(Math.atan2(Math.sin(angle - 2.66), Math.cos(angle - 2.66)), 2) / 0.16);
  const cliffRidge = Math.max(0, Math.sin(angle * 8.0 + 0.9)) * 4.4 * cliffFactor * (1 - bayMask) * (1 - portMask);
  h += cliffRidge;

  // Smooth flat playable plateaus for the 6 cities!
  for (let i = 0; i < CITIES.length; i++) {
    const c = CITIES[i];
    const d = Math.hypot(x - c.x, z - c.z);
    if (c.id === "vale_sombrio") {
      // Dramatic quarry crater with gentle rim saddles on N, E & W road entrances (zero vertical cliffs!)
      const eastWestGap = Math.exp(-Math.pow((z - c.z) / 14, 2)) * 0.72;
      const northGap = (1.0 - smoothstep(8, 22, Math.abs(x - c.x))) * smoothstep(c.z - 2, c.z - 22, z);
      const rimMask = Math.max(0, 1.0 - Math.max(eastWestGap, northGap));
      const rim = Math.exp(-Math.pow((d - 38) / 13, 2)) * 5.2 * rimMask;
      const basinMask = 1.0 - smoothstep(c.flatRadius - 4, c.flatRadius + 14, d);
      h += rim;
      h = lerp(h, c.elevation, basinMask);
      // Smooth continuous ramp along the north approach [4, 96] -> [4, 122]
      const rampLat = 1.0 - smoothstep(6, 16, Math.abs(x - c.x));
      const rampAlong = smoothstep(c.z - 42, c.z - 10, z) * (1.0 - smoothstep(c.z - 6, c.z + 6, z));
      h = lerp(h, lerp(2.6, c.elevation, smoothstep(c.z - 34, c.z - 8, z)), rampLat * rampAlong * 0.9);
    } else if (c.id === "costa_dourada") {
      // Gentle golden beach plateau sloping smoothly toward SE turquoise cove
      const flat = 1.0 - smoothstep(c.flatRadius - 6, c.radius + 8, d);
      const baySlope = smoothstep(c.x + 12, c.x + 38, x) * 1.4;
      h = lerp(h, c.elevation - baySlope, flat);
    } else {
      const flat = 1.0 - smoothstep(c.flatRadius - 4, c.radius + 10, d);
      h = lerp(h, c.elevation, flat);
    }
  }

  // Carve the winding diagonal turquoise river bed cleanly down to -1.75m
  const river = getRiverInfo(x, z);
  const bankOuter = river.width + 8.5;
  if (river.dist < bankOuter) {
    const carve = 1.0 - smoothstep(river.width * 0.42, bankOuter, river.dist);
    const bedY = river.dist < river.width * 0.55 ? -1.8 : -0.8;
    h = lerp(h, bedY, carve);
  }

  return Math.max(-4.2, h);
}

/**
 * Returns the Portuguese region or city name for the player's current (x, z) position.
 */
export function getRegionNameAt(x, z) {
  for (let i = 0; i < CITIES.length; i++) {
    const c = CITIES[i];
    if (Math.hypot(x - c.x, z - c.z) <= c.radius + 4) return c.name;
  }
  const river = getRiverInfo(x, z);
  if (river.dist < river.width + 4) return "RIO CENTRAL";
  for (let i = 0; i < REGIONS.length; i++) {
    const r = REGIONS[i];
    if (Math.hypot(x - r.x, z - r.z) <= r.radius) return r.name;
  }
  const dist = Math.hypot(x, z);
  const shoreR = getShoreRadius(Math.atan2(z, x));
  if (dist > shoreR - 14) return "PRAIA SOLARIS";
  return "ILHA SOLARIS";
}

export function isPointNearRoad(x, z, pad = 2.8) {
  for (let r = 0; r < ROADS.length; r++) {
    const road = ROADS[r];
    const hw = road.w * 0.5 + pad;
    const pts = road.pts;
    for (let i = 0; i < pts.length - 1; i++) {
      const [x1, z1] = pts[i];
      const [x2, z2] = pts[i + 1];
      const dx = x2 - x1;
      const dz = z2 - z1;
      const lenSq = dx * dx + dz * dz || 1;
      const t = Math.max(0, Math.min(1, ((x - x1) * dx + (z - z1) * dz) / lenSq));
      if (Math.hypot(x - (x1 + t * dx), z - (z1 + t * dz)) < hw) return true;
    }
  }
  return false;
}

export function isPointOnBridge(x, z, pad = 2.5) {
  for (let i = 0; i < BRIDGES.length; i++) {
    const b = BRIDGES[i];
    const dx = b.x2 - b.x1;
    const dz = b.z2 - b.z1;
    const lenSq = dx * dx + dz * dz || 1;
    const t = Math.max(0, Math.min(1, ((x - b.x1) * dx + (z - b.z1) * dz) / lenSq));
    if (Math.hypot(x - (b.x1 + t * dx), z - (b.z1 + t * dz)) < b.width * 0.5 + pad) return true;
  }
  return false;
}

/**
 * Returns deck height if (x, z) is standing over a pier or bridge (used by loot/props grounding).
 */
export function getDeckSurfaceY(x, z) {
  let y = sampleIslandHeight(x, z);
  for (let i = 0; i < PIERS.length; i++) {
    const p = PIERS[i];
    const dx = x - p.x;
    const dz = z - p.z;
    const cosA = Math.cos(-p.rotY);
    const sinA = Math.sin(-p.rotY);
    const lx = dx * cosA - dz * sinA;
    const lz = dx * sinA + dz * cosA;
    if (Math.abs(lx) <= p.width * 0.5 && Math.abs(lz) <= p.len * 0.5) {
      y = Math.max(y, p.y);
    }
  }
  return y;
}
