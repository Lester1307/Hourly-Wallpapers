package com.example.data

object WallpaperDataset {
    val wallpapers = listOf(
        // Nature Category
        WallpaperEntity(
            id = "nature_1",
            title = "Misty Pine Valley",
            photographer = "Kalen Emsley",
            category = "NATURE",
            imageUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis() - 3600000L * 10
        ),
        WallpaperEntity(
            id = "nature_2",
            title = "Golden Desert Dunes",
            photographer = "Wolfgang Hasselmann",
            category = "NATURE",
            imageUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 1,
            timestamp = System.currentTimeMillis() - 3600000L * 9
        ),
        WallpaperEntity(
            id = "nature_3",
            title = "Emerald Forest Stream",
            photographer = "Luke Stackpoole",
            category = "NATURE",
            imageUrl = "https://images.unsplash.com/photo-1447752875215-b2761acb3c5d?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis() - 3600000L * 8
        ),
        WallpaperEntity(
            id = "nature_4",
            title = "Autumn Crimson Maple",
            photographer = "Kseniya Lapteva",
            category = "NATURE",
            imageUrl = "https://images.unsplash.com/photo-1473448912268-2022ce9509d8?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 2,
            timestamp = System.currentTimeMillis() - 3600000L * 7
        ),
        WallpaperEntity(
            id = "nature_5",
            title = "Evergreen Cascade",
            photographer = "Luca Bravo",
            category = "NATURE",
            imageUrl = "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 4,
            timestamp = System.currentTimeMillis() - 3600000L * 6
        ),
        WallpaperEntity(
            id = "nature_6",
            title = "Majestic Mountain Peak",
            photographer = "Benas Sarka",
            category = "NATURE",
            imageUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 6,
            timestamp = System.currentTimeMillis() - 3600000L * 5
        ),

        // Abstract Category
        WallpaperEntity(
            id = "abstract_1",
            title = "Acrylic Pastel Flows",
            photographer = "Joel Filipe",
            category = "ABSTRACT",
            imageUrl = "https://images.unsplash.com/photo-1541701494587-cb58502866ab?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis() - 3600000L * 10
        ),
        WallpaperEntity(
            id = "abstract_2",
            title = "Obsidian Glass Wave",
            photographer = "Simeon Muller",
            category = "ABSTRACT",
            imageUrl = "https://images.unsplash.com/photo-1604871000636-074fa5117945?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 1,
            timestamp = System.currentTimeMillis() - 3600000L * 9
        ),
        WallpaperEntity(
            id = "abstract_3",
            title = "Liquid Chrome Flow",
            photographer = "Kufar Design",
            category = "ABSTRACT",
            imageUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 3,
            timestamp = System.currentTimeMillis() - 3600000L * 8
        ),
        WallpaperEntity(
            id = "abstract_4",
            title = "Polychromatic Synthesis",
            photographer = "Steve Johnson",
            category = "ABSTRACT",
            imageUrl = "https://images.unsplash.com/photo-1541701494587-cb58502866ab?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 5,
            timestamp = System.currentTimeMillis() - 3600000L * 7
        ),
        WallpaperEntity(
            id = "abstract_5",
            title = "Wavy Hologram Iridescent",
            photographer = "Fakurian Design",
            category = "ABSTRACT",
            imageUrl = "https://images.unsplash.com/photo-1535223289827-42f1e9919769?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 7,
            timestamp = System.currentTimeMillis() - 3600000L * 6
        ),

        // Animals Category
        WallpaperEntity(
            id = "animal_1",
            title = "Majestic Snow Leopard",
            photographer = "Frans Lanting",
            category = "ANIMALS",
            imageUrl = "https://images.unsplash.com/photo-1602491453979-02654baf0c96?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis() - 3600000L * 10
        ),
        WallpaperEntity(
            id = "animal_2",
            title = "King of Serengeti",
            photographer = "David Yarrow",
            category = "ANIMALS",
            imageUrl = "https://images.unsplash.com/photo-1546182990-dffeafbe841d?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 2,
            timestamp = System.currentTimeMillis() - 3600000L * 9
        ),
        WallpaperEntity(
            id = "animal_3",
            title = "Forest Red Deer",
            photographer = "Sven-Erik",
            category = "ANIMALS",
            imageUrl = "https://images.unsplash.com/photo-1484406566174-9da000fda645?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis() - 3600000L * 8
        ),
        WallpaperEntity(
            id = "animal_4",
            title = "Ocean Green Turtle",
            photographer = "Willyam S",
            category = "ANIMALS",
            imageUrl = "https://images.unsplash.com/photo-1559583985-c80d8ad9b29f?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 4,
            timestamp = System.currentTimeMillis() - 3600000L * 7
        ),
        WallpaperEntity(
            id = "animal_5",
            title = "Lone Arctic Fox",
            photographer = "Jonatan Pie",
            category = "ANIMALS",
            imageUrl = "https://images.unsplash.com/photo-1470240731273-7821a6eeb6bd?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 6,
            timestamp = System.currentTimeMillis() - 3600000L * 6
        ),

        // Minimalist Category
        WallpaperEntity(
            id = "minimal_1",
            title = "Geometric Terrazzo Circle",
            photographer = "Pawel Czerwinski",
            category = "MINIMALIST",
            imageUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis() - 3600000L * 10
        ),
        WallpaperEntity(
            id = "minimal_2",
            title = "Cream & Sand Arches",
            photographer = "Sora Sagano",
            category = "MINIMALIST",
            imageUrl = "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 1,
            timestamp = System.currentTimeMillis() - 3600000L * 9
        ),
        WallpaperEntity(
            id = "minimal_3",
            title = "Desert Sage Pastel",
            photographer = "Tanya S",
            category = "MINIMALIST",
            imageUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b6a5?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 3,
            timestamp = System.currentTimeMillis() - 3600000L * 8
        ),
        WallpaperEntity(
            id = "minimal_4",
            title = "Golden Silk Waves",
            photographer = "Kseniya Lapteva",
            category = "MINIMALIST",
            imageUrl = "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 5,
            timestamp = System.currentTimeMillis() - 3600000L * 7
        ),
        WallpaperEntity(
            id = "minimal_5",
            title = "Faded Concrete Shadow",
            photographer = "Monosilent Studio",
            category = "MINIMALIST",
            imageUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 7,
            timestamp = System.currentTimeMillis() - 3600000L * 6
        ),

        // Cosmic Category
        WallpaperEntity(
            id = "cosmic_1",
            title = "Helix Deep Space Nebula",
            photographer = "Hubble Team",
            category = "COSMIC",
            imageUrl = "https://images.unsplash.com/photo-1462331940025-496dfbfc7564?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis() - 3600000L * 10
        ),
        WallpaperEntity(
            id = "cosmic_2",
            title = "Andromeda Starlit Void",
            photographer = "Vincentiu Solomon",
            category = "COSMIC",
            imageUrl = "https://images.unsplash.com/photo-1444703686981-a3abbc4d4fe3?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 1,
            timestamp = System.currentTimeMillis() - 3600000L * 9
        ),
        WallpaperEntity(
            id = "cosmic_3",
            title = "Supernova Stellar Core",
            photographer = "NASA Galaxy Labs",
            category = "COSMIC",
            imageUrl = "https://images.unsplash.com/photo-1419242902214-272b3f66ee7a?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 3,
            timestamp = System.currentTimeMillis() - 3600000L * 8
        ),
        WallpaperEntity(
            id = "cosmic_4",
            title = "Interstellar Gas Cloud",
            photographer = "MilkyWay Sight",
            category = "COSMIC",
            imageUrl = "https://images.unsplash.com/photo-1502481851512-e9e2529bbbf9?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 5,
            timestamp = System.currentTimeMillis() - 3600000L * 7
        ),
        WallpaperEntity(
            id = "cosmic_5",
            title = "Orion Purple Dust",
            photographer = "Dr. S Solis",
            category = "COSMIC",
            imageUrl = "https://images.unsplash.com/photo-1506318137071-a8e063b4bec0?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 7,
            timestamp = System.currentTimeMillis() - 3600000L * 6
        ),

        // Neon City Category
        WallpaperEntity(
            id = "neon_1",
            title = "Shinjuku Luminescent Grid",
            photographer = "Jezael Melgoza",
            category = "NEON CITY",
            imageUrl = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis() - 3600000L * 10
        ),
        WallpaperEntity(
            id = "neon_2",
            title = "Tokyo Rain Cyberpunk Alley",
            photographer = "Alex Knight",
            category = "NEON CITY",
            imageUrl = "https://images.unsplash.com/photo-1540959733332-eab4deceeaf7?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 2,
            timestamp = System.currentTimeMillis() - 3600000L * 9
        ),
        WallpaperEntity(
            id = "neon_3",
            title = "Cyberpunk Skyscraper Heights",
            photographer = "Jeje Melg",
            category = "NEON CITY",
            imageUrl = "https://images.unsplash.com/photo-1519501025264-65ba15a82390?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 4,
            timestamp = System.currentTimeMillis() - 3600000L * 8
        ),
        WallpaperEntity(
            id = "neon_4",
            title = "Night Grid Metropolis",
            photographer = "Taka H",
            category = "NEON CITY",
            imageUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 6,
            timestamp = System.currentTimeMillis() - 3600000L * 7
        ),

        // Architecture Category
        WallpaperEntity(
            id = "archi_1",
            title = "Symmetrical Brutalist Columns",
            photographer = "Benas S",
            category = "ARCHITECTURE",
            imageUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0,
            timestamp = System.currentTimeMillis() - 3600000L * 10
        ),
        WallpaperEntity(
            id = "archi_2",
            title = "Spiral Monolith Steps",
            photographer = "Rory K",
            category = "ARCHITECTURE",
            imageUrl = "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 2,
            timestamp = System.currentTimeMillis() - 3600000L * 9
        ),
        WallpaperEntity(
            id = "archi_3",
            title = "Geometric Vault Glasshouse",
            photographer = "Luca G",
            category = "ARCHITECTURE",
            imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 5,
            timestamp = System.currentTimeMillis() - 3600000L * 8
        ),

        // SPECIAL WALLPAPER OF THE DAY (WOTD)
        WallpaperEntity(
            id = "wotd_premium_1",
            title = "Chroma Ethereal Drift",
            photographer = "Supernova Curator",
            category = "WOTD", 
            imageUrl = "https://images.unsplash.com/photo-1419242902214-272b3f66ee7a?auto=format&fit=crop&w=1080&h=1920&q=85",
            arriveHour = 0, 
            timestamp = System.currentTimeMillis()
        )
    )
}
