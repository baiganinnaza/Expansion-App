package com.example.expansionapp.ai.prompts

/**
 * Web UI Prompts - NO ANDROID/KOTLIN CODE
 * All prompts focused on HTML/CSS/JavaScript generation
 */
object UIPrompts {

    const val WEB_UI_GENERATION = """
        Generate HTML/CSS/JavaScript web UI code following these principles:
        
        1. Use semantic HTML5 elements
        2. Implement responsive CSS with modern techniques
        3. Use proper JavaScript for interactivity
        4. Follow web accessibility guidelines
        5. Optimize for performance and modern browsers
        
        STRUCTURE:
        - Use semantic tags: <header>, <main>, <section>, <article>, <nav>, <aside>, <footer>
        - Apply proper CSS classes and IDs
        - Use CSS Grid and Flexbox for layouts
        - Implement proper event handling in JavaScript
    """

    const val COLOR_CUSTOMIZATION = """
        For color customization requests:
        
        SUPPORTED FORMATS:
        - Hex colors (#RRGGBB, #RGB)
        - RGB/RGBA colors (rgb(r,g,b), rgba(r,g,b,a))
        - HSL/HSLA colors (hsl(h,s%,l%), hsla(h,s%,l%,a))
        - Named colors (red, blue, green, etc.)
        - CSS custom properties (--primary-color, --secondary-color)
        
        Generate CSS-compatible color schemes with custom properties.
    """

    const val LAYOUT_MODIFICATION = """
        For layout modifications:
        
        CSS PROPERTIES:
        - Display (flex, grid, block, inline-block, none)
        - Flexbox (justify-content, align-items, flex-direction, flex-wrap)
        - Grid (grid-template-columns, grid-template-rows, gap)
        - Positioning (relative, absolute, fixed, sticky)
        - Spacing (margin, padding with px, em, rem, %, vh, vw)
        - Sizing (width, height, max-width, min-height, etc.)
    """

    const val COMPONENT_STYLING = """
        Style web components with:
        
        - Border (border-width, border-style, border-color, border-radius)
        - Box Shadow (box-shadow for depth and elevation)
        - Background (background-color, background-image, gradients)
        - Typography (font-family, font-size, font-weight, line-height, letter-spacing)
        - Transitions (transition, transform for animations)
        - Pseudo-classes (:hover, :focus, :active, :visited)
        - Pseudo-elements (::before, ::after)
    """

    const val RESPONSIVE_DESIGN = """
        Make web UI responsive:
        
        1. Use CSS Media Queries (@media screen and (max-width: ...))
        2. Use relative units (rem, em, %, vw, vh)
        3. Implement mobile-first design approach
        4. Use CSS Grid and Flexbox for flexible layouts
        5. Handle different viewport sizes
        6. Optimize images with responsive techniques
        7. Use CSS clamp() for fluid typography
    """

    const val ACCESSIBILITY = """
        Ensure web accessibility:
        
        1. Add alt attributes for images
        2. Use proper semantic HTML elements
        3. Ensure sufficient color contrast
        4. Make interactive elements keyboard accessible
        5. Add ARIA labels and roles where needed
        6. Use proper heading hierarchy (h1-h6)
        7. Provide focus indicators
        8. Support screen readers
    """

    fun generateCSSRules(
        width: String? = null,
        height: String? = null,
        padding: String? = null,
        background: String? = null,
        clickable: Boolean = false
    ): String {
        val rules = mutableListOf<String>()

        width?.let { rules.add("width: $it") }
        height?.let { rules.add("height: $it") }
        padding?.let { rules.add("padding: $it") }
        background?.let { rules.add("background: $it") }
        if (clickable) {
            rules.add("cursor: pointer")
            rules.add("user-select: none")
        }

        return if (rules.isNotEmpty()) {
            "{\n  " + rules.joinToString(";\n  ") + ";\n}"
        } else {
            "{}"
        }
    }
}