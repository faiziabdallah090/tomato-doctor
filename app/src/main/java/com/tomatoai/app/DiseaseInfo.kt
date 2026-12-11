package com.tomatoai.app

/** Class id of the "Healthy" class in the model (see TomatoYoloDetector.CLASS_NAMES). */
const val HEALTHY_CLASS_ID = 5

data class DiseaseInfo(
    val nameEn: String,          // must match TomatoYoloDetector.CLASS_NAMES
    val summary: String,
    val symptoms: List<String>,
    val causes: String,
    val treatment: List<String>
)

val diseaseInfoList: List<DiseaseInfo> = listOf(
    DiseaseInfo(
        nameEn = "Anthracnose",
        summary = "A fungal disease that mostly affects ripe fruit and causes sunken spots.",
        symptoms = listOf(
            "Dark, sunken, circular spots on the fruit",
            "Concentric rings inside the spot as the disease progresses",
            "Pink or orange spore masses in humid weather"
        ),
        causes = "Fungi of the genus Colletotrichum, spread by rain splash, overhead irrigation and infected plant debris.",
        treatment = listOf(
            "Pick infected fruits and remove them from the field",
            "Avoid overhead irrigation and keep good air circulation",
            "Rotate crops over several seasons",
            "Harvest fruits on time and do not let them over-ripen",
            "Ask an agricultural engineer which fungicide is permitted locally"
        )
    ),
    DiseaseInfo(
        nameEn = "Blossom End Rot",
        summary = "A non-infectious physiological disorder caused by calcium deficiency in the fruit tissue.",
        symptoms = listOf(
            "A dark brown, leathery, sunken patch at the end opposite the stem",
            "The patch grows as the fruit grows",
            "Secondary rots may appear later"
        ),
        causes = "Usually irregular watering or intermittent drought, so calcium does not reach the fruit even when the soil contains it. Excess nitrogen fertilizer makes the problem worse.",
        treatment = listOf(
            "Water regularly; do not let the soil dry out and then flood it",
            "Use mulch to keep soil moisture steady",
            "Avoid excess nitrogen fertilizers",
            "Check soil pH and add calcium only when a deficiency is confirmed",
            "Remove affected fruits so the plant feeds the healthy ones"
        )
    ),
    DiseaseInfo(
        nameEn = "Cracking",
        summary = "Splits in the fruit skin that open the door to secondary rots.",
        symptoms = listOf(
            "Radial or concentric cracks around the stem",
            "Cracks may be shallow or deep",
            "The fruit may rot later if fungi get in"
        ),
        causes = "The fruit takes up a lot of water suddenly after a dry period, or temperature and humidity change sharply.",
        treatment = listOf(
            "Water regularly and avoid large swings in moisture",
            "Mulch the soil to keep it evenly moist",
            "Choose crack-resistant varieties",
            "Harvest fruits on time",
            "Use cracked fruits quickly, or remove them if they start to rot"
        )
    ),
    DiseaseInfo(
        nameEn = "Early Blight",
        summary = "A common fungal disease that starts on the lower leaves and can also affect fruits and stems.",
        symptoms = listOf(
            "Dark brown spots with concentric rings (target-like) on the leaves",
            "Yellowing around the spots, then leaf drop",
            "Dark sunken spots near the stem end of the fruit"
        ),
        causes = "The fungus Alternaria solani, which survives in plant debris and soil and thrives in warm, humid weather.",
        treatment = listOf(
            "Remove infected lower leaves and dispose of them",
            "Rotate crops; do not plant tomatoes in the same place every season",
            "Water at the base (drip irrigation) and keep the leaves dry",
            "Space and stake the plants for better air flow",
            "Ask an agricultural engineer about a suitable fungicide"
        )
    ),
    DiseaseInfo(
        nameEn = "Fruitworm",
        summary = "Insect larvae that bore into the fruit and feed from the inside.",
        symptoms = listOf(
            "Holes in the fruit surrounded by larval droppings",
            "Internal rot and softening of the fruit",
            "Damaged fruits may fall before ripening"
        ),
        causes = "Moth larvae such as Helicoverpa; the females lay eggs on flowers and young fruits.",
        treatment = listOf(
            "Inspect the plants regularly, especially flowers and young fruits",
            "Collect damaged fruits and dispose of them away from the field",
            "Use pheromone traps to monitor the pest",
            "Biological control (for example Bt bacteria) and natural enemies can help",
            "Follow an agricultural engineer's advice before using any pesticide"
        )
    ),
    DiseaseInfo(
        nameEn = "Healthy",
        summary = "The model found no signs of the diseases it was trained on.",
        symptoms = listOf(
            "Normal colour and shape, with no spots, cracks or holes"
        ),
        causes = "This does not rule out other diseases or hidden problems; the model covers only eight conditions.",
        treatment = listOf(
            "Keep watering regularly and the air circulation good",
            "Inspect the plants regularly to spot changes early",
            "Keep the field clean and remove plant debris"
        )
    ),
    DiseaseInfo(
        nameEn = "Late Blight",
        summary = "A serious, fast-spreading disease, especially in cool, wet weather.",
        symptoms = listOf(
            "Large greasy grey-green to brown blotches on leaves and stems",
            "White fuzzy growth under the leaves in high humidity",
            "Firm brown, greasy-looking patches on the fruit"
        ),
        causes = "The organism Phytophthora infestans, spread by wind and rain and favoured by cool, humid weather.",
        treatment = listOf(
            "Act quickly: remove infected plants or parts and dispose of them (do not compost them)",
            "Avoid overhead irrigation and improve ventilation",
            "Do not store infected fruits together with healthy ones",
            "Ask an agricultural engineer immediately about a preventive control programme suited to your region"
        )
    ),
    DiseaseInfo(
        nameEn = "Mold",
        summary = "Fungal growth on the fruit that makes it soft and spoiled.",
        symptoms = listOf(
            "Fuzzy grey, white or green growth on the fruit surface",
            "Softness and decay of the tissue",
            "An unusual smell in advanced cases"
        ),
        causes = "High humidity, poor air circulation and wounds on the fruit that let fungi grow.",
        treatment = listOf(
            "Remove moldy fruits immediately so the mold does not spread",
            "Improve ventilation and reduce humidity around the plants",
            "Avoid wounding the fruits when picking and transporting them",
            "Do not store fruits while they are wet"
        )
    )
)

fun diseaseInfo(classId: Int): DiseaseInfo? {
    val name = TomatoYoloDetector.CLASS_NAMES.getOrNull(classId) ?: return null
    return diseaseInfoList.firstOrNull { it.nameEn == name }
}

fun diseaseName(classId: Int): String =
    diseaseInfo(classId)?.nameEn ?: "Unknown condition"

fun diseaseAdvice(classId: Int): String = when (classId) {
    0 -> "Isolate the infected fruits."
    1 -> "Keep watering regular and check calcium levels."
    2 -> "Avoid sudden changes in watering."
    3 -> "Inspect the plant and remove infected parts."
    4 -> "Check the fruit for signs of insects."
    5 -> "The model found no signs of the disease classes it was trained on."
    6 -> "Inspect the whole plant and ask for agronomic confirmation."
    7 -> "Isolate the moldy fruits."
    else -> "Please scan again."
}
