package com.example.data

enum class GameModeOption(
    val id: String,
    val label: String,
    val shortDesc: String,
    val maxPlayers: Int,
    val teamSize: Int,
    val mapName: String,
    val trainingOnly: Boolean = false
) {
    SOLO(
        id = "SOLO",
        label = "BATTLE ROYALE SOLO",
        shortDesc = "50 jogadores • Todos contra todos",
        maxPlayers = 50,
        teamSize = 1,
        mapName = "Ilha Solaris"
    ),
    DUO(
        id = "DUO",
        label = "DUPLA TÁTICA",
        shortDesc = "50 jogadores • Equipes de 2",
        maxPlayers = 50,
        teamSize = 2,
        mapName = "Ilha Solaris"
    ),
    SQUAD(
        id = "SQUAD",
        label = "ESQUADRÃO 4X4",
        shortDesc = "50 jogadores • Equipes de 4",
        maxPlayers = 50,
        teamSize = 4,
        mapName = "Ilha Solaris"
    ),
    ARENA(
        id = "ARENA",
        label = "ARENA RÁPIDA",
        shortDesc = "Zona compacta • Online",
        maxPlayers = 6,
        teamSize = 1,
        mapName = "Porto Apex"
    ),
    TRAINING(
        id = "TRAINING",
        label = "BR COM BOTS",
        shortDesc = "11 bots com nomes reais • Airdrop e zona segura",
        maxPlayers = 12,
        teamSize = 1,
        mapName = "Ilha Solaris",
        trainingOnly = true
    );

    companion object {
        fun fromId(raw: String): GameModeOption =
            entries.firstOrNull { it.id == raw } ?: SQUAD
    }
}

enum class ShopCategory(val label: String) {
    DESTAQUES("DESTAQUES"),
    GELOS("GELOS"),
    MODA("MODA"),
    PACOTES("PACOTES"),
    ARMAS("ARMAS"),
    OFERTAS("OFERTAS"),
    TOKEN_ROYALE("TOKEN ROYALE"),
    VEICULOS("VEÍCULOS"),
    PETS("PET")
}

enum class ShopSubTab(val label: String) {
    NORMAL("NORMAL"),
    ARSENAL("ARSENAL"),
    PACOTES("PACOTES"),
    RESGATAR("RESGATAR")
}

data class CharacterDef(
    val id: String,
    val name: String,
    val role: String,
    val perk: String,
    val primaryHex: String,
    val accentHex: String,
    val armorHex: String,
    val priceCoins: Int,
    val rarity: String
)

data class WeaponDef(
    val id: String,
    val name: String,
    val category: String,
    val damage: Int,
    val fireRateMs: Int,
    val magSize: Int,
    val reloadMs: Int,
    val range: Int,
    val spread: Double
)

data class ShopItemDef(
    val id: String,
    val name: String,
    val kind: String, // "CHARACTER" | "SKIN" | "BUNDLE" | "FASHION" | "ITEM" | "VEHICLE" | "PET" | "TOKEN"
    val targetId: String,
    val category: ShopCategory = ShopCategory.DESTAQUES,
    val subTab: ShopSubTab = ShopSubTab.NORMAL,
    val priceCoins: Int = 0,
    val priceGems: Int = 0,
    val originalPriceCoins: Int = 0,
    val originalPriceGems: Int = 0,
    val discountPercent: Int = 0,
    val rarity: String = "RARO",
    val swatchHex: String = "#334155",
    val description: String = "",
    /** "CHARACTER" | "FASHION" | "WEAPON" | "ITEM" | "MISSING" */
    val previewType: String = "CHARACTER",
    val previewModelId: String = "",
    val previewWeaponId: String = "ar_valkyrie",
    val fashionJson: String? = null,
    /** Explicit missing .glb filename when no 3D mesh is bundled yet. */
    val missingModelFile: String? = null,
    val isFeatured: Boolean = false,
    /** Optional badge label for 3D shape (e.g. JETPACK, ASAS, SAMURAI). */
    val shapeTag: String? = null,
    /** Optional secondary swatch for dual-tone art thumbnails. */
    val secondaryHex: String = "#1E293B"
)

object GameCatalog {
    val missingAssetsNotice = listOf(
        "cabelo_pack.glb / mascara_tatica.glb / calca_cargo.glb / tenis_urban.glb (Moda modular separada)"
    )

    val characters = listOf(
        CharacterDef(
            id = "defiers_anthem",
            name = "DEFIER'S ANTHEM",
            role = "Rebelde Urbano • 3D GLB",
            perk = "Bundle oficial 3D com estilo street tático",
            primaryHex = "#1E1B4B",
            accentHex = "#A855F7",
            armorHex = "#312E81",
            priceCoins = 0,
            rarity = "LENDÁRIO"
        ),
        CharacterDef(
            id = "berg_clay",
            name = "BERG CLAY",
            role = "Operador Berg • 3D GLB",
            perk = "Personagem 3D articulado extraído do pacote Berg",
            primaryHex = "#292524",
            accentHex = "#F59E0B",
            armorHex = "#44403C",
            priceCoins = 0,
            rarity = "LENDÁRIO"
        ),
        CharacterDef(
            id = "berg_masculino",
            name = "BERG ANDERX",
            role = "Especialista Tático • 3D GLB",
            perk = "Versão masculina tática do personagem Berg com rig completo",
            primaryHex = "#0F172A",
            accentHex = "#22D3EE",
            armorHex = "#1E293B",
            priceCoins = 0,
            rarity = "LENDÁRIO"
        )
    )

    val weapons = listOf(
        WeaponDef("ar_valkyrie", "VX-47 VALKYRIE", "Fuzil de Assalto", 24, 112, 30, 1500, 195, 0.017),
        WeaponDef("smg_pulse", "K-9 PULSO", "Submetralhadora", 17, 76, 36, 1250, 140, 0.029),
        WeaponDef("dmr_solaris", "S-12 SOLARIS", "Rifle de Precisão", 46, 410, 12, 1750, 230, 0.004),
        WeaponDef("sniper_apex", "AWM-X APEX", "Sniper", 92, 920, 5, 2150, 290, 0.001),
        WeaponDef("sg_titan", "T-8 TITÃ", "Escopeta", 64, 650, 8, 1950, 48, 0.068),
        WeaponDef("dmr_woodpecker", "WOODPECKER", "Rifle de Precisão", 54, 365, 12, 1700, 235, 0.003),
        WeaponDef("sg_m1887", "M1887", "Escopeta", 84, 720, 2, 1650, 44, 0.056),
        WeaponDef("lmg_stoner", "STONER LMG", "Metralhadora Leve", 29, 125, 60, 2250, 185, 0.023),
        WeaponDef("ar_scifi", "PULSE SCI-FI", "Fuzil de Assalto", 27, 98, 32, 1400, 205, 0.012),
        WeaponDef("ar_qbz95", "QBZ-95", "Fuzil de Assalto", 26, 106, 30, 1480, 198, 0.015),
        WeaponDef("ar_as3", "AS-3", "Fuzil de Assalto", 25, 96, 32, 1420, 200, 0.014),
        WeaponDef("ar_ef88", "EF88 AUSTEYR", "Fuzil de Assalto", 26, 108, 30, 1460, 202, 0.013),
        WeaponDef("ar_fn_arka", "FN ARKA", "Fuzil de Assalto", 29, 118, 28, 1580, 208, 0.015),
        WeaponDef("smg_msmc", "MSMC", "Submetralhadora", 19, 68, 35, 1220, 142, 0.025),
        WeaponDef("ar_sak21", "SAK-21", "Fuzil de Assalto", 27, 112, 30, 1500, 196, 0.016),
        WeaponDef("dmr_sks_sage", "SKS SAGE", "Rifle de Precisão", 52, 380, 15, 1720, 240, 0.003),
        WeaponDef("sniper_kar98k", "KAR98K", "Sniper", 88, 960, 5, 2100, 280, 0.001),
        WeaponDef("sniper_awm_cube", "AWM CUBE", "Sniper", 94, 940, 5, 2150, 292, 0.001),
        WeaponDef("smg_p90_cat", "P90 CAT ATTACC", "Submetralhadora", 18, 70, 50, 1420, 145, 0.026),
        WeaponDef("smg_mac10_cat", "MAC-10 CAT", "Submetralhadora", 16, 62, 32, 1180, 120, 0.032),
        WeaponDef("ar_tactical", "FUZIL TÁTICO", "Fuzil de Assalto", 25, 110, 30, 1500, 196, 0.016),
        WeaponDef("ar_custom_mk", "MK-20 TÁTICO", "Fuzil de Assalto", 28, 102, 30, 1460, 204, 0.014),
        WeaponDef("ar_m16a4", "M16A4", "Fuzil de Assalto", 28, 108, 30, 1520, 210, 0.014),
        WeaponDef("smg_apc308", "B&T APC-308", "Submetralhadora", 24, 92, 32, 1380, 165, 0.022),
        WeaponDef("sniper_l118a1", "L118A1", "Sniper", 95, 930, 5, 2180, 295, 0.001),
        WeaponDef("ar_vhsd", "VHS-D2", "Fuzil de Assalto", 27, 104, 30, 1490, 200, 0.015),
        WeaponDef("ar_stg940", "STG-940", "Fuzil de Assalto", 29, 114, 30, 1540, 204, 0.016),
        WeaponDef("dmr_sks_bullpup", "SKS BULLPUP", "Rifle de Precisão", 50, 355, 16, 1680, 238, 0.004),
        WeaponDef("ar_qbz192", "QBZ-192", "Fuzil de Assalto", 26, 98, 30, 1450, 198, 0.014),
        WeaponDef("sniper_lee_metford", "LEE-METFORD", "Sniper", 86, 890, 8, 2050, 275, 0.002),
        WeaponDef("sniper_barrett_mrad", "BARRETT MRAD", "Sniper", 104, 1050, 5, 2350, 320, 0.001),
        WeaponDef("sniper_hera_h6", "HERA H6", "Sniper", 90, 860, 6, 2080, 285, 0.001),
        WeaponDef("sniper_sommer_gr", "SOMMER GR", "Sniper", 92, 910, 5, 2120, 288, 0.001),
        WeaponDef("smg_ruger_lc", "RUGER LC", "Submetralhadora", 20, 74, 34, 1280, 152, 0.024),
        WeaponDef("melee_katana_cobra", "KATANA COBRA", "Corpo a Corpo", 68, 360, 0, 0, 4, 0.01),
        WeaponDef("pistol_viper", "VP-15 VÍBORA", "Pistola", 20, 210, 15, 1050, 95, 0.022),
        WeaponDef("melee_fists", "PUNHO TÁTICO", "Corpo a Corpo", 42, 380, 0, 0, 3, 0.01)
    )

