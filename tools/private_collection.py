"""Install locally owned packs into a personal copy of a built MenuSalamoN jar.
Usage: python tools/private_collection.py base.jar directory-with-zips personal.jar
No assets are downloaded, extracted to disk or published.
"""
from pathlib import Path
import json
import re
import shutil
import sys
import zipfile

BASE = 'assets/minecraft/'
NAMES = {'sword':'Меч','axe':'Топор','pickaxe':'Кирка','hoe':'Мотыга','shovel':'Лопата',
         'spear':'Копьё','mace':'Булава','bow':'Лук','crossbow':'Арбалет','trident':'Трезубец',
         'fishing_rod':'Удочка','carrot_on_a_stick':'Морковь','warped_fungus_on_a_stick':'Искажённый гриб'}
MATERIAL = {'wooden':'Дерево','stone':'Камень','copper':'Медь','iron':'Железо',
            'golden':'Золото','diamond':'Алмаз','netherite':'Незерит'}
SLOTS = {'pickaxe':'TOOL','fishing_rod':'ROD','carrot_on_a_stick':'CARROT',
         'warped_fungus_on_a_stick':'FUNGUS'}
def classify(name):
    if 'trident' in name: return 'trident'
    if any(w in name for w in ('glaive','spear','halberd','partisan')): return 'spear'
    if any(w in name for w in ('scythe','reaper','harvester','crescentrose')): return 'hoe'
    if any(w in name for w in ('hammer','mjolnir','thunderbringer')): return 'mace'
    if any(w in name for w in ('axe','cleaver','aciddemon')): return 'axe'
    return 'sword'

def encode(data):
    return json.dumps(data,ensure_ascii=False,separators=(',',':')).encode()

def convert(source,pack,out,entries):
    ns='slamaon_'+pack
    root='assets/'+ns+'/'
    with zipfile.ZipFile(source) as z:
        if sum(f.file_size for f in z.infolist()) > 64000000: raise ValueError(source)
        paths={s.lower():s for s in z.namelist() if not s.endswith('/')}
        def read(n): return json.loads(z.read(paths[BASE+n]))
        def redirect(s):
            name=s.removeprefix('minecraft:').lower()
            if name.startswith('item/'): return ns+':'+name.replace(' ','_')
            return s
        def remap(obj):
            if isinstance(obj,dict): return {k:remap(v) for k,v in obj.items()}
            if isinstance(obj,list): return [remap(v) for v in obj]
            return redirect(obj) if isinstance(obj,str) else obj
        def add(kind,key,title,definition):
            uid=pack+'_'+key
            entries.append([SLOTS.get(kind,kind.upper()),uid,title,pack])
            out['assets/slamaon/items/wardrobe/'+uid+'.json']=encode(remap(definition))
        for path,original in paths.items():
            if path in ('license.txt','lisensi.txt','readme.txt','pack.mcmeta'):
                out['notices/'+pack+'/'+original]=z.read(original)
            if not path.startswith(BASE): continue
            name=path[len(BASE):].replace(' ','_')
            if not re.fullmatch('[a-z0-9_./-]+',name) or '..' in name: raise ValueError(name)
            if name.startswith('textures/') and name.endswith(('.png','.png.mcmeta')):
                data=z.read(original)
                if name.endswith('.mcmeta'):
                    meta=json.loads(data)
                    a=meta.get('animation',{})
                    if 'frametime' in a: a['frametime']=max(1,int(a['frametime']+.5))
                    data=encode(meta)
                out[root+name]=data
            if name.startswith('models/item/') and name.endswith('.json'):
                m=read(name)
                m.pop('parent',None)
                m['textures']={k:redirect(v) for k,v in m['textures'].items()}
                out[root+name]=encode(m)
        if pack=='majestica':
            for case in read('items/diamond_sword.json')['model']['cases']:
                key=case['model']['model'].split('/')[-1]
                add(classify(key),key,case['when'],{'model':case['model']})
        else:
            for path in sorted(paths):
                if not path.startswith(BASE+'items/') or not path.endswith('.json'): continue
                key=Path(path).stem
                material,_,kind=key.partition('_')
                if material not in MATERIAL: kind=key
                title='Рождество' if pack=='vuzj' else MATERIAL.get(material,'Голод')
                definition=read('items/'+key+'.json')
                if pack=='ciso':
                    out[root+'models/item/'+key+'.json']=encode({
                        'parent':'minecraft:item/generated','textures':{'layer0':ns+':item/'+key}})
                if key=='netherite_spear' and pack=='vuzj':
                    definition={'model':{'type':'minecraft:select','property':'minecraft:display_context',
                        'cases':[{'when':'gui','model':definition['model']}],
                        'fallback':{'type':'minecraft:model','model':'item/3d_christmas_spear_in_hand'}}}
                add(kind,key,NAMES[kind]+' · '+title,definition)

def main(base,folder,dest):
    out,entries={},[]
    for pack,pattern in [('vuzj','Vuzj*.zip'),('ciso','Ciso*.zip'),('majestica','Blades*Majestica*.zip')]:
        source,=folder.glob(pattern)
        convert(source,pack,out,entries)
    assert len(entries)==len(set(e[1] for e in entries))==175
    for name,data in out.items():
        if '/models/' in name:
            for tex in json.loads(data)['textures'].values():
                if tex.startswith('#'): continue
                ns,path=tex.split(':')
                assert 'assets/'+ns+'/textures/'+path+'.png' in out,(name,tex)
        if '/items/' in name:
            for ns,path in re.findall(r'"(slamaon_[a-z]+):(item/[^"]+)"',data.decode()):
                assert 'assets/'+ns+'/models/'+path+'.json' in out,(name,path)
    from model_icons import bake
    bake(out,entries)
    out['slamaon-collection.tsv']=''.join('\t'.join(row)+'\n' for row in entries).encode()
    if dest.exists(): raise FileExistsError(dest)
    with zipfile.ZipFile(base) as jar:
        assert 'slamaon-collection.tsv' not in jar.namelist()
    shutil.copyfile(base,dest)
    with zipfile.ZipFile(dest,'a',compression=zipfile.ZIP_DEFLATED) as jar:
        for path,data in sorted(out.items()): jar.writestr(path,data)
    print(len(entries),'wardrobe entries,',len(out),'files')
if __name__=='__main__': main(*map(Path,sys.argv[1:]))
