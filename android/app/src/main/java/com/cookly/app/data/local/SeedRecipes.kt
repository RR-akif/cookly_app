package com.cookly.app.data.local

import com.cookly.app.domain.models.CookingStep
import com.cookly.app.domain.models.Ingredient
import com.cookly.app.domain.models.Recipe
import com.cookly.app.domain.models.VisualCategory

object StitchImages {
    private const val ASSET_PREFIX = "file:///android_asset/images/"

    val HERO_AUTH_TABLE = "${ASSET_PREFIX}hero_auth_table_1795706738690.jpg"
    val WELCOME_BG_KITCHEN = "${ASSET_PREFIX}welcome_bg_kitchen_1795706738764.jpg"
    val AVATAR_MAYA = "${ASSET_PREFIX}avatar_maya_1795706739132.jpg"
    val CAT_BURGERS = "${ASSET_PREFIX}cat_burgers_1795706739834.jpg"
    val CAT_PIZZA = "${ASSET_PREFIX}cat_pizza_1795706739591.jpg"
    val CAT_BIRYANI = "${ASSET_PREFIX}cat_biryani_1795706740022.jpg"
    val CAT_MOMOS = "${ASSET_PREFIX}cat_momos_1795706741150.jpg"
    val CAT_PASTA = "${ASSET_PREFIX}cat_pasta_1795706740519.jpg"
    val CAT_DESSERTS = "${ASSET_PREFIX}cat_desserts_1795706758743.jpg"
    val RECIPE_BUTTER_CHICKEN = "${ASSET_PREFIX}recipe_butter_chicken_1795706759479.jpg"
    val RECIPE_KACCHI_BIRYANI = "${ASSET_PREFIX}cat_biryani_1795706740022.jpg"
    val RECIPE_RAMEN = "${ASSET_PREFIX}recipe_ramen_1795706841575.jpg"
    val RECIPE_TACOS = "${ASSET_PREFIX}recipe_tacos_1795706826508.jpg"
    val RECIPE_AVOCADO_TOAST = "${ASSET_PREFIX}recipe_avocado_toast_1795706861684.jpg"
    val RECIPE_SALMON = "${ASSET_PREFIX}recipe_salmon_1795706827081.jpg"
    val STEP_SAUTE = "${ASSET_PREFIX}step_saute_1795706766865.jpg"

    fun normalizeImageUrl(url: String): String {
        val marker = "/src/assets/images/"
        val idx = url.indexOf(marker)
        return if (idx >= 0) {
            ASSET_PREFIX + url.substring(idx + marker.length)
        } else {
            url
        }
    }
}

object SeedRecipes {
    val visualCategories = listOf(
        VisualCategory("Burgers", StitchImages.CAT_BURGERS),
        VisualCategory("Pizza", StitchImages.CAT_PIZZA),
        VisualCategory("Rice & Biryani", StitchImages.CAT_BIRYANI),
        VisualCategory("Momos & Dumplings", StitchImages.CAT_MOMOS),
        VisualCategory("Pasta & Noodles", StitchImages.CAT_PASTA),
        VisualCategory("Desserts", StitchImages.CAT_DESSERTS),
    )

    val remainingCategories = listOf(
        "Sandwiches",
        "Chinese",
        "Indian Cuisine",
        "Bangladeshi Cuisine",
        "Mexican",
        "Breakfast",
        "Soups",
        "Salads",
        "Snacks",
    )

