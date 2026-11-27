"""
Icon generation script for Ceylon Explorer
Generates:
1. res/drawable/ic_launcher_background.xml
2. res/drawable/ic_launcher_foreground.xml
3. res/drawable/ic_launcher_monochrome.xml
4. res/mipmap-anydpi/ic_launcher.xml
5. res/mipmap-anydpi/ic_launcher_round.xml
6. res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.webp
7. res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher_round.webp
"""

import os
import math
from PIL import Image, ImageDraw, ImageFilter, ImageFont

PROJECT_ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
RES_DIR = os.path.join(PROJECT_ROOT, "app", "src", "main", "res")
ARTIFACT_DIR = r"C:\Users\User\.gemini\antigravity-ide\brain\0ac937e9-94b7-412b-a19f-f2878038f0af"

DENSITIES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

# 1. Generate Vector Drawables

BACKGROUND_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    
    <!-- Base Background with Rich Emerald Gradient -->
    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:startX="18"
                android:startY="10"
                android:endX="90"
                android:endY="98"
                android:type="linear">
                <item android:offset="0.0" android:color="#073B30" />
                <item android:offset="0.4" android:color="#0A5243" />
                <item android:offset="0.75" android:color="#087F5B" />
                <item android:offset="1.0" android:color="#136F58" />
            </gradient>
        </aapt:attr>
    </path>

    <!-- Subtle Ceylon Highland Topographical Contours -->
    <!-- Lower Left Hill Wave -->
    <path
        android:pathData="M-5,108 C15,92 38,98 56,113 L-5,115 Z"
        android:fillColor="#0D000000" />
    <path
        android:pathData="M-5,92 C20,78 45,86 65,108"
        android:strokeWidth="0.75"
        android:strokeColor="#18FFFFFF"
        android:fillColor="#00000000" />
    <path
        android:pathData="M-5,78 C25,65 52,74 74,98"
        android:strokeWidth="0.75"
        android:strokeColor="#10FFFFFF"
        android:fillColor="#00000000" />

    <!-- Upper Right Mist Wave -->
    <path
        android:pathData="M48,-5 C68,18 88,14 113,32"
        android:strokeWidth="0.75"
        android:strokeColor="#12FFFFFF"
        android:fillColor="#00000000" />
    <path
        android:pathData="M60,-5 C78,10 95,8 113,20"
        android:strokeWidth="0.75"
        android:strokeColor="#0AFFFFFF"
        android:fillColor="#00000000" />

