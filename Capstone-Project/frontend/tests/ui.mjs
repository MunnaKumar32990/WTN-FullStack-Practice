import {chromium} from '../../local/package/index.mjs'
import assert from 'node:assert/strict'
const b=await chromium.launch({executablePath:'C:/Program Files/Google/Chrome/Application/chrome.exe'})
try {
const p=await b.newPage({viewport:{width:1360,height:900}})
p.setDefaultTimeout(7500)
p.on('pageerror',e=>console.log(e.message))
await p.goto('http://127.0.0.1:8081/')
await p.fill('[name=email]','desk@library.test')
await p.fill('[name=password]','Library123!')
await p.getByText('Sign in',{exact:true}).click()
await p.locator('article').first().waitFor()
await p.screenshot({path:'local/desktop.png'})
await p.getByText('Science',{exact:true}).first().click()
assert.equal(await p.locator('article').count(),3)
await p.fill('input[type=search]','zzz')
await p.getByText('Clear filters').click()
await p.check('input[type=checkbox]')
await p.getByText('Default order').click()
await p.setViewportSize({width:390,height:844})
await p.screenshot({path:'local/phone.png'})
for(const path of ['Catalog','Manage','Reservations','Reports','Loans']){
 await p.locator('nav').getByText(path).click()
 await p.waitForTimeout(400)
 console.log(path,await p.evaluate(()=>document.body.scrollWidth))
}
await p.getByText('Active',{exact:true}).click()
await p.locator('summary').click()
await p.getByText('Sign out ↗').click()
await p.getByText('Welcome back').waitFor()
console.log('UI checks passed')
}finally{await b.close()}
