#!/usr/bin/env python3
"""Capture the actual approved HTML reference, not a newly drawn approximation."""
import hashlib
import json
from pathlib import Path
from playwright.sync_api import sync_playwright

ROOT=Path(__file__).resolve().parents[1]
REF=ROOT/"docs/promotion/approved-html"
OUT=ROOT/"build/approved-html-reference"
OUT.mkdir(parents=True,exist_ok=True)
rows=json.loads((REF/"manifest.json").read_text())
measure="""() => {
 const stage=document.querySelector('.stage'),r=stage.getBoundingClientRect(),s=r.width/1280;
 const box=e=>{let b=e.getBoundingClientRect();return {x:Math.round((b.left-r.left)/s),y:Math.round((b.top-r.top)/s),w:Math.round(b.width/s),h:Math.round(b.height/s)}};
 const main=document.querySelector('.main');
 return {stage:box(stage),header:box(document.querySelector('.header')),main:box(main),
   areas:[...main.children].map(e=>({label:e.dataset.component||e.className,rect:box(e),
       child:[...e.children].filter(c=>c.className).slice(0,8).map(c=>({label:c.className,rect:box(c)}))})),
   dock:box(document.querySelector('.dock'))};
}"""
result={}
with sync_playwright() as p:
    browser=p.chromium.launch(headless=True,args=["--no-sandbox","--disable-dev-shm-usage"])
    for reference in rows:
        src=REF/reference["file"]
        assert hashlib.sha256(src.read_bytes()).hexdigest()==reference["sha256"]
        page=browser.new_page(viewport={"width":1280,"height":720},device_scale_factor=1)
        failures=[]
        page.on("pageerror",lambda err:failures.append(str(err)))
        page.goto(src.as_uri())
        page.wait_for_selector(".stage[data-screen=home]")
        state={}
        for name,screen in (("home","home"),("player","tv"),("haybook","book"),("haycast","cast"),("settings","settings"),("apps","apps")):
            if screen!="home":
                # The existing prototype's render function updates the complete real DOM.
                page.evaluate("(screen)=>{S.screen=screen;render()}",screen)
                page.wait_for_selector(".stage[data-screen="+screen+"]")
            state[name]=page.evaluate(measure)
            assert state[name]["stage"]["w"]==1280 and state[name]["stage"]["h"]==720,(reference["id"],name,state[name])
            assert state[name]["main"]["w"]>0 and state[name]["main"]["h"]>0
            page.screenshot(path=str(OUT/f"{reference['id']}-{name}.png"))
        assert not failures,(reference["id"],failures)
        result[reference["id"]]=state
        page.close()
    browser.close()
(OUT/"geometry.json").write_text(json.dumps(result,indent=2,ensure_ascii=False)+"\n")
print(f"Captured {len(result)*6} approved HTML screens at 1280×720 and measured actual DOM rectangles.")
