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
function displayTheme(){const option=$('skin').selectedOptions[0];$('description').textContent=option.dataset.note;$('caption').textContent=option.text+' — yeni gerçek ekran çekimi doğrulanmayı bekliyor.';$('palette').replaceChildren(...option.dataset.colors.split(',').map(color=>{const swatch=document.createElement('span');swatch.style.background=color;swatch.title=color;return swatch}))}
$('skin').onchange=displayTheme
displayTheme()
