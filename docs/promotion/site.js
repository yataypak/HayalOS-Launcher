const $ = id => document.getElementById(id)
function mode(value) {
  document.documentElement.dataset.mode = value
  $('mode').textContent = value === 'dark' ? 'Açık tema' : 'Koyu tema'
}
let preferred = matchMedia('(prefers-color-scheme: light)').matches ? 'light' : 'dark'
try { preferred = localStorage.getItem('hayalos-appearance') || preferred } catch {}
mode(preferred)
$('mode').onclick = () => {
  mode(document.documentElement.dataset.mode === 'dark' ? 'light' : 'dark')
  try { localStorage.setItem('hayalos-appearance', document.documentElement.dataset.mode) } catch {}
}
function displayTheme(){
  const option=$('skin').selectedOptions[0]
  $('description').textContent=option.dataset.note
  const img=$('themeReference'), path=option.dataset.reference
  img.hidden=!path
  if(path){img.src=path;img.alt=option.text+' — tema renk referansı'}
  else img.removeAttribute('src')
  $('caption').textContent=option.text+(path?' — 23 Aralık emülatör çekimi; son APK görüntüsü değildir.':' — yeni gerçek ekran çekimi bekleniyor.')
  $('palette').replaceChildren(...option.dataset.colors.split(',').map(color=>{const swatch=document.createElement('span');swatch.style.background=color;swatch.title=color;return swatch}))
}
$('skin').onchange=displayTheme
displayTheme()