    val shopItems = listOf(
        // === DESTAQUES & PACOTES (REAL 3D GLB) ===
        ShopItemDef(
            id = "bundle_defiers",
            name = "Conjunto Defier's",
            kind = "CHARACTER",
            targetId = "defiers_anthem",
            category = ShopCategory.PACOTES,
            subTab = ShopSubTab.PACOTES,
            priceCoins = 0,
            priceGems = 0,
            rarity = "LENDÁRIO",
            swatchHex = "#A855F7",
            description = "Modelo 3D oficial completo com jaqueta urbana e detalhes neon.",
            previewType = "CHARACTER",
            previewModelId = "defiers_anthem",
            isFeatured = true
        ),
        ShopItemDef(
            id = "bundle_berg_clay",
            name = "Berg Clay 3D",
            kind = "CHARACTER",
            targetId = "berg_clay",
            category = ShopCategory.PACOTES,
            subTab = ShopSubTab.PACOTES,
            priceCoins = 0,
            priceGems = 0,
            rarity = "LENDÁRIO",
            swatchHex = "#F59E0B",
            secondaryHex = "#292524",
            description = "Personagem Berg Clay 3D articulado com animações táticas de partida.",
            previewType = "CHARACTER",
            previewModelId = "berg_clay",
            isFeatured = true
        ),
        ShopItemDef(
            id = "bundle_berg_masculino",
            name = "Berg AnderX 3D",
            kind = "CHARACTER",
            targetId = "berg_masculino",
            category = ShopCategory.PACOTES,
            subTab = ShopSubTab.PACOTES,
            priceCoins = 0,
            priceGems = 0,
            rarity = "LENDÁRIO",
            swatchHex = "#22D3EE",
            secondaryHex = "#0F172A",
            description = "Versão masculina tática do Berg com esqueleto completo.",
            previewType = "CHARACTER",
            previewModelId = "berg_masculino",
            isFeatured = true
        ),
        // === MOCHILAS 3D REAIS (MODA) ===
        ShopItemDef(
            id = "item_mochila_militar",
            name = "Mochila Militar 3D",
            kind = "ITEM",
            targetId = "item_mochila_militar",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 680,
            originalPriceCoins = 1100,
            discountPercent = 38,
            rarity = "ÉPICO",
            swatchHex = "#84CC16",
            description = "Visualização 3D real da mochila_militar.glb girável em 360°.",
            previewType = "ITEM",
            previewModelId = "mochila_militar",
            isFeatured = true,
            shapeTag = "TÁTICA",
            secondaryHex = "#334155"
        ),
        ShopItemDef(
            id = "pack_electrify_bunny",
            name = "Mochila Bunny Elétrica",
            kind = "BACKPACK_SKIN",
            targetId = "pack_electrify_bunny",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 1150,
            originalPriceCoins = 1650,
            discountPercent = 30,
            rarity = "LENDÁRIO",
            swatchHex = "#22D3EE",
            secondaryHex = "#EC4899",
            description = "Mochila 3D real Electrify Bunny (electrify_bunny_free_fire_backpack.glb) ajustada a todos os personagens.",
            previewType = "ITEM",
            previewModelId = "electrify_bunny_backpack",
            isFeatured = true,
            shapeTag = "3D GLB"
        ),
        // === 5 NOVAS MOCHILAS 3D COM FORMATOS DIFERENTES ===
        ShopItemDef(
            id = "pack_cyber_jetpack",
            name = "Propulsor Cyber",
            kind = "BACKPACK_SKIN",
            targetId = "pack_cyber_jetpack",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 980,
            originalPriceCoins = 1480,
            discountPercent = 34,
            rarity = "ÉPICO",
            swatchHex = "#22D3EE",
            secondaryHex = "#0F172A",
            description = "Mochila 3D estilo JETPACK com turbinas duplas e chamas neon pulsantes.",
            previewType = "ITEM",
            previewModelId = "pack_cyber_jetpack",
            isFeatured = true,
            shapeTag = "JETPACK"
        ),
        ShopItemDef(
            id = "pack_dragon_wings",
            name = "Asas do Dragão",
            kind = "BACKPACK_SKIN",
            targetId = "pack_dragon_wings",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 88,
            originalPriceGems = 140,
            discountPercent = 37,
            rarity = "LENDÁRIO",
            swatchHex = "#EF4444",
            secondaryHex = "#18121E",
            description = "Asas 3D articuladas com núcleo de brasa e veios incandescentes.",
            previewType = "ITEM",
            previewModelId = "pack_dragon_wings",
            isFeatured = true,
            shapeTag = "ASAS"
        ),
        ShopItemDef(
            id = "pack_shadow_dragon",
            name = "Dragão Sombrio",
            kind = "BACKPACK_SKIN",
            targetId = "pack_shadow_dragon",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 95,
            originalPriceGems = 150,
            discountPercent = 37,
            rarity = "LENDÁRIO",
            swatchHex = "#272A2E",
            secondaryHex = "#FACC15",
            description = "Mochila 3D exclusiva Dragão Sombrio com asas abertas, chifres, olhos dourados e cauda blindada.",
            previewType = "ITEM",
            previewModelId = "pack_shadow_dragon",
            isFeatured = true,
            shapeTag = "DRAGÃO"
        ),
        ShopItemDef(
            id = "pack_pink_bunny",
            name = "Coelhinha Retalho",
            kind = "BACKPACK_SKIN",
            targetId = "pack_pink_bunny",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 1280,
            originalPriceCoins = 1890,
            discountPercent = 32,
            rarity = "LENDÁRIO",
            swatchHex = "#FF52C8",
            secondaryHex = "#EF233C",
            description = "Mochila 3D fofa de pelúcia rosa com orelha dobrada, coração, costuras e laço vermelho.",
            previewType = "ITEM",
            previewModelId = "pack_pink_bunny",
            isFeatured = true,
            shapeTag = "COELHA"
        ),
        ShopItemDef(
            id = "pack_katana_shield",
            name = "Escudo & Katanas",
            kind = "BACKPACK_SKIN",
            targetId = "pack_katana_shield",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 1380,
            originalPriceCoins = 2100,
            discountPercent = 34,
            rarity = "LENDÁRIO",
            swatchHex = "#FACC15",
            secondaryHex = "#B91C1C",
            description = "Escudo hexagonal dourado com duas katanas cruzadas nas costas.",
            previewType = "ITEM",
            previewModelId = "pack_katana_shield",
            isFeatured = true,
            shapeTag = "SAMURAI"
        ),
        ShopItemDef(
            id = "pack_crystal_core",
            name = "Prisma Glacial",
            kind = "BACKPACK_SKIN",
            targetId = "pack_crystal_core",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 1120,
            originalPriceCoins = 1650,
            discountPercent = 32,
            rarity = "ÉPICO",
            swatchHex = "#67E8F9",
            secondaryHex = "#0C4A6E",
            description = "Aglomerado de cristais 3D com núcleo flutuante e halo giratório.",
            previewType = "ITEM",
            previewModelId = "pack_crystal_core",
            isFeatured = true,
            shapeTag = "CRISTAL"
        ),
        ShopItemDef(
            id = "pack_solar_drone",
            name = "Drone Solaris",
            kind = "BACKPACK_SKIN",
            targetId = "pack_solar_drone",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 76,
            originalPriceGems = 120,
            discountPercent = 37,
            rarity = "LENDÁRIO",
            swatchHex = "#F59E0B",
            secondaryHex = "#F1F5F9",
            description = "Mochila-drone aeroespacial branca e dourada com hélices girando.",
            previewType = "ITEM",
            previewModelId = "pack_solar_drone",
            isFeatured = true,
            shapeTag = "DRONE"
        ),

        // === OFERTAS & TOKEN ROYALE (Modelos 3D reais bundled!) ===
        ShopItemDef(
            id = "offer_supply_crate",
            name = "Caixa Suprimento 3D",
            kind = "ITEM",
            targetId = "offer_supply_crate",
            category = ShopCategory.OFERTAS,
            subTab = ShopSubTab.PACOTES,
            priceCoins = 500,
            originalPriceCoins = 1000,
            discountPercent = 50,
            rarity = "ÉPICO",
            swatchHex = "#F59E0B",
            description = "Skin tática de caixa de suprimento (supply_crate.glb).",
            previewType = "ITEM",
            previewModelId = "supply_crate",
            isFeatured = true
        ),
        ShopItemDef(
            id = "skin_gloo_lbr",
            name = "Parede LBR Rara",
            kind = "GLOO_SKIN",
            targetId = "skin_gloo_lbr",
            category = ShopCategory.GELOS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 650,
            originalPriceCoins = 1000,
            discountPercent = 35,
            rarity = "RARO",
            swatchHex = "#38BDF8",
            description = "1ª skin oficial de Gelo com a logotipo alada do Last Stand Battle Royale!",
            previewType = "ITEM",
            previewModelId = "gloo_wall_lbr_rare",
            isFeatured = true
        ),
        ShopItemDef(
            id = "skin_gloo_inferno",
            name = "Parede Dragão Rubro",
            kind = "GLOO_SKIN",
            targetId = "skin_gloo_inferno",
            category = ShopCategory.GELOS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 950,
            originalPriceCoins = 1450,
            discountPercent = 34,
            rarity = "ÉPICO",
            swatchHex = "#EF4444",
            description = "Pedra vulcânica escura com lava incandescente e dragão escarlate.",
            previewType = "ITEM",
            previewModelId = "gloo_wall_inferno_dragon",
            isFeatured = true
        ),
        ShopItemDef(
            id = "skin_gloo_cyber",
            name = "Parede Pulso Cyber",
            kind = "GLOO_SKIN",
            targetId = "skin_gloo_cyber",
            category = ShopCategory.GELOS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 950,
            originalPriceCoins = 1450,
            discountPercent = 34,
            rarity = "ÉPICO",
            swatchHex = "#22D3EE",
            description = "Gelo azul-escuro estilhaçado com fendas neon ciano e lobo cyber.",
            previewType = "ITEM",
            previewModelId = "gloo_wall_cyber_pulse",
            isFeatured = true
        ),
        ShopItemDef(
            id = "skin_gloo_solar",
            name = "Parede Fênix Dourada",
            kind = "GLOO_SKIN",
            targetId = "skin_gloo_solar",
            category = ShopCategory.GELOS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 1450,
            originalPriceCoins = 2100,
            discountPercent = 31,
            rarity = "LENDÁRIO",
            swatchHex = "#FACC15",
            description = "Mármore glacial branco com veios de ouro e a majestosa Fênix Solar.",
            previewType = "ITEM",
            previewModelId = "gloo_wall_solar_phoenix",
            isFeatured = true
        ),
        ShopItemDef(
            id = "skin_gloo_hex_aegis",
            name = "Égide Hexagonal",
            kind = "GLOO_SKIN",
            targetId = "skin_gloo_hex_aegis",
            category = ShopCategory.GELOS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 1280,
            originalPriceCoins = 1900,
            discountPercent = 33,
            rarity = "LENDÁRIO",
            swatchHex = "#22D3EE",
            description = "NOVO FORMATO: Bunker hexagonal blindado com 3 painéis e abas angulares neon.",
            previewType = "ITEM",
            previewModelId = "gloo_wall_hex_aegis",
            isFeatured = true
        ),
        ShopItemDef(
            id = "skin_gloo_crystal_spire",
            name = "Bastião Cristalino",
            kind = "GLOO_SKIN",
            targetId = "skin_gloo_crystal_spire",
            category = ShopCategory.GELOS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 78,
            originalPriceGems = 120,
            discountPercent = 35,
            rarity = "LENDÁRIO",
            swatchHex = "#67E8F9",
            description = "NOVO FORMATO: Fortaleza de pilares de cristal glacial com pontas luminosas.",
            previewType = "ITEM",
            previewModelId = "gloo_wall_crystal_spire",
            isFeatured = true
        ),
        ShopItemDef(
            id = "offer_gloo_ice",
            name = "Gelo Glacial (Padrão)",
            kind = "GLOO_SKIN",
            targetId = "gloo_default",
            category = ShopCategory.GELOS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 0,
            rarity = "PADRÃO",
            swatchHex = "#7DD3FC",
            description = "Parede tática clássica translúcida de gelo (gloo_wall_free_fire.glb).",
            previewType = "ITEM",
            previewModelId = "gloo_wall_free_fire",
            isFeatured = false
        ),
        ShopItemDef(
            id = "token_loot_case",
            name = "Maleta Token Royale",
            kind = "TOKEN",
            targetId = "token_loot_case",
            category = ShopCategory.TOKEN_ROYALE,
            subTab = ShopSubTab.RESGATAR,
            priceCoins = 750,
            originalPriceCoins = 1250,
            discountPercent = 40,
            rarity = "ÉPICO",
            swatchHex = "#A855F7",
            description = "Maleta colecionável do Token Royale (loot_case.glb).",
            previewType = "ITEM",
            previewModelId = "loot_case"
        ),
        ShopItemDef(
            id = "token_medkit_pro",
            name = "Kit Médico Tático 3D",
            kind = "TOKEN",
            targetId = "token_medkit_pro",
            category = ShopCategory.TOKEN_ROYALE,
            subTab = ShopSubTab.RESGATAR,
            priceCoins = 320,
            originalPriceCoins = 520,
            discountPercent = 38,
            rarity = "RARO",
            swatchHex = "#10B981",
            description = "Modelo 3D real do kit de primeiros socorros (medkit_2.glb).",
            previewType = "ITEM",
            previewModelId = "medkit_2"
        ),

        // === ARMAS & SKINS 3D ===
        ShopItemDef(
            id = "skin_default",
            name = "Aço Carbono",
            kind = "SKIN",
            targetId = "skin_default",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 0,
            rarity = "PADRÃO",
            swatchHex = "#475569",
            description = "Acabamento fosco tático de fábrica.",
            previewType = "WEAPON",
            previewWeaponId = "ar_valkyrie"
        ),
        ShopItemDef(
            id = "skin_solar_amber",
            name = "Âmbar Solar",
            kind = "SKIN",
            targetId = "skin_solar_amber",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 600,
            originalPriceCoins = 950,
            discountPercent = 37,
            rarity = "RARO",
            swatchHex = "#F59E0B",
            description = "Pintura metálica dourada com detalhe térmico.",
            previewType = "WEAPON",
            previewWeaponId = "ar_valkyrie",
            isFeatured = true
        ),
        ShopItemDef(
            id = "skin_cyber_cyan",
            name = "Pulso Ciano",
            kind = "SKIN",
            targetId = "skin_cyber_cyan",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 950,
            originalPriceCoins = 1500,
            discountPercent = 37,
            rarity = "ÉPICO",
            swatchHex = "#22D3EE",
            description = "Edição holográfica para K-9 Pulso e todas as armas.",
            previewType = "WEAPON",
            previewWeaponId = "smg_pulse"
        ),
        ShopItemDef(
            id = "skin_crimson_apex",
            name = "Fúria Rubra",
            kind = "SKIN",
            targetId = "skin_crimson_apex",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1400,
            originalPriceCoins = 2200,
            discountPercent = 36,
            rarity = "LENDÁRIO",
            swatchHex = "#EF4444",
            description = "Chassi esportivo vermelho vivo para AWM-X Apex.",
            previewType = "WEAPON",
            previewWeaponId = "sniper_apex",
            isFeatured = true
        ),
        ShopItemDef(
            id = "skin_neon_violet",
            name = "Violeta Neon",
            kind = "SKIN",
            targetId = "skin_neon_violet",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 0,
            priceGems = 55,
            originalPriceGems = 110,
            discountPercent = 50,
            rarity = "ÉPICO",
            swatchHex = "#A855F7",
            description = "Skin neon exclusiva para a pistola VP-15 Víbora e fuzis.",
            previewType = "WEAPON",
            previewWeaponId = "pistol_viper"
        ),
        ShopItemDef(
            id = "skin_arctic_blue",
            name = "Ártico Glacial",
            kind = "SKIN",
            targetId = "skin_arctic_blue",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 640,
            originalPriceCoins = 980,
            discountPercent = 35,
            rarity = "RARO",
            swatchHex = "#38BDF8",
            secondaryHex = "#0C4A6E",
            description = "Camuflagem digital de neve e gelo para todas as armas.",
            previewType = "WEAPON",
            previewWeaponId = "ar_valkyrie"
        ),
        ShopItemDef(
            id = "skin_emerald_ops",
            name = "Esmeralda Tático",
            kind = "SKIN",
            targetId = "skin_emerald_ops",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 740,
            originalPriceCoins = 1120,
            discountPercent = 34,
            rarity = "ÉPICO",
            swatchHex = "#10B981",
            secondaryHex = "#052E16",
            description = "Malha hexagonal verde esmeralda de operações especiais.",
            previewType = "WEAPON",
            previewWeaponId = "dmr_solaris"
        ),
        ShopItemDef(
            id = "skin_royal_gold",
            name = "Ouro Real",
            kind = "SKIN",
            targetId = "skin_royal_gold",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 0,
            priceGems = 85,
            originalPriceGems = 170,
            discountPercent = 50,
            rarity = "LENDÁRIO",
            swatchHex = "#FACC15",
            description = "Acabamento dourado premium compatível com todas as armas.",
            previewType = "WEAPON",
            previewWeaponId = "sg_titan"
        ),
        ShopItemDef(
            id = "skin_plasma_magenta",
            name = "Plasma Magenta",
            kind = "SKIN",
            targetId = "skin_plasma_magenta",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1050,
            originalPriceCoins = 1600,
            discountPercent = 34,
            rarity = "ÉPICO",
            swatchHex = "#EC4899",
            description = "Brilho metálico rosa-plasma de alta energia para qualquer arma.",
            previewType = "WEAPON",
            previewWeaponId = "smg_pulse",
            isFeatured = true
        ),
        ShopItemDef(
            id = "skin_toxic_venom",
            name = "Veneno Tóxico",
            kind = "SKIN",
            targetId = "skin_toxic_venom",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 720,
            originalPriceCoins = 1100,
            discountPercent = 35,
            rarity = "RARO",
            swatchHex = "#84CC16",
            description = "Acabamento ácido verde-limão com detalhe tático brilhante.",
            previewType = "WEAPON",
            previewWeaponId = "ar_valkyrie"
        ),
        ShopItemDef(
            id = "skin_obsidian_gold",
            name = "Obsidiana Imperial",
            kind = "SKIN",
            targetId = "skin_obsidian_gold",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 0,
            priceGems = 92,
            originalPriceGems = 160,
            discountPercent = 42,
            rarity = "LENDÁRIO",
            swatchHex = "#FBBF24",
            description = "Corpo preto obsidiana polido com emissão dourada real.",
            previewType = "WEAPON",
            previewWeaponId = "sniper_apex",
            isFeatured = true
        ),
        ShopItemDef(
            id = "skin_frost_diamond",
            name = "Diamante Glacial",
            kind = "SKIN",
            targetId = "skin_frost_diamond",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1550,
            originalPriceCoins = 2300,
            discountPercent = 33,
            rarity = "LENDÁRIO",
            swatchHex = "#67E8F9",
            description = "Liga cristalina ultra-brilhante inspirada no Bastião de Gelo.",
            previewType = "WEAPON",
            previewWeaponId = "dmr_solaris",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_tactical_rifle_glb",
            name = "Rifle Tático GLB",
            kind = "ITEM",
            targetId = "weapon_tactical_rifle_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1100,
            originalPriceCoins = 1600,
            discountPercent = 31,
            rarity = "ÉPICO",
            swatchHex = "#0EA5E9",
            description = "Fuzil Tático 3D real disponível no loot da Ilha Solaris.",
            previewType = "ITEM",
            previewModelId = "tactical_rifle"
        ),
        ShopItemDef(
            id = "weapon_awm_cube_glb",
            name = "AWM Cube",
            kind = "ITEM",
            targetId = "weapon_awm_cube_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1650,
            originalPriceCoins = 2200,
            discountPercent = 25,
            rarity = "LENDÁRIO",
            swatchHex = "#F59E0B",
            secondaryHex = "#1E293B",
            description = "Sniper AWM Cube 3D com mira telescópica disponível no loot da ilha.",
            previewType = "ITEM",
            previewModelId = "awm_cube",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_p90_cat_glb",
            name = "P90 Cat Attacc",
            kind = "ITEM",
            targetId = "weapon_p90_cat_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1400,
            originalPriceCoins = 1850,
            discountPercent = 24,
            rarity = "ÉPICO",
            swatchHex = "#EC4899",
            secondaryHex = "#2E1065",
            description = "Submetralhadora P90 Cat Attacc 3D com 50 tiros disponível no loot da ilha.",
            previewType = "ITEM",
            previewModelId = "p90_cat_attacc",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_mac10_cat_glb",
            name = "MAC-10 Cat Attacc",
            kind = "ITEM",
            targetId = "weapon_mac10_cat_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1250,
            originalPriceCoins = 1700,
            discountPercent = 26,
            rarity = "ÉPICO",
            swatchHex = "#A855F7",
            secondaryHex = "#1E1B4B",
            description = "MAC-10 Cat Attacc 3D de alta cadência disponível no loot da ilha.",
            previewType = "ITEM",
            previewModelId = "mac10_cat_attacc"
        ),
        ShopItemDef(
            id = "weapon_woodpecker_glb",
            name = "Woodpecker 3D",
            kind = "ITEM",
            targetId = "weapon_woodpecker_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1350,
            originalPriceCoins = 1900,
            discountPercent = 29,
            rarity = "ÉPICO",
            swatchHex = "#F59E0B",
            secondaryHex = "#1E293B",
            description = "Rifle de precisão Woodpecker 3D disponível no loot da Ilha Solaris.",
            previewType = "ITEM",
            previewModelId = "woodpecker",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_m1887_glb",
            name = "M1887 Dois Tiros",
            kind = "ITEM",
            targetId = "weapon_m1887_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1480,
            originalPriceCoins = 2100,
            discountPercent = 30,
            rarity = "LENDÁRIO",
            swatchHex = "#EF4444",
            secondaryHex = "#1E293B",
            description = "Escopeta M1887 3D de alto impacto disponível no loot da Ilha Solaris.",
            previewType = "ITEM",
            previewModelId = "m1887",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_stoner_glb",
            name = "Stoner LMG 3D",
            kind = "ITEM",
            targetId = "weapon_stoner_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1520,
            originalPriceCoins = 2150,
            discountPercent = 29,
            rarity = "ÉPICO",
            swatchHex = "#84CC16",
            secondaryHex = "#1E293B",
            description = "Metralhadora leve Stoner 60 tiros disponível no loot da Ilha Solaris.",
            previewType = "ITEM",
            previewModelId = "stoner_lmg",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_scifi_glb",
            name = "Pulse Sci-Fi 3D",
            kind = "ITEM",
            targetId = "weapon_scifi_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1620,
            originalPriceCoins = 2280,
            discountPercent = 29,
            rarity = "LENDÁRIO",
            swatchHex = "#22D3EE",
            secondaryHex = "#0F172A",
            description = "Fuzil futurista Sci-Fi 3D com inspeção real disponível no loot da ilha.",
            previewType = "ITEM",
            previewModelId = "sci_fi_gun",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_qbz95_glb",
            name = "QBZ-95 3D",
            kind = "ITEM",
            targetId = "weapon_qbz95_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1320,
            originalPriceCoins = 1850,
            discountPercent = 29,
            rarity = "ÉPICO",
            swatchHex = "#34D399",
            secondaryHex = "#0F172A",
            description = "Fuzil bullpup QBZ-95 3D equilibrado e disponível no loot da ilha.",
            previewType = "ITEM",
            previewModelId = "qbz95",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_as3_glb",
            name = "AS-3 3D",
            kind = "ITEM",
            targetId = "weapon_as3_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1280,
            originalPriceCoins = 1800,
            discountPercent = 29,
            rarity = "ÉPICO",
            swatchHex = "#38BDF8",
            secondaryHex = "#0F172A",
            description = "Fuzil tático AS-3 3D com cadência rápida e recuo controlado no loot.",
            previewType = "ITEM",
            previewModelId = "as3",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_ef88_glb",
            name = "EF88 Austeyr 3D",
            kind = "ITEM",
            targetId = "weapon_ef88_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1360,
            originalPriceCoins = 1900,
            discountPercent = 28,
            rarity = "ÉPICO",
            swatchHex = "#10B981",
            secondaryHex = "#0F172A",
            description = "Fuzil bullpup EF88 Austeyr 3D preciso em médias distâncias na Ilha Solaris.",
            previewType = "ITEM",
            previewModelId = "ef88_austeyr",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_fn_arka_glb",
            name = "FN Arka 3D",
            kind = "ITEM",
            targetId = "weapon_fn_arka_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1520,
            originalPriceCoins = 2150,
            discountPercent = 29,
            rarity = "LENDÁRIO",
            swatchHex = "#F59E0B",
            secondaryHex = "#0F172A",
            description = "Fuzil pesado FN Arka 3D de alto impacto disponível no Forte Militar.",
            previewType = "ITEM",
            previewModelId = "fn_arka",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_msmc_glb",
            name = "MSMC 3D",
            kind = "ITEM",
            targetId = "weapon_msmc_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1120,
            originalPriceCoins = 1580,
            discountPercent = 29,
            rarity = "RARO",
            swatchHex = "#22D3EE",
            secondaryHex = "#0F172A",
            description = "Submetralhadora MSMC 3D compacta e veloz para combates de curta distância.",
            previewType = "ITEM",
            previewModelId = "msmc",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_sak21_glb",
            name = "SAK-21 3D",
            kind = "ITEM",
            targetId = "weapon_sak21_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1420,
            originalPriceCoins = 1980,
            discountPercent = 28,
            rarity = "ÉPICO",
            swatchHex = "#A855F7",
            secondaryHex = "#0F172A",
            description = "Fuzil SAK-21 3D versátil com excelente estabilidade e acabamento metálico.",
            previewType = "ITEM",
            previewModelId = "sak21",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_sks_sage_glb",
            name = "SKS Sage 3D",
            kind = "ITEM",
            targetId = "weapon_sks_sage_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1560,
            originalPriceCoins = 2200,
            discountPercent = 29,
            rarity = "LENDÁRIO",
            swatchHex = "#84CC16",
            secondaryHex = "#0F172A",
            description = "Rifle de precisão SKS Sage 3D semiautomático com ótimo alcance na ilha.",
            previewType = "ITEM",
            previewModelId = "sks_sage",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_kar98k_glb",
            name = "Kar98K 3D",
            kind = "ITEM",
            targetId = "weapon_kar98k_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1580,
            originalPriceCoins = 2200,
            discountPercent = 28,
            rarity = "LENDÁRIO",
            swatchHex = "#FBBF24",
            secondaryHex = "#0F172A",
            description = "Sniper clássica Kar98K 3D com mira telescópica e alto dano no loot.",
            previewType = "ITEM",
            previewModelId = "kar98k",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_custom_mk_glb",
            name = "MK-20 Tático 3D",
            kind = "ITEM",
            targetId = "weapon_custom_mk_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1480,
            originalPriceCoins = 2050,
            discountPercent = 28,
            rarity = "ÉPICO",
            swatchHex = "#38BDF8",
            secondaryHex = "#0F172A",
            description = "Fuzil MK-20 Tático 3D real sincronizado do GitHub e disponível no loot.",
            previewType = "ITEM",
            previewModelId = "gun_mk20",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_katana_cobra_glb",
            name = "Katana Cobra 3D",
            kind = "ITEM",
            targetId = "weapon_katana_cobra_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1150,
            originalPriceCoins = 1650,
            discountPercent = 30,
            rarity = "LENDÁRIO",
            swatchHex = "#EF4444",
            secondaryHex = "#1E1B4B",
            description = "Lâmina Katana Cobra 3D real disponível no loot da Ilha Solaris.",
            previewType = "ITEM",
            previewModelId = "katana_cobra",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_m16a4_glb",
            name = "M16A4 3D",
            kind = "ITEM",
            targetId = "weapon_m16a4_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1350,
            originalPriceCoins = 1850,
            discountPercent = 27,
            rarity = "ÉPICO",
            swatchHex = "#38BDF8",
            secondaryHex = "#0F172A",
            description = "Fuzil clássico M16A4 3D de alta precisão sincronizado do GitHub.",
            previewType = "ITEM",
            previewModelId = "m16a4",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_apc308_glb",
            name = "B&T APC-308",
            kind = "ITEM",
            targetId = "weapon_apc308_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1280,
            originalPriceCoins = 1750,
            discountPercent = 27,
            rarity = "ÉPICO",
            swatchHex = "#94A3B8",
            secondaryHex = "#1E293B",
            description = "Submetralhadora tática APC-308 leve e precisa no combate médio.",
            previewType = "ITEM",
            previewModelId = "apc308"
        ),
        ShopItemDef(
            id = "weapon_l118a1_glb",
            name = "L118A1 Sniper",
            kind = "ITEM",
            targetId = "weapon_l118a1_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1650,
            originalPriceCoins = 2300,
            discountPercent = 28,
            rarity = "LENDÁRIO",
            swatchHex = "#22C55E",
            secondaryHex = "#0F172A",
            description = "Rifle de precisão militar L118A1 3D com ótimo dano à distância.",
            previewType = "ITEM",
            previewModelId = "l118a1",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_vhsd_glb",
            name = "VHS-D2 Bullpup",
            kind = "ITEM",
            targetId = "weapon_vhsd_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1420,
            originalPriceCoins = 1950,
            discountPercent = 27,
            rarity = "ÉPICO",
            swatchHex = "#60A5FA",
            secondaryHex = "#0F172A",
            description = "Fuzil bullpup moderno VHS-D2 3D ágil e equilibrado.",
            previewType = "ITEM",
            previewModelId = "vhsd"
        ),
        ShopItemDef(
            id = "weapon_stg940_glb",
            name = "STG-940 3D",
            kind = "ITEM",
            targetId = "weapon_stg940_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1390,
            originalPriceCoins = 1900,
            discountPercent = 27,
            rarity = "RARO",
            swatchHex = "#F59E0B",
            secondaryHex = "#1E293B",
            description = "Fuzil de assalto robusto STG-940 3D com alto impacto.",
            previewType = "ITEM",
            previewModelId = "stg940"
        ),
        ShopItemDef(
            id = "weapon_sks_bullpup_glb",
            name = "SKS Bullpup 3D",
            kind = "ITEM",
            targetId = "weapon_sks_bullpup_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1520,
            originalPriceCoins = 2100,
            discountPercent = 28,
            rarity = "ÉPICO",
            swatchHex = "#10B981",
            secondaryHex = "#052E16",
            description = "DMR compacta SKS Bullpup 3D para rajadas precisas.",
            previewType = "ITEM",
            previewModelId = "sks_bullpup"
        ),
        ShopItemDef(
            id = "weapon_qbz192_glb",
            name = "QBZ-192 3D",
            kind = "ITEM",
            targetId = "weapon_qbz192_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1380,
            originalPriceCoins = 1900,
            discountPercent = 27,
            rarity = "ÉPICO",
            swatchHex = "#22D3EE",
            secondaryHex = "#0F172A",
            description = "Carabina tática QBZ-192 3D com cadência rápida e recuo estável.",
            previewType = "ITEM",
            previewModelId = "qbz192"
        ),
        ShopItemDef(
            id = "weapon_lee_metford_glb",
            name = "Lee-Metford 3D",
            kind = "ITEM",
            targetId = "weapon_lee_metford_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1290,
            originalPriceCoins = 1800,
            discountPercent = 28,
            rarity = "RARO",
            swatchHex = "#D97706",
            secondaryHex = "#292524",
            description = "Rifle de ferrolho clássico Lee-Metford 3D com carregador ampliado.",
            previewType = "ITEM",
            previewModelId = "lee_metford"
        ),
        ShopItemDef(
            id = "weapon_barrett_mrad_glb",
            name = "Barrett MRAD ELR",
            kind = "ITEM",
            targetId = "weapon_barrett_mrad_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1890,
            originalPriceCoins = 2600,
            discountPercent = 27,
            rarity = "LENDÁRIO",
            swatchHex = "#FACC15",
            secondaryHex = "#1E1B4B",
            description = "Sniper extrema Barrett MRAD ELR 3D com poder devastador.",
            previewType = "ITEM",
            previewModelId = "barrett_mrad",
            isFeatured = true
        ),
        ShopItemDef(
            id = "weapon_hera_h6_glb",
            name = "Hera H6 Sniper",
            kind = "ITEM",
            targetId = "weapon_hera_h6_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1580,
            originalPriceCoins = 2150,
            discountPercent = 27,
            rarity = "ÉPICO",
            swatchHex = "#A855F7",
            secondaryHex = "#0F172A",
            description = "Rifle leve Hera H6 3D para disparos rápidos em longa distância.",
            previewType = "ITEM",
            previewModelId = "hera_h6"
        ),
        ShopItemDef(
            id = "weapon_sommer_gr_glb",
            name = "Sommer GR 3D",
            kind = "ITEM",
            targetId = "weapon_sommer_gr_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1620,
            originalPriceCoins = 2250,
            discountPercent = 28,
            rarity = "LENDÁRIO",
            swatchHex = "#FB7185",
            secondaryHex = "#1E293B",
            description = "Rifle de precisão Sommer & Ockenfuss 3D de alta categoria.",
            previewType = "ITEM",
            previewModelId = "sommer_gr"
        ),
        ShopItemDef(
            id = "weapon_ruger_lc_glb",
            name = "Ruger LC Carbine",
            kind = "ITEM",
            targetId = "weapon_ruger_lc_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 1190,
            originalPriceCoins = 1650,
            discountPercent = 28,
            rarity = "RARO",
            swatchHex = "#84CC16",
            secondaryHex = "#0F172A",
            description = "Carabina compacta Ruger LC 3D de recarga veloz.",
            previewType = "ITEM",
            previewModelId = "ruger_lc"
        ),
        ShopItemDef(
            id = "item_frag_grenade_glb",
            name = "Granada MK2 3D",
            kind = "ITEM",
            targetId = "item_frag_grenade_glb",
            category = ShopCategory.ARMAS,
            subTab = ShopSubTab.ARSENAL,
            priceCoins = 680,
            originalPriceCoins = 950,
            discountPercent = 28,
            rarity = "RARO",
            swatchHex = "#F59E0B",
            secondaryHex = "#1E293B",
            description = "Granada MK2 low-poly otimizada usada nas partidas.",
            previewType = "ITEM",
            previewModelId = "frag_grenade"
        ),

        // === VEÍCULOS (Apenas o carro original sem skins: Opala Coupé BR) ===
        ShopItemDef(
            id = "veh_opala_coupe",
            name = "Opala Coupé BR",
            kind = "CAR_SKIN",
            targetId = "car_default",
            category = ShopCategory.VEICULOS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 0,
            rarity = "PADRÃO",
            swatchHex = "#38BDF8",
            secondaryHex = "#0F172A",
            description = "Carro oficial original Chevrolet Opala Coupé 3D estacionado em Ilha Solaris.",
            previewType = "ITEM",
            previewModelId = "opala_coupe",
            shapeTag = "ORIGINAL",
            isFeatured = true
        ),

        // === PETS (Apenas o pet 3D original: Frango Tático) ===
        ShopItemDef(
            id = "pet_chicken_default",
            name = "Frango Tático",
            kind = "PET_SKIN",
            targetId = "pet_chicken_default",
            category = ShopCategory.PETS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 0,
            rarity = "PADRÃO",
            swatchHex = "#F8FAFC",
            secondaryHex = "#F97316",
            description = "Companheiro 3D animado oficial do lobby.",
            previewType = "ITEM",
            previewModelId = "chicken_pet",
            shapeTag = "ORIGINAL",
            isFeatured = true
        )
    )

