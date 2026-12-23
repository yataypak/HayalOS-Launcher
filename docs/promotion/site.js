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
  const option = $('skin').selectedOptions[0]
  const settings = $('view').getAttribute('aria-pressed') === 'true'
  const path = settings ? option.dataset.settings : option.dataset.home
  $('view').hidden = !option.dataset.settings
  $('view').textContent = settings ? 'Ana ekranı göster' : 'Ayarları göster'
  $('preview').hidden = !path
  if(path) $('preview').src = path
  $('preview').alt = option.text + (settings ? ' ayarları' : ' ana ekranı')
  $('caption').textContent = path ? option.dataset.source : 'Bu temanın emülatör görüntüsü bekleniyor.'
  $('description').textContent = option.dataset.note
  $('palette').replaceChildren(...option.dataset.colors.split(',').map(color=>{
    const swatch=document.createElement('span')
    swatch.style.background=color
    swatch.title=color
    return swatch
  }))
}
$('skin').onchange=()=>{ $('view').setAttribute('aria-pressed','false'); displayTheme() }
$('view').onclick=()=>{ $('view').setAttribute('aria-pressed',String($('view').getAttribute('aria-pressed')!=='true')); displayTheme() }
displayTheme()
