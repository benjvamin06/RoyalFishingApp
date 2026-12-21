package cl.royalfishing.data

import cl.royalfishing.data.model.Product

/** Catálogo de mentira. Se reemplaza por la Storefront API de Shopify más adelante. */
object FakeCatalog {
    val products = listOf(
        // Pesca con mosca
        Product("1", "Caña Mosca #5 9 pies", 89990, 119990, "🎣", lowStock = true, brand = "Redington", category = "Pesca con mosca", description = "Caña de acción media, ligera y precisa. Ideal para truchas en ríos y lagos del sur.", variantLabel = "Peso de línea", variants = listOf("#4", "#5", "#6")),
        Product("2", "Reel Mosca Large Arbor", 64990, 79990, "⚙️", brand = "Orvis", category = "Pesca con mosca"),
        Product("3", "Waders Respirables", 149990, 189990, "🥾", brand = "Simms", category = "Equipamiento", description = "Waders respirables de 3 capas, con costuras selladas y botines de neopreno. Cómodos para jornadas largas.", variantLabel = "Talla", variants = listOf("M", "L", "XL")),
        Product("4", "Caja de Moscas Secas x24", 18990, null, "🪰", brand = "Hareline", category = "Pesca con mosca"),
        Product("5", "Línea Flotante WF5", 42990, null, "🧵", brand = "Scientific Anglers", category = "Pesca con mosca"),
        Product("6", "Chaqueta Impermeable", 99990, null, "🧥", lowStock = true, brand = "Simms", category = "Equipamiento", description = "Chaqueta impermeable y liviana con capucha ajustable. Se guarda en su propio bolsillo.", variantLabel = "Talla", variants = listOf("M", "L", "XL")),
        Product("11", "Línea Hundimiento WF6", 38990, null, "🧵", brand = "Scientific Anglers", inStock = false, category = "Pesca con mosca"),
        Product("7", "Mosca Seca Parachute Adams", 2490, null, "🪰", brand = "Hareline", category = "Pesca con mosca"),
        Product("8", "Tippet Fluorocarbono 5X", 7990, null, "🧵", brand = "Scientific Anglers", category = "Pesca con mosca"),
        Product("12", "Reel Mosca Ultra Light", 79990, null, "⚙️", brand = "Redington", category = "Pesca con mosca"),

        // Pesca tradicional
        Product("13", "Caña Spinning 2,10 m", 54990, null, "🎣", brand = "Shimano", category = "Pesca tradicional"),
        Product("14", "Reel Frontal 3000", 49990, 62990, "⚙️", brand = "Daiwa", category = "Pesca tradicional"),
        Product("15", "Set de Cucharitas x5", 12990, null, "🐟", brand = "Daiwa", inStock = false, category = "Pesca tradicional"),

        // Materiales de atado
        Product("16", "Vise de Atado Rotativo", 79990, null, "🔧", brand = "Orvis", inStock = false, category = "Materiales de atado"),
        Product("17", "Kit de Atado Principiante", 34990, null, "🪶", brand = "Hareline", category = "Materiales de atado"),
        Product("18", "Plumas de Gallo Hackle", 6990, null, "🪶", brand = "Hareline", category = "Materiales de atado"),

        // Caza y outdoor
        Product("19", "Cuchillo Outdoor Plegable", 24990, null, "🔪", brand = "Trek Pro", category = "Caza y outdoor"),
        Product("20", "Linterna Frontal Recargable", 19990, null, "🔦", brand = "Trek Pro", category = "Caza y outdoor"),

        // Equipamiento
        Product("3", "Waders Respirables", 149990, 189990, "🥾", brand = "Simms", category = "Equipamiento"),
        Product("6", "Chaqueta Impermeable", 99990, null, "🧥", lowStock = true, brand = "Simms", category = "Equipamiento"),
        Product("9", "Alicate Cortahilos", 9990, null, "✂️", brand = "Daiwa", category = "Equipamiento"),
        Product("10", "Mochila Impermeable 20L", 54990, 69990, "🎒", brand = "Orvis", category = "Equipamiento"),
    )
}