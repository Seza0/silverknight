import json,os,random,math,re
import numpy as np
from PIL import Image
from scipy import ndimage
random.seed(11)
A='src/main/resources/assets/silverknight'
def w(p,c):
    os.makedirs(os.path.dirname(p) or '.',exist_ok=True); open(p,'w').write(json.dumps(c,separators=(',',':')))
def load(f,box):
    im=np.array(Image.open('art/'+f+'-image.png').convert('RGB')).astype(int)
    bg=np.median(im.reshape(-1,3),axis=0)
    x0,y0,x1,y1=box; a=im[y0:y1,x0:x1]
    m=np.sqrt(((a-bg)**2).sum(2))>36
    l,n=ndimage.label(m,structure=np.ones((3,3)))
    l,n=ndimage.label(ndimage.binary_dilation(m,iterations=2),structure=np.ones((3,3)))
    s=ndimage.sum(m,l,range(1,n+1)); m=m&(l==1+int(s.argmax()))
    return a,m
SRC={'great':load('d45a14d8',(2,19,95,431)),'long':load('d45a14d8',(85,37,159,331)),
 'rapier':load('d45a14d8',(162,22,211,288)),'dagger':load('d45a14d8',(88,349,148,490)),
 'scab':load('d45a14d8',(163,312,199,486)),'sheath':load('1b0831af',(4,24,381,80)),
 'sheathb':load('1b0831af',(400,25,660,112)),
 'rifle':load('7d8dd29c',(25,41,693,272)),'pistol':load('42b68053',(151,35,490,262))}
# one shared palette traced from the artwork
pix=np.concatenate([a[m] for a,m in SRC.values()]).astype(np.uint8)
q=Image.fromarray(pix[None]).quantize(40,method=Image.MEDIANCUT)
pal=np.array(q.getpalette()[:120]).reshape(-1,3)
extra=np.array([[24,21,29],[38,33,44],[168,138,106],[214,186,148],[239,224,220]])
pal=np.concatenate([pal,extra]); DARK,DARK2,GOLD,LGOLD,CREAM=range(40,45)
def nearest(c): return int(((pal-c)**2).sum(1).argmin())
tex=Image.new('RGB',(64,64))
for i,c in enumerate(pal):
    for x in range(8):
        for y in range(8):
            v=random.randint(-4,4)+(9 if x==0 or y==0 else 0)-(9 if x==7 or y==7 else 0)
            tex.putpixel((i%8*8+x,i//8*8+y),tuple(int(max(0,min(255,k+v))) for k in c))
os.makedirs(A+'/textures/item',exist_ok=True); tex.save(A+'/textures/item/palette.png')
TEX={'p':'silverknight:item/palette','particle':'silverknight:item/palette'}
def box(f,t,col,rot=None):
    u,v=col%8*2,col//8*2
    face={'uv':[u+.25,v+.25,u+1.75,v+1.75],'texture':'#p'}
    e={'from':[round(float(min(48,max(-16,x))),3) if False else round(float(min(32,max(-16,x))),3) for x in f],
       'to':[round(float(min(32,max(-16,x))),3) for x in t],
       'faces':{n:face for n in ('north','south','east','west','up','down')}}
    if rot: e['rotation']=rot
    return e
def grid(name,rows=None,cols=None):
    a,m=SRC[name]; H,W=m.shape
    k=H/rows if rows else W/cols
    R,C=int(math.ceil(H/k)),int(math.ceil(W/k))
    full=((a[:,:,None,:]-pal[None,None,:40,:])**2).sum(3).argmin(2)
    G=-np.ones((R,C),int)
    for r in range(R):
        for c in range(C):
            ys=slice(int(r*k),max(int(r*k)+1,int((r+1)*k)));xs=slice(int(c*k),max(int(c*k)+1,int((c+1)*k)))
            mm=m[ys,xs]
            if mm.size and mm.mean()>.42: G[r,c]=np.bincount(full[ys,xs][mm]).argmax()
    return G
def depths(G,base):
    """rounded cross-section plus raised trim: base is a function (r,c)->thickness"""
    dist=ndimage.distance_transform_cdt(np.pad(G>=0,1),metric='taxicab')[1:-1,1:-1]
    D=np.zeros(G.shape)
    for r,c in zip(*np.where(G>=0)):
        col=pal[G[r,c]];lum=col.mean();warm=col[0]-col[2]
        d=base(r,c)*[0,.6,.85,1][min(3,int(dist[r,c]))]
        if warm>18 and lum>105: d+=.35
        elif lum>185: d+=.12
        D[r,c]=round(d,2)
    return D
def rects(G,D):
    done=np.zeros(G.shape,bool);R,C=G.shape
    for r in range(R):
        for c in range(C):
            if done[r,c] or G[r,c]<0: continue
            key=(G[r,c],D[r,c]);ok=lambda y,x:not done[y,x] and (G[y,x],D[y,x])==key
            c2=c+1
            while c2<C and ok(r,c2): c2+=1
            r2=r+1
            while r2<R and all(ok(r2,x) for x in range(c,c2)): r2+=1
            done[r:r2,c:c2]=True
            yield r,r2,c,c2,int(key[0]),float(key[1])
def upright(G,D,px,face=0):   # swords: image top = hilt = low y, width = x, thickness = z
    C=G.shape[1];x0=8-C*px/2
    return [box((x0+c*px,-16+r*px,8-d/2),(x0+c2*px,-16+r2*px,8+d/2),col) for r,r2,c,c2,col,d in rects(G,D)]
def side(G,D,px):             # guns: image left = muzzle = -z, image top = +y, thickness = x
    R,C=G.shape;z0=8-C*px/2;y1=8+R*px/2
    return [box((8-d/2,y1-r2*px,z0+c*px),(8+d/2,y1-r*px,z0+c2*px),col) for r,r2,c,c2,col,d in rects(G,D)]
def model(name,els,display):
    w(f'{A}/models/item/{name}.json',{'gui_light':'front','textures':TEX,'elements':els,'display':display})
def sword_display(gy,s,fs,gs,gui_scale_t=0):
    def t(target,sc,ry=10):
        g=sc*gy
        return [round(v,2) for v in (target[0],target[1]-.985*g,target[2]+.174*g)]
    def hand(target,sc,left=False):
        return {'rotation':[0,90 if left else -90,-10 if left else 10],'translation':t(target,sc),'scale':[sc]*3}
    return {'thirdperson_righthand':hand((0,-.7,1.3),s),'thirdperson_lefthand':hand((0,-.7,1.3),s,True),
     'firstperson_righthand':hand((1.13,-.4,-.17),fs),'firstperson_lefthand':hand((1.13,-.4,-.17),fs,True),
     'gui':{'rotation':[180,0,45],'scale':[gs]*3},'ground':{'translation':[0,3,0],'scale':[s*.5]*3},
     'fixed':{'rotation':[180,0,45],'scale':[gs]*3}}
INFO={}
# name: (source, rows, guard fraction, grip fraction, hand scale, first-person scale)
for name,src,rows,guard,grip,s,fs in (('greatsword','great',96,.21,.125,.75,.45),('longsword','long',96,.31,.16,.66,.42),
        ('rapier','rapier',96,.31,.16,.6,.4),('dagger','dagger',72,.5,.3,.36,.34)):
    px=48/rows; G=grid(src,rows=rows); gr=int(guard*rows)
    D=depths(G,lambda r,c,gr=gr,G=G:(.55 if r>gr+4 else 1.5 if abs(r-gr)<6 else 1.1))
    els=upright(G,D,px)
    # ridge along the blade for a second shading layer
    for r in range(gr+5,int(rows*.86)):
        cs=np.where(G[r]>=0)[0]
        if len(cs)>3:
            mid=8-G.shape[1]*px/2+(cs.mean()+.5)*px
            els.append(box((mid-px*.4,-16+r*px,8-D[r].max()/2-.12),(mid+px*.4,-16+(r+1)*px,8+D[r].max()/2+.12),DARK2))
    model(name,els,sword_display(-16+grip*48-8,s,fs,.34))
    INFO[name]=guard
# scabbard (mouth at low y) and long sheath
G=grid('scab',rows=96); model('dagger_scabbard',upright(G,depths(G,lambda r,c:2.6),.5),{'gui':{'rotation':[180,0,45],'scale':[.34]*3}})
a,m=SRC['sheath'];SRC['sheath']=(np.rot90(a),np.rot90(m))
G=grid('sheath',rows=96); els=upright(G,depths(G,lambda r,c:2.4),.5)
a,m=SRC['sheathb'];H,Wd=m.shape
x0=int(Wd*.34);x1=int(Wd*.66);SRC['bow']=(np.rot90(a[:,x0:x1]),np.rot90(m[:,x0:x1]))
B=grid('bow',cols=26); R,C=B.shape
for r,r2,c,c2,col,d in rects(B,depths(B,lambda r,c:.7)):
    px=.55; X=8-C*px/2; Y=-16+48*.3
    els.append(box((X+c*px,Y+r*px,9.3),(X+c2*px,Y+r2*px,9.3+d),col))
model('greatsword_sheath',els,{'gui':{'rotation':[180,0,45],'scale':[.34]*3}})
# guns
def gun_display(grip,s,fs,gs,third=(0,-.7,.5),first=(1.5,1.0,0)):
    def h(t,sc): return {'translation':[round(t[i]-sc*(grip[i]-8),2) for i in range(3)],'scale':[sc]*3}
    return {'thirdperson_righthand':h(third,s),'thirdperson_lefthand':h(third,s),
     'firstperson_righthand':h(first,fs),'firstperson_lefthand':h(first,fs),
     'gui':{'rotation':[0,90,0],'scale':[gs]*3},'fixed':{'rotation':[0,90,0],'scale':[gs]*3},
     'ground':{'translation':[0,3,0],'scale':[s*.6]*3}}
def gun(name,src,cols,thick,grip_rel,s,fs,gs,bow,charm_row):
    px=48/cols;G=grid(src,cols=cols);R,C=G.shape
    def base(r,c):
        u,v=(c+.5)/C,(r+.5)/R
        if src=='rifle' and v>charm_row and u<.2: return .5
        if bow[0]<u<bow[1] and bow[2]<v<bow[3]: return thick*1.5
        return thick
    D=depths(G,base);els=side(G,D,px)
    grip=(8,8+R*px/2-grip_rel[1]*R*px,8-C*px/2+grip_rel[0]*C*px)
    model(name,els,gun_display(grip,s,fs,gs))
gun('rifle','rifle',96,2.2,(.54,.7),.7,.55,.34,(.55,.72,.25,.75),.6)
gun('pistol','pistol',72,4.6,(.8,.68),.27,.27,.36,(.55,1,0,.5),2)
# gold bullet
model('gold_bullet',[box((6.5,6.5,4),(9.5,9.5,12),GOLD),box((7,7,2),(9,9,4),LGOLD),box((7.5,7.5,1),(8.5,8.5,2),CREAM),
  box((6.2,6.2,10),(9.8,9.8,11),LGOLD)],{'gui':{'rotation':[30,45,0]},'ground':{'scale':[.5]*3}})
# ---- belt and sling. torso space: x 4..12, y 4(bottom)..16(neck), +z front
def cross(x,y,z,s=1,face='z'):
    out=[]
    for (dx,dy,ww,hh,col) in ((-.2,-1.2,.4,1.7,GOLD),(-.65,-.35,1.3,.4,GOLD),(-.12,-.3,.24,.3,CREAM),(-.3,-1.45,.6,.3,LGOLD),(-.75,-.4,.2,.5,LGOLD),(.55,-.4,.2,.5,LGOLD),(-.3,.4,.6,.25,LGOLD)):
        if face=='z': out.append(box((x+dx*s,y+dy*s,z-.15),(x+(dx+ww)*s,y+(dy+hh)*s,z+.15),col))
        else: out.append(box((x-.15,y+dy*s,z+dx*s),(x+.15,y+(dy+hh)*s,z+(dx+ww)*s),col))
    return out
def strap(p0,p1,width,th,col=DARK,studs=True):
    """smooth strap between two points on a flat torso face (front/back) or side"""
    out=[];L=math.dist(p0,p1);n=max(2,int(L/.3))
    for i in range(n+1):
        t=i/n;p=[p0[k]+(p1[k]-p0[k])*t for k in range(3)]
        flat=2 if abs(p1[2]-p0[2])<.01 else 0
        h=[width/2]*3;h[flat]=th/2
        j=(i%2)*.012
        h=[v+j for v in h]
        out.append(box([p[k]-h[k] for k in range(3)],[p[k]+h[k] for k in range(3)],col if i%9 else DARK2))
        if studs and i%5==2:
            h=[.13]*3;h[flat]=th/2+.1
            out.append(box([p[k]-h[k] for k in range(3)],[p[k]+h[k] for k in range(3)],GOLD))
    return out
def buckle(x,y,z,s=1):
    f=lambda a,b,c,d,col,dz=0:box((x+a*s,y+b*s,z-.2-dz),(x+c*s,y+d*s,z+.2+dz),col)
    return [f(-1,.6,1,1,GOLD),f(-1,-1,1,-.6,GOLD),f(-1,-.6,-.6,.6,GOLD),f(.6,-.6,1,.6,GOLD),f(-.15,-.6,.15,.6,LGOLD,.05),
            f(-1,.8,-.7,1.1,CREAM,.08),f(.7,-1.1,1,-.8,CREAM,.08)]
def loop(y,h,drop,col):
    """waist ring that sags toward the player's right hip (low x)"""
    out=[];n=24
    for i in range(n):
        a=3.4+9.2*i/n;b=3.4+9.2*(i+1)/n;yy=y-drop*(1-i/(n-1))
        for z0,z1 in ((10.45,10.85),(5.15,5.55)):
            out+=[box((a,yy,z0),(b,yy+h,z1),col),box((a,yy+h-.18,z0-.05),(b,yy+h+.02,z1+.05),DARK2),
                  box((a,yy-.02,z0-.05),(b,yy+.18,z1+.05),DARK2)]
            if i%3==1: out.append(box((a,yy+h*.35,z0-.1),(a+.25,yy+h*.65,z1+.1),GOLD))
    out+=[box((3.1,y-drop,5.15),(3.55,y-drop+h,10.85),col),box((12.45,y,5.15),(12.9,y+h,10.85),col)]
    for x,yy in ((3.0,y-drop),(12.55,y)):
        for z in (6,7.6,9.2): out.append(box((x,yy+.1,z),(x+.45,yy+h-.1,z+.5),GOLD))
    return out
belt=loop(5.6,1.3,.3,DARK)+loop(4.5,.8,1.1,DARK2)
belt+=buckle(9.6,6.2,11,1)+buckle(5,3.9,11,.6)+cross(5.9,3.3,11.1,1.1)+cross(11.6,4.3,11.1,.8)
belt+=strap((12.95,6.2,8.6),(12.95,3.4,8.6),.7,.35)+cross(13.2,3,8.6,.9,'x')
belt+=strap((3.0,5.6,7),(3.0,2.8,7),.7,.35)+cross(2.8,2.4,7,.9,'x')
def show(gs,y): return {'gui':{'rotation':[20,30,0],'translation':[0,y,0],'scale':[gs]*3},'ground':{'scale':[.7]*3},'fixed':{'scale':[1]*3},
  'thirdperson_righthand':{'scale':[.55]*3},'firstperson_righthand':{'rotation':[20,30,0],'scale':[.55]*3}}
model('sword_belt',belt,show(1.4,3))
sl=[]
for z in (10.65,5.35):
    sl+=strap((11.3,15.9,z),(3.7,7.2,z),1.2,.4)+strap((4.6,15.9,z),(4.6,10.5,z),.8,.35)+strap((4.6,10.5,z),(11.8,7.0,z+(.08 if z>8 else -.08)),.8,.35)
for x in (4.6,11.3): sl+=strap((x,16.15,5.35),(x,16.15,10.65),.9,.4,studs=False)
sl+=strap((3.4,7,10.7),(12.6,7,10.7),1.1,.45)+strap((3.4,7,5.3),(12.6,7,5.3),1.1,.45)
sl+=strap((3.25,7,5.3),(3.25,7,10.7),1.1,.45)+strap((12.75,7,5.3),(12.75,7,10.7),1.1,.45)
sl+=buckle(8.6,12.8,11.05,.9)+buckle(5,7,11.1,.8)+buckle(4.6,13,10.95,.55)+buckle(8,11.5,4.95,.8)
# side pocket for the pistol
sl+=[box((9.6,3.4,10.7),(12.8,8,11.3),DARK),box((9.5,7,10.7),(12.9,8.2,12.2),DARK2),box((9.6,3.4,11.3),(12.8,4,12.2),DARK2),
     box((9.6,4,11.9),(10.1,7,12.2),DARK2),box((12.3,4,11.9),(12.8,7,12.2),DARK2)]
for x in (9.6,12.55):
    for y in (3.4,7.95): sl.append(box((x,y,12.1),(x+.3,y+.3,12.4),GOLD))
sl+=cross(11.2,6,12.35,1.1)+cross(4,5.6,11.3,1.1)
model('gun_sling',sl,show(1.15,-1.5))
json.dump(INFO,open('art/info.json','w'))
# ---- preview
def render(name,W,H,yaw,roll,pitch=.08):
    els=json.load(open(f'{A}/models/item/{name}.json'))['elements'];Q=[];P=[]
    for e in els:
        a,b=e['from'],e['to'];V=[]
        u,v=e['faces']['up']['uv'][:2];col=pal[int(v//2)*8+int(u//2)]
        for i in range(8):
            x,y,z=[(a,b)[i>>k&1][k]-8 for k in range(3)]
            x,y=x*math.cos(roll)-y*math.sin(roll),x*math.sin(roll)+y*math.cos(roll)
            x,z=x*math.cos(yaw)+z*math.sin(yaw),-x*math.sin(yaw)+z*math.cos(yaw)
            y,z=y*math.cos(pitch)-z*math.sin(pitch),y*math.sin(pitch)+z*math.cos(pitch)
            V.append((x,y,z))
        P+=V
        for idx,sh in (((0,1,3,2),.8),((4,5,7,6),1),((0,2,6,4),.7),((1,3,7,5),.85),((0,1,5,4),.6),((2,3,7,6),1.15)):
            q=[V[i] for i in idx];Q.append((sum(p[2] for p in q)/4,q,tuple(int(min(255,c*sh)) for c in col)))
    P=np.array(P);mn,mx=P.min(0),P.max(0);s=min((W-20)/(mx[0]-mn[0]),(H-20)/(mx[1]-mn[1]));c=(mn+mx)/2
    from PIL import ImageDraw
    im=Image.new('RGB',(W,H),(118,110,132));d=ImageDraw.Draw(im)
    for _,q,col in sorted(Q,key=lambda t:t[0]): d.polygon([(W/2+(p[0]-c[0])*s,H/2-(p[1]-c[1])*s) for p in q],fill=col)
    return im,len(els)
sheet=Image.new('RGB',(1600,1500),(118,110,132));x=0
for n in ('greatsword','longsword','rapier','dagger','dagger_scabbard','greatsword_sheath'):
    im,c=render(n,260,800,.3 if 'sheath' not in n else .25,math.pi);sheet.paste(im,(x,0));x+=265;print(n,c)
for n,pos,size,yaw in (('rifle',(0,810),(850,340),math.pi/2-.25),('pistol',(860,810),(600,340),math.pi/2-.3),('sword_belt',(0,1150),(600,350),.5),('gun_sling',(620,1150),(500,350),.5)):
    im,c=render(n,*size,yaw,0,.25 if 'l' in n[-2:] else .1);sheet.paste(im,pos);print(n,c)
sheet.save('art/preview.png')
# straps that tie each hanging weapon to the belt
model('belt_frog',[box((7.3,6,7.5),(8.7,9.8,8.5),DARK),box((7,7.4,7.3),(9,8.4,8.7),DARK2),
  box((7.1,7.7,7.2),(8.9,8.1,8.8),GOLD),box((7.7,9,8.5),(8.3,9.6,8.75),LGOLD),box((7.7,9,7.25),(8.3,9.6,7.5),LGOLD)],{})
model('belt_link',[box((0,7.4,7.5),(16,8.6,8.5),DARK),box((0,7.9,7.4),(16,8.1,8.6),DARK2)],{})