</vector>
"""

FOREGROUND_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">

    <!-- ALL VISUAL ELEMENTS STRICTLY CONFINED WITHIN 66dp SAFE ZONE (Radius 33dp around center 54,54) -->

    <!-- 1. Rising Golden Sun (Dawn of Sri Lanka) -->
    <!-- Sun Disc behind the central peak -->
    <path android:pathData="M45.5,47 A8.5,8.5 0 0,1 62.5,47 Z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:startX="54"
                android:startY="38.5"
                android:endX="54"
                android:endY="47"
                android:type="linear">
                <item android:offset="0.0" android:color="#FFE082" />
                <item android:offset="0.5" android:color="#F5B041" />
                <item android:offset="1.0" android:color="#E9AE45" />
            </gradient>
        </aapt:attr>
    </path>

    <!-- Delicate Radiant Sun Rays -->
    <path
        android:pathData="M54,34 L54,36.5"
        android:strokeWidth="1.2"
        android:strokeColor="#FBBF24"
        android:strokeLineCap="round" />
    <path
        android:pathData="M59.5,35.5 L58,37.5"
        android:strokeWidth="1.2"
        android:strokeColor="#FBBF24"
        android:strokeLineCap="round" />
    <path
        android:pathData="M48.5,35.5 L50,37.5"
        android:strokeWidth="1.2"
        android:strokeColor="#FBBF24"
        android:strokeLineCap="round" />
    <path
        android:pathData="M63.5,39 L61.5,40.5"
        android:strokeWidth="1.2"
        android:strokeColor="#FBBF24"
        android:strokeLineCap="round" />
    <path
        android:pathData="M44.5,39 L46.5,40.5"
        android:strokeWidth="1.2"
        android:strokeColor="#FBBF24"
        android:strokeLineCap="round" />

    <!-- 2. Outer Circular Crest & Ceylon Tea Leaf Contour -->
    <!-- Elegant Circular Ring (Radius 27dp centered at 54,54, bounds: 27..81 -> well within 21..87 safe zone) -->
    <path
        android:pathData="M54,27 A27,27 0 1,0 77,40"
        android:strokeWidth="1.6"
        android:strokeColor="#6EE7B7"
        android:fillColor="#00000000"
        android:strokeLineCap="round" />
    
    <path
        android:pathData="M77,40 A27,27 0 0,0 54,27"
        android:strokeWidth="1.6"
        android:strokeColor="#A7F3D0"
        android:fillColor="#00000000"
        android:strokeLineCap="round" />

    <!-- Stylized Ceylon Tea Leaf across the upper rim -->
    <path
        android:pathData="M49,27 C56,22 69,24 75,32 C71,36 60,35 49,27 Z"
        android:fillColor="#336EE7B7"
        android:strokeWidth="1.3"
        android:strokeColor="#A7F3D0" />
    <path
        android:pathData="M53,26 C60,27 68,30 73,33"
        android:strokeWidth="0.8"
        android:strokeColor="#D1FAE5"
        android:fillColor="#00000000" />

    <!-- 3. Layered Highland Mountains (Central Highlands / Pidurutalagala & Ella Rock) -->
    <!-- Background Misty Mountain Ridge -->
    <path
        android:pathData="M27.5,63.5 L36,54 L44.5,61.5 L54,51 L63.5,61.5 L72,54 L80.5,63.5 Z"
        android:fillColor="#4034D399" />

    <!-- Main Majestic Central Mountain Peak (Apex at 54, 43.5) -->
    <!-- Left Shadow Facet (Deep Forest Emerald) -->
    <path
        android:pathData="M54,43.5 L32,65.5 L54,65.5 Z"
        android:fillColor="#064E3B" />
    <!-- Right Illuminated Facet (Lush Ceylon Tea Slope) -->
    <path
        android:pathData="M54,43.5 L54,65.5 L76,65.5 Z"
        android:fillColor="#10B981" />
    <!-- Ridge Highlight Line -->
    <path
        android:pathData="M54,43.5 L54,65.5"
        android:strokeWidth="0.8"
        android:strokeColor="#E6FFFA" />

    <!-- 4. Exploration Compass Star (Travel & Discovery Symbol) -->
    <!-- Positioned proudly at center (54, 62.5) -->
    <!-- North Pointer (Pointing to the apex) -->
    <path
        android:pathData="M54,47.5 L51.5,59.5 L54,62.5 Z"
        android:fillColor="#FFFFFF" />
    <path
        android:pathData="M54,47.5 L54,62.5 L56.5,59.5 Z"
        android:fillColor="#F59E0B" />

    <!-- South Pointer -->
    <path
        android:pathData="M54,77.5 L51.5,65.5 L54,62.5 Z"
        android:fillColor="#E2E8F0" />
    <path
        android:pathData="M54,77.5 L54,62.5 L56.5,65.5 Z"
        android:fillColor="#047857" />

    <!-- East Pointer -->
    <path
        android:pathData="M69,62.5 L57,60 L54,62.5 Z"
        android:fillColor="#FFFFFF" />
    <path
        android:pathData="M69,62.5 L54,62.5 L57,65 Z"
        android:fillColor="#E9AE45" />

    <!-- West Pointer -->
    <path
        android:pathData="M39,62.5 L54,62.5 L51,60 Z"
        android:fillColor="#FFFFFF" />
    <path
        android:pathData="M39,62.5 L51,65 L54,62.5 Z"
        android:fillColor="#34D399" />

    <!-- Diagonal Secondary Pointers (NE, NW, SE, SW) -->
    <path
        android:pathData="M54,62.5 L62,54.5 L57,60 Z"
        android:fillColor="#6EE7B7" />
    <path
        android:pathData="M54,62.5 L51,60 L46,54.5 Z"
        android:fillColor="#A7F3D0" />
    <path
        android:pathData="M54,62.5 L57,65 L62,70.5 Z"
        android:fillColor="#34D399" />
    <path
        android:pathData="M54,62.5 L46,70.5 L51,65 Z"
        android:fillColor="#6EE7B7" />

    <!-- Compass Core Pivot Pin -->
    <path
        android:pathData="M54,60.5 A2,2 0 1,1 53.99,60.5 Z"
        android:fillColor="#FFFFFF" />
    <path
        android:pathData="M54,61.5 A1,1 0 1,1 53.99,61.5 Z"
        android:fillColor="#064E3B" />

    <!-- 5. Base Oceanic Wave / Tea Valley Curve -->
    <path
        android:pathData="M32,69.5 C42,75.5 66,75.5 76,69.5"
        android:strokeWidth="1.5"
        android:strokeColor="#34D399"
        android:fillColor="#00000000"
        android:strokeLineCap="round" />
    <path
        android:pathData="M37,73.5 C45,78 63,78 71,73.5"
        android:strokeWidth="1.0"
        android:strokeColor="#6EE7B7"
        android:fillColor="#00000000"
        android:strokeLineCap="round" />

</vector>
"""

