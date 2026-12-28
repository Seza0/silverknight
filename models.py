import json,os,random,math
import numpy as np
from PIL import Image,ImageDraw
random.seed(11)
A='src/main/resources/assets/silverknight'
def w(p,c): open(p,'w').write(json.dumps(c,separators=(',',':')))
# few, clean colours
pal=[(30,26,36),(52,46,60),(172,142,108),(216,190,150),(238,226,220),(196,190,200),(14,12,18)]
DARK,DARK2,GOLD,LGOLD,CREAM,STEEL,BLACK=range(7)
tex=Image.new('RGB',(64,64))
for i,c in enumerate(pal):
    for x in range(8):
        for y in range(8):
            v=random.randint(-2,2)+(12 if x==0 or y==0 else 0)-(10 if x==7 or y==7 else 0)
            tex.putpixel((i%8*8+x,i//8*8+y),tuple(max(0,min(255,k+v)) for k in c))
tex.save(A+'/textures/item/palette.png')
TEX={'p':'silverknight:item/palette','particle':'silverknight:item/palette'}
def box(f,t,col,rot=None):
    u,v=col%8*2,col//8*2
    face={'uv':[u+.1,v+.1,u+1.9,v+1.9],'texture':'#p'}
    for x in list(f)+list(t): assert -16<=x<=32,(f,t)
    e={'from':[round(x,3) for x in f],'to':[round(x,3) for x in t],'faces':{n:face for n in ('north','south','east','west','up','down')}}
    if rot: e['rotation']=rot
    return e
def model(name,els,display): w(f'{A}/models/item/{name}.json',{'gui_light':'front','textures':TEX,'elements':els,'display':display})
def rot(axis,angle,origin): return {'axis':axis,'angle':angle,'origin':list(origin)}
def c(x,y,z,sx,sy,sz,col,r=None):  # box by centre and size
    return box((x-sx/2,y-sy/2,z-sz/2),(x+sx/2,y+sy/2,z+sz/2),col,r)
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
def gun_display(grip,s,fs,gs,third=(0,-.7,.5),first=(1.5,1.0,0)):
    def h(t,sc): return {'translation':[round(t[i]-sc*(grip[i]-8),2) for i in range(3)],'scale':[sc]*3}
    return {'thirdperson_righthand':h(third,s),'thirdperson_lefthand':h(third,s),
     'firstperson_righthand':h(first,fs),'firstperson_lefthand':h(first,fs),
     'gui':{'rotation':[0,90,0],'scale':[gs]*3},'fixed':{'rotation':[0,90,0],'scale':[gs]*3},
     'ground':{'translation':[0,3,0],'scale':[s*.6]*3}}

def octo_y(y1,y2,wx,col,cz=8):   # rounded bar along y
    y=(y1+y2)/2;h=y2-y1
    return [c(8,y,cz,wx,h,wx*.62,col),c(8,y,cz,wx*.62,h,wx,col)]
def octo_z(z1,z2,y,d,col):       # rounded tube along z
    z=(z1+z2)/2;l=z2-z1
    return [c(8,y,z,d,d*.45,l,col),c(8,y,z,d*.45,d,l,col),c(8,y,z,d*.76,d*.76,l-.02,col)]
def cross(x,y,z,s,axis='x'):     # little gold cross; flat towards 'axis'
    f=lambda dy,dz,h,wd,col: (c(x,y+dy*s,z,max(.4,.35*s),h*s,wd*s,col) if axis=='x' else c(x,y+dy*s,z,wd*s,h*s,max(.4,.35*s),col))
    g=[f(0,0,2.6,.55,GOLD),f(.45,0,.55,1.8,GOLD),f(1.45,0,.4,.85,LGOLD),f(-1.45,0,.4,.85,LGOLD),f(.45,0,.75,.75,CREAM)]
    return g
def chain_cross(x,y,z,s=1):      # charm hanging below point y
    return [c(x,y-.6*s,z,.4,1.3*s,.4,LGOLD),c(x,y-1.7*s,z,.55,.55,.55,GOLD)]+cross(x,y-3.4*s,z,s)
def bow(x,y,z,out):              # ribbon bow on one side of a gun; out = -1 or 1
    X=x+out*.4; o=(X,y,z);E=[]
    for side in (-1,1):
        E+=[c(X,y+.6,z+side*2.4,.9,2.2,4,DARK,rot('x',-22.5*side,o)),c(X+out*.25,y+.6,z+side*2.6,.9,.9,3.2,DARK2,rot('x',-22.5*side,o)),
            c(X,y-.9,z+side*1.9,.8,1.5,3.4,DARK,rot('x',22.5*side,o)),c(X-out*.1,y-3,z+side*1.2,.7,4.6,1.5,DARK,rot('x',-22.5*side,o))]
    E+=[c(X+out*.6,y,z,1,2,2,GOLD,rot('x',45,(X+out*.6,y,z))),c(X+out*1.1,y,z,.6,1,1,CREAM,rot('x',45,(X+out*1.1,y,z)))]
    return E
# ================= pistol: muzzle at -z
P=[]
P+=[box((5.6,11,-7),(10.4,15.6,21),DARK),box((6.3,15.6,-6),(9.7,16.4,20),DARK2)]
for x in (5.35,10.15):
    P+=[box((x,15,-7.1),(x+.5,15.8,21.1),GOLD),box((x,11,-7.1),(x+.5,11.7,21.1),GOLD)]
    for z in (13.5,15.3,17.1,18.9): P.append(box((x,12,z),(x+.5,14.8,z+.7),BLACK))
P+=[box((5.3,10.8,-7.6),(10.7,15.9,-5.6),GOLD),box((6.4,11.9,-7.9),(9.6,14.9,-7.5),CREAM),box((7,12.4,-8.1),(9,14.4,-7.8),BLACK)]
P+=[box((5.4,11,20.6),(10.6,15.7,22),GOLD),c(8,16.8,-5,1,1.6,1.4,LGOLD),c(6.7,17,19,1,1.4,1.4,GOLD),c(9.3,17,19,1,1.4,1.4,GOLD)]
# frame, trigger guard
P+=[box((6,8.8,-3),(10,11,19),DARK2),box((5.8,8.6,-3.2),(10.2,9.3,4),GOLD),
    box((6.8,4.2,6),(9.2,5.2,13),DARK),box((6.8,5,5.4),(9.2,8.8,6.6),DARK),c(8,7,9.6,1,3.4,1,LGOLD,rot('x',22.5,(8,8.8,9.6)))]
# grip: slanted in steps, cream panels standing proud on both sides
for i in range(9):
    y=8.8-i*1.3;z=15.2+i*.5
    P+=[c(8,y-.65,z,4.6,1.32,6.4,DARK),c(8,y-.65,z-3.3,3.4,1.32,.5,GOLD),c(8,y-.65,z+3.3,3.4,1.32,.6,DARK2)]
    if 0<i<8:
        for x in (5.45,10.55): P+=[c(x,y-.65,z,.6,1.32,4.6,CREAM),c(x,y-.65,z-2.5,.7,1.32,.45,GOLD),c(x,y-.65,z+2.5,.7,1.32,.45,GOLD)]
for x in (5.05,10.95): P+=[c(x,3.4,17.3,.35,4,.9,DARK),c(x,4.2,17.3,.36,.9,2.8,DARK),c(x,4.2,17.3,.5,.6,.6,GOLD)]
P+=[c(8,-3.3,19.7,5.4,1.4,7.4,GOLD),c(8,-4.2,19.9,4.2,.6,6,DARK)]
P+=bow(5.6,11.8,17,-1)+bow(10.4,11.8,17,1)+chain_cross(8,4.2,7,.9)
# ================= rifle: muzzle at -z
R=[]
R+=octo_z(-13,-1,12,2.2,DARK2)+octo_z(-16,-13,12,3.4,DARK)+octo_z(-13.4,-12.6,12,3.9,GOLD)+octo_z(-16,-15.3,12,3.9,GOLD)+[c(8,12,-15.9,1.2,1.2,.2,BLACK)]
R+=[box((5.8,9.6,-4),(10.2,13.8,9),DARK),box((6.4,13.8,-3),(9.6,14.5,9),DARK2),box((6.2,9,-3),(9.8,9.6,8),DARK2)]
for z in (-4.3,8.6): R.append(box((5.5,9.3,z),(10.5,14.1,z+.7),GOLD))
for x in (5.65,10.35): R+=cross(x,11.7,2.5,.9)+[c(x,13.4,2.5,.35,.4,11,GOLD),c(x,10,2.5,.35,.4,11,GOLD)]
R+=[box((6,9,9),(10,14.4,20),DARK),box((6.8,14.4,9),(9.2,15.2,20),DARK2),box((5.8,13.6,9),(10.2,14.2,20),GOLD)]
# scope on two mounts
R+=[c(8,15.8,9,1.6,1.8,1.6,GOLD),c(8,15.8,18,1.6,1.8,1.6,GOLD)]
R+=octo_z(5,21,18.3,3.4,DARK)+octo_z(1.5,5.5,18.3,4.6,DARK2)+octo_z(20,23.5,18.3,4.2,DARK2)
for z in (1.5,5,12.5,20,23): R+=octo_z(z,z+.6,18.3,4.8 if z<20 else 4.4,GOLD)
R+=[c(8,18.3,1.3,2.6,2.6,.3,CREAM),c(8,18.3,23.7,2.2,2.2,.3,STEEL),c(8,21,13,2,1.8,2,GOLD),c(10.5,18.3,13,1.6,2,2,GOLD)]
# curved magazine
for i in range(6):
    y=8.4-i*1.35;z=11.6-i*i*.17
    R+=[c(8,y,z,3.2,1.4,3.6,DARK),c(8,y,z-1.9,3.5,1.4,.4,GOLD)]
    for x in (6.3,9.7): R.append(c(x,y,z+.6,.25,1.4,.5,DARK2))
R+=[c(8,1.2,7.3,3.8,1,4.4,GOLD)]
# trigger and grip
R+=[box((7,6.4,13),(9,7.2,18),DARK),c(8,8,15.2,.8,2.2,.8,LGOLD,rot('x',22.5,(8,9,15.2)))]
for i in range(6):
    y=8.6-i*1.25;z=18+i*.55
    R+=[c(8,y,z,3.2,1.3,3,DARK),c(8,y,z+1.6,2.4,1.3,.4,GOLD)]
R+=[c(8,1.4,21,3.8,.9,3.6,GOLD)]
# stock
R+=[box((6.2,11,20),(9.8,13.6,32),DARK),box((6,13.6,23),(10,14.4,32),DARK2),box((5.9,13,20),(10.1,13.6,32),GOLD)]
for i in range(7):
    z=21+i*1.5;low=10.2-i*.85
    R+=[box((6.4,low,z),(9.6,11,z+1.5),DARK),box((6.2,low-.6,z),(9.8,low+.2,z+1.5),GOLD)]
R+=[box((5.8,4.2,30.6),(10.2,14.6,32),GOLD),box((6.6,5,31.6),(9.4,13.8,32),DARK)]
for x in (6.1,9.9): R+=cross(x,9.3,28,1)
R+=bow(6,11.6,14.5,-1)+bow(10,11.6,14.5,1)+chain_cross(8,10,-12,.9)+chain_cross(8,9,1,.8)
# ================= blades: tip at +y
def sword(guard,grip_len,blade_w,guard_w,thick,tip=32):
    E=[];pom=guard-grip_len
    # grip with rings, faceted pommel
    E+=octo_y(pom,guard-1,2.2,DARK)
    n=int(grip_len//2.2)
    for i in range(1,n): E+=octo_y(pom+i*grip_len/n-.2,pom+i*grip_len/n+.2,2.6,GOLD)
    E+=octo_y(pom-.8,pom+.4,3,GOLD)+[c(8,pom-2,8,2.8,2.8,thick+.8,LGOLD,rot('z',45,(8,pom-2,8))),c(8,pom-2,8,1.3,1.3,thick+1.4,CREAM,rot('z',45,(8,pom-2,8))),c(8,pom-4,8,1.2,1.4,1.2,GOLD)]
    # crossguard
    E+=[c(8,guard,8,guard_w,2,thick+.6,DARK),c(8,guard+.9,8,guard_w-1,.5,thick+1,GOLD),c(8,guard-.9,8,guard_w-1,.5,thick+1,GOLD)]
    for s in (-1,1):
        x=8+s*guard_w/2
        E+=[c(x,guard,8,2.6,2.6,thick+1,LGOLD,rot('z',45,(x,guard,8))),c(x+s*2,guard,8,1.6,1,thick,CREAM),
            c(8+s*blade_w*.62,guard+2.2,8,1.2,3.4,thick+.4,GOLD,rot('z',-22.5*s,(8+s*blade_w*.62,guard+2.2,8)))]
    E+=[c(8,guard,8,4.6,4.6,thick+1.6,GOLD,rot('z',45,(8,guard,8))),c(8,guard,8,2.8,2.8,thick+2.2,DARK,rot('z',45,(8,guard,8))),
        c(8,guard,8,1.5,1.5,thick+2.8,CREAM,rot('z',45,(8,guard,8)))]
    # blade: thick spine, thinner flats, bright edges, stepped point
    start=guard+1;end=tip-blade_w*1.3
    E+=[box((8-blade_w/2+.6,start,8-thick*.28),(8+blade_w/2-.6,end,8+thick*.28),DARK),
        box((8-.6,start,8-thick*.5),(8+.6,end-1,8+thick*.5),DARK2),box((8-.2,start,8-thick*.62),(8+.2,start+(end-start)*.45,8+thick*.62),GOLD)]
    for s in (-1,1):
        a,b=sorted((8+s*blade_w/2,8+s*(blade_w/2-.65)))
        E.append(box((a,start,8-thick*.14),(b,end,8+thick*.14),CREAM))
    for i in range(5):
        wd=blade_w*(1-i/5.3);y=end+i*(tip-end)/5
        E+=[box((8-wd/2,y,8-thick*(.2-i*.025)),(8+wd/2,y+(tip-end)/5,8+thick*(.2-i*.025)),CREAM),
            box((8-wd*.22,y,8-thick*.3+i*.08),(8+wd*.22,y+(tip-end)/5-.1,8+thick*.3-i*.08),STEEL)]
    for i in range(3): y=start+1.5+i*2.6; E.append(c(8,y,8,1.3,1.3,thick*1.15,LGOLD,rot('z',45,(8,y,8))))
    return E
INFO={'greatsword':(-2,-7),'dagger':(4,-1)}
model('greatsword',sword(-2,9,4.6,10,1.8),sword_display(-7-8,.72,.45,.34))
model('dagger',sword(4,10,4.4,9,1.6,24),sword_display(-1-8,.42,.4,.45))
S=[box((4,-15,6),(12,27,10),DARK),box((5,-15,5.5),(11,26,10.5),DARK2),box((7.4,-12,5.2),(8.6,24,10.8),DARK)]
for y,h in ((-16,3),(-4,2),(14,1.2)):
    S+=[box((3.4,y,5),(12.6,y+h,11),GOLD),box((6.8,y+h*.2,4.6),(9.2,y+h*.8,11.4),LGOLD)]
S+=[box((4.6,27,6.2),(11.4,29.5,9.8),GOLD),box((5.8,29.5,6.5),(10.2,31,9.5),LGOLD),box((7,31,7),(9,32,9),CREAM)]
S+=cross(8,5,11.2,2,'z')+cross(8,5,4.8,2,'z')
model('dagger_scabbard',S,{'gui':{'rotation':[180,30,45],'scale':[.34]*3}})
def gd(grip,s,fs,gs):
    d=gun_display(grip,s,fs,gs); d['gui']={'rotation':[20,65,0],'scale':[gs]*3}; d['fixed']={'rotation':[0,90,0],'scale':[gs]*3}; return d
model('pistol',P,gd((8,3.5,16.5),.42,.4,.52))
model('rifle',R,gd((8,5.5,19.3),.68,.52,.34))
model('gold_bullet',octo_z(4,11,8,3.4,GOLD)+octo_z(2,4,8,2.4,LGOLD)+octo_z(1,2,8,1.2,CREAM)+octo_z(10,11.4,8,3.9,LGOLD),{'gui':{'rotation':[30,45,0]},'ground':{'scale':[.5]*3}})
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
# straps that tie each hanging weapon to the belt
model('belt_frog',[box((7.3,6,7.5),(8.7,9.8,8.5),DARK),box((7,7.4,7.3),(9,8.4,8.7),DARK2),
  box((7.1,7.7,7.2),(8.9,8.1,8.8),GOLD),box((7.7,9,8.5),(8.3,9.6,8.75),LGOLD),box((7.7,9,7.25),(8.3,9.6,7.5),LGOLD)],{})
model('belt_link',[box((0,7.4,7.5),(16,8.6,8.5),DARK),box((0,7.9,7.4),(16,8.1,8.6),DARK2)],{})

def render(name,W,H,yaw,pitch,roll=0):
    els=json.load(open(f'{A}/models/item/{name}.json'))['elements'];Q=[];P=[]
    for e in els:
        a,b=e['from'],e['to'];V=[];r=e.get('rotation')
        col=pal[int(e['faces']['up']['uv'][0]//2)]
        for i in range(8):
            q=[(a,b)[i>>k&1][k] for k in range(3)]
            if r:
                t=math.radians(r['angle']);ax='xyz'.index(r['axis']);j,k=(ax+1)%3,(ax+2)%3;o=r['origin']
                dj,dk=q[j]-o[j],q[k]-o[k];q[j]=o[j]+dj*math.cos(t)-dk*math.sin(t);q[k]=o[k]+dj*math.sin(t)+dk*math.cos(t)
            x,y,z=[v-8 for v in q]
            x,y=x*math.cos(roll)-y*math.sin(roll),x*math.sin(roll)+y*math.cos(roll)
            x,z=x*math.cos(yaw)+z*math.sin(yaw),-x*math.sin(yaw)+z*math.cos(yaw)
            y,z=y*math.cos(pitch)-z*math.sin(pitch),y*math.sin(pitch)+z*math.cos(pitch)
            V.append((x,y,z))
        P+=V
        for idx,sh in (((0,1,3,2),.75),((4,5,7,6),1),((0,2,6,4),.65),((1,3,7,5),.85),((0,1,5,4),.55),((2,3,7,6),1.2)):
            f=[V[i] for i in idx];Q.append((sum(p[2] for p in f)/4,f,tuple(int(min(255,v*sh)) for v in col)))
    P=np.array(P);mn,mx=P.min(0),P.max(0);s=min((W-30)/(mx[0]-mn[0]),(H-30)/(mx[1]-mn[1]));m=(mn+mx)/2
    im=Image.new('RGB',(W,H),(128,120,142));d=ImageDraw.Draw(im)
    for _,f,col in sorted(Q,key=lambda t:t[0]): d.polygon([(W/2+(p[0]-m[0])*s,H/2-(p[1]-m[1])*s) for p in f],fill=col,outline=tuple(int(v*.7) for v in col))
    return im
sheet=Image.new('RGB',(1400,1500),(128,120,142))
sheet.paste(render('pistol',700,520,1.0,.4),(0,0));sheet.paste(render('pistol',700,520,2.4,.35),(700,0))
sheet.paste(render('rifle',1400,520,1.05,.35),(0,500))
for i,(n,y) in enumerate((('greatsword',.6),('dagger',.6),('dagger_scabbard',.6))): sheet.paste(render(n,460,480,y,.25,math.pi),(i*465,1020))
sheet.save('art/preview.png')
