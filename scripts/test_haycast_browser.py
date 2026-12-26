"""HayCast UI runtime regression (Chromium + mock TV; no hardware required)."""
from pathlib import Path
import json, os
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
import threading
from playwright.sync_api import sync_playwright

root = Path("haycast-pwa").resolve()
calls = []
mock_status = {"title":"Mock TV","playing":False,"page":"haytv","volumePercent":61,"muted":False,"controlsLocked":False,"themeId":""}
mock_connection = {"connected":True}
# Test-only installed icon, never uses a remote brand image or external URL.
mock_app_icon = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACgAAAAoCAYAAACM/rhtAAABD0lEQVR4nNXYsRHCMAwF0A/HEqlpoGAENmAPZsoeaZiDAjZgDKh8F0zsKNGXZNSSRO++sA3Z3PbnNxqubTRgrpoH7iQXnQ5HM8D9+ah+XgVawvIeJWhxxB44Sb9JoDeu1vcHGIUr9W9+FX8Bo9NLNXaoE+yGXvuIalFGbImkfQe7oTeB0hcJG2myiplpmm4zDKT5PqhFumzUmpG7niRrkO5H3dI0w85iKTIM+LpcRdeJfvIzSwpL5ZrgUhzglOAaWCrzBDU4wBioxQFGI2bAUtETZOIAYoJsWCpKglY4gAC0xAEZcO5FjleNHf/1xx2ITzHvP5lgFHKqb3HE3shSv+o+mG5q9g2r9CGW1fwq/gA4g0+S7i/GDAAAAABJRU5ErkJggg=="
class Handler(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs): super().__init__(*args, directory=str(root), **kwargs)
    def log_message(self, *args): pass
    def reply(self, obj):
        raw = json.dumps(obj).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(raw)))
        self.end_headers()
        self.wfile.write(raw)
    def do_GET(self):
        path = self.path.split("?")[0]
        if path == "/pairing-status": return self.reply({"approved": True, "connected": mock_connection["connected"], "scopes": ["remote","apps","player","screen"], "token": "mock-token"})
        if path == "/installed-apps": return self.reply({"items":[{"packageName":"test.youtube","label":"YouTube","icon":mock_app_icon},{"packageName":"test.other","label":"Other TV App","icon":"https://example.invalid/untrusted.png"}]})
        if path == "/status": return self.reply(dict(mock_status))
        return super().do_GET()
    def do_POST(self):
        path = self.path.split("?")[0]
        raw = self.rfile.read(int(self.headers.get("Content-Length", "0")))
        calls.append((path,json.loads(raw or b"{}")))
        self.reply({"ok":True})

server=ThreadingHTTPServer(("127.0.0.1",0),Handler)
threading.Thread(target=server.serve_forever,daemon=True).start()
url=f"http://127.0.0.1:{server.server_port}/index.html?token=mock-token"
try:
    with sync_playwright() as p:
        browser=p.chromium.launch(headless=True,args=["--no-sandbox"],executable_path=os.getenv("HAYCAST_CHROMIUM") or None)
        page=browser.new_page(viewport={"width":390,"height":844},service_workers="block")
        errors=[]
        page.on("pageerror",lambda e: errors.append(str(e)))
        def capture(name):
            if os.getenv("HAYCAST_GALLERY"):
                page.screenshot(path=f"docs/promotion/assets/pwa/{name}.png")
        page.goto(url)
        page.locator("#shortcuts button").first.wait_for()
        if page.locator('#haycastInstallNotice').is_visible(): page.locator('#haycastInstallLater').click()
        page.wait_for_function("document.getElementById('remoteFeedback').textContent.includes('Mock TV') || document.getElementById('remoteFeedback').textContent.includes('TV bağlı')")
        assert page.locator("#numbers button").all_text_contents()==["1","2","3","4","5","6","7","8","9","←","0","OK"]
        assert page.locator("#shortcuts button").count()==6
        page.wait_for_function("document.querySelector('#shortcuts button img')?.naturalWidth===40")
        assert page.locator("#shortcuts img").count()==1
        assert page.locator("#inputFold").is_hidden()
        assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
        capture("kumanda")
        # A currently paired handset follows real changes without a new QR code.
        mock_status["themeId"] = "skin-nova-command"
        page.wait_for_function("document.documentElement.dataset.keyStyle==='nova-command'")
        mock_status["themeId"] = "skin-ivory-lounge"
        page.wait_for_function("document.documentElement.dataset.keyStyle==='ivory-lounge'")
        page.wait_for_function("document.getElementById('nowplaying').textContent.includes('Player ses %61')")
        mock_connection["connected"] = False
        page.wait_for_function("!document.getElementById('deviceSwitch').classList.contains('online')")
        mock_connection["connected"] = True
        mock_status["themeId"] = ""
        page.wait_for_function("document.getElementById('deviceSwitch').classList.contains('online')")
        page.wait_for_function("document.documentElement.dataset.keyStyle==='3d'")
        # Select each new style through the same UI a user operates. Keep all original controls.
        def change_style(style):
            page.locator("#pwaEdge").click()
            page.locator("#pwaDrawer [data-open=settings]").click()
            if page.locator("#pref_followTvStyle").is_checked(): page.locator("#pref_followTvStyle").uncheck()
            page.locator("#pref_style").select_option(style)
            page.locator("#savePwaPrefs").click()
            page.locator("#close").click()
            assert page.locator("html").get_attribute("data-key-style") == style
            assert page.evaluate("JSON.parse(localStorage.getItem('haycast_pwa_preferences_v2')).style") == style

        original_actions = sorted(page.locator(".remote-shell [data-action]").evaluate_all("(nodes) => nodes.map(n => n.dataset.action)"))
        def group_order():
            return page.locator(".remote-shell").evaluate("(e) => Array.from(e.children, n => n.id || n.className)")
        original_order = group_order()
        new_orders = []
        for style in ("orbit", "mosaic", "frost", "nova-command", "mosaic-pro", "ivory-lounge"):
            change_style(style)
            assert page.locator(".remote-shell").get_attribute("data-premium-layout") == style
            order = group_order()
            assert sorted(order) == sorted(original_order) and order != original_order
            new_orders.append(tuple(order))
            assert sorted(page.locator(".remote-shell [data-action]").evaluate_all("(nodes) => nodes.map(n => n.dataset.action)")) == original_actions
            if style=="orbit":
                assert page.locator(".reference-orbit-nav [data-action=home]").count()==1
                assert page.locator(".controlstage .dpad").bounding_box()["width"]>=180
                assert page.locator(".reference-shortcuts #shortcuts").is_visible()
            if style=="mosaic":
                assert page.locator(".reference-mosaic-grid button").count()==8
                assert page.locator(".controlstage").is_hidden()
                page.locator("#referenceMosaicMode").click()
            if style == "frost":
                assert page.locator(".reference-frost-side button").count()==4
                pad=page.locator(".controlstage #touchpad").bounding_box()
                side=page.locator(".reference-frost-side").bounding_box()
                volume=page.locator(".controlstage [data-ref-slot=volume]").bounding_box()
                assert side["x"]+side["width"]<=pad["x"]+2
                assert pad["x"]+pad["width"]<=volume["x"]+2
                assert page.locator(".controlstage #touchpad").is_visible(), "Frost must have a real primary touchpad"
                assert page.locator(".dpad").is_hidden()
                assert page.locator("#frostPadMode").is_visible()
                page.locator("#frostPadMode").click()
            assert page.locator(".dpad [data-action=ok]").is_visible()
            before_commands = len(calls)
            with page.expect_response(lambda response: "/command" in response.url and response.request.method == "POST") as command_response:
                page.locator(".dpad [data-action=ok]").click()
            assert command_response.value.ok
            page.wait_for_function("document.getElementById('remoteFeedback').textContent.includes('Komut TV')")
            assert any(path == "/command" and payload.get("action") == "ok" for path, payload in calls[before_commands:]), style
            if style=="mosaic":
                page.locator("#referenceMosaicMode").click()
                assert page.locator(".controlstage").is_hidden()
            if style == "frost":
                page.locator("#frostPadMode").click()
                assert page.locator(".controlstage #touchpad").is_visible()
                assert page.locator(".dpad").is_hidden()
            else:
                assert page.locator("#inputFold #touchpad").count()==1
            if style in ("nova-command", "mosaic-pro", "ivory-lounge"):
                assert page.locator("#remoteThemeBrand").is_visible()
                assert page.locator("#remoteThemeName").inner_text() == {"nova-command":"YILDIZ KOMUTA","mosaic-pro":"MOZAİK","ivory-lounge":"FİLDİŞİ SALONU"}[style]
                assert page.locator(".v8split").evaluate("(e) => e.firstElementChild.classList.contains('v8apps')") == (style == "mosaic-pro")
            for width, height in ((390, 844), (320, 640), (844, 390), (1024, 768)):
                page.set_viewport_size({"width": width, "height": height})
                assert page.evaluate("document.documentElement.scrollWidth <= innerWidth + 2"), (style, width)
            page.set_viewport_size({"width":390,"height":844})
            page.evaluate("document.documentElement.scrollTop=0;document.body.scrollTop=0;window.scrollTo(0,0)")
            page.wait_for_timeout(300)
            capture("kumanda-" + style)
            page.locator('[data-jump="v8numbers"]').click()
            assert page.locator('#numbers button:focus').count() == 1
            page.locator('[data-jump="v8input"]').click()
            assert page.locator('#inputFold').is_visible()
            assert page.evaluate("document.documentElement.scrollWidth <= innerWidth + 2")
            page.locator('#inputToggle').click()
            page.locator('[data-jump="v8main"]').click()
            page.evaluate("window.scrollTo(0,0)")
        assert len(set(new_orders)) == 6
        for style in ("flat", "glass", "3d"):
            change_style(style)
            assert group_order() == original_order
            assert page.locator(".v8apps #shortcuts").count()==1
            assert page.locator(".session #remoteJump").count()==1
            assert page.locator(".v8system #powerKey").count()==1
            assert sorted(page.locator(".remote-shell [data-action]").evaluate_all("(nodes) => nodes.map(n => n.dataset.action)")) == original_actions
            before_commands = len(calls)
            with page.expect_response(lambda response: "/command" in response.url and response.request.method == "POST") as command_response:
                page.locator(".dpad [data-action=ok]").click()
            assert command_response.value.ok
            assert any(path == "/command" and payload.get("action") == "ok" for path, payload in calls[before_commands:]), style
            for width, height in ((320, 640), (390, 844), (844, 390), (1024, 768)):
                page.set_viewport_size({"width": width, "height": height})
                assert page.evaluate("document.documentElement.scrollWidth <= innerWidth + 2"), (style, width)
            page.set_viewport_size({"width": 390, "height": 844})
        change_style("3d")
        assert group_order() == original_order
        if os.getenv("HAYCAST_LAYOUT_ONLY")=="1":
            assert not errors, errors
            print("HayCast nine layouts, responsive geometry, actual mock-TV commands and layout restoration passed.")
            browser.close()
            raise SystemExit(0)

        assert page.locator(".remote-shell").get_attribute("data-premium-layout") is None
        page.locator("#dayMode").click()
        assert page.locator("html.day").count() == 1
        capture("acik")
        page.locator("#dayMode").click()
        page.locator("#deviceSwitch").click()
        assert page.locator("#tokenInput").input_value() == ""
        page.locator("#close").click()
        before=page.locator(".v8media").evaluate('(e) => e.offsetTop')
        page.locator("#inputToggle").click()
        page.locator("#inputFold").wait_for(state="visible")
        page.locator("#inputToggle").evaluate("el=>el.scrollIntoView({block:'start'})")
        page.wait_for_timeout(420)
        capture("klavye")
        page.locator("#row1 button").first.click()
        assert page.locator("#text").input_value().lower()=="q"
        page.locator("#sendtext").click()
        page.wait_for_function("document.getElementById('text').value === ''")
        assert any(path=="/text" for path,_ in calls)
        sample = "İstanbul Iğdır Çç Ğğ İı Şş Öö Üü"
        page.locator("#text").fill(sample)
        page.locator("#sendtext").click()
        page.wait_for_function("document.getElementById('text').value === ''")
        assert ("/text", {"text": sample}) in calls
        assert page.locator(".v8media").evaluate("(e) => e.offsetTop")>before
        page.locator("#inputToggle").click()
        assert page.locator("#inputFold").is_hidden()
        page.locator("[data-action=home]").click()
        page.wait_for_function("document.getElementById('remoteFeedback').textContent.includes('Komut TV')")
        assert any(path=="/command" and body.get("action")=="home" for path,body in calls)
        page.locator("#pwaEdge").click()
        page.locator("#pwaShortcuts").click()
        page.locator("#shortcutEditor input").first.fill("Video")
        page.locator("#shortcutEditor select").first.select_option("test.other")
        page.locator("#saveShortcuts").click()
        page.locator("#close").click()
        assert page.locator("#shortcuts button").first.inner_text()=="Video"
        page.locator("#shortcuts button").first.click()
        page.wait_for_timeout(400)
        assert any(path=="/launch-app" and body.get("packageName")=="test.other" for path,body in calls)
        page.locator("#pwaEdge").click()
        page.locator("#pwaDrawer [data-open=settings]").click()
        page.locator("#v8SettingsTabs button").nth(1).click()
        page.locator("#pref_layout").select_option("en")
        page.locator("#savePwaPrefs").click()
        page.locator("#close").click()
        page.locator("#inputToggle").click()
        assert page.locator("#row1 button").count()==10
        page.locator("#inputToggle").click()
        page.set_viewport_size({"width":844,"height":390})
        page.locator("#pwaEdge").click()
        page.locator("#pwaDrawer [data-open=gamepad]").click()
        page.locator(".v8deck").wait_for(state="visible")
        page.wait_for_timeout(340)
        capture("gamepad")
        assert page.locator(".v8stick").count()==2
        assert page.evaluate("document.getElementById('dialogBody').scrollWidth <= document.getElementById('dialogBody').clientWidth + 2")
        for _ in range(3): page.locator("#v8Profile").click()
        assert "OYUN" in page.locator("#v8Profile").inner_text()
        page.locator(".v8diamond [data-vp=a]").click()
        page.wait_for_timeout(400)
        assert any(path=="/command" and body.get("action")=="gamepad_a" for path,body in calls)
        page.locator("#close").click()
        page.locator("#pwaEdge").click()
        page.locator("#pwaUpdate").click()
        assert page.locator("#v8LastCheck").is_visible()
        page.locator("#close").click()
        # Use two genuine Chromium WebRTC peers, with a canvas in place of OS capture.
        # Replace only the TV signaling endpoint. Deliberately return an early ICE candidate.
        page.evaluate("""() => {
          const canvas=document.createElement('canvas');
          canvas.width=320;canvas.height=180;
          const ctx=canvas.getContext('2d');
          window.paint=setInterval(()=>{ctx.fillStyle='green';ctx.fillRect(0,0,320,180);ctx.fillText(String(Date.now()),20,20)},50);
          const stream=canvas.captureStream(15);
          navigator.mediaDevices.getDisplayMedia=async()=>stream;
          const orig=window.fetch, queue=[], pending=[];
          window.signals=[];window.recv=document.createElement('video');
          recv.autoplay=true;recv.muted=true;document.body.appendChild(recv);
          let tv;
          function peer(){
            window.tv=tv=new RTCPeerConnection();
            tv.onicecandidate=e=>{if(e.candidate)queue.unshift({kind:'ice',signal:e.candidate.toJSON()})};
            tv.ontrack=e=>{recv.srcObject=e.streams[0];recv.play()};
          }
          window.fetch=async(url,opts={})=>{
            if(!String(url).includes('/live/signal'))return orig(url,opts);
            if(opts.method!=='POST')return new Response(JSON.stringify(queue.splice(0)));
            const {kind,signal}=JSON.parse(opts.body);
            signals.push(signal.type||kind);
            if(signal.type==='viewer_ready'){
              peer();tv.addTrack(stream.getVideoTracks()[0],stream);
              await tv.setLocalDescription(await tv.createOffer());
              queue.push({kind:'offer',signal:tv.localDescription.toJSON()})
            }else if(kind==='answer'){
              await tv.setRemoteDescription(signal);
              for(const c of pending.splice(0))await tv.addIceCandidate(c)
            }else if(kind==='offer'){
              peer();await tv.setRemoteDescription(signal);
              await tv.setLocalDescription(await tv.createAnswer());
              queue.push({kind:'answer',signal:tv.localDescription.toJSON()})
            }else if(signal.candidate){
              if(tv.remoteDescription)await tv.addIceCandidate(signal);else pending.push(signal)
            }else if(['viewer_disconnected','phone_share_stopped'].includes(signal.type)){
              tv.close();queue.length=0
            }
            return new Response('{}')
          };
          document.querySelector('[data-open=control]').click()
        }""")
        page.locator('#mirrorToggle').click()
        page.wait_for_function("document.getElementById('livePreview').currentTime > .15",timeout=12000)
        video=page.locator('#livePreview')
        video.click()
        box=video.bounding_box()
        width=min(box["width"],box["height"]*16/9)
        page.mouse.move(box["x"]+box["width"]*.5-width*.30,box["y"]+box["height"]*.5)
        page.mouse.down()
        page.mouse.move(box["x"]+box["width"]*.5+width*.30,box["y"]+box["height"]*.5)
        page.mouse.up()
        page.wait_for_timeout(350)
        assert any(path=='/tap' and abs(body['x']-.5)<.02 and abs(body['y']-.5)<.02 for path,body in calls)
        assert any(path=='/swipe' and body['x2']-body['x1']>.5 for path,body in calls)
        page.locator('#mirrorToggle').click()
        page.wait_for_function("signals.includes('viewer_disconnected')")
        page.locator('#sharePhoneScreen').click()
        page.wait_for_function("recv.currentTime>.15",timeout=12000)
        page.locator('#sharePhoneScreen').click()
        page.wait_for_function("signals.includes('phone_share_stopped')")
        assert page.evaluate("signals[signals.indexOf('viewer_disconnected')+1]==='offer'")
        print('HayCast WebRTC video in both directions, tap, swipe and stop passed.')
        page.locator("#close").click()
        page.locator("#endSession").click()
        assert "token=" not in page.url
        page.locator("#endSession").wait_for(state="hidden")
        assert page.evaluate("!document.querySelector('#deviceSwitch.online') && !Object.keys(localStorage).some(k => k.startsWith('haycast_token_') || k.startsWith('haycast_pair_client_'))")
        assert not errors, errors
        for hint in ("nova-command", "mosaic-pro", "ivory-lounge"):
            extra = browser.new_page(viewport={"width": 390, "height": 844}, service_workers="block")
            extra.goto(url + "&style=" + hint)
            extra.wait_for_function("(hint) => document.documentElement.dataset.keyStyle === hint", arg=hint)
            assert "style=" not in extra.url and "token=" not in extra.url
            extra.close()
        browser.close()
        print("HayCast Chromium UI, keyboard, shortcuts, gamepad and update screen passed.")
finally:
    server.shutdown()