    fun itemsFor(category: ShopCategory, subTab: ShopSubTab, query: String): List<ShopItemDef> {
        val base = when (category) {
            ShopCategory.DESTAQUES -> shopItems
                .filter { it.isFeatured }
                .sortedByDescending { if (it.kind == "GLOO_SKIN") 1 else 0 }
            else -> shopItems.filter { it.category == category }
        }
        val bySub = when {
            category == ShopCategory.DESTAQUES && subTab == ShopSubTab.ARSENAL ->
                shopItems.filter { it.category == ShopCategory.ARMAS }
            category == ShopCategory.DESTAQUES && subTab == ShopSubTab.PACOTES ->
                shopItems.filter { it.category == ShopCategory.PACOTES || it.category == ShopCategory.OFERTAS }
            category == ShopCategory.DESTAQUES && subTab == ShopSubTab.RESGATAR ->
                shopItems.filter { it.category == ShopCategory.TOKEN_ROYALE }
            else -> base
        }
        val q = query.trim()
        return if (q.isEmpty()) bySub
        else shopItems.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.description.contains(q, ignoreCase = true) ||
                it.rarity.contains(q, ignoreCase = true)
        }
    }

    fun characterById(id: String): CharacterDef =
        characters.firstOrNull { it.id == id } ?: characters.first()

    fun weaponById(id: String): WeaponDef =
        weapons.firstOrNull { it.id == id } ?: weapons.first()

    fun skinHex(skinId: String): String = when (skinId) {
        "skin_solar_amber" -> "#F59E0B"
        "skin_cyber_cyan" -> "#22D3EE"
        "skin_crimson_apex" -> "#EF4444"
        "skin_neon_violet" -> "#A855F7"
        "skin_arctic_blue" -> "#38BDF8"
        "skin_emerald_ops" -> "#10B981"
        "skin_royal_gold" -> "#FACC15"
        "skin_plasma_magenta" -> "#EC4899"
        "skin_toxic_venom" -> "#84CC16"
        "skin_obsidian_gold" -> "#FBBF24"
        "skin_frost_diamond" -> "#67E8F9"
        else -> "#64748B"
    }

    fun skinName(skinId: String): String =
        shopItems.firstOrNull { it.kind == "SKIN" && it.targetId == skinId }?.name ?: "Aço Carbono"
}

