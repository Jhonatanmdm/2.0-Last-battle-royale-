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
        shortDesc = "Todos contra todos • Online",
        maxPlayers = 8,
        teamSize = 1,
        mapName = "Ilha Solaris"
    ),
    DUO(
        id = "DUO",
        label = "DUPLA TÁTICA",
        shortDesc = "2 jogadores por equipe • Online",
        maxPlayers = 8,
        teamSize = 2,
        mapName = "Ilha Solaris"
    ),
    SQUAD(
        id = "SQUAD",
        label = "ESQUADRÃO 4X4",
        shortDesc = "Equipes táticas • Online",
        maxPlayers = 8,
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
        "j.b_chimpanski.glb (substituído pelo Chisel Dream 3D)",
        "veiculo_jeep.glb / veiculo_moto.glb (Veículos 3D)",
        "pet_panda.glb / pet_aguia.glb (Pets 3D)",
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
            id = "bonebruiser",
            name = "BONEBRUISER SCORCH",
            role = "Guardião Infernal • 3D GLB",
            perk = "Bundle oficial 3D com armadura em chamas",
            primaryHex = "#2B1414",
            accentHex = "#F97316",
            armorHex = "#451A1A",
            priceCoins = 0,
            rarity = "LENDÁRIO"
        ),
        CharacterDef(
            id = "chisel_dream",
            name = "CHISEL DREAM ALFA",
            role = "Campeão S41 • 3D GLB",
            perk = "Personagem Alfa separado do pacote Chisel Dream",
            primaryHex = "#18243D",
            accentHex = "#FACC15",
            armorHex = "#2E4062",
            priceCoins = 0,
            rarity = "LENDÁRIO"
        ),
        CharacterDef(
            id = "chisel_dream_beta",
            name = "CHISEL DREAM BETA",
            role = "Guardião S41 • 3D GLB",
            perk = "Personagem Beta separado do pacote Chisel Dream",
            primaryHex = "#172554",
            accentHex = "#38BDF8",
            armorHex = "#1E3A8A",
            priceCoins = 0,
            rarity = "LENDÁRIO"
        ),
        CharacterDef(
            id = "kaelen",
            name = "KAELEN",
            role = "Assalto Tático • Customizável",
            perk = "+10% velocidade ao recarregar • Visual dinâmico",
            primaryHex = "#1E293B",
            accentHex = "#22D3EE",
            armorHex = "#334155",
            priceCoins = 0,
            rarity = "ÉPICO"
        )
    )

    val weapons = listOf(
        WeaponDef("ar_valkyrie", "VX-47 VALKYRIE", "Fuzil de Assalto", 24, 112, 30, 1500, 195, 0.017),
        WeaponDef("smg_pulse", "K-9 PULSO", "Submetralhadora", 17, 76, 36, 1250, 140, 0.029),
        WeaponDef("dmr_solaris", "S-12 SOLARIS", "Rifle de Precisão", 46, 410, 12, 1750, 230, 0.004),
        WeaponDef("sniper_apex", "AWM-X APEX", "Sniper", 92, 920, 5, 2150, 290, 0.001),
        WeaponDef("sg_titan", "T-8 TITÃ", "Escopeta", 64, 650, 8, 1950, 48, 0.068),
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
            id = "bundle_bonebruiser",
            name = "Bonebruiser Scorch",
            kind = "CHARACTER",
            targetId = "bonebruiser",
            category = ShopCategory.PACOTES,
            subTab = ShopSubTab.PACOTES,
            priceCoins = 0,
            priceGems = 0,
            rarity = "LENDÁRIO",
            swatchHex = "#F97316",
            description = "Armadura vulcânica 3D oficial pronta para a Ilha Solaris.",
            previewType = "CHARACTER",
            previewModelId = "bonebruiser",
            isFeatured = true
        ),
        ShopItemDef(
            id = "bundle_chisel",
            name = "Chisel Dream Alfa",
            kind = "CHARACTER",
            targetId = "chisel_dream",
            category = ShopCategory.PACOTES,
            subTab = ShopSubTab.PACOTES,
            priceCoins = 0,
            priceGems = 0,
            rarity = "LENDÁRIO",
            swatchHex = "#FACC15",
            description = "Modelo 3D Alfa separado em tamanho real no lobby.",
            previewType = "CHARACTER",
            previewModelId = "chisel_dream",
            isFeatured = true
        ),
        ShopItemDef(
            id = "bundle_chisel_beta",
            name = "Chisel Dream Beta",
            kind = "CHARACTER",
            targetId = "chisel_dream_beta",
            category = ShopCategory.PACOTES,
            subTab = ShopSubTab.PACOTES,
            priceCoins = 0,
            priceGems = 0,
            rarity = "LENDÁRIO",
            swatchHex = "#38BDF8",
            description = "Modelo 3D Beta separado em tamanho real no lobby.",
            previewType = "CHARACTER",
            previewModelId = "chisel_dream_beta",
            isFeatured = true
        ),
        // === MODA (Visualização em tempo real no personagem Kaelen) ===
        ShopItemDef(
            id = "fashion_horizonte",
            name = "Conjunto Horizonte",
            kind = "FASHION",
            targetId = "fashion_horizonte",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 75,
            originalPriceGems = 150,
            discountPercent = 50,
            rarity = "LENDÁRIO",
            swatchHex = "#EF4444",
            description = "Jaqueta preta com vermelho neon, calça tática e máscara facial no Kaelen.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":1184276,"pantsHex":921104,"accentHex":15680580,"hairHex":1118481,"visorHex":15680580,"shoeHex":14431557,"shoeAccentHex":16185078,"maskVisible":true,"maskHex":987154,"backpackVisible":true}""",
            isFeatured = true
        ),
        ShopItemDef(
            id = "fashion_vortice_azul",
            name = "Jaqueta Vórtice Azul",
            kind = "FASHION",
            targetId = "fashion_vortice_azul",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 900,
            originalPriceCoins = 1500,
            discountPercent = 40,
            rarity = "ÉPICO",
            swatchHex = "#2563EB",
            description = "Conjunto azul elétrico com detalhes cibernéticos brancos.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":1918666,"pantsHex":1056058,"accentHex":3718648,"hairHex":2565933,"visorHex":3718648,"shoeHex":2451179,"shoeAccentHex":15922425,"maskVisible":true,"maskHex":1522026,"backpackVisible":true}""",
            isFeatured = true
        ),
        ShopItemDef(
            id = "fashion_espectro_branco",
            name = "Traje Espectro Alpha",
            kind = "FASHION",
            targetId = "fashion_espectro_branco",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 1200,
            originalPriceCoins = 2000,
            discountPercent = 40,
            rarity = "ÉPICO",
            swatchHex = "#E2E8F0",
            description = "Estilo urbano branco gelo com traços carmesim.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":14869221,"pantsHex":2501170,"accentHex":14431557,"hairHex":14869221,"visorHex":15680580,"shoeHex":15132390,"shoeAccentHex":14431557,"maskVisible":true,"maskHex":13487565,"backpackVisible":true}"""
        ),
        ShopItemDef(
            id = "fashion_cabelo_neve",
            name = "Cabelo Gelo Urbano",
            kind = "FASHION",
            targetId = "fashion_cabelo_neve",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 450,
            originalPriceCoins = 750,
            discountPercent = 40,
            rarity = "RARO",
            swatchHex = "#F8FAFC",
            description = "Visual aplicado em tempo real no cabelo do Kaelen.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":1976123,"pantsHex":1056058,"accentHex":2282478,"hairHex":15922425,"visorHex":2282478,"shoeHex":15922425,"shoeAccentHex":2282478,"maskVisible":false,"backpackVisible":true}"""
        ),
        ShopItemDef(
            id = "fashion_mascara_rubra",
            name = "Máscara Bandana Rubra",
            kind = "FASHION",
            targetId = "fashion_mascara_rubra",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 380,
            originalPriceCoins = 640,
            discountPercent = 40,
            rarity = "RARO",
            swatchHex = "#DC2626",
            description = "Aplica bandana tática escura com detalhe vermelho no rosto.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":1976123,"pantsHex":1056058,"accentHex":14431557,"hairHex":1118481,"visorHex":14431557,"shoeHex":1976123,"shoeAccentHex":14431557,"maskVisible":true,"maskHex":9961472,"backpackVisible":true}"""
        ),
        ShopItemDef(
            id = "fashion_calca_cargo",
            name = "Calça Cargo Sombria",
            kind = "FASHION",
            targetId = "fashion_calca_cargo",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 520,
            originalPriceCoins = 860,
            discountPercent = 40,
            rarity = "RARO",
            swatchHex = "#475569",
            description = "Calça tática reforçada com costura amarela neon.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":1976123,"pantsHex":1184274,"accentHex":16436245,"hairHex":1118481,"visorHex":16436245,"shoeHex":16436245,"shoeAccentHex":1118481,"maskVisible":false,"backpackVisible":true}"""
        ),
        ShopItemDef(
            id = "fashion_tenis_solar",
            name = "Tênis Runner Solar",
            kind = "FASHION",
            targetId = "fashion_tenis_solar",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 420,
            originalPriceCoins = 700,
            discountPercent = 40,
            rarity = "RARO",
            swatchHex = "#FACC15",
            description = "Calçado esportivo em alto contraste preto e amarelo.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":1976123,"pantsHex":1056058,"accentHex":16436245,"hairHex":1118481,"visorHex":16436245,"shoeHex":16436245,"shoeAccentHex":1184274,"maskVisible":false,"backpackVisible":true}"""
        ),
        ShopItemDef(
            id = "fashion_cyber_ninja",
            name = "Ninja Cibernético",
            kind = "FASHION",
            targetId = "fashion_cyber_ninja",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 1150,
            originalPriceCoins = 1750,
            discountPercent = 34,
            rarity = "ÉPICO",
            swatchHex = "#EC4899",
            description = "Armadura furtiva escura com detalhes magenta neon, capacete e máscara.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":986906,"pantsHex":723728,"accentHex":15485081,"hairHex":15485081,"visorHex":2282478,"shoeHex":15485081,"shoeAccentHex":986906,"maskVisible":true,"maskHex":986906,"helmetVisible":true,"helmetHex":986906,"helmetAccentHex":15485081,"backpackVisible":true}""",
            isFeatured = true
        ),
        ShopItemDef(
            id = "fashion_solar_commander",
            name = "Comandante Solaris",
            kind = "FASHION",
            targetId = "fashion_solar_commander",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 85,
            originalPriceGems = 140,
            discountPercent = 39,
            rarity = "LENDÁRIO",
            swatchHex = "#FACC15",
            description = "Uniforme tático dourado e azul-marinho com visor e capacete de elite.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":1056058,"pantsHex":658966,"accentHex":16436245,"hairHex":16436245,"visorHex":16436245,"shoeHex":16436245,"shoeAccentHex":1056058,"maskVisible":false,"helmetVisible":true,"helmetHex":1056058,"helmetAccentHex":16436245,"backpackVisible":true}""",
            isFeatured = true
        ),
        ShopItemDef(
            id = "fashion_crimson_ghost",
            name = "Fantasma Escarlate",
            kind = "FASHION",
            targetId = "fashion_crimson_ghost",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 980,
            originalPriceCoins = 1480,
            discountPercent = 34,
            rarity = "ÉPICO",
            swatchHex = "#EF4444",
            description = "Traje de combate fosco com máscara carmesim e detalhes em brasa.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":2823444,"pantsHex":1118481,"accentHex":15680580,"hairHex":14431557,"visorHex":15680580,"shoeHex":14431557,"shoeAccentHex":1118481,"maskVisible":true,"maskHex":9961472,"helmetVisible":false,"backpackVisible":true}"""
        ),
        ShopItemDef(
            id = "fashion_arctic_wolf",
            name = "Lobo Ártico",
            kind = "FASHION",
            targetId = "fashion_arctic_wolf",
            category = ShopCategory.MODA,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 890,
            originalPriceCoins = 1350,
            discountPercent = 34,
            rarity = "RARO",
            swatchHex = "#67E8F9",
            description = "Camuflagem glacial branca e ciano com capacete de assalto.",
            previewType = "FASHION",
            fashionJson = """{"hoodieHex":14869221,"pantsHex":3359829,"accentHex":6809849,"hairHex":15922425,"visorHex":6809849,"shoeHex":6809849,"shoeAccentHex":15922425,"maskVisible":true,"maskHex":3359829,"helmetVisible":true,"helmetHex":14869221,"helmetAccentHex":6809849,"backpackVisible":true}"""
        ),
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
            description = "1ª skin oficial de Gelo com a logotipo alada do Last Battle Royale!",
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
            description = "Inspeção 3D real do arquivo tactical_rifle.glb.",
            previewType = "ITEM",
            previewModelId = "tactical_rifle"
        ),

        // === VEÍCULOS (Modelos .glb ainda ausentes — reportados claramente) ===
        ShopItemDef(
            id = "veh_jeep_tatico",
            name = "Jipe Solaris",
            kind = "VEHICLE",
            targetId = "veh_jeep_tatico",
            category = ShopCategory.VEICULOS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 1800,
            rarity = "ÉPICO",
            swatchHex = "#38BDF8",
            description = "Requer modelo 3D externo para renderização no showroom.",
            previewType = "MISSING",
            missingModelFile = "veiculo_jeep.glb"
        ),
        ShopItemDef(
            id = "veh_moto_neon",
            name = "Moto Nitro",
            kind = "VEHICLE",
            targetId = "veh_moto_neon",
            category = ShopCategory.VEICULOS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 90,
            rarity = "LENDÁRIO",
            swatchHex = "#FACC15",
            description = "Requer modelo 3D externo para renderização no showroom.",
            previewType = "MISSING",
            missingModelFile = "veiculo_moto.glb"
        ),

        // === PETS (Modelos .glb ainda ausentes — reportados claramente) ===
        ShopItemDef(
            id = "pet_panda_tatico",
            name = "Panda Tático",
            kind = "PET",
            targetId = "pet_panda_tatico",
            category = ShopCategory.PETS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 0,
            priceGems = 99,
            originalPriceGems = 165,
            discountPercent = 40,
            rarity = "ÉPICO",
            swatchHex = "#E2E8F0",
            description = "Requer modelo 3D externo para renderização no showroom.",
            previewType = "MISSING",
            missingModelFile = "pet_panda.glb"
        ),
        ShopItemDef(
            id = "pet_aguia_solaris",
            name = "Águia Solaris",
            kind = "PET",
            targetId = "pet_aguia_solaris",
            category = ShopCategory.PETS,
            subTab = ShopSubTab.NORMAL,
            priceCoins = 1200,
            rarity = "RARO",
            swatchHex = "#F59E0B",
            description = "Requer modelo 3D externo para renderização no showroom.",
            previewType = "MISSING",
            missingModelFile = "pet_aguia.glb"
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
    val tiers = listOf(
        RankedTierDef("bronze", "Bronze", 1000L, 1299L, 3, "#CD7F32", "#7C4A1D", "200 Ouro + Emblema Bronze"),
        RankedTierDef("prata", "Prata", 1300L, 1599L, 3, "#CBD5E1", "#64748B", "400 Ouro + Emblema Prata"),
        RankedTierDef("ouro", "Ouro", 1600L, 2099L, 4, "#FACC15", "#B45309", "800 Ouro + Skin Arma Ouro"),
        RankedTierDef("platina", "Platina", 2100L, 2599L, 4, "#2DD4BF", "#0F766E", "1000 Ouro + 20 Diamantes"),
        RankedTierDef("diamante", "Diamante", 2600L, 3199L, 4, "#38BDF8", "#1D4ED8", "1500 Ouro + 40 Diamantes"),
        RankedTierDef("mestre", "Mestre", 3200L, 3999L, 1, "#EF4444", "#991B1B", "2200 Ouro + 80 Diamantes"),
        RankedTierDef("desafiante", "Desafiante", 4000L, 4999L, 1, "#F97316", "#7C2D12", "3000 Ouro + 120 Diamantes"),
        RankedTierDef("grao_mestre", "Grão-Mestre", 5000L, Long.MAX_VALUE, 1, "#A855F7", "#FACC15", "Troféu S1 + 200 Diamantes")
    )

    fun pointsFor(profile: UserProfile): Long =
        1000L + profile.matchesPlayed * 25L + profile.wins * 120L + profile.eliminations * 18L

    fun statusFor(profile: UserProfile): RankedStatus = statusForPoints(pointsFor(profile))

    fun statusForPoints(rp: Long): RankedStatus {
        val safeRp = rp.coerceAtLeast(1000L)
        val idx = tiers.indexOfLast { safeRp >= it.minRp }.coerceAtLeast(0)
        val tier = tiers[idx]
        val nextTier = tiers.getOrNull(idx + 1)
        val divLabel = if (tier.subdivisions <= 1) {
            ""
        } else {
            val span = ((tier.maxRp - tier.minRp + 1L) / tier.subdivisions).coerceAtLeast(1L)
            val divIndex = ((safeRp - tier.minRp) / span).toInt().coerceIn(0, tier.subdivisions - 1)
            listOf("I", "II", "III", "IV").getOrElse(divIndex) { "I" }
        }
        val progress = if (nextTier == null) {
            1f
        } else {
            ((safeRp - tier.minRp).toFloat() / (nextTier.minRp - tier.minRp).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
        }
        val fullTitle = if (divLabel.isEmpty()) tier.name else "${tier.name} $divLabel"
        return RankedStatus(tier, divLabel, fullTitle, safeRp, nextTier?.minRp, progress)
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
            ElitePassReward("Cabelo Gelo Urbano", "Visual Kaelen", grantItemId = "fashion_cabelo_neve", rarity = "RARO", iconType = "ITEM")
        ),
        ElitePassTierDef(
            5, 60,
            ElitePassReward("15 Diamantes", "Gema Solar", gems = 15L, rarity = "RARO", iconType = "GEM"),
            ElitePassReward("Máscara Rubra", "Visual Kaelen", grantItemId = "fashion_mascara_rubra", rarity = "RARO", iconType = "ITEM")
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
        VaultItemDef("bonebruiser", "Bonebruiser Scorch", VaultCategory.ROUPAS, "LENDÁRIO", "#F97316", "#2B1414", "Armadura infernal 3D completa.", starterOwned = true, isCharacterBundle = true, targetCharId = "bonebruiser"),
        VaultItemDef("chisel_dream", "Chisel Dream Alfa", VaultCategory.ROUPAS, "LENDÁRIO", "#FACC15", "#18243D", "Campeão Alfa S41 em tamanho real.", starterOwned = true, isCharacterBundle = true, targetCharId = "chisel_dream"),
        VaultItemDef("chisel_dream_beta", "Chisel Dream Beta", VaultCategory.ROUPAS, "LENDÁRIO", "#38BDF8", "#172554", "Guardião Beta S41 em tamanho real.", starterOwned = true, isCharacterBundle = true, targetCharId = "chisel_dream_beta"),
        VaultItemDef("kaelen", "Kaelen Custom", VaultCategory.ROUPAS, "ÉPICO", "#22D3EE", "#1E293B", "Personagem modular que exibe todas as peças do Cofre.", starterOwned = true, isCharacterBundle = true, targetCharId = "kaelen"),
        VaultItemDef("vault_outfit_horizonte", "Conjunto Horizonte", VaultCategory.ROUPAS, "LENDÁRIO", "#EF4444", "#121214", "Jaqueta preta com detalhes vermelho neon.", ownerCheckId = "fashion_horizonte", targetCharId = "kaelen", outfitOverrideJson = """{"hoodieHex":1184276,"pantsHex":921104,"accentHex":15680580,"hairHex":1118481,"visorHex":15680580,"shoeHex":14431557,"shoeAccentHex":16185078,"maskVisible":true,"maskHex":987154,"helmetVisible":false,"backpackVisible":true}"""),
        VaultItemDef("vault_outfit_cyber_ninja", "Ninja Cibernético", VaultCategory.ROUPAS, "ÉPICO", "#EC4899", "#0F0F1A", "Traje furtivo com detalhes magenta e capacete.", ownerCheckId = "fashion_cyber_ninja", targetCharId = "kaelen", outfitOverrideJson = """{"hoodieHex":986906,"pantsHex":723728,"accentHex":15485081,"hairHex":15485081,"visorHex":2282478,"shoeHex":15485081,"shoeAccentHex":986906,"maskVisible":true,"maskHex":986906,"helmetVisible":true,"helmetHex":986906,"helmetAccentHex":15485081,"backpackVisible":true}"""),
        VaultItemDef("vault_outfit_solar_cmd", "Comandante Solaris", VaultCategory.ROUPAS, "LENDÁRIO", "#FACC15", "#101D3A", "Uniforme de elite dourado e azul-marinho.", ownerCheckId = "fashion_solar_commander", targetCharId = "kaelen", outfitOverrideJson = """{"hoodieHex":1056058,"pantsHex":658966,"accentHex":16436245,"hairHex":16436245,"visorHex":16436245,"shoeHex":16436245,"shoeAccentHex":1056058,"maskVisible":false,"helmetVisible":true,"helmetHex":1056058,"helmetAccentHex":16436245,"backpackVisible":true}"""),
        VaultItemDef("vault_outfit_crimson_ghost", "Fantasma Escarlate", VaultCategory.ROUPAS, "ÉPICO", "#EF4444", "#2B1514", "Traje fosco de assalto com máscara carmesim.", ownerCheckId = "fashion_crimson_ghost", targetCharId = "kaelen", outfitOverrideJson = """{"hoodieHex":2823444,"pantsHex":1118481,"accentHex":15680580,"hairHex":14431557,"visorHex":15680580,"shoeHex":14431557,"shoeAccentHex":1118481,"maskVisible":true,"maskHex":9961472,"helmetVisible":false,"backpackVisible":true}"""),
        VaultItemDef("vault_outfit_arctic_wolf", "Lobo Ártico", VaultCategory.ROUPAS, "RARO", "#67E8F9", "#E2E8F0", "Camuflagem glacial de inverno com capacete.", ownerCheckId = "fashion_arctic_wolf", targetCharId = "kaelen", outfitOverrideJson = """{"hoodieHex":14869221,"pantsHex":3359829,"accentHex":6809849,"hairHex":15922425,"visorHex":6809849,"shoeHex":6809849,"shoeAccentHex":15922425,"maskVisible":true,"maskHex":3359829,"helmetVisible":true,"helmetHex":14869221,"helmetAccentHex":6809849,"backpackVisible":true}"""),

        // === 2. CABEÇAS E CABELOS ===
        VaultItemDef("vault_hair_silver", "Prata Tático", VaultCategory.CABELO, "PADRÃO", "#E2E8F0", "#64748B", "Corte espetado prata padrão do Kaelen.", starterOwned = true),
        VaultItemDef("vault_hair_obsidian", "Sombra Negra", VaultCategory.CABELO, "PADRÃO", "#111827", "#334155", "Cabelo preto fosco discreto.", starterOwned = true),
        VaultItemDef("vault_hair_snow", "Gelo Urbano", VaultCategory.CABELO, "RARO", "#F8FAFC", "#38BDF8", "Visual nevado de alto destaque.", ownerCheckId = "fashion_cabelo_neve"),
        VaultItemDef("vault_hair_crimson", "Chama Rubra", VaultCategory.CABELO, "ÉPICO", "#EF4444", "#7F1D1D", "Fios vermelhos brilhantes de batalha.", ownerCheckId = "fashion_horizonte"),
        VaultItemDef("vault_hair_magenta", "Pulso Neon", VaultCategory.CABELO, "ÉPICO", "#EC4899", "#500724", "Estilo cibernético magenta.", ownerCheckId = "fashion_cyber_ninja"),
        VaultItemDef("vault_hair_gold", "Coroa Solar", VaultCategory.CABELO, "LENDÁRIO", "#FACC15", "#713F12", "Cabelo dourado da elite Solaris.", ownerCheckId = "fashion_solar_commander"),

        // === 3. CAMISAS ===
        VaultItemDef("vault_shirt_tactical", "Jaqueta Tática", VaultCategory.CAMISAS, "PADRÃO", "#1E293B", "#22D3EE", "Casaco de combate padrão em grafite.", starterOwned = true),
        VaultItemDef("vault_shirt_desert", "Camisa Solaris", VaultCategory.CAMISAS, "PADRÃO", "#334155", "#FACC15", "Uniforme leve cinza-aço.", starterOwned = true),
        VaultItemDef("vault_shirt_vortex", "Jaqueta Vórtice Azul", VaultCategory.CAMISAS, "ÉPICO", "#2563EB", "#38BDF8", "Jaqueta azul elétrica com linhas neon.", ownerCheckId = "fashion_vortice_azul"),
        VaultItemDef("vault_shirt_espectro", "Traje Espectro Branco", VaultCategory.CAMISAS, "ÉPICO", "#E2E8F0", "#EF4444", "Jaqueta branca urbana com acentos rubros.", ownerCheckId = "fashion_espectro_branco"),
        VaultItemDef("vault_shirt_horizonte", "Jaqueta Horizonte", VaultCategory.CAMISAS, "LENDÁRIO", "#121214", "#EF4444", "Casaco preto obsidiana com friso vermelho.", ownerCheckId = "fashion_horizonte"),
        VaultItemDef("vault_shirt_arctic", "Jaqueta Ártica", VaultCategory.CAMISAS, "RARO", "#CBD5E1", "#67E8F9", "Corta-vento glacial branco e ciano.", ownerCheckId = "fashion_arctic_wolf"),

        // === 4. CALÇAS ===
        VaultItemDef("vault_pants_default", "Calça Operacional", VaultCategory.CALCAS, "PADRÃO", "#111827", "#334155", "Calça tática escura padrão.", starterOwned = true),
        VaultItemDef("vault_pants_navy", "Calça Marinha", VaultCategory.CALCAS, "PADRÃO", "#101D3A", "#38BDF8", "Corte slim azul-marinho reforçado.", starterOwned = true),
        VaultItemDef("vault_pants_cargo", "Calça Cargo Sombria", VaultCategory.CALCAS, "RARO", "#475569", "#FACC15", "Bolsos reforçados com costura amarela.", ownerCheckId = "fashion_calca_cargo"),
        VaultItemDef("vault_pants_crimson", "Calça Fantasma", VaultCategory.CALCAS, "ÉPICO", "#1C1917", "#EF4444", "Calça de assalto preta com frisos vermelhos.", ownerCheckId = "fashion_crimson_ghost"),
        VaultItemDef("vault_pants_arctic", "Calça Glacial", VaultCategory.CALCAS, "RARO", "#334155", "#67E8F9", "Isolamento térmico branco-azulado.", ownerCheckId = "fashion_arctic_wolf"),

        // === 5. SAPATOS ===
        VaultItemDef("vault_shoes_default", "Botas Táticas", VaultCategory.SAPATOS, "PADRÃO", "#334155", "#F8FAFC", "Botas reforçadas padrão.", starterOwned = true),
        VaultItemDef("vault_shoes_stealth", "Coturno Preto", VaultCategory.SAPATOS, "PADRÃO", "#111827", "#22D3EE", "Sola aderente escura para corrida.", starterOwned = true),
        VaultItemDef("vault_shoes_solar", "Tênis Runner Solar", VaultCategory.SAPATOS, "RARO", "#FACC15", "#111827", "Tênis esportivo preto e amarelo neon.", ownerCheckId = "fashion_tenis_solar"),
        VaultItemDef("vault_shoes_horizonte", "Tênis Horizonte", VaultCategory.SAPATOS, "LENDÁRIO", "#DC2626", "#F8FAFC", "Cano alto vermelho e branco.", ownerCheckId = "fashion_horizonte"),
        VaultItemDef("vault_shoes_magenta", "Tênis Cibernético", VaultCategory.SAPATOS, "ÉPICO", "#EC4899", "#0F172A", "Calçado leve com sola neon.", ownerCheckId = "fashion_cyber_ninja"),

        // === 6. MOCHILAS ===
        VaultItemDef("vault_pack_default", "Mochila Militar", VaultCategory.MOCHILAS, "PADRÃO", "#84CC16", "#334155", "Mochila 3D real ajustada à coluna.", starterOwned = true, backpackVisible = true, shapeTag = "TÁTICA"),
        VaultItemDef("vault_pack_none", "Sem Mochila", VaultCategory.MOCHILAS, "PADRÃO", "#475569", "#0F172A", "Oculta a mochila no personagem.", starterOwned = true, backpackVisible = false, shapeTag = "OCULTA"),
        VaultItemDef("pack_cyber_jetpack", "Propulsor Cyber", VaultCategory.MOCHILAS, "ÉPICO", "#22D3EE", "#0F172A", "Turbinas duplas 3D estilo Jetpack com chamas neon.", ownerCheckId = "pack_cyber_jetpack", backpackVisible = true, shapeTag = "JETPACK"),
        VaultItemDef("pack_dragon_wings", "Asas do Dragão", VaultCategory.MOCHILAS, "LENDÁRIO", "#EF4444", "#18121E", "Asas 3D articuladas com veios de brasa.", ownerCheckId = "pack_dragon_wings", backpackVisible = true, shapeTag = "ASAS"),
        VaultItemDef("pack_katana_shield", "Escudo & Katanas", VaultCategory.MOCHILAS, "LENDÁRIO", "#FACC15", "#B91C1C", "Escudo hexagonal com duas katanas cruzadas.", ownerCheckId = "pack_katana_shield", backpackVisible = true, shapeTag = "SAMURAI"),
        VaultItemDef("pack_crystal_core", "Prisma Glacial", VaultCategory.MOCHILAS, "ÉPICO", "#67E8F9", "#0C4A6E", "Cristais 3D radiando ao redor de núcleo flutuante.", ownerCheckId = "pack_crystal_core", backpackVisible = true, shapeTag = "CRISTAL"),
        VaultItemDef("pack_solar_drone", "Drone Solaris", VaultCategory.MOCHILAS, "LENDÁRIO", "#F59E0B", "#F1F5F9", "Drone quad-rotor branco e ouro com hélices girando.", ownerCheckId = "pack_solar_drone", backpackVisible = true, shapeTag = "DRONE"),
        VaultItemDef("vault_pack_cyber", "Mochila Aura Ciano", VaultCategory.MOCHILAS, "ÉPICO", "#22D3EE", "#083344", "Mochila militar com aura holográfica ciano.", ownerCheckId = "item_mochila_militar", backpackVisible = true, shapeTag = "AURA"),
        VaultItemDef("vault_pack_gold", "Mochila Elite Ouro", VaultCategory.MOCHILAS, "LENDÁRIO", "#FACC15", "#451A03", "Aura dourada exclusiva da elite.", ownerCheckId = "fashion_solar_commander", backpackVisible = true, shapeTag = "OURO"),

        // === 7. CAPACETES ===
        VaultItemDef("vault_helmet_none", "Sem Capacete", VaultCategory.CAPACETES, "PADRÃO", "#475569", "#0F172A", "Deixa o cabelo totalmente visível.", starterOwned = true, helmetVisible = false),
        VaultItemDef("vault_helmet_tactical", "Capacete Tático Nv.1", VaultCategory.CAPACETES, "PADRÃO", "#1E293B", "#22D3EE", "Proteção leve em grafite e ciano.", starterOwned = true, helmetVisible = true),
        VaultItemDef("vault_helmet_solar", "Capacete Solaris", VaultCategory.CAPACETES, "LENDÁRIO", "#101D3A", "#FACC15", "Capacete blindado dourado de comando.", ownerCheckId = "fashion_solar_commander", helmetVisible = true),
        VaultItemDef("vault_helmet_ninja", "Capacete Cibernético", VaultCategory.CAPACETES, "ÉPICO", "#0F0F1A", "#EC4899", "Crista neon magenta de alto contraste.", ownerCheckId = "fashion_cyber_ninja", helmetVisible = true),
        VaultItemDef("vault_helmet_arctic", "Capacete Lobo Ártico", VaultCategory.CAPACETES, "RARO", "#E2E8F0", "#67E8F9", "Blindagem térmica glacial.", ownerCheckId = "fashion_arctic_wolf", helmetVisible = true),

        // === 8. MÁSCARAS ===
        VaultItemDef("vault_mask_default", "Máscara Tática", VaultCategory.MASCARAS, "PADRÃO", "#111827", "#38BDF8", "Respirador tático padrão.", starterOwned = true, maskVisible = true),
        VaultItemDef("vault_mask_none", "Sem Máscara", VaultCategory.MASCARAS, "PADRÃO", "#64748B", "#0F172A", "Mostra o rosto completo do operador.", starterOwned = true, maskVisible = false),
        VaultItemDef("vault_mask_rubra", "Bandana Rubra", VaultCategory.MASCARAS, "RARO", "#DC2626", "#7F1D1D", "Bandana vermelha escura de combate.", ownerCheckId = "fashion_mascara_rubra", maskVisible = true),
        VaultItemDef("vault_mask_white", "Máscara Espectro", VaultCategory.MASCARAS, "ÉPICO", "#E2E8F0", "#EF4444", "Máscara clara de operações especiais.", ownerCheckId = "fashion_espectro_branco", maskVisible = true),
        VaultItemDef("vault_mask_ninja", "Máscara Magenta", VaultCategory.MASCARAS, "ÉPICO", "#EC4899", "#0F0F1A", "Vedação tática do Ninja Cibernético.", ownerCheckId = "fashion_cyber_ninja", maskVisible = true),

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

        // === 11. EMOTES ===
        VaultItemDef("emote_wave", "Saudação LBR", VaultCategory.EMOTES, "PADRÃO", "#38BDF8", "#0F172A", "Acena para o esquadrão no lobby.", starterOwned = true, emoteId = "emote_wave"),
        VaultItemDef("emote_salute", "Continência", VaultCategory.EMOTES, "PADRÃO", "#FACC15", "#1E293B", "Pose militar de respeito.", starterOwned = true, emoteId = "emote_salute"),
        VaultItemDef("emote_victory", "Salto da Vitória", VaultCategory.EMOTES, "RARO", "#10B981", "#064E3B", "Comemora erguendo os dois braços.", starterOwned = true, emoteId = "emote_victory"),
        VaultItemDef("emote_dance", "Dança Solaris", VaultCategory.EMOTES, "ÉPICO", "#A855F7", "#2E1065", "Coreografia ritmada no pátio.", ownerCheckId = "fashion_vortice_azul", emoteId = "emote_dance"),
        VaultItemDef("emote_flex", "Força Alfa", VaultCategory.EMOTES, "LENDÁRIO", "#EF4444", "#450A0A", "Exibe poder e confiança máxima.", ownerCheckId = "fashion_horizonte", emoteId = "emote_flex"),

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
                put("chuteHex", hexToInt(it.swatchHex, 0x22D3EE))
                put("chuteAccentHex", hexToInt(it.secondaryHex, 0xFACC15))
            }
        }
    }
}
