import json,os,random,math
from PIL import Image,ImageDraw
random.seed(7)
R='src/main/resources';A=R+'/assets/silverknight';D=R+'/data'
def w(p,c):
    os.makedirs(os.path.dirname(p),exist_ok=True)
    open(p,'w').write(c if isinstance(c,str) else json.dumps(c,indent=1))
# ---- textures
def metal(base,scroll=0,N=64):
    im=Image.new('RGB',(N,N));px=im.load()
    for y in range(N):
        for x in range(N):
            v=base+int(16*math.sin((x+y*.35)/6))+random.randint(-7,7)
            px[x,y]=(v,v,min(255,v+5))
    d=ImageDraw.Draw(im)
    for i in range(scroll):
        x,y,r=random.randrange(N),random.randrange(N),random.randint(2,6)
        a=random.randrange(360)
        d.arc([x-r,y-r+1,x+r,y+r+1],a,a+260,fill=(base-65,)*3)
        d.arc([x-r,y-r,x+r,y+r],a,a+260,fill=(min(255,base+55),)*3)
        d.point((x,y),fill=(245,245,250))
    return im
os.makedirs(A+'/textures/item',exist_ok=True)
tex={'silver':metal(170),'engraved':metal(155,150),'dark':metal(85,110),'bright':metal(215)}
lea=Image.new('RGB',(64,64))
for x in range(64):
    for y in range(64):
        v=30+random.randint(-7,7);lea.putpixel((x,y),(v+3,v,v))
d=ImageDraw.Draw(lea)
for y in range(3,64,8):
    for x in range(0,64,4): d.line([x,y,x+1,y],fill=(72,66,62))
tex['leather']=lea
for k,v in tex.items(): v.save(f'{A}/textures/item/{k}.png')
# ---- models
def box(x1,y1,z1,x2,y2,z2,t,rot=0,org=None):
    f=[x1,y1,z1];to=[x2,y2,z2]
    sx,sy,sz=x2-x1,y2-y1,z2-z1
    ox,oy=random.uniform(0,8),random.uniform(0,8)
    uv=lambda a,b:[round(ox,2),round(oy,2),round(ox+min(8,max(.5,a)),2),round(oy+min(8,max(.5,b)),2)]
    dims={'north':(sx,sy),'south':(sx,sy),'east':(sz,sy),'west':(sz,sy),'up':(sx,sz),'down':(sx,sz)}
    e={'from':[round(v,3) for v in f],'to':[round(v,3) for v in to],
       'faces':{n:{'uv':uv(*s),'texture':'#'+t} for n,s in dims.items()}}
    if rot: e['rotation']={'angle':rot,'axis':'z','origin':org or [(x1+x2)/2,(y1+y2)/2,(z1+z2)/2]}
    return e
def c(cx,y1,y2,wd,dp,t,cz=8,**k): return box(cx-wd/2,y1,cz-dp/2,cx+wd/2,y2,cz+dp/2,t,**k)
def both(cx,y1,y2,wd,t,dp,rot=0):  # mirrored pair
    return [c(8+s*cx,y1,y2,wd,dp,t,rot=rot*s) for s in (1,-1)]
S=[]
# blade: core, raised fuller, engraving, bright edges, tapered tip
S+=[c(8,0,26,1.7,.45,'bright'),c(8,26,29,1.3,.4,'bright'),c(8,29,31,.8,.35,'bright'),c(8,31,32,.35,.3,'bright')]
S+=[c(8,0,25,.8,.65,'silver'),c(8,0,19,.45,.85,'engraved')]
S+=both(.95,0,24,.2,'silver',.25)
for i in range(9): S+=[c(8,1+i*2,2+i*2,.7,.95,'dark',rot=45 if i%2 else -45)]
# ricasso and crossguard
S+=[c(8,-1,3,2.2,1.1,'engraved'),c(8,2.6,3.4,1.7,1.3,'silver')]
S+=[c(8,-3,-.6,6,1.7,'engraved'),c(8,-2.4,-1.2,7.4,1.2,'silver')]
S+=both(4.2,-2.8,-.8,1.6,'engraved',1.4,22.5)+both(5.2,-1.6,.6,1,'silver',1.1,-22.5)
S+=both(5.3,.4,1.6,1.3,'bright',1.3,45)+both(3.2,-.8,.8,.8,'silver',1,-45)
# lion head on the guard
S+=[c(8,-4.4,.4,4.2,2.6,'engraved'),c(8,-4,0,3.4,3.2,'silver'),c(8,-3.4,-.4,2.2,3.8,'engraved'),
    c(8,-3.6,-2,1.2,4.4,'silver'),c(8,-4.3,-3.7,1.6,3.6,'dark')]
S+=both(.85,-1.6,-1.1,.55,'dark',4.2)+both(1.7,-.2,1,1.1,'silver',2.4,45)+both(2.4,-3.4,-1.6,1,'engraved',2,45)
# grip with wire wrap
S+=[c(8,-12,-4,1.6,1.6,'leather')]
for i in range(8): S+=[c(8,-11.6+i,-11.15+i,1.95,1.95,'silver',rot=22.5)]
S+=[c(8,-5,-4,2.4,2.4,'engraved'),c(8,-12.6,-11.6,2.4,2.4,'engraved')]
# knuckle bow
S+=[c(11.7,-11,-3,.7,.9,'silver'),c(11.1,-12.6,-10.8,.7,.9,'silver',rot=-45),c(11.1,-3.6,-1.8,.7,.9,'silver',rot=45),
    c(9.8,-13,-12.3,2,.9,'silver'),c(12.1,-7.6,-6.2,.6,1.4,'engraved',rot=45)]
# pommel
S+=[c(8,-14.6,-12.6,2.8,2.4,'engraved'),c(8,-14.2,-13,3.4,1.8,'silver'),c(8,-14.6,-12.6,2,2,'dark',rot=45),c(8,-16,-14.6,1.1,1.1,'bright')]
T={k:f'silverknight:item/{k}' for k in tex};T['particle']=T['silver']
def disp(tp,fp,gs,ty):
    hand=lambda t,s:{'rotation':[0,-90,10],'translation':t,'scale':[s]*3}
    left=lambda t,s:{'rotation':[0,90,-10],'translation':t,'scale':[s]*3}
    return {'thirdperson_righthand':hand(*tp),'thirdperson_lefthand':left(*tp),
      'firstperson_righthand':hand(*fp),'firstperson_lefthand':left(*fp),
      'gui':{'rotation':[0,0,-45],'translation':[-1.4,-1.4,0],'scale':[gs]*3},
      'ground':{'translation':[0,3,0],'scale':[.5]*3},'fixed':{'rotation':[0,0,45],'translation':[-2,-2,0],'scale':[.5]*3}}
w(A+'/models/item/silver_sword.json',{'gui_light':'front','textures':T,'elements':S,
  'display':disp(([0,18.8,-2.9],1.1),([1.13,10.2,-2.1],.6),.42,0)})
# belt around the waist (body is 8 x 4 px, centred on 8,_,8). front = +z
B=[]
def band(x1,x2,y1,y2,z1,z2,t): 
    return [box(x1,y1,z2-.35,x2,y2,z2,t),box(x1,y1,z1,x2,y2,z1+.35,t),
            box(x1,y1,z1+.35,x1+.35,y2,z2-.35,t),box(x2-.35,y1,z1+.35,x2,y2,z2-.35,t)]
B+=band(3.4,12.6,7,9,5.4,10.6,'leather')
B+=band(3.3,12.7,8.7,9.1,5.3,10.7,'silver')+band(3.3,12.7,6.9,7.3,5.3,10.7,'silver')
for i in range(17):
    x=3.7+i*.5
    B+=[box(x,7.8,10.6,x+.3,8.2,10.85,'bright'),box(x,7.8,5.15,x+.3,8.2,5.4,'bright')]
B+=[box(6.6,6.5,10.6,9.4,9.5,10.95,'engraved'),box(7.1,7,10.9,8.9,9,11.15,'silver'),
    box(7.6,7.5,11.1,8.4,8.5,11.35,'dark',rot=45)]
for i in range(9):  # draped chain
    x=3.8+i*.95;y=6.4-1.3*math.sin(math.pi*i/8)
    B+=[box(x,y,10.7,x+.8,y+.4,11,'silver',rot=[-22.5,0,22.5][0 if i<3 else 1 if i<6 else 2])]
# hanger on the player's left hip
B+=[box(12.6,5,7,13,9.4,9,'leather'),box(12.9,7.6,7.3,13.3,8.8,8.7,'engraved'),
    box(12.8,4,7.2,13.4,5.4,8.8,'silver'),box(13.2,4.3,7.6,13.6,5.1,8.4,'dark',rot=45)]
w(A+'/models/item/silver_belt.json',{'gui_light':'front','textures':T,'elements':B,'display':{
 'gui':{'rotation':[25,30,0],'scale':[1.45]*3},'ground':{'translation':[0,2,0],'scale':[.7]*3},'fixed':{'scale':[1.2]*3},
 'thirdperson_righthand':{'translation':[0,2,0],'scale':[.6]*3},'firstperson_righthand':{'rotation':[20,30,0],'scale':[.6]*3}}})
# ---- data
w(A+'/lang/en_us.json',{'item.silverknight.silver_sword':'Silver Sword','item.silverknight.silver_belt':'Silver Belt'})
I=lambda n:{'item':n}
def recipe(n,cat,pat,key): w(f'{D}/silverknight/recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':cat,'pattern':pat,'key':key,'result':{'id':'silverknight:'+n,'count':1}})
recipe('silver_belt','equipment',['LLL','   ','III'],{'L':I('minecraft:leather'),'I':I('minecraft:iron_ingot')})
recipe('silver_sword','equipment',[' I ','GIG',' S '],{'I':I('minecraft:iron_ingot'),'G':I('minecraft:gold_ingot'),'S':I('minecraft:stick')})
w(D+'/trinkets/tags/item/legs/belt.json',{'replace':False,'values':['silverknight:silver_belt']})
w(D+'/trinkets/entities/silverknight.json',{'entities':['player'],'slots':['legs/belt']})
w(D+'/minecraft/tags/item/swords.json',{'replace':False,'values':['silverknight:silver_sword']})