data class RankedTierDef(
    val id: String,
    val name: String,
    val minRp: Long,
    val maxRp: Long,
    val subdivisions: Int,
    val accentHex: String,
    val secondaryHex: String,
    val seasonReward: String
)

data class RankedStatus(
    val tier: RankedTierDef,
    val divisionLabel: String,
    val fullTitle: String,
    val currentRp: Long,
    val nextTierRp: Long?,
    val progressFraction: Float
)

object RankedCatalog {
    private val ROMAN_NUMERALS = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII")

    val tiers = listOf(
        RankedTierDef("bronze", "Bronze", 1000L, 1299L, 3, "#CD7F32", "#7C4A1D", "200 Ouro + Emblema Bronze"),
        RankedTierDef("prata", "Prata", 1300L, 1599L, 3, "#CBD5E1", "#64748B", "400 Ouro + Emblema Prata"),
        RankedTierDef("ouro", "Ouro", 1600L, 2099L, 4, "#FACC15", "#B45309", "800 Ouro + Skin Arma Ouro"),
        RankedTierDef("diamante", "Diamante", 2100L, 2849L, 5, "#38BDF8", "#0284C7", "1500 Ouro + 40 Diamantes"),
        RankedTierDef("mestre", "Mestre", 2850L, 3849L, 5, "#EF4444", "#991B1B", "2500 Ouro + 100 Diamantes"),
        RankedTierDef("grao_mestre", "Grão-Mestre", 3850L, Long.MAX_VALUE, 8, "#FACC15", "#DC2626", "Troféu S1 + 250 Diamantes")
    )

