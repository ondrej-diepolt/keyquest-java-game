from PIL import Image

# Načti obrázek
image = Image.open("koruna.png")

tile_width, tile_height = 32, 32

# Výpočet počtu sloupců a řádků
columns = image.width // tile_width   # 256 / 32 = 8
rows = image.height // tile_height   # 192 / 32 = 6

# Iterace přes dlaždice
for row in range(rows):       # 0 až 5
    for col in range(columns):  # 0 až 7
        # Výpočet pozice v pixelech
        x = col * tile_width
        y = image.height - (row + 1) * tile_height  # Y počítáme odspodu!

        box = (x, y, x + tile_width, y + tile_height)
        tile = image.crop(box)

        # Pojmenuj jako R_C, např. 1_1, 2_1, atd.
        filename = f"{row + 1}_{col + 1}.png"
        tile.save(filename)

print("Hotovo! Dlaždice jsou uložené v aktuálním adresáři.")
