import sys; sys.path[:0]=['/tmp/promo/lib','/tmp/promo/sharks']
from render import *; from brand import BRAND
R='/home/user/dwurdy-sharks/docs/promo/capture/raw/'
F=lambda *a,**k: feature_card(BRAND,*a,**k)
HERO=R+'sh_hero.png'

Sv=[("~470 sharks, p95 tick 5 to 13 ms","Five-minute stress runs with 500 sharks alive on the GameTest server."),
    ("Wild sharks despawn again","Fixes the upstream bug that kept every large shark loaded forever. Tamed and named sharks stay."),
    ("Oceans only","Natural spawns are limited to ocean biomes by a biome tag that datapacks can extend. No more bull sharks in rivers."),
    ("Spawn caps that hold","Local and whole-dimension caps. A 2,000-attempt spawn storm settled at 8 admitted sharks.")]
sb="".join(f'<div class="box"><div class="bt">{a}</div><div class="bd">{b}</div></div>' for a,b in Sv)
server=info_card(BRAND,"Built for servers and big packs","The shark mod that won't melt your server",f'<div class="grid" style="grid-template-columns:1fr 1fr;grid-template-rows:1fr 1fr">{sb}</div>')

Cf=[("Per-species switches","Turn natural spawning off for any of the 24 species, or all of them at once."),
    ("Balance every shark","Damage, speed and max health per species, plus global multipliers. Megalodon damage and armor bypass have their own keys."),
    ("Caps as gamerules","dwurdySharksLargeSharkLocalCap, AmbientFishLocalCap, SpawnCapRadius and global caps, live per world."),
    ("Behaviour toggles","Dryout timing, item eating, despawn distance, aggro range, and opt-in boat attacks.")]
cb="".join(f'<div class="box"><div class="bt">{a}</div><div class="bd">{b}</div></div>' for a,b in Cf)
config=info_card(BRAND,"For modpack makers","Tune every shark from one config",f'<div class="grid" style="grid-template-columns:1fr 1fr;grid-template-rows:1fr 1fr;height:calc(100% - 70px)">{cb}</div><div class="bd" style="margin-top:20px"><span class="mono" style="color:var(--fg)">dwurdysharks-server.toml</span> plus seven <span class="mono" style="color:var(--fg)">dwurdySharks*</span> gamerules. Defaults keep the original mod\'s feel.</div>')

def title():
    W,H=1920,1080
    css=f""".hero{{position:absolute;inset:0;background:url({uri(HERO)}) center/cover}}
    .shade{{position:absolute;inset:0;background:linear-gradient(0deg,rgba(5,15,22,.9) 0,rgba(5,15,22,.45) 40%,transparent 65%)}}
    .wrap{{position:absolute;left:84px;bottom:84px;display:flex;align-items:flex-end;gap:40px}}
    .icon{{width:210px;height:210px;border-radius:26px;box-shadow:0 10px 40px rgba(0,0,0,.6)}}
    .eyebrow{{font-size:28px;margin-bottom:10px}} .word{{font-size:130px;text-shadow:0 4px 30px rgba(0,0,0,.5)}}
    .tag{{font-size:36px;margin:16px 0 22px;color:#fff;max-width:1250px}} .chip{{font-size:24px}}"""
    body=f"""<div class="hero"></div><div class="shade"></div><div class="wrap"><img class="icon" src="{uri(BRAND['icon'])}"><div>
      <div class="eyebrow">{BRAND['eyebrow']}</div><div class="word">{BRAND['name']}</div><div class="tag">{BRAND['tagline']}</div><div>{chips(BRAND)}</div></div></div>"""
    return page(BRAND,body,W,H,css),W,H

cards=[
 ('01-title',title()),
 ('02-megalodon',F(R+'sh_megalodon.png',"Meet the Megalodon","The biggest predator in the ocean. Its bite has its own damage setting, and armor bypass is optional.")),
 ('03-greatwhite',F(R+'sh_greatwhite.png',"Great White","The classic predator. Hunts other sea life and fights back hard when hurt.")),
 ('04-lineup',F(R+'sh_lineup.png',"23 creatures, one mod","Great White, Tiger, Bull, Mako, Blue, Oceanic Whitetip, Lemon, Nurse, Greenland, Megalodon and many more.")),
 ('05-whaleshark',F(R+'sh_whaleshark.png',"Gentle giants","The Whale Shark cruises with Pilot Fish and Remora. Filter feeders never attack players.")),
 ('06-basking',F(R+'sh_basking.png',"Basking Sharks eat krill","Krill swarms feed the filter feeders and the fish that hunt them.")),
 ('07-reef',F(R+'sh_reef.png',"Life on the reef","Blacktip, Lemon and Bonnethead sharks share the reef with Nurse Sharks resting on the bottom.")),
 ('08-greenland',F(R+'sh_greenland.png',"Greenland Shark under the ice","Cold and frozen oceans get their own shark.")),
 ('09-axodile',F(R+'sh_axodile.png',"Axodiles","The Axodile and the Greater Axodile lurk at the water's edge.")),
 ('10-landshark',F(R+'sh_landshark.png',"Land Shark","A shark that lives on land and burrows under the sand.")),
 ('11-barracuda',F(R+'sh_barracuda_krill.png',"Barracuda","Fast hunters that sprint through schools of krill and pilot fish.")),
 ('12-aggressive',F(R+'sh_extra_bite.png',"Want danger? Turn it on","/gamerule dwurdySharksAggressiveSharks true makes big predators hunt players. Off by default.")),
 ('13-boat',F(R+'sh_boat.png',"Sharks that sink boats","Opt in with sharksAttackBoats and large sharks ram occupied boats until they break.")),
 ('14-armor',F(R+'sh_armor.png',"Shark-tooth gear","Jagged armor, the Shark Tooth Club, Megalodon Tooth, Spetum, Maelstrom Bow and the Land Mine.",focus="center 60%")),
 ('15-food',F(R+'sh_food.png',"Cook the catch","Shark fin soup, krill noodles, krill cake, cellophane noodles, fish broth, cooked barracuda and more.")),
 ('16-plush',F(R+'sh_plush.png',"Shark Plush","A shark plushie to decorate your base.",focus="center 70%")),
 ('17-tab',F(R+'sh_creative_tab.png',"Everything in one tab","Spawn eggs, buckets, gear, food and the plush, all in the Dwurdy Sharks creative tab.",zoom=1.3,focus="50% 45%")),
 ('18-server',server),
 ('19-config',config),
]
O2='/tmp/promo/sharks/gallery/'
import shutil; shutil.rmtree(O2,ignore_errors=True)
J=[(*c,O2+f'gallery-{k}.png') for k,c in cards]
B2=dict(BRAND,tagline='23 sea creatures, shark-tooth gear and food. Built for busy servers.')
J.append((*header_banner(B2,HERO),O2+'banner.png'))
render_all(J)
from PIL import Image
import os
for f in sorted(os.listdir(O2)):
    p=O2+f
    if f.startswith('gallery') and os.path.getsize(p)>1_400_000:
        Image.open(p).convert('RGB').save(p[:-4]+'.jpg',quality=92); os.remove(p)