    val totalDivisions: Int get() = tiers.sumOf { it.subdivisions }

    fun romanFor(index: Int): String = ROMAN_NUMERALS.getOrElse(index) { "I" }

    fun pointsFor(profile: UserProfile): Long =
        1000L + profile.matchesPlayed * 25L + profile.wins * 120L + profile.eliminations * 18L

    fun statusFor(profile: UserProfile): RankedStatus = statusForPoints(pointsFor(profile))

    fun divisionIndexFor(tier: RankedTierDef, rp: Long): Int {
        val safeRp = rp.coerceAtLeast(tier.minRp)
        return if (tier.maxRp == Long.MAX_VALUE) {
            // Grão-Mestre I..VIII: +250 RP per division
            ((safeRp - tier.minRp) / 250L).toInt().coerceIn(0, tier.subdivisions - 1)
        } else {
            val span = ((tier.maxRp - tier.minRp + 1L) / tier.subdivisions).coerceAtLeast(1L)
            ((safeRp - tier.minRp) / span).toInt().coerceIn(0, tier.subdivisions - 1)
        }
    }

    fun statusForPoints(rp: Long): RankedStatus {
        val safeRp = rp.coerceAtLeast(1000L)
        val idx = tiers.indexOfLast { safeRp >= it.minRp }.coerceAtLeast(0)
        val tier = tiers[idx]
        val nextTier = tiers.getOrNull(idx + 1)
        val divIndex = divisionIndexFor(tier, safeRp)
        val divLabel = romanFor(divIndex)
        val nextTargetRp: Long? = if (nextTier != null) {
            val span = ((tier.maxRp - tier.minRp + 1L) / tier.subdivisions).coerceAtLeast(1L)
            if (divIndex < tier.subdivisions - 1) tier.minRp + (divIndex + 1L) * span else nextTier.minRp
        } else if (divIndex < tier.subdivisions - 1) {
            tier.minRp + (divIndex + 1L) * 250L
        } else {
            null
        }
        val progress = if (nextTargetRp == null) {
            1f
        } else {
            val divStart = if (tier.maxRp == Long.MAX_VALUE) {
                tier.minRp + divIndex * 250L
            } else {
                val span = ((tier.maxRp - tier.minRp + 1L) / tier.subdivisions).coerceAtLeast(1L)
                tier.minRp + divIndex * span
            }
            ((safeRp - divStart).toFloat() / (nextTargetRp - divStart).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
        }
        val fullTitle = "${tier.name} $divLabel"
        return RankedStatus(tier, divLabel, fullTitle, safeRp, nextTargetRp, progress)
    }
}

data class ElitePassReward(
    val title: String,
    val subtitle: String,
    val coins: Long = 0L,
    val gems: Long = 0L,
    val grantItemId: String? = null,
    val rarity: String = "RARO",
    val iconType: String = "COIN" // COIN | GEM | SKIN | ITEM | BUNDLE
)

data class ElitePassTierDef(
    val level: Int,
    val requiredBadges: Int,
    val freeReward: ElitePassReward,
    val eliteReward: ElitePassReward
) {
    val freeClaimKey: String get() = "ep_f_$level"
    val eliteClaimKey: String get() = "ep_e_$level"
}

object ElitePassCatalog {
    const val SEASON_TITLE = "HORIZONTE SOLAR"
    const val SEASON_LABEL = "PASSE DE ELITE • TEMPORADA 1"
    const val UNLOCK_KEY = "elite_pass_s1"
    const val UNLOCK_COST_GEMS = 100