MONOCHROME_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">

    <!-- Android 13+ Themed Icons Silhouette -->
    <!-- Sun -->
    <path
        android:pathData="M45.5,47 A8.5,8.5 0 0,1 62.5,47 Z"
        android:fillColor="#B3FFFFFF" />
    <path
        android:pathData="M54,34 L54,36.5 M59.5,35.5 L58,37.5 M48.5,35.5 L50,37.5 M63.5,39 L61.5,40.5 M44.5,39 L46.5,40.5"
        android:strokeWidth="1.2"
        android:strokeColor="#FFFFFF"
        android:strokeLineCap="round" />

    <!-- Outer Crest Ring & Leaf -->
    <path
        android:pathData="M54,27 A27,27 0 1,0 77,40 M77,40 A27,27 0 0,0 54,27"
        android:strokeWidth="1.6"
        android:strokeColor="#FFFFFF"
        android:fillColor="#00000000"
        android:strokeLineCap="round" />
    <path
        android:pathData="M49,27 C56,22 69,24 75,32 C71,36 60,35 49,27 Z"
        android:fillColor="#4DFFFFFF"
        android:strokeWidth="1.3"
        android:strokeColor="#FFFFFF" />

    <!-- Mountains -->
    <path
        android:pathData="M27.5,63.5 L36,54 L44.5,61.5 L54,51 L63.5,61.5 L72,54 L80.5,63.5 Z"
        android:fillColor="#33FFFFFF" />
    <path
        android:pathData="M54,43.5 L32,65.5 L54,65.5 Z"
        android:fillColor="#80FFFFFF" />
    <path
        android:pathData="M54,43.5 L54,65.5 L76,65.5 Z"
        android:fillColor="#CCFFFFFF" />
    <path
        android:pathData="M54,43.5 L54,65.5"
        android:strokeWidth="0.8"
        android:strokeColor="#FFFFFF" />

    <!-- Compass -->
    <path
        android:pathData="M54,47.5 L51.5,59.5 L54,62.5 Z"
        android:fillColor="#FFFFFF" />
    <path
        android:pathData="M54,47.5 L54,62.5 L56.5,59.5 Z"
        android:fillColor="#99FFFFFF" />
    <path
        android:pathData="M54,77.5 L51.5,65.5 L54,62.5 Z"
        android:fillColor="#B3FFFFFF" />
    <path
        android:pathData="M54,77.5 L54,62.5 L56.5,65.5 Z"
        android:fillColor="#80FFFFFF" />
    <path
        android:pathData="M69,62.5 L57,60 L54,62.5 Z"
        android:fillColor="#FFFFFF" />
    <path
        android:pathData="M69,62.5 L54,62.5 L57,65 Z"
        android:fillColor="#99FFFFFF" />
    <path
        android:pathData="M39,62.5 L54,62.5 L51,60 Z"
        android:fillColor="#FFFFFF" />
    <path
        android:pathData="M39,62.5 L51,65 L54,62.5 Z"
        android:fillColor="#99FFFFFF" />
    <path
        android:pathData="M54,62.5 L62,54.5 L57,60 Z M54,62.5 L51,60 L46,54.5 Z M54,62.5 L57,65 L62,70.5 Z M54,62.5 L46,70.5 L51,65 Z"
        android:fillColor="#B3FFFFFF" />
    <path
        android:pathData="M54,60.5 A2,2 0 1,1 53.99,60.5 Z"
        android:fillColor="#FFFFFF" />

    <!-- Waves -->
    <path
        android:pathData="M32,69.5 C42,75.5 66,75.5 76,69.5 M37,73.5 C45,78 63,78 71,73.5"
        android:strokeWidth="1.3"
        android:strokeColor="#FFFFFF"
        android:fillColor="#00000000"
        android:strokeLineCap="round" />

