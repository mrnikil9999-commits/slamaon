"""Orthographic thumbnails of Blockbench item models for pre-world menus."""
import io
import math
import json
import numpy as np
from PIL import Image

# Face corners ordered as texture TL, TR, BR, BL. The bits encode x,y,z.
FACES={'south':(3,7,5,1),'north':(6,2,0,4),'west':(2,3,1,0),
       'east':(7,6,4,5),'up':(2,6,7,3),'down':(1,5,4,0)}
BITS=np.array([[(v>>i)&1 for i in (2,1,0)] for v in range(8)])

def rotate(axis,degrees):
    a=math.radians(degrees)
    c,s=math.cos(a),math.sin(a)
    k='xyz'.index(axis)
    return np.roll(np.array([[1,0,0],[0,c,-s],[0,s,c]]),(k,k),(0,1))

def render(files,source):
    model=json.loads(files[source])
    textures={}
    for key,path in model['textures'].items():
        ns,loc=path.split(':')
        file=f'assets/{ns}/textures/{loc}.png'
        with Image.open(io.BytesIO(files[file])) as im:
            data=np.array(im.convert('RGBA'))
        if file+'.mcmeta' in files: data=data[:data.shape[1]]
        textures['#'+key]=data
    display=model.get('display',{}).get('gui',{})
    rx,ry,rz=display.get('rotation',[0,0,0])
    view=rotate('x',rx)@rotate('y',ry)@rotate('z',rz)
    faces=[]
    for e in model['elements']:
        pos=np.where(BITS,e['to'],e['from']).astype(float)
        rot=e.get('rotation')
        if rot:
            origin=np.array(rot['origin'])
            matrix=rotate(rot['axis'],rot['angle']) if 'axis' in rot else (
                rotate('z',rot['z'])@rotate('y',rot['y'])@rotate('x',rot['x']))
            pos=(pos-origin)@matrix.T+origin
        pos=((pos-8)*display.get('scale',[1,1,1]))@view.T
        pos[:,1]*=-1
        for direction,f in e['faces'].items():
            points=pos[list(FACES[direction])]
            points=np.roll(points,f.get('rotation',0)//90,axis=0)
            a,b,c,d=points
            normal=np.cross(b-a,d-a)
            if abs(normal[2])<1e-7: continue
            normal/=np.linalg.norm(normal)
            light=.78+.22*abs(normal[2])-.15*normal[1]-.08*normal[0]
            faces.append((points,f,light))
    bounds=np.vstack([q[0] for q in faces])
    mid=(bounds.max(0)+bounds.min(0))/2
    size=128
    factor=(size-8)/np.ptp(bounds[:,:2],axis=0).max()
    image=np.zeros((size,size,4),dtype=np.uint8)
    depth=np.full((size,size),-np.inf)
    for points,f,light in faces:
        a,b,c,d=(points-mid)*factor+size/2
        u,v=b-a,d-a
        x,y=np.floor(np.min([a,b,c,d],axis=0)[:2]).astype(int)
        x1,y1=np.ceil(np.max([a,b,c,d],axis=0)[:2]).astype(int)
        yy,xx=np.mgrid[y:y1,x:x1]
        xx=xx+.5-a[0]
        yy=yy+.5-a[1]
        det=u[0]*v[1]-u[1]*v[0]
        s=(xx*v[1]-yy*v[0])/det
        t=(yy*u[0]-xx*u[1])/det
        z=a[2]+s*u[2]+t*v[2]
        tex=textures[f['texture']]
        h,w=tex.shape[:2]
        l,top,r,bot=f.get('uv',[0,0,16,16])
        tx=np.clip(((l+s*(r-l))*w/16).astype(int),0,w-1)
        ty=np.clip(((top+t*(bot-top))*h/16).astype(int),0,h-1)
        colors=tex[ty,tx]
        colors[:,:,:3]=np.clip(colors[:,:,:3]*light,0,255)
        buf=depth[y:y1,x:x1]
        mask=(s>=0)&(s<=1)&(t>=0)&(t<=1)&(z>=buf)&(colors[:,:,3]>10)
        image[y:y1,x:x1][mask]=colors[mask]
        buf[mask]=z[mask]
    if not image[:,:,3].any(): raise ValueError(source)
    output=io.BytesIO()
    Image.fromarray(image).save(output,format='PNG')
    return output.getvalue()

def bake(files,entries):
    for slot,uid,title,pack in entries:
        key=uid[len(pack)+1:]
        root='assets/slamaon_'+pack+'/'
        if pack=='ciso':
            data=files[root+'textures/item/'+key+'.png']
        else:
            if pack=='vuzj':
                key='3d_christmas_'+key.removeprefix('netherite_')
                if slot in ('BOW','CROSSBOW'): key+='_main'
                if slot in ('ROD','CARROT','FUNGUS'): key='fishing_rod/'+key
            data=render(files,root+'models/item/'+key+'.json')
        files['assets/slamaon/textures/cosmetics/icons/'+uid+'.png']=data