    val tiers = listOf(
        ElitePassTierDef(
            1, 0,
            ElitePassReward("200 Ouro", "Bônus inicial", coins = 200L, rarity = "COMUM", iconType = "COIN"),
            ElitePassReward("35 Diamantes", "Reembolso S1", gems = 35L, rarity = "ÉPICO", iconType = "GEM")
        ),
        ElitePassTierDef(
            2, 10,
            ElitePassReward("250 Ouro", "Suprimento", coins = 250L, rarity = "COMUM", iconType = "COIN"),
            ElitePassReward("Skin Âmbar Solar", "Arma Tática", grantItemId = "skin_solar_amber", rarity = "RARO", iconType = "SKIN")
        ),
        ElitePassTierDef(
            3, 25,
            ElitePassReward("10 Diamantes", "Gema Bônus", gems = 10L, rarity = "RARO", iconType = "GEM"),
            ElitePassReward("500 Ouro", "Cofre Elite", coins = 500L, rarity = "RARO", iconType = "COIN")
        ),
        ElitePassTierDef(
            4, 40,
            ElitePassReward("350 Ouro", "Suprimento", coins = 350L, rarity = "COMUM", iconType = "COIN"),
            ElitePassReward("Mochila Cyber", "Visual 3D", grantItemId = "pack_cyber_jetpack", rarity = "RARO", iconType = "ITEM")
        ),
        ElitePassTierDef(
            5, 60,
            ElitePassReward("15 Diamantes", "Gema Solar", gems = 15L, rarity = "RARO", iconType = "GEM"),
            ElitePassReward("Mochila Samurai", "Visual 3D", grantItemId = "pack_katana_shield", rarity = "ÉPICO", iconType = "ITEM")
        ),
        ElitePassTierDef(
            6, 80,
            ElitePassReward("400 Ouro", "Recompensa", coins = 400L, rarity = "RARO", iconType = "COIN"),
            ElitePassReward("Skin Pulso Ciano", "Holográfica", grantItemId = "skin_cyber_cyan", rarity = "ÉPICO", iconType = "SKIN")
        ),
        ElitePassTierDef(
            7, 100,
            ElitePassReward("20 Diamantes", "Gema Solar", gems = 20L, rarity = "ÉPICO", iconType = "GEM"),
            ElitePassReward("750 Ouro", "Cofre Elite", coins = 750L, rarity = "ÉPICO", iconType = "COIN")
        ),
        ElitePassTierDef(
            8, 125,
            ElitePassReward("500 Ouro", "Recompensa", coins = 500L, rarity = "RARO", iconType = "COIN"),
            ElitePassReward("Parede de Gelo 3D", "Item Tático", grantItemId = "offer_gloo_ice", rarity = "LENDÁRIO", iconType = "ITEM")
        ),
        ElitePassTierDef(
            9, 150,
            ElitePassReward("25 Diamantes", "Gema Bônus", gems = 25L, rarity = "ÉPICO", iconType = "GEM"),
            ElitePassReward("Skin Violeta Neon", "Edição S1", grantItemId = "skin_neon_violet", rarity = "ÉPICO", iconType = "SKIN")
        ),
        ElitePassTierDef(
            10, 180,
            ElitePassReward("650 Ouro", "Pacote Tático", coins = 650L, rarity = "ÉPICO", iconType = "COIN"),
            ElitePassReward("Skin Fúria Rubra", "Rifle Apex", grantItemId = "skin_crimson_apex", rarity = "LENDÁRIO", iconType = "SKIN")
        ),
        ElitePassTierDef(
            11, 210,
            ElitePassReward("30 Diamantes", "Gema Solar", gems = 30L, rarity = "ÉPICO", iconType = "GEM"),
            ElitePassReward("1000 Ouro", "Tesouro S1", coins = 1000L, rarity = "LENDÁRIO", iconType = "COIN")
        ),
        ElitePassTierDef(
            12, 250,
            ElitePassReward("800 Ouro", "Final Grátis", coins = 800L, rarity = "LENDÁRIO", iconType = "COIN"),
            ElitePassReward("Skin Ouro Real", "Coroa S1", grantItemId = "skin_royal_gold", rarity = "LENDÁRIO", iconType = "BUNDLE")
        )
    )

    fun badgesFor(profile: UserProfile): Int =
        (profile.matchesPlayed * 12L + profile.wins * 30L + profile.eliminations * 6L + (profile.level - 1L).coerceAtLeast(0L) * 10L).toInt()

    fun isEliteUnlocked(profile: UserProfile): Boolean = UNLOCK_KEY in profile.ownedSkinIds
}

data class GlooSkinDef(
    val id: String,
    val name: String,
    val rarity: String,
    val accentHex: String,
    val shapeLabel: String = "ARCO",
    val previewModelId: String = "gloo_wall_free_fire"
)

object GlooSkinCatalog {
    val skins = listOf(
        GlooSkinDef("gloo_default", "Gelo Glacial", "PADRÃO", "#7DD3FC", "ARCO", "gloo_wall_free_fire"),
        GlooSkinDef("skin_gloo_lbr", "Parede LBR Rara", "RARO", "#38BDF8", "ARCO", "gloo_wall_lbr_rare"),
        GlooSkinDef("skin_gloo_inferno", "Parede Dragão Rubro", "ÉPICO", "#EF4444", "ARCO", "gloo_wall_inferno_dragon"),
        GlooSkinDef("skin_gloo_cyber", "Parede Pulso Cyber", "ÉPICO", "#22D3EE", "ARCO", "gloo_wall_cyber_pulse"),
        GlooSkinDef("skin_gloo_solar", "Parede Fênix Dourada", "LENDÁRIO", "#FACC15", "ARCO", "gloo_wall_solar_phoenix"),
        GlooSkinDef("skin_gloo_hex_aegis", "Égide Hexagonal", "LENDÁRIO", "#22D3EE", "HEX", "gloo_wall_hex_aegis"),
        GlooSkinDef("skin_gloo_crystal_spire", "Bastião Cristalino", "LENDÁRIO", "#67E8F9", "CRISTAL", "gloo_wall_crystal_spire")
    )

    fun byId(id: String): GlooSkinDef = skins.firstOrNull { it.id == id } ?: skins.first()
}

enum class VaultCategory(val label: String, val shortLabel: String) {
    ROUPAS("Roupas completas", "ROUPAS"),
    CABELO("Cabeças e cabelos", "CABELO"),
    CAMISAS("Camisas", "CAMISAS"),
    CALCAS("Calças", "CALÇAS"),
    SAPATOS("Sapatos", "SAPATOS"),
    MOCHILAS("Mochilas", "MOCHILAS"),
    CAPACETES("Capacetes", "CAPACETES"),
    MASCARAS("Máscaras", "MÁSCARAS"),
    ARMAS("Skins de armas", "ARMAS"),
    PARAQUEDAS("Paraquedas", "PARAQUEDAS"),
    EMOTES("Emotes", "EMOTES"),
    GELOS("Paredes de gelo", "GELOS")
}

data class VaultItemDef(
    val id: String,
    val name: String,
    val category: VaultCategory,
    val rarity: String,
    val swatchHex: String,
    val secondaryHex: String = "#1E293B",
    val description: String = "",
    /** True for default starter items owned by every player immediately. */
    val starterOwned: Boolean = false,
    /** If set, item unlocks when this id is inside profile.ownedSkinIds (or ownedCharacterIds for ROUPAS GLB). */
    val ownerCheckId: String? = null,
    val isCharacterBundle: Boolean = false,
    val targetCharId: String? = null,
    val targetSkinId: String? = null,
    val targetGlooId: String? = null,
    val previewModelId: String? = null,
    val emoteId: String? = null,
    val helmetVisible: Boolean? = null,
    val maskVisible: Boolean? = null,
    val backpackVisible: Boolean? = null,
    val outfitOverrideJson: String? = null,
    val shapeTag: String? = null
)

object VaultCatalog {
    val items = listOf(
        // === 1. ROUPAS COMPLETAS ===
        VaultItemDef("defiers_anthem", "Defier's Anthem", VaultCategory.ROUPAS, "LENDÁRIO", "#A855F7", "#1E1B4B", "Modelo 3D completo com jaqueta urbana neon.", starterOwned = true, isCharacterBundle = true, targetCharId = "defiers_anthem"),
        VaultItemDef("berg_clay", "Berg Clay", VaultCategory.ROUPAS, "LENDÁRIO", "#F59E0B", "#292524", "Personagem Berg Clay 3D articulado.", starterOwned = true, isCharacterBundle = true, targetCharId = "berg_clay"),
        VaultItemDef("berg_masculino", "Berg AnderX", VaultCategory.ROUPAS, "LENDÁRIO", "#22D3EE", "#0F172A", "Versão masculina tática do Berg.", starterOwned = true, isCharacterBundle = true, targetCharId = "berg_masculino"),

        // === 2. CABEÇAS E CABELOS ===
        VaultItemDef("vault_hair_silver", "Prata Tático", VaultCategory.CABELO, "PADRÃO", "#E2E8F0", "#64748B", "Corte espetado prata.", starterOwned = true),
        VaultItemDef("vault_hair_obsidian", "Sombra Negra", VaultCategory.CABELO, "PADRÃO", "#111827", "#334155", "Cabelo preto fosco discreto.", starterOwned = true),
        VaultItemDef("vault_hair_snow", "Gelo Urbano", VaultCategory.CABELO, "RARO", "#F8FAFC", "#38BDF8", "Visual nevado de alto destaque.", starterOwned = true),
        VaultItemDef("vault_hair_crimson", "Chama Rubra", VaultCategory.CABELO, "ÉPICO", "#EF4444", "#7F1D1D", "Fios vermelhos brilhantes de batalha.", starterOwned = true),
        VaultItemDef("vault_hair_magenta", "Pulso Neon", VaultCategory.CABELO, "ÉPICO", "#EC4899", "#500724", "Estilo cibernético magenta.", starterOwned = true),
        VaultItemDef("vault_hair_gold", "Coroa Solar", VaultCategory.CABELO, "LENDÁRIO", "#FACC15", "#713F12", "Cabelo dourado da elite Solaris.", starterOwned = true),

        // === 3. CAMISAS ===
        VaultItemDef("vault_shirt_tactical", "Jaqueta Tática", VaultCategory.CAMISAS, "PADRÃO", "#1E293B", "#22D3EE", "Casaco de combate padrão em grafite.", starterOwned = true),
        VaultItemDef("vault_shirt_desert", "Camisa Solaris", VaultCategory.CAMISAS, "PADRÃO", "#334155", "#FACC15", "Uniforme leve cinza-aço.", starterOwned = true),
        VaultItemDef("vault_shirt_vortex", "Jaqueta Vórtice Azul", VaultCategory.CAMISAS, "ÉPICO", "#2563EB", "#38BDF8", "Jaqueta azul elétrica com linhas neon.", starterOwned = true),
        VaultItemDef("vault_shirt_espectro", "Traje Espectro Branco", VaultCategory.CAMISAS, "ÉPICO", "#E2E8F0", "#EF4444", "Jaqueta branca urbana com acentos rubros.", starterOwned = true),
        VaultItemDef("vault_shirt_horizonte", "Jaqueta Horizonte", VaultCategory.CAMISAS, "LENDÁRIO", "#121214", "#EF4444", "Casaco preto obsidiana com friso vermelho.", starterOwned = true),
        VaultItemDef("vault_shirt_arctic", "Jaqueta Ártica", VaultCategory.CAMISAS, "RARO", "#CBD5E1", "#67E8F9", "Corta-vento glacial branco e ciano.", starterOwned = true),

        // === 4. CALÇAS ===
        VaultItemDef("vault_pants_default", "Calça Operacional", VaultCategory.CALCAS, "PADRÃO", "#111827", "#334155", "Calça tática escura padrão.", starterOwned = true),
        VaultItemDef("vault_pants_navy", "Calça Marinha", VaultCategory.CALCAS, "PADRÃO", "#101D3A", "#38BDF8", "Corte slim azul-marinho reforçado.", starterOwned = true),
        VaultItemDef("vault_pants_cargo", "Calça Cargo Sombria", VaultCategory.CALCAS, "RARO", "#475569", "#FACC15", "Bolsos reforçados com costura amarela.", starterOwned = true),
        VaultItemDef("vault_pants_crimson", "Calça Fantasma", VaultCategory.CALCAS, "ÉPICO", "#1C1917", "#EF4444", "Calça de assalto preta com frisos vermelhos.", starterOwned = true),
        VaultItemDef("vault_pants_arctic", "Calça Glacial", VaultCategory.CALCAS, "RARO", "#334155", "#67E8F9", "Isolamento térmico branco-azulado.", starterOwned = true),

        // === 5. SAPATOS ===
        VaultItemDef("vault_shoes_default", "Botas Táticas", VaultCategory.SAPATOS, "PADRÃO", "#334155", "#F8FAFC", "Botas reforçadas padrão.", starterOwned = true),
        VaultItemDef("vault_shoes_stealth", "Coturno Preto", VaultCategory.SAPATOS, "PADRÃO", "#111827", "#22D3EE", "Sola aderente escura para corrida.", starterOwned = true),
        VaultItemDef("vault_shoes_solar", "Tênis Runner Solar", VaultCategory.SAPATOS, "RARO", "#FACC15", "#111827", "Tênis esportivo preto e amarelo neon.", starterOwned = true),
        VaultItemDef("vault_shoes_horizonte", "Tênis Horizonte", VaultCategory.SAPATOS, "LENDÁRIO", "#DC2626", "#F8FAFC", "Cano alto vermelho e branco.", starterOwned = true),
        VaultItemDef("vault_shoes_magenta", "Tênis Cibernético", VaultCategory.SAPATOS, "ÉPICO", "#EC4899", "#0F172A", "Calçado leve com sola neon.", starterOwned = true),

        // === 6. MOCHILAS ===
        VaultItemDef("vault_pack_default", "Mochila Militar", VaultCategory.MOCHILAS, "PADRÃO", "#84CC16", "#334155", "Mochila 3D real ajustada à coluna.", starterOwned = true, backpackVisible = true, shapeTag = "TÁTICA"),
        VaultItemDef("vault_pack_none", "Sem Mochila", VaultCategory.MOCHILAS, "PADRÃO", "#475569", "#0F172A", "Oculta a mochila no personagem.", starterOwned = true, backpackVisible = false, shapeTag = "OCULTA"),
        VaultItemDef("pack_electrify_bunny", "Mochila Bunny Elétrica", VaultCategory.MOCHILAS, "LENDÁRIO", "#22D3EE", "#EC4899", "Mochila 3D real Electrify Bunny ajustada a todos os personagens.", ownerCheckId = "pack_electrify_bunny", backpackVisible = true, shapeTag = "3D GLB"),
        VaultItemDef("pack_cyber_jetpack", "Propulsor Cyber", VaultCategory.MOCHILAS, "ÉPICO", "#22D3EE", "#0F172A", "Turbinas duplas 3D estilo Jetpack com chamas neon.", ownerCheckId = "pack_cyber_jetpack", backpackVisible = true, shapeTag = "JETPACK"),
        VaultItemDef("pack_dragon_wings", "Asas do Dragão", VaultCategory.MOCHILAS, "LENDÁRIO", "#EF4444", "#18121E", "Asas 3D articuladas com veios de brasa.", ownerCheckId = "pack_dragon_wings", backpackVisible = true, shapeTag = "ASAS"),
        VaultItemDef("pack_shadow_dragon", "Dragão Sombrio", VaultCategory.MOCHILAS, "LENDÁRIO", "#272A2E", "#FACC15", "Dragão negro blindado com asas abertas, chifres e olhos dourados.", ownerCheckId = "pack_shadow_dragon", backpackVisible = true, shapeTag = "DRAGÃO"),
        VaultItemDef("pack_pink_bunny", "Coelhinha Retalho", VaultCategory.MOCHILAS, "LENDÁRIO", "#FF52C8", "#EF233C", "Coelhinha rosa costurada com orelha dobrada, coração e laço vermelho.", ownerCheckId = "pack_pink_bunny", backpackVisible = true, shapeTag = "COELHA"),
        VaultItemDef("pack_katana_shield", "Escudo & Katanas", VaultCategory.MOCHILAS, "LENDÁRIO", "#FACC15", "#B91C1C", "Escudo hexagonal com duas katanas cruzadas.", ownerCheckId = "pack_katana_shield", backpackVisible = true, shapeTag = "SAMURAI"),
        VaultItemDef("pack_crystal_core", "Prisma Glacial", VaultCategory.MOCHILAS, "ÉPICO", "#67E8F9", "#0C4A6E", "Cristais 3D radiando ao redor de núcleo flutuante.", ownerCheckId = "pack_crystal_core", backpackVisible = true, shapeTag = "CRISTAL"),
        VaultItemDef("pack_solar_drone", "Drone Solaris", VaultCategory.MOCHILAS, "LENDÁRIO", "#F59E0B", "#F1F5F9", "Drone quad-rotor branco e ouro com hélices girando.", ownerCheckId = "pack_solar_drone", backpackVisible = true, shapeTag = "DRONE"),
        VaultItemDef("vault_pack_cyber", "Mochila Aura Ciano", VaultCategory.MOCHILAS, "ÉPICO", "#22D3EE", "#083344", "Mochila militar com aura holográfica ciano.", ownerCheckId = "item_mochila_militar", backpackVisible = true, shapeTag = "AURA"),
        VaultItemDef("vault_pack_gold", "Mochila Elite Ouro", VaultCategory.MOCHILAS, "LENDÁRIO", "#FACC15", "#451A03", "Aura dourada exclusiva da elite.", starterOwned = true, backpackVisible = true, shapeTag = "OURO"),

        // === 7. CAPACETES ===
        VaultItemDef("vault_helmet_none", "Sem Capacete", VaultCategory.CAPACETES, "PADRÃO", "#475569", "#0F172A", "Deixa o cabelo totalmente visível.", starterOwned = true, helmetVisible = false),
        VaultItemDef("vault_helmet_tactical", "Capacete Tático Nv.1", VaultCategory.CAPACETES, "PADRÃO", "#1E293B", "#22D3EE", "Proteção leve em grafite e ciano.", starterOwned = true, helmetVisible = true),
        VaultItemDef("vault_helmet_solar", "Capacete Solaris", VaultCategory.CAPACETES, "LENDÁRIO", "#101D3A", "#FACC15", "Capacete blindado dourado de comando.", starterOwned = true, helmetVisible = true),
        VaultItemDef("vault_helmet_ninja", "Capacete Cibernético", VaultCategory.CAPACETES, "ÉPICO", "#0F0F1A", "#EC4899", "Crista neon magenta de alto contraste.", starterOwned = true, helmetVisible = true),
        VaultItemDef("vault_helmet_arctic", "Capacete Lobo Ártico", VaultCategory.CAPACETES, "RARO", "#E2E8F0", "#67E8F9", "Blindagem térmica glacial.", starterOwned = true, helmetVisible = true),

        // === 8. MÁSCARAS ===
        VaultItemDef("vault_mask_default", "Máscara Tática", VaultCategory.MASCARAS, "PADRÃO", "#111827", "#38BDF8", "Respirador tático padrão.", starterOwned = true, maskVisible = true),
        VaultItemDef("vault_mask_none", "Sem Máscara", VaultCategory.MASCARAS, "PADRÃO", "#64748B", "#0F172A", "Mostra o rosto completo do operador.", starterOwned = true, maskVisible = false),
        VaultItemDef("vault_mask_rubra", "Bandana Rubra", VaultCategory.MASCARAS, "RARO", "#DC2626", "#7F1D1D", "Bandana vermelha escura de combate.", starterOwned = true, maskVisible = true),
        VaultItemDef("vault_mask_white", "Máscara Espectro", VaultCategory.MASCARAS, "ÉPICO", "#E2E8F0", "#EF4444", "Máscara clara de operações especiais.", starterOwned = true, maskVisible = true),
        VaultItemDef("vault_mask_ninja", "Máscara Magenta", VaultCategory.MASCARAS, "ÉPICO", "#EC4899", "#0F0F1A", "Vedação tática do Ninja Cibernético.", starterOwned = true, maskVisible = true),

        // === 9. SKINS DE ARMAS ===
        VaultItemDef("vault_wskin_default", "Aço Carbono", VaultCategory.ARMAS, "PADRÃO", "#475569", "#1E293B", "Acabamento fosco de fábrica.", starterOwned = true, targetSkinId = "skin_default"),
        VaultItemDef("vault_wskin_amber", "Âmbar Solar", VaultCategory.ARMAS, "RARO", "#F59E0B", "#78350F", "Pintura dourada térmica.", ownerCheckId = "skin_solar_amber", targetSkinId = "skin_solar_amber"),
        VaultItemDef("vault_wskin_cyan", "Pulso Ciano", VaultCategory.ARMAS, "ÉPICO", "#22D3EE", "#083344", "Brilho holográfico ciano.", ownerCheckId = "skin_cyber_cyan", targetSkinId = "skin_cyber_cyan"),
        VaultItemDef("vault_wskin_crimson", "Fúria Rubra", VaultCategory.ARMAS, "LENDÁRIO", "#EF4444", "#450A0A", "Chassi vermelho esportivo.", ownerCheckId = "skin_crimson_apex", targetSkinId = "skin_crimson_apex"),
        VaultItemDef("vault_wskin_violet", "Violeta Neon", VaultCategory.ARMAS, "ÉPICO", "#A855F7", "#2E1065", "Neon roxo vibrante.", ownerCheckId = "skin_neon_violet", targetSkinId = "skin_neon_violet"),
        VaultItemDef("vault_wskin_arctic", "Ártico Glacial", VaultCategory.ARMAS, "RARO", "#38BDF8", "#0C4A6E", "Camuflagem digital de neve e gelo.", ownerCheckId = "skin_arctic_blue", targetSkinId = "skin_arctic_blue"),
        VaultItemDef("vault_wskin_emerald", "Esmeralda Tático", VaultCategory.ARMAS, "ÉPICO", "#10B981", "#052E16", "Malha hexagonal verde esmeralda.", ownerCheckId = "skin_emerald_ops", targetSkinId = "skin_emerald_ops"),
        VaultItemDef("vault_wskin_gold", "Ouro Real", VaultCategory.ARMAS, "LENDÁRIO", "#FACC15", "#713F12", "Revestimento dourado real.", ownerCheckId = "skin_royal_gold", targetSkinId = "skin_royal_gold"),
        VaultItemDef("vault_wskin_magenta", "Plasma Magenta", VaultCategory.ARMAS, "ÉPICO", "#EC4899", "#500724", "Energia metálica rosa-plasma.", ownerCheckId = "skin_plasma_magenta", targetSkinId = "skin_plasma_magenta"),
        VaultItemDef("vault_wskin_venom", "Veneno Tóxico", VaultCategory.ARMAS, "RARO", "#84CC16", "#1A2E05", "Acabamento verde ácido.", ownerCheckId = "skin_toxic_venom", targetSkinId = "skin_toxic_venom"),
        VaultItemDef("vault_wskin_obsidian", "Obsidiana Imperial", VaultCategory.ARMAS, "LENDÁRIO", "#FBBF24", "#18181B", "Corpo preto polido com emissão ouro.", ownerCheckId = "skin_obsidian_gold", targetSkinId = "skin_obsidian_gold"),
        VaultItemDef("vault_wskin_frost", "Diamante Glacial", VaultCategory.ARMAS, "LENDÁRIO", "#67E8F9", "#0C4A6E", "Acabamento cristalino brilhante.", ownerCheckId = "skin_frost_diamond", targetSkinId = "skin_frost_diamond"),

        // === 10. PARAQUEDAS ===
        VaultItemDef("vault_chute_default", "Solaris Padrão", VaultCategory.PARAQUEDAS, "PADRÃO", "#22D3EE", "#FACC15", "Paraquedas oficial da Ilha Solaris.", starterOwned = true),
        VaultItemDef("vault_chute_amber", "Asa Dourada", VaultCategory.PARAQUEDAS, "PADRÃO", "#F59E0B", "#0F172A", "Cúpula dourada de alta visibilidade.", starterOwned = true),
        VaultItemDef("vault_chute_inferno", "Queda Vulcânica", VaultCategory.PARAQUEDAS, "ÉPICO", "#EF4444", "#FACC15", "Inspirado na Parede Dragão Rubro.", ownerCheckId = "skin_gloo_inferno"),
        VaultItemDef("vault_chute_cyber", "Queda Cyber", VaultCategory.PARAQUEDAS, "ÉPICO", "#06B6D4", "#A855F7", "Desenho futurista neon.", ownerCheckId = "skin_gloo_cyber"),
        VaultItemDef("vault_chute_phoenix", "Fênix Imperial", VaultCategory.PARAQUEDAS, "LENDÁRIO", "#FACC15", "#F97316", "Paraquedas lendário da Fênix Solar.", ownerCheckId = "skin_gloo_solar"),
        VaultItemDef("vault_chute_simple", "Tático Simples 3D", VaultCategory.PARAQUEDAS, "RARO", "#E2E8F0", "#38BDF8", "Paraquedas 3D leve sincronizado do GitHub.", starterOwned = true, shapeTag = "3D GLB"),

        // === 11. EMOTES UNIVERSAIS (apenas as animações reais dos arquivos GLB, sem efeitos inventados!) ===
        VaultItemDef("emote_aura", "Aura Suprema", VaultCategory.EMOTES, "LENDÁRIO", "#22D3EE", "#083344", "Animação oficial Aura (GLB) aplicada no personagem equipado.", starterOwned = true, emoteId = "emote_aura", shapeTag = "GLB REAL"),
        VaultItemDef("emote_boss_energy", "Energia do Chefe", VaultCategory.EMOTES, "LENDÁRIO", "#F59E0B", "#451A03", "Animação oficial Boss Energy (GLB) aplicada no personagem equipado.", starterOwned = true, emoteId = "emote_boss_energy", shapeTag = "GLB REAL"),
        VaultItemDef("emote_funk_carnival", "Funk Carnaval", VaultCategory.EMOTES, "ÉPICO", "#FACC15", "#500724", "Animação oficial Funk Carnaval (GLB) aplicada no personagem equipado.", starterOwned = true, emoteId = "emote_funk_carnival", shapeTag = "GLB REAL"),
        VaultItemDef("emote_panther_move", "Passo Pantera", VaultCategory.EMOTES, "LENDÁRIO", "#A855F7", "#2E1065", "Animação oficial Panther Move (GLB) aplicada no personagem equipado.", starterOwned = true, emoteId = "emote_panther_move", shapeTag = "GLB REAL"),
        VaultItemDef("emote_chicken", "Dança da Galinha", VaultCategory.EMOTES, "ÉPICO", "#FACC15", "#713F12", "Animação oficial Acts Like a Chicken (GLB) aplicada no personagem equipado.", starterOwned = true, emoteId = "emote_chicken", shapeTag = "GLB REAL"),
        VaultItemDef("emote_clap", "Bater Palmas", VaultCategory.EMOTES, "RARO", "#38BDF8", "#0C4A6E", "Animação oficial Claps the Hands (GLB) aplicada no personagem equipado.", starterOwned = true, emoteId = "emote_clap", shapeTag = "GLB REAL"),
        VaultItemDef("emote_laugh", "Gargalhada", VaultCategory.EMOTES, "ÉPICO", "#FB923C", "#7C2D12", "Animação oficial Laughs Out Loud (GLB) aplicada no personagem equipado.", starterOwned = true, emoteId = "emote_laugh", shapeTag = "GLB REAL"),

        // === 12. PAREDES DE GELO ===
        VaultItemDef("vault_gloo_default", "Gelo Glacial", VaultCategory.GELOS, "PADRÃO", "#7DD3FC", "#0EA5E9", "Barreira clássica em arco (Padrão).", starterOwned = true, targetGlooId = "gloo_default", previewModelId = "gloo_wall_free_fire"),
        VaultItemDef("vault_gloo_lbr", "Parede LBR Rara", VaultCategory.GELOS, "RARO", "#38BDF8", "#FACC15", "1ª skin oficial com logo alada LBR.", ownerCheckId = "skin_gloo_lbr", targetGlooId = "skin_gloo_lbr", previewModelId = "gloo_wall_lbr_rare"),
        VaultItemDef("vault_gloo_inferno", "Parede Dragão Rubro", VaultCategory.GELOS, "ÉPICO", "#EF4444", "#7F1D1D", "Lava vulcânica e dragão escarlate.", ownerCheckId = "skin_gloo_inferno", targetGlooId = "skin_gloo_inferno", previewModelId = "gloo_wall_inferno_dragon"),
        VaultItemDef("vault_gloo_cyber", "Parede Pulso Cyber", VaultCategory.GELOS, "ÉPICO", "#22D3EE", "#083344", "Gelo neon ciano com lobo cibernético.", ownerCheckId = "skin_gloo_cyber", targetGlooId = "skin_gloo_cyber", previewModelId = "gloo_wall_cyber_pulse"),
        VaultItemDef("vault_gloo_solar", "Parede Fênix Dourada", VaultCategory.GELOS, "LENDÁRIO", "#FACC15", "#713F12", "Mármore branco e ouro com a Fênix.", ownerCheckId = "skin_gloo_solar", targetGlooId = "skin_gloo_solar", previewModelId = "gloo_wall_solar_phoenix"),
        VaultItemDef("vault_gloo_hex_aegis", "Égide Hexagonal", VaultCategory.GELOS, "LENDÁRIO", "#22D3EE", "#0F172A", "NOVO FORMATO: Bunker hexagonal com abas angulares.", ownerCheckId = "skin_gloo_hex_aegis", targetGlooId = "skin_gloo_hex_aegis", previewModelId = "gloo_wall_hex_aegis"),
        VaultItemDef("vault_gloo_crystal_spire", "Bastião Cristalino", VaultCategory.GELOS, "LENDÁRIO", "#67E8F9", "#3B0764", "NOVO FORMATO: Fortaleza de pilares de cristal.", ownerCheckId = "skin_gloo_crystal_spire", targetGlooId = "skin_gloo_crystal_spire", previewModelId = "gloo_wall_crystal_spire")
    )