</vector>
"""

ADAPTIVE_ICON_XML = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
"""


def render_high_res_master_graphics():
    """
    Renders high-res 1024x1024 raster master graphics:
    1. Square / Squircle app icon with emerald gradient, safe zone padding, and emblem
    2. Circular round launcher icon
    3. Adaptive foreground with transparent background
    """
    scale = 10  # 108dp * 10 = 1080px
    canvas_size = 1080

    # Gradient background
    bg = Image.new("RGBA", (canvas_size, canvas_size))
    # Diagonal gradient from top-left (7, 59, 48) to bottom-right (19, 111, 88)
    for y in range(canvas_size):
        for x in range(canvas_size):
            # normalized factor along diagonal
            factor = (x * 0.7 + y * 0.7) / (canvas_size * 1.4)
            r = int(7 * (1 - factor) + 19 * factor)
            g = int(59 * (1 - factor) + 120 * factor)
            b = int(48 * (1 - factor) + 90 * factor)
            bg.putpixel((x, y), (r, g, b, 255))

    # Add soft diagonal highland contour waves
    bg_draw = ImageDraw.Draw(bg)
    for offset in [-100, 0, 100, 200]:
        bg_draw.arc(
            [-200 + offset, 400 + offset, 800 + offset, 1400 + offset],
            start=200,
            end=320,
            fill=(255, 255, 255, 18),
            width=8,
        )

    # Master Foreground Emblem (transparent)
    fg = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(fg)

    cx, cy = 540, 540

    # 1. Sun (center at 540, 470, radius 85)
    sun_bbox = [cx - 85, 470 - 85, cx + 85, 470 + 85]
    draw.pieslice(sun_bbox, start=180, end=360, fill=(245, 176, 65, 255))
    # Inner sun highlight
    draw.pieslice(
        [cx - 55, 470 - 55, cx + 55, 470 + 55],
        start=180,
        end=360,
        fill=(255, 224, 130, 255),
    )

    # Sun rays
    for angle_deg in [-150, -125, -90, -55, -30]:
        rad = math.radians(angle_deg)
        x1 = cx + int(115 * math.cos(rad))
        y1 = 470 + int(115 * math.sin(rad))
        x2 = cx + int(140 * math.cos(rad))
        y2 = 470 + int(140 * math.sin(rad))
        draw.line([(x1, y1), (x2, y2)], fill=(251, 191, 36, 255), width=12)

    # 2. Outer Crest Ring (radius 270px)
    ring_bbox = [cx - 270, cy - 270, cx + 270, cy + 270]
    draw.ellipse(ring_bbox, outline=(110, 231, 183, 255), width=16)

    # Leaf across the top right
    leaf_pts = [
        (cx - 50, cy - 270),
        (cx + 60, cy - 320),
        (cx + 170, cy - 220),
        (cx + 210, cy - 140),
        (cx + 100, cy - 190),
    ]
    draw.polygon(leaf_pts, fill=(52, 211, 153, 90), outline=(167, 243, 208, 255))
    draw.line(
        [(cx - 20, cy - 270), (cx + 160, cy - 180)],
        fill=(209, 250, 229, 255),
        width=8,
    )

    # 3. Layered Highland Mountains
    # Secondary ridge
    back_mountain = [
        (275, 635),
        (360, 540),
        (445, 615),
        (540, 510),
        (635, 615),
        (720, 540),
        (805, 635),
    ]
    draw.polygon(back_mountain, fill=(52, 211, 153, 90))

    # Main Central Mountain (Apex at 540, 435)
    # Left shadow facet
    draw.polygon(
        [(540, 435), (320, 655), (540, 655)],
        fill=(6, 78, 59, 255),
        outline=(6, 78, 59, 255),
    )
    # Right illuminated slope
    draw.polygon(
        [(540, 435), (540, 655), (760, 655)],
        fill=(16, 185, 129, 255),
        outline=(16, 185, 129, 255),
    )
    # Ridge spine highlight
    draw.line([(540, 435), (540, 655)], fill=(230, 255, 250, 255), width=8)

    # 4. Exploration Compass Star (Apex at 540, 625)
    star_cx, star_cy = 540, 625

    # North pointer (apex at 540, 475)
    draw.polygon(
        [(star_cx, 475), (star_cx - 25, 595), (star_cx, star_cy)],
        fill=(255, 255, 255, 255),
    )
    draw.polygon(
        [(star_cx, 475), (star_cx, star_cy), (star_cx + 25, 595)],
        fill=(245, 158, 11, 255),
    )

    # South pointer (apex at 540, 775)
    draw.polygon(
        [(star_cx, 775), (star_cx - 25, 655), (star_cx, star_cy)],
        fill=(226, 232, 240, 255),
    )
    draw.polygon(
        [(star_cx, 775), (star_cx, star_cy), (star_cx + 25, 655)],
        fill=(4, 120, 87, 255),
    )

    # East pointer (apex at 690, 625)
    draw.polygon(
        [(690, star_cy), (star_cx + 30, 600), (star_cx, star_cy)],
        fill=(255, 255, 255, 255),
    )
    draw.polygon(
        [(690, star_cy), (star_cx, star_cy), (star_cx + 30, 650)],
        fill=(233, 174, 69, 255),
    )

    # West pointer (apex at 390, 625)
    draw.polygon(
        [(390, star_cy), (star_cx, star_cy), (star_cx - 30, 600)],
        fill=(255, 255, 255, 255),
    )
    draw.polygon(
        [(390, star_cy), (star_cx - 30, 650), (star_cx, star_cy)],
        fill=(52, 211, 153, 255),
    )

    # Diagonal pointers
    draw.polygon(
        [(star_cx, star_cy), (620, 545), (570, 600)], fill=(110, 231, 183, 255)
    )
    draw.polygon(
        [(star_cx, star_cy), (510, 600), (460, 545)], fill=(167, 243, 208, 255)
    )
    draw.polygon(
        [(star_cx, star_cy), (570, 650), (620, 705)], fill=(52, 211, 153, 255)
    )
    draw.polygon(
        [(star_cx, star_cy), (460, 705), (510, 650)], fill=(110, 231, 183, 255)
    )

    # Compass pivot jewel
    draw.ellipse(
        [star_cx - 20, star_cy - 20, star_cx + 20, star_cy + 20],
        fill=(255, 255, 255, 255),
    )
    draw.ellipse(
        [star_cx - 10, star_cy - 10, star_cx + 10, star_cy + 10],
        fill=(6, 78, 59, 255),
    )

    # 5. Base Oceanic & Tea Contour Waves
    draw.arc(
        [cx - 220, cy + 155, cx + 220, cy + 245],
        start=0,
        end=180,
        fill=(52, 211, 153, 255),
        width=15,
    )
    draw.arc(
        [cx - 170, cy + 195, cx + 170, cy + 265],
        start=0,
        end=180,
        fill=(110, 231, 183, 255),
        width=10,
    )

    # Composite full master icon
    composite_full = Image.alpha_composite(bg, fg)

    # Create Squircle / Rounded Rectangle for legacy square icon
    # Standard squircle mask
    squircle_mask = Image.new("L", (canvas_size, canvas_size), 0)
    squircle_draw = ImageDraw.Draw(squircle_mask)
    squircle_draw.rounded_rectangle(
        [40, 40, canvas_size - 40, canvas_size - 40], radius=220, fill=255
    )

    master_squircle = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
    master_squircle.paste(composite_full, (0, 0), squircle_mask)

    # Create Circle for legacy round icon
    circle_mask = Image.new("L", (canvas_size, canvas_size), 0)
    circle_draw = ImageDraw.Draw(circle_mask)
    circle_draw.ellipse(
        [40, 40, canvas_size - 40, canvas_size - 40], fill=255
    )

    master_round = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
    master_round.paste(composite_full, (0, 0), circle_mask)

    # Save artifacts for preview
    os.makedirs(ARTIFACT_DIR, exist_ok=True)
    master_squircle.save(
        os.path.join(ARTIFACT_DIR, "icon_master_squircle.png"), "PNG"
    )
    master_round.save(
        os.path.join(ARTIFACT_DIR, "icon_master_round.png"), "PNG"
    )
    composite_full.save(
        os.path.join(ARTIFACT_DIR, "icon_master_adaptive_preview.png"), "PNG"
    )

    print("Master graphics generated and saved to artifacts.")
    return master_squircle, master_round, composite_full


