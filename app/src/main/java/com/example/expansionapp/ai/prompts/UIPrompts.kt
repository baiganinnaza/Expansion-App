package com.example.expansionapp.ai.prompts

object UIPrompts {

    const val COMPOSE_UI_GENERATION = """
        Generate Jetpack Compose UI code following these principles:
        
        1. Use Material Design 3 components
        2. Implement responsive layouts
        3. Use proper state management
        4. Follow accessibility guidelines
        5. Optimize for performance
        
        STRUCTURE:
        - Use Column, Row, Box for layout
        - Apply proper modifiers
        - Use remember for expensive operations
        - Implement proper recomposition scope
    """

    const val COLOR_CUSTOMIZATION = """
        For color customization requests:
        
        SUPPORTED FORMATS:
        - Hex colors (#RRGGBB)
        - Material color names (Red, Blue, Green, etc.)
        - Descriptive names (ocean blue, sunset orange)
        - Theme colors (primary, secondary, tertiary)
        
        Generate MaterialTheme compatible color schemes.
    """

    const val LAYOUT_MODIFICATION = """
        For layout modifications:
        
        PROPERTIES:
        - Arrangement (Start, End, Center, SpaceBetween, SpaceAround, SpaceEvenly)
        - Alignment (Top, Bottom, CenterVertically, CenterHorizontally)
        - Padding (dp values)
        - Size (fillMaxWidth, fillMaxHeight, wrapContent, specific dp)
        - Weight (for flexible sizing)
    """

    const val COMPONENT_STYLING = """
        Style components with:
        
        - Shape (RoundedCornerShape, CircleShape, CutCornerShape)
        - Border (width, color, shape)
        - Shadow/Elevation
        - Background (color, gradient, image)
        - Typography (fontSize, fontWeight, fontFamily, letterSpacing)
        - Animation (animateColorAsState, animateDpAsState, etc.)
    """

    const val RESPONSIVE_DESIGN = """
        Make UI responsive:
        
        1. Use BoxWithConstraints for adaptive layouts
        2. Calculate sizes based on screen dimensions
        3. Use different layouts for portrait/landscape
        4. Implement proper text scaling
        5. Handle different screen densities
    """

    const val ACCESSIBILITY = """
        Ensure accessibility:
        
        1. Add contentDescription for images
        2. Use semantics modifiers
        3. Ensure proper contrast ratios
        4. Make touch targets at least 48dp
        5. Support screen readers
        6. Handle keyboard navigation
    """

    fun generateModifierChain(
        width: String? = null,
        height: String? = null,
        padding: String? = null,
        background: String? = null,
        clickable: Boolean = false
    ): String {
        val modifiers = mutableListOf<String>()

        width?.let { modifiers.add("fillMaxWidth()") }
        height?.let { modifiers.add("height($it.dp)") }
        padding?.let { modifiers.add("padding($it.dp)") }
        background?.let { modifiers.add("background(Color.parse(\"$it\"))") }
        if (clickable) modifiers.add("clickable { /* TODO */ }")

        return if (modifiers.isNotEmpty()) {
            "Modifier." + modifiers.joinToString(".")
        } else {
            "Modifier"
        }
    }
}