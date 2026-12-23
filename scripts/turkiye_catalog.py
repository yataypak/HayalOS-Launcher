"""Refresh packaged public Turkey listings. Run from repo root. No streams are redistributed."""
import json, re, sys, unicodedata
from pathlib import Path
from urllib.parse import urlsplit
import datetime as dt
from audit_ready_catalog import inspect_url, audit, digest, approval_reason, CATALOG, RIGHTS
from urllib.request import Request, urlopen

SOURCES = {
    'nexus.json':'https://dearbulut.github.io/iptv/api/v1/by-country/tr.json',
    'iptv.m3u':'https://iptv-org.github.io/iptv/countries/tr.m3u',
    'radio.json':'https://de1.api.radio-browser.info/json/stations/bycountrycodeexact/TR?hidebroken=true&order=clickcount&reverse=true'
}
def fetch(name):
    if len(sys.argv)>1: return (Path(sys.argv[1])/name).read_text()
    with urlopen(Request(SOURCES[name],headers={'User-Agent':'HayalOS/4.4 Turkiye catalog'}),timeout=25) as r:
        return r.read(10_000_000).decode('utf-8')
def media(url):
    try:
        if inspect_url(url)!="eligible_syntax":return False
        u=urlsplit(url)
        h=u.hostname or ''
        if not u.scheme in ('http','https') or u.username or not re.fullmatch(r'[a-z0-9.-]+\.[a-z]{2,}',h):return False
        if any(s in h for s in ['vavoo','alwaysdata','onrender.com','raw.githubusercontent','localhost','tawk.to','.local','.internal']):return False
        if re.search(r'[\s<>\x00-\x1f]',url) or len(url)>600 or re.search('token|sig=|expires|password|auth=|key=',u.query,re.I):return False
        return True
    except ValueError:return False
local=set("ASTV ATVAlanya AksuTV AltasTV AnadoluNetTV ArasTV BRTV BirTV CayTV DenizPostasiTV DiyarTV ERTV ESTV ETVKayseri ETVManisa EdessaTV GuneydoguTV Haber61TV HunatTV IcelTV Kanal12 Kanal15 Kanal23 Kanal26 Kanal32 Kanal58 KanalFirat KanalV KayTV KentTurk KocaeliTV KonyaOlayTV LineTV MaviKaradenizTV MercanTV OBBTV OlayTurkTV SunRTV TV1 TV264 TV41 TV42 TV52 TVDen TempoTV TonTV TrabzonBuyuksehirBelediyesiTV UrfaNatikTV Van65TV".split())
order='TRT1 ATV KanalD ShowTV StarTV NOW TV8 Kanal7 TRT2 TRTHaber NTV CNNTurk HaberturkTV AHaber HaberGlobal HalkTV SozcuTV TGRTHaber BloombergHT TRTBelgesel TRTSpor TRTCocuk'.split()
def quality(label):
    m=re.search(r'(\d{3,4})p',label or '')
    return int(m[1]) if m else 0
def television():
    items={}
    for c in json.loads(fetch('nexus.json')):
        if c['is_nsfw'] or c.get('closed') or c['country']!='TR' or not c['id'].endswith('.tr'):continue
        short=c['id'][:-3]
        if short.startswith(('beIN','Tivibu','DisneyJr','BabyTV','FX','CartoonNetwork')):continue
        streams={}
        items[c['id']]=(c,streams)
        for t in c['streams']:
            u=t['url']
            if short == 'StarTV' and u.startswith('https://dogus.daioncdn.net/startv/startv_720p.m3u8?'):
                u='https://dogus.daioncdn.net/startv/startv_720p.m3u8?app=a20ac41e-bdc3-4aa1-934d-26b484480ac9&ce=3'
            if u.startswith('http://canli.tvden.com.tr/'): u='https:'+u[5:]
            if not media(u) or t.get('referrer') or t.get('user_agent') or '.m3u8' not in u.lower():continue
            status=(t.get('health') or {}).get('status')
            if status not in ('online','regional','blocked','timeout'):continue
            streams[u]=(quality(t.get('quality')),status=='online')
    key=None
    for line in fetch('iptv.m3u').splitlines():
        if line.startswith('#EXTINF'):
            match=re.search('tvg-id="([^@"]+)',line)
            key=match[1] if match else None
            height=quality(line.split(',')[-1])
        elif key in items and media(line) and '.m3u8' in line.lower():
            items[key][1].setdefault(line,(height,False))
    checks=Path(sys.argv[1],"tvresult.json") if len(sys.argv)>1 else None
    status=json.loads(checks.read_text()) if checks and checks.exists() else {}
    out=[]
    for key,(c,streams) in items.items():
        streams={u:v for u,v in streams.items() if status.get(u) not in ("401","404","502")}
        if not streams:continue
        short=key[:-3]
        urls=sorted(streams,key=lambda u:(status.get(u)=='HLS',streams[u][0],streams[u][1],u.startswith('https:'), 'master' in u),reverse=True)
        cats={'news':'Haber','sports':'Spor','kids':'Çocuk','music':'Müzik','documentary':'Belgesel','religious':'Din','business':'Ekonomi'}
        group='Yerel' if short in local else 'Ulusal'
        if short in {'AlmahriahTV','ElsharqTV','MekameleenTV','TRTArabi','TRTWorld','EuroD','Kanal7Avrupa','ShowTurk'}:group='Dünya'
        label=next((cats[g] for g in c['categories'] if g in cats),'')
        if label:group+=' • '+label
        out.append(dict(id=key,name=c['name'],group=group,urls=urls,logo=c.get('logo') or '',height=streams[urls[0]][0]))
    return sorted(out,key=lambda x:(order.index(x['id'][:-3]) if x['id'][:-3] in order else len(order),x['group'].startswith('Yerel'),x['name']))
def radio():
    rows={}; seen=set()
    for s in json.loads(fetch('radio.json')):
        name=' '.join(s['name'].split())[:90]
        url=s.get('url_resolved') or s['url']
        if url.startswith('https://dygedge.radyotvonline.net/radyovoyage/playlist.m3u8?'):
            url='https://dygedge.radyotvonline.net/radyovoyage/playlist.m3u8'
        if url in {
            'https://turkmedya.radyotvonline.com/turkmedya/ligradyo.stream/playlist.m3u8',
            'https://sslyayin.netyayin.net/tempo/stream','https://gozdefm.80.yayin.com.tr/stream',
        } or 'test yayını' in name.lower():continue
        if s['countrycode']!='TR' or not s['lastcheckok'] or not media(url) or url in seen or not name or s.get('is_nsfw'):continue
        if re.search(r'\b(porn|adult|xxx|erotik)\b',name+' '+s['tags'],re.I):continue
        seen.add(url)
        k=re.sub(r'[\W_]+','',unicodedata.normalize('NFKD',name.casefold()).replace('ı','i'))
        if not k:continue
        icon=s.get('favicon') or ''
        area=' '.join(s.get('state','').split())[:50]
        row=rows.setdefault(k,dict(id='radio:'+s['stationuuid'],name=name,group='Radyo • '+(area or 'Türkiye'),logo=icon if media(icon) and icon.startswith('https:') else '',urls={}))
        row['urls'][url]=(s['bitrate'],url.startswith('https:'))
    for row in rows.values():row['urls']=sorted(row['urls'],key=row['urls'].get,reverse=True)
    return list(rows.values())

def approved_refresh(current, candidates, rights, today):
    """Do not turn discovery into publishing. Never import third-party artwork."""
    audit(candidates, rights, today)
    grants = {(g["channel_id"], g["stream_sha256"]): g for g in rights["grants"]}
    result = dict(current)
    for kind in ("tv", "radio"):
        rows = {row["id"]: dict(row) for row in current[kind]}
        for item in candidates[kind]:
            allowed = []
            for url in item["urls"]:
                if inspect_url(url) != "eligible_syntax":
                    continue
                key = (item["id"], digest(url.strip()))
                grant = grants.get(key)
                if approval_reason(grant, *key, today) == "documented_approval" and "redistribution" in grant["scopes"]:
                    allowed.append(url.strip())
            if allowed:
                row = rows.setdefault(item["id"], dict(item, logo="", urls=[]))
                row["urls"] = list(dict.fromkeys(allowed + row["urls"]))
        result[kind] = list(rows.values())
    return result


if __name__ == "__main__":
    tv, stations = television(), radio()
    assert len(tv)>100 and len(stations)>400 and all(t['urls'] for t in tv+stations)
    current = json.loads(CATALOG.read_text())
    result = approved_refresh(current, {"tv": tv, "radio": stations}, json.loads(RIGHTS.read_text()), dt.date.today())
    if current != result:
        CATALOG.write_text(json.dumps(result, ensure_ascii=False, indent=1) + "\n")
    else:
        print("İzinli yeni yayın bulunamadı. Katalog korunuyor.")
