import openpyxl
from PIL import Image, ImageDraw, ImageFont

# 1. Create Sample Excel
wb = openpyxl.Workbook()
ws = wb.active
ws.title = "Data"
ws.append(["NAME", "DATE", "COURSE", "EMAIL"])
ws.append(["Alice Smith", "2026-05-14", "JavaFX Mastery", "alice@example.com"])
ws.append(["Bob Johnson", "2026-05-14", "JavaFX Mastery", "bob@example.com"])
wb.save("sample_data.xlsx")
print("sample_data.xlsx created.")

# 2. Create Sample Template Image
width, height = 1200, 800
img = Image.new('RGB', (width, height), color=(240, 248, 255))
draw = ImageDraw.Draw(img)

# Draw some borders
draw.rectangle([20, 20, width-20, height-20], outline=(100, 149, 237), width=10)
draw.rectangle([30, 30, width-30, height-30], outline=(100, 149, 237), width=2)

# Save
img.save("sample_template.png")
print("sample_template.png created.")
