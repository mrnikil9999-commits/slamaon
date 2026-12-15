"""Regenerate the original pixel icon and character sheets (requires Pillow)."""
from PIL import Image, ImageDraw, ImageFont, ImageFilter
from pathlib import Path
root=Path(__file__).resolve().parents[1]/'src/main/resources/assets/slamaon'
out=root/'textures/gui'
out.mkdir(parents=True,exist_ok=True)
sheet=Image.new('RGBA',(32*12,32))
for i in range(12):
 im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im)
 def poly(p,c):d.polygon(p,fill=c)
 def box(b,c):d.rectangle(b,fill=c)
 def cube(x,y,s,top='#9b713a',left='#664021',right='#996133'):
  poly([(x,y),(x+s,y-s//2),(x+s*2,y),(x+s,y+s//2)],top)
  poly([(x,y),(x+s,y+s//2),(x+s,y+s+s//2),(x,y+s)],left)
  poly([(x+s,y+s//2),(x+s*2,y),(x+s*2,y+s),(x+s,y+s+s//2)],right)
 if i==0: # Crossed pixel swords
  for flip in [False,True]:
   def p(points):return [(31-x if flip else x,y) for x,y in points]
   poly(p([(7,25),(5,23),(23,5),(27,3),(27,7),(9,25)]),'#162a27')
   poly(p([(8,22),(7,21),(23,5),(25,5),(25,7),(10,22)]),'#e0e5c7')
   poly(p([(9,22),(8,21),(23,6),(24,6),(24,8),(10,23)]),'#9dac9d')
   poly(p([(4,22),(7,19),(13,25),(10,28)]),'#b8944f')
   poly(p([(4,27),(7,24),(9,26),(6,29)]),'#6b3926')
 elif i==1:
  cube(5,11,11,'#bd8b51','#5c3626','#8d5835');poly([(6,12),(16,17),(27,12),(27,16),(16,21),(6,16)],'#321e1c');box((15,18,18,23),'#e6c576')
 elif i==2:
  cube(2,12,8,'#ffb14f','#bd572b','#e87e30');cube(15,17,7,'#e0bc89','#867050','#b69a70');box((8,13,9,15),'#ffe3a2');box((21,18,22,20),'#fff4d5')
 elif i in [3,8]:
  cube(4,10,12,'#8bd13c','#734729','#9b653b');poly([(4,10),(16,16),(28,10),(28,16),(24,18),(22,15),(19,20),(16,21),(12,17),(8,17),(4,15)],'#55a22a')
  for x,y in [(8,19),(10,23),(20,21),(23,17),(18,25)]:box((x,y,x+1,y+1),'#bd9b64')
  if i==3:box((24,23,30,29),'#162b29');box((25,24,29,28),'#61e276');box((26,24,28,25),'#c9ffb9')
 elif i==4:
  poly([(11,3),(20,3),(20,7),(25,6),(29,12),(25,15),(29,20),(24,26),(20,24),(20,29),(11,29),(11,25),(6,27),(2,20),(6,16),(2,12),(6,6),(11,8)],'#dce0cf')
  poly([(11,7),(20,7),(25,12),(25,20),(20,25),(11,25),(6,20),(6,12)],'#97a6a0');box((12,12,19,20),'#31464c');box((14,14,17,18),'#16282f')
 elif i==5:
  poly([(7,4),(27,16),(7,28)],'#24601f');poly([(8,3),(26,15),(8,26)],'#f1ffdd');poly([(11,7),(23,15),(11,22)],'#ffffff')
 elif i==6:
  for x,y in [(13,3),(3,21),(23,21)]:box((x-2,y-2,x+5,y+5),'#84c9eb');box((x,y,x+3,y+3),'#214963')
  box((14,10,16,16),'#70aece');box((5,15,25,17),'#70aece');box((5,17,7,19),'#70aece');box((24,17,26,19),'#70aece')
 elif i==7:
  d.ellipse((3,3,29,29),fill='#1d425a',outline='#a0e9fa',width=2);d.ellipse((6,5,26,27),fill='#349acd');poly([(9,7),(16,6),(16,10),(21,12),(18,16),(13,15),(10,12)],'#8bdfb5');poly([(12,19),(18,17),(23,20),(19,25),(16,27),(15,23)],'#8bdfb5');d.arc((10,4,22,28),-90,90,fill='#c1eeec',width=1)
 elif i==9:
  poly([(17,6),(5,16),(17,26),(17,20),(28,20),(28,12),(17,12)],'#d9f4f1')
 elif i==10:
  poly([(7,5),(16,13),(25,5),(28,8),(20,16),(28,24),(25,27),(16,19),(7,27),(4,24),(12,16),(4,8)],'#d1e8e5')
 elif i==11:
  poly([(4,25),(6,14),(12,6),(27,3),(27,14),(22,24),(12,27)],'#234d2e');poly([(6,23),(8,14),(14,8),(25,5),(24,15),(19,23)],'#8bcd60');poly([(5,28),(4,26),(24,7),(25,8)],'#d9e8a4')
 # A one-pixel dark contour separates each sprite from the animated garden.
 alpha=im.getchannel('A');dilate=alpha.filter(ImageFilter.MaxFilter(3));outline=Image.new('RGBA',im.size,'#13232a');outline.putalpha(dilate);outline.alpha_composite(im)
 sheet.alpha_composite(outline,(i*32,0))
sheet.save(out/'icons.png')
characters=Image.new('RGBA',(64*3,64))
for i in range(3):
 im=Image.new('RGBA',(64,64));d=ImageDraw.Draw(im)
 colors=[('#267b53','#50c49a','#b5dd50','#792d31'),('#914b6a','#ef9fbd','#f2d896','#62465c'),('#386b72','#63bac7','#9bd59d','#43596e')][i]
 dark,light,trim,pants=colors
 # Pixel silhouette, back arm, blocky boots and armour plates.
 d.polygon([(18,23),(31,20),(46,26),(47,45),(38,48),(38,60),(28,62),(19,59),(20,47),(14,44),(12,30)],fill='#122628')
 d.rectangle((20,44,28,57),fill=pants);d.rectangle((30,43,38,57),fill=pants)
 d.rectangle((19,56,28,60),fill='#402d2f');d.rectangle((30,56,39,60),fill='#34292c')
 d.rectangle((21,47,24,55),fill='#aa4c4a');d.rectangle((32,46,34,54),fill='#aa4c4a')
 d.polygon([(19,27),(31,23),(40,28),(39,45),(28,48),(19,43)],fill=dark)
 d.polygon([(20,28),(28,31),(28,44),(20,40)],fill=light)
 d.polygon([(29,31),(38,28),(37,42),(29,46)],fill='#245347')
 d.rectangle((26,37,29,40),fill=trim);d.rectangle((20,42,38,44),fill='#9d824b')
 d.polygon([(13,27),(18,25),(23,30),(20,39),(14,38)],fill=light);d.rectangle((14,37,19,43),fill='#b9a17c')
 # Faceted emerald shoulder and a small lantern/weapon to the right.
 d.polygon([(38,26),(48,23),(55,29),(53,39),(44,41),(37,34)],fill='#144d46')
 d.polygon([(40,26),(48,24),(53,29),(46,34),(38,31)],fill=light)
 d.polygon([(46,34),(53,30),(52,38),(46,40)],fill='#2b9676')
 d.line((48,40,47,49),fill='#413824',width=2);d.rectangle((44,47,50,51),fill='#403f36');d.rectangle((46,47,49,49),fill='#d5cc9c')
 # Block head, hair and glowing eyes under a leafy crown.
 d.polygon([(21,12),(30,9),(38,14),(37,26),(29,29),(21,24)],fill='#bda477')
 d.polygon([(30,14),(38,14),(37,26),(30,29)],fill='#817651')
 d.rectangle((22,13,29,17),fill='#253c2b');d.rectangle((22,18,25,20),fill='#f1edc1');d.rectangle((27,18,29,20),fill='#e8f3cb')
 d.rectangle((23,18,24,19),fill='#2e7c56');d.rectangle((27,18,28,19),fill='#1f7152')
 d.rectangle((25,23,28,24),fill='#82493b');d.rectangle((22,21,24,22),fill='#dcaa89')
 d.polygon([(17,12),(24,9),(21,5),(28,7),(31,2),(33,9),(41,7),(38,13),(43,16),(32,16),(25,14),(18,17)],fill=dark)
 d.rectangle((20,9,24,12),fill=trim);d.rectangle((31,5,33,12),fill=trim);d.rectangle((36,10,40,12),fill=trim)
 d.rectangle((17,17,20,19),fill='#d4a9b5');d.rectangle((16,18,18,21),fill='#d4a9b5');d.rectangle((19,19,21,22),fill='#8a4153')
 d.rectangle((13,32,15,35),fill=trim);d.rectangle((17,35,18,37),fill='#d9dc94')
 characters.alpha_composite(im,(i*64,0))
characters.save(out/'avatars.png')
# Loading lettering is a texture, since the first resource load has no ready font.
font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf',25)
small=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf',9)
card=Image.new('RGBA',(384,96));d=ImageDraw.Draw(card)
label='SLAMAON';w=d.textlength(label,font=font);x=(384-w)/2
for dy in range(5,0,-1):d.text((x+1,7+dy),label,font=font,fill='#061319',stroke_width=2)
d.text((x,7),label,font=font,fill='#e2f0db',stroke_width=1,stroke_fill='#172e30')
d.line((114,45,270,45),fill='#a2d8af',width=1)
for text,y in [('MINECRAFT 26.3 / FABRIC',53),('ЗАГРУЗКА РЕСУРСОВ',73)]:
 w=d.textlength(text,font=small);d.text(((384-w)/2,y),text,font=small,fill='#e2f1e5')
card.save(out/'loading.png')
icon=Image.new('RGBA',(128,128),'#102a30');icon.alpha_composite(sheet.crop((11*32,0,12*32,32)).resize((96,96),Image.Resampling.NEAREST),(16,16));icon.save(root/'icon.png')