    val allRecipes = listOf(
        Recipe(
            id = "velvety-butter-chicken",
            title = "Velvety Butter Chicken",
            description = "Tender yogurt-marinated chicken simmered in a silky spiced tomato and cultured butter sauce, finished with fenugreek leaves.",
            category = "Indian Cuisine",
            cuisine = "Indian",
            imageUrl = StitchImages.RECIPE_BUTTER_CHICKEN,
            prepTimeMinutes = 15,
            cookTimeMinutes = 20,
            difficulty = "Medium",
            servings = 4,
            tags = listOf("Popular", "High protein", "One-pot meals"),
            section = "popular",
            ingredients = listOf(
                Ingredient("Boneless chicken thighs", "650 g", "kebab_dining"),
                Ingredient("Crushed San Marzano tomatoes", "400 g", "nutrition"),
                Ingredient("Unsalted cultured butter", "3 tbsp", "bakery_dining"),
                Ingredient("Heavy cream", "120 ml", "water_drop"),
                Ingredient("Ginger-garlic paste", "2 tbsp", "eco"),
                Ingredient("Kashmiri chili & garam masala", "2 tsp", "local_fire_department"),
                Ingredient("Dried fenugreek (kasuri methi)", "1 tbsp", "spa"),
            ),
            steps = listOf(
                CookingStep(1, "Sear the marinated chicken", "Melt 1 tablespoon of butter in a wide skillet over medium-high heat. Sear the chicken thighs for 3–4 minutes per side until lightly charred, then transfer to a warm plate.", 8, "Medium-high skillet", StitchImages.STEP_SAUTE),
                CookingStep(2, "Bloom aromatics & spices", "Lower heat to medium. Add another tablespoon of butter, then stir in ginger-garlic paste for 60 seconds until fragrant. Sprinkle Kashmiri chili and garam masala, stirring constantly.", 5, "Medium heat", StitchImages.STEP_SAUTE),
                CookingStep(3, "Simmer the tomato gravy", "Pour in the crushed San Marzano tomatoes and simmer gently for 10 minutes until the sauce thickens and deepens in colour.", 10, "Gentle simmer"),
                CookingStep(4, "Finish with cream & serve", "Return the seared chicken and juices to the pan. Swirl in the heavy cream, remaining butter, and crushed fenugreek leaves. Serve hot with charred garlic naan.", 4, "Low heat finish", StitchImages.RECIPE_BUTTER_CHICKEN),
            ),
        ),
        Recipe(
            id = "dhakai-kacchi-biryani",
            title = "Dhakai Kacchi Biryani",
            description = "Fragrant saffron basmati rice slow-steamed over spiced marinated mutton, crispy shallots, and golden potatoes in a sealed dum pot.",
            category = "Bangladeshi Cuisine",
            cuisine = "Bangladeshi",
            imageUrl = StitchImages.RECIPE_KACCHI_BIRYANI,
            prepTimeMinutes = 35,
            cookTimeMinutes = 55,
            difficulty = "Chef Level",
            servings = 6,
            tags = listOf("Popular", "Rice & Biryani", "One-pot meals"),
            section = "popular",
            ingredients = listOf(
                Ingredient("Aged basmati rice", "600 g"),
                Ingredient("Bone-in mutton shoulder", "900 g"),
                Ingredient("Full-fat yogurt & saffron milk", "200 ml"),
                Ingredient("Crispy fried shallots", "150 g"),
                Ingredient("Baby potatoes, halved", "300 g"),
            ),
            steps = listOf(
                CookingStep(1, "Marinate the mutton", "Coat mutton in yogurt, ginger-garlic, chili, and biryani spice blend.", 15, imageUrl = StitchImages.STEP_SAUTE),
                CookingStep(2, "Parboil basmati rice", "Boil soaked rice with whole spices until 70% tender, then drain.", 12),
                CookingStep(3, "Layer & dum steam", "Layer mutton, potatoes, rice, saffron milk, and shallots; seal and steam 40 minutes.", 40, "Very low dum heat", StitchImages.RECIPE_KACCHI_BIRYANI),
            ),
        ),
        Recipe(
            id = "miso-tonkotsu-ramen",
            title = "Miso Tonkotsu Ramen",
            description = "Rich roasted garlic miso broth poured over springy ramen noodles, soft-boiled jammy egg, and charred scallions.",
            category = "Pasta & Noodles",
            cuisine = "Japanese",
            imageUrl = StitchImages.RECIPE_RAMEN,
            prepTimeMinutes = 15,
            cookTimeMinutes = 25,
            difficulty = "Medium",
            servings = 2,
            tags = listOf("Trending", "Soups", "High protein"),
            section = "trending",
            ingredients = listOf(
                Ingredient("Fresh ramen noodles", "240 g"),
                Ingredient("White & red miso paste", "3 tbsp"),
                Ingredient("Chicken or pork bone broth", "800 ml"),
                Ingredient("Soft-boiled eggs", "2 large"),
            ),
            steps = listOf(
                CookingStep(1, "Simmer miso broth", "Warm broth with garlic and ginger, then whisk in miso off the boil.", 12),
                CookingStep(2, "Boil eggs & noodles", "Cook jammy eggs for 6.5 minutes and noodles for 90 seconds; assemble bowls.", 8, imageUrl = StitchImages.RECIPE_RAMEN),
            ),
        ),
        Recipe(
            id = "chipotle-street-tacos",
            title = "Chipotle Street Tacos",
            description = "Char-grilled smoky chipotle chicken on warm corn tortillas topped with bright avocado crema and pickled red onions.",
            category = "Mexican",
            cuisine = "Mexican",
            imageUrl = StitchImages.RECIPE_TACOS,
            prepTimeMinutes = 10,
            cookTimeMinutes = 15,
            difficulty = "Easy",
            servings = 3,
            tags = listOf("Trending", "30-minute dinners", "High protein"),
            section = "trending",
            ingredients = listOf(
                Ingredient("Chicken breast or thigh strips", "450 g"),
                Ingredient("Chipotle peppers in adobo", "2 tbsp"),
                Ingredient("Corn tortillas", "6 pcs"),
                Ingredient("Ripe avocado & lime juice", "1 large"),
            ),
            steps = listOf(
                CookingStep(1, "Char-sear chipotle chicken", "Toss chicken with chipotle glaze and sear over high heat for 6–7 minutes.", 8, imageUrl = StitchImages.STEP_SAUTE),
                CookingStep(2, "Warm tortillas & assemble", "Char tortillas and pile with chicken, avocado crema, and pickled onions.", 4, imageUrl = StitchImages.RECIPE_TACOS),
            ),
        ),
        Recipe(
            id = "poached-egg-avocado-toast",
            title = "Poached Egg Avocado Toast",
            description = "Crisp sourdough layered with lemon-whipped avocado, a silky poached egg, and flaky sea salt.",
            category = "Breakfast",
            cuisine = "Modern Cafe",
            imageUrl = StitchImages.RECIPE_AVOCADO_TOAST,
            prepTimeMinutes = 6,
            cookTimeMinutes = 6,
            difficulty = "Easy",
            servings = 1,
            tags = listOf("Quick & Easy", "30-minute dinners"),
            section = "quick",
            ingredients = listOf(
                Ingredient("Thick-cut sourdough", "2 slices"),
                Ingredient("Ripe avocado", "1 whole"),
                Ingredient("Fresh eggs", "2 eggs"),
            ),
            steps = listOf(
                CookingStep(1, "Toast sourdough & mash avocado", "Toast bread and whip avocado with lemon juice and flaky salt.", 5),
                CookingStep(2, "Poach eggs & assemble", "Poach eggs for 3 minutes and layer over avocado toast.", 4, imageUrl = StitchImages.RECIPE_AVOCADO_TOAST),
            ),
        ),
        Recipe(
            id = "herb-crusted-pan-salmon",
            title = "Herb-Crusted Pan Salmon",
            description = "Crispy-skin Atlantic salmon basted in garlic-dill butter with charred lemon halves and tender asparagus.",
            category = "Salads",
            cuisine = "Coastal European",
            imageUrl = StitchImages.RECIPE_SALMON,
            prepTimeMinutes = 8,
            cookTimeMinutes = 14,
            difficulty = "Easy",
            servings = 2,
            tags = listOf("AI Pick", "High protein", "30-minute dinners"),
            section = "recommended",
            ingredients = listOf(
                Ingredient("Skin-on salmon fillets", "2 fillets"),
                Ingredient("Fresh dill & parsley", "3 tbsp"),
                Ingredient("Unsalted butter & olive oil", "2 tbsp"),
                Ingredient("Asparagus & baby greens", "180 g"),
            ),
            steps = listOf(
                CookingStep(1, "Crisp salmon skin-side down", "Sear fillets skin-side down for 5 minutes until crisp.", 6),
                CookingStep(2, "Baste with garlic herb butter", "Flip, add butter, garlic, dill, and lemon; baste 3 minutes and plate.", 5, imageUrl = StitchImages.RECIPE_SALMON),
            ),
        ),
        Recipe(
            id = "smash-brioche-burger",
            title = "Double Smash Brioche Burger",
            description = "Lacy-edged seared beef patties stacked with aged cheddar, caramelized onions, and dill pickles.",
            category = "Burgers",
            cuisine = "American",
            imageUrl = StitchImages.CAT_BURGERS,
            prepTimeMinutes = 10,
            cookTimeMinutes = 12,
            difficulty = "Easy",
            servings = 2,
            tags = listOf("30-minute dinners", "High protein"),
            ingredients = listOf(
                Ingredient("80/20 ground chuck", "360 g"),
                Ingredient("Brioche buns", "2 buns"),
                Ingredient("Sharp cheddar slices", "4 slices"),
            ),
            steps = listOf(
                CookingStep(1, "Smash & sear patties", "Press beef flat on a hot skillet for 2 minutes per side; melt cheddar.", 6),
                CookingStep(2, "Build brioche burgers", "Stack patties on toasted sauced buns with pickles.", 3, imageUrl = StitchImages.CAT_BURGERS),
            ),
        ),
        Recipe(
            id = "wood-fired-margherita-pizza",
            title = "Blistered Basil Margherita Pizza",
            description = "Airy 48-hour dough blistered with crushed San Marzano tomatoes, fior di latte mozzarella, and sweet basil.",
            category = "Pizza",
            cuisine = "Italian",
            imageUrl = StitchImages.CAT_PIZZA,
            prepTimeMinutes = 15,
            cookTimeMinutes = 10,
            difficulty = "Medium",
            servings = 2,
            tags = listOf("30-minute dinners"),
            ingredients = listOf(
                Ingredient("Neapolitan pizza dough", "280 g"),
                Ingredient("Crushed tomatoes", "150 g"),
                Ingredient("Fresh mozzarella", "140 g"),
            ),
            steps = listOf(
                CookingStep(1, "Stretch dough & top", "Spread crushed tomatoes and torn mozzarella over stretched dough.", 5),
                CookingStep(2, "Bake until blistered", "Bake on preheated stone at 260°C for 8 minutes.", 8, imageUrl = StitchImages.CAT_PIZZA),
            ),
        ),
        Recipe(
            id = "steamed-himalayan-momos",
            title = "Steamed Himalayan Momos",
            description = "Hand-pleated dumplings filled with ginger-scallion minced chicken and served with roasted tomato chutney.",
            category = "Momos & Dumplings",
            cuisine = "Himalayan",
            imageUrl = StitchImages.CAT_MOMOS,
            prepTimeMinutes = 25,
            cookTimeMinutes = 15,
            difficulty = "Medium",
            servings = 4,
            tags = listOf("Snacks", "High protein"),
            ingredients = listOf(
                Ingredient("Dumpling wrappers", "24 pcs"),
                Ingredient("Minced chicken & cabbage", "400 g"),
                Ingredient("Ginger, garlic & scallions", "3 tbsp"),
            ),
            steps = listOf(
                CookingStep(1, "Fill & pleat dumplings", "Spoon spiced chicken filling into wrappers and pleat neatly.", 15),
                CookingStep(2, "Steam & serve", "Steam 12 minutes until glossy; serve with chili chutney.", 12, imageUrl = StitchImages.CAT_MOMOS),
            ),
        ),
        Recipe(
            id = "molten-chocolate-tiramisu-tart",
            title = "Dark Chocolate Espresso Tart",
            description = "Rich 70% dark chocolate ganache infused with espresso in a crisp cocoa almond crust.",
            category = "Desserts",
            cuisine = "French Pastry",
            imageUrl = StitchImages.CAT_DESSERTS,
            prepTimeMinutes = 20,
            cookTimeMinutes = 15,
            difficulty = "Medium",
            servings = 6,
            tags = listOf("Desserts"),
            ingredients = listOf(
                Ingredient("70% dark chocolate", "220 g"),
                Ingredient("Heavy whipping cream", "240 ml"),
                Ingredient("Fresh espresso", "30 ml"),
            ),
            steps = listOf(
                CookingStep(1, "Whisk warm espresso ganache", "Pour simmered cream and espresso over dark chocolate until glossy.", 8),
                CookingStep(2, "Pour & chill", "Pour into tart crust and chill 2 hours until silky set.", 12, imageUrl = StitchImages.CAT_DESSERTS),
            ),
        ),
    )
}