def generate_all_resources():
    print("Writing vector XML resources...")
    # 1. Write Drawables
    drawable_dir = os.path.join(RES_DIR, "drawable")
    os.makedirs(drawable_dir, exist_ok=True)

    with open(
        os.path.join(drawable_dir, "ic_launcher_background.xml"),
        "w",
        encoding="utf-8",
    ) as f:
        f.write(BACKGROUND_XML)
    print("Wrote ic_launcher_background.xml")

    with open(
        os.path.join(drawable_dir, "ic_launcher_foreground.xml"),
        "w",
        encoding="utf-8",
    ) as f:
        f.write(FOREGROUND_XML)
    print("Wrote ic_launcher_foreground.xml")

    with open(
        os.path.join(drawable_dir, "ic_launcher_monochrome.xml"),
        "w",
        encoding="utf-8",
    ) as f:
        f.write(MONOCHROME_XML)
    print("Wrote ic_launcher_monochrome.xml")

    # 2. Write mipmap-anydpi and mipmap-anydpi-v26
    for folder in ["mipmap-anydpi", "mipmap-anydpi-v26"]:
        anydpi_dir = os.path.join(RES_DIR, folder)
        os.makedirs(anydpi_dir, exist_ok=True)
        with open(
            os.path.join(anydpi_dir, "ic_launcher.xml"), "w", encoding="utf-8"
        ) as f:
            f.write(ADAPTIVE_ICON_XML)
        with open(
            os.path.join(anydpi_dir, "ic_launcher_round.xml"),
            "w",
            encoding="utf-8",
        ) as f:
            f.write(ADAPTIVE_ICON_XML)
        print(f"Wrote adaptive icon configs in {folder}")

    # 3. Render and save density webp files
    master_squircle, master_round, _ = render_high_res_master_graphics()

    for folder, size in DENSITIES.items():
        density_dir = os.path.join(RES_DIR, folder)
        os.makedirs(density_dir, exist_ok=True)

        # Standard icon
        icon_resized = master_squircle.resize((size, size), Image.Resampling.LANCZOS)
        icon_path = os.path.join(density_dir, "ic_launcher.webp")
        icon_resized.save(icon_path, "WEBP", quality=95)

        # Round icon
        round_resized = master_round.resize((size, size), Image.Resampling.LANCZOS)
        round_path = os.path.join(density_dir, "ic_launcher_round.webp")
        round_resized.save(round_path, "WEBP", quality=95)

        print(f"Generated {folder}: ic_launcher.webp & ic_launcher_round.webp ({size}x{size}px)")


if __name__ == "__main__":
    generate_all_resources()
    print("All Ceylon Explorer icon resources successfully generated!")
