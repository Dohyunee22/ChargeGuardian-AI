"""Browser smoke checks and screenshot capture. Requires Playwright and Chromium."""
import os
from pathlib import Path
from playwright.sync_api import sync_playwright

root=Path(__file__).resolve().parents[1]
out=root/'screenshots'
html=(root/'index.html').read_text().replace('<link rel="stylesheet" href="style.css">','<style>'+(root/'style.css').read_text()+'</style>')
for name in ('data.js','app.js'):
    html=html.replace(f'<script src="{name}"></script>','<script>'+(root/name).read_text()+'</script>')
errors=[]
with sync_playwright() as pw:
    b=pw.chromium.launch(executable_path=os.environ.get('CHROMIUM_PATH') or None,headless=True)
    page=b.new_page(viewport={'width':1440,'height':900},device_scale_factor=1)
    page.on('pageerror',lambda e:errors.append(str(e)))
    page.set_content(html)
    page.locator('.metric').first.wait_for()
    assert page.locator('.metric').all_text_contents()==['26.0%','22.0%']
    page.screenshot(path=str(out/'01-overview-dark.png'),full_page=True)
    page.select_option('#event','OCCUPIED'); assert 'Station B' in page.locator('#workspace').inner_text()
    page.click('button[data-page=evidence]'); assert 'OCCUPIED' in page.locator('#workspace').inner_text()
    page.screenshot(path=str(out/'02-evidence.png'),full_page=True)
    page.click('#reset'); page.click('button[data-page=compare]'); page.screenshot(path=str(out/'03-comparison.png'),full_page=True)
    page.click('button[data-page=system]'); page.click('button[data-theme=white]'); page.click('button[data-page=overview]'); page.screenshot(path=str(out/'04-overview-white.png'),full_page=True)
    page.select_option('#event','OFFLINE'); assert 'no recommendation' in page.locator('#workspace').inner_text().lower(); assert page.locator('.metric').count()==0
    page.select_option('#event','MISSING'); assert page.locator('#soc').is_disabled(); assert page.locator('#soc-value').inner_text()=='Unavailable'
    page.click('#reset'); page.click('button[data-page=system]'); page.click('#lock'); assert not page.locator('.controls').is_visible(); assert not page.locator('nav').is_visible(); page.click('#unlock'); assert page.locator('.controls').is_visible(); page.click('button[data-theme=contrast]'); assert page.locator('body').get_attribute('class')=='contrast'
    page.click('#reset'); page.set_viewport_size({'width':390,'height':844}); assert page.evaluate('document.documentElement.scrollWidth <= innerWidth'); page.screenshot(path=str(out/'05-mobile-contrast.png'),full_page=True)
    assert not errors,errors; b.close()
print('PASS: normal fixture, occupied evidence, compare, white, offline, missing, restriction, contrast, responsive overflow, zero browser exceptions')
