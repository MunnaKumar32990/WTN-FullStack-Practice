import assert from 'node:assert/strict'
const base=process.env.BASE || 'http://127.0.0.1:8081/api/'
async function call(path,token,body,expected=200){
 const r=await fetch(base+path,{method:body?'POST':'GET',headers:{'Content-Type':'application/json',...(token?{Authorization:'Bearer '+token}:{})},body:JSON.stringify(body)})
 const data=await r.text()
 assert.equal(r.status,expected,path+' '+data)
 return data&&JSON.parse(data)
}
const account={name:'Test Reader',email:'reader'+Date.now()+'@library.test',password:'Reader123!',role:'STUDENT'}
await call('auth/register',null,account)
const s=(await call('auth/login',null,account)).token
const a=(await call('auth/login',null,{email:'desk@library.test',password:process.env.ADMIN_PASSWORD||'Library123!'})).token
const [book]=await call('books?q=Java',s)
const hold=await call('holds/'+book.id,s,{})
await call('admin/issue/'+hold.id,s,{},403)
const loan=await call('admin/issue/'+hold.id,a,{})
await call('admin/issue/'+hold.id,a,{},400)
const returned=await call('admin/return/'+loan.id,a,{})
assert.equal(returned.fine,0)
await call('admin/return/'+loan.id,a,{},400)
assert.equal((await call('books?q=Java',s))[0].available,book.available)
console.log('Passed',book.title,returned,await call('admin/reports',a))