    fun itemsFor(category: VaultCategory): List<VaultItemDef> = items.filter { it.category == category }

    fun byId(id: String): VaultItemDef? = items.firstOrNull { it.id == id }

    fun isOwned(item: VaultItemDef, profile: UserProfile): Boolean {
        if (item.starterOwned) return true
        val check = item.ownerCheckId ?: return false
        return if (item.isCharacterBundle) {
            check in profile.ownedCharacterIds
        } else {
            check in profile.ownedSkinIds || check in profile.ownedCharacterIds
        }
    }

    private fun hexToInt(hex: String, fallback: Int): Int = try {
        android.graphics.Color.parseColor(hex) and 0xFFFFFF
    } catch (_: Exception) {
        fallback
    }

    /** Combines all equipped Vault loadout slots (plus optional live preview override) into a Three.js fashionStyle JSON object. */
    fun buildFashionStyleJson(
        loadout: VaultLoadout,
        overrideItem: VaultItemDef? = null
    ): org.json.JSONObject {
        val hair = (if (overrideItem?.category == VaultCategory.CABELO) overrideItem else byId(loadout.hairId))
        val shirt = (if (overrideItem?.category == VaultCategory.CAMISAS) overrideItem else byId(loadout.shirtId))
        val pants = (if (overrideItem?.category == VaultCategory.CALCAS) overrideItem else byId(loadout.pantsId))
        val shoes = (if (overrideItem?.category == VaultCategory.SAPATOS) overrideItem else byId(loadout.shoesId))
        val pack = (if (overrideItem?.category == VaultCategory.MOCHILAS) overrideItem else byId(loadout.backpackId))
        val helmet = (if (overrideItem?.category == VaultCategory.CAPACETES) overrideItem else byId(loadout.helmetId))
        val mask = (if (overrideItem?.category == VaultCategory.MASCARAS) overrideItem else byId(loadout.maskId))
        val chute = (if (overrideItem?.category == VaultCategory.PARAQUEDAS) overrideItem else byId(loadout.parachuteId))

        return org.json.JSONObject().apply {
            hair?.let { put("hairHex", hexToInt(it.swatchHex, 0xE2E8F0)) }
            shirt?.let {
                put("hoodieHex", hexToInt(it.swatchHex, 0x1E293B))
                put("accentHex", hexToInt(it.secondaryHex, 0x22D3EE))
                put("visorHex", hexToInt(it.secondaryHex, 0x22D3EE))
            }
            pants?.let { put("pantsHex", hexToInt(it.swatchHex, 0x111827)) }
            shoes?.let {
                put("shoeHex", hexToInt(it.swatchHex, 0x334155))
                put("shoeAccentHex", hexToInt(it.secondaryHex, 0xF8FAFC))
            }
            pack?.let {
                put("backpackId", it.id)
                put("backpackVisible", it.backpackVisible ?: true)
                when (it.id) {
                    "vault_pack_cyber" -> put("backpackAuraHex", 0x22D3EE)
                    "vault_pack_gold" -> put("backpackAuraHex", 0xFACC15)
                    else -> put("backpackAuraHex", org.json.JSONObject.NULL)
                }
            }
            helmet?.let {
                val vis = it.helmetVisible ?: false
                put("helmetVisible", vis)
                if (vis) {
                    put("helmetHex", hexToInt(it.swatchHex, 0x1E293B))
                    put("helmetAccentHex", hexToInt(it.secondaryHex, 0x22D3EE))
                }
            }
            mask?.let {
                val vis = it.maskVisible ?: true
                put("maskVisible", vis)
                if (vis) put("maskHex", hexToInt(it.swatchHex, 0x111827))
            }
            chute?.let {
                put("chuteId", it.id)
                put("chuteHex", hexToInt(it.swatchHex, 0x22D3EE))
                put("chuteAccentHex", hexToInt(it.secondaryHex, 0xFACC15))
            }
        }
    }
}
