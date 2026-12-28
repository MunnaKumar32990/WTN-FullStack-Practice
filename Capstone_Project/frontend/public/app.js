const html=htm.bind(React.createElement)
const {useState:state,useEffect}=React
const icon=(key,size=20)=>html`<svg aria-hidden="true" width=${size} height=${size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round"><path d=${{
 Catalog:'M12 6Q8 3 2 4v15q6-1 10 2 4-3 10-2V4q-6-1-10 2v15',
 Reservations:'M5 21V5q0-2 2-2h10q2 0 2 2v16l-7-5z',
 Loans:'M4 3v18M9 3v18M14 5l6-1 3 16-6 1z',
 Inbox:'M3 5h18v14H3zM3 6l9 7 9-7',
 Manage:'M3 7h5m4 0h9M3 17h10m4 0h4M8 5h4v4H8zM13 15h4v4h-4z',
 Reports:'M4 3v18h17M9 16v-5m5 5V6m5 10V9',
 search:'M17 10a7 7 0 1 1-14 0 7 7 0 0 1 14 0m-2 5 6 6',
 check:'M4 12l5 5L20 6'
 }[key]}/></svg>`
const brand=html`<strong className="brand">${icon('Catalog',33)}Folio</strong>`
function StillLife(){
 return html`<svg className="art" viewBox="0 0 500 265" aria-hidden="true">
 <circle cx="278" cy="152" r="142" fill="#f5e9c7"/>
 <path fill="#c0d2b6" d="M22 229Q140 95 260 174T500 127V265H0Z"/>
 <path fill="#9bbc9c" d="M150 265Q405 65 500 201V265Z"/>
 <ellipse cx="265" cy="238" rx="230" ry="13" fill="#285a4238"/>
 <g stroke="#275946" strokeWidth="3" fill="none"><path d="M374 160Q388 90 432 41M372 142Q364 78 318 50M380 140Q431 91 464 98M378 138L382 35"/></g>
 <g fill="#24614e">
 <path d="M401 82Q401 33 455 22Q445 69 401 82M373 125Q338 122 313 87Q364 85 373 125M381 80Q350 44 378 8Q404 40 381 80M414 111Q446 73 487 93Q463 123 414 111"/>
 <path fill="#63966f" d="M354 86Q307 80 301 34Q341 41 354 86M382 111Q380 61 423 59Q422 97 382 111M409 116Q443 141 473 121Q445 102 409 116M366 105Q339 68 356 50Q383 70 366 105"/>
 </g>
 <path d="M334 138h94l-12 83q-4 16-36 16t-35-16z" fill="#c26946"/>
 <path d="M334 138h59l-7 97q-36 0-41-14z" fill="#dd895e"/>
 <rect x="328" y="135" width="105" height="16" rx="5" fill="#b65738"/>
 ${[['#19483f',41,198,284,0],['#c7633e',64,160,259,-3],['#c38a35',78,119,217,3],['#346e61',111,81,197,-4]].map(([color,x,y,w,r])=>html`<g key=${y} transform=${'translate('+x+' '+y+') rotate('+r+' '+w/2+' 20)'}>
 <rect width=${w} height="41" rx="8" fill=${color}/>
 <path fill="#fff1d2" d=${'M'+(w-57)+' 5h58q-7 14 0 30h-58q-6-15 0-30'}/>
 <path d=${'M'+(w-48)+' 15h42m-42 10h42'} stroke="#cfb88e" strokeWidth="1.5"/>
 <path stroke="#ffe3a0" strokeWidth="2" d=${'M14 1v39m6-39v39m'+(w-96)+'-39v39m6-39v39'}/>
 <path fill="#f4d894" d=${'M'+(w/2-30)+' 10l5 10-5 10-5-10z'}/>
 </g>`)}
 <path fill="#ac432e" d="M270 95h12l2 49-7-6-6 6z"/>
 <g fill="#e4a13a"><path d="M63 58l4 13 12 4-12 4-4 13-4-13-12-4 12-4zM268 22l3 9 9 3-9 3-3 10-3-10-9-3 9-3z"/></g>
 <g fill="none" stroke="#173f36" strokeWidth="4"><ellipse cx="166" cy="62" rx="25" ry="19"/><ellipse cx="230" cy="58" rx="25" ry="19"/><path d="M191 59q7-9 14-1m49-8 27 11m-139-4 13-18"/></g>
 </svg>`
}
function Cover({book}){
 const i=book.id%9
 return html`<div aria-hidden="true" className=${'cover c'+i}><b>${book.title==='Java Programming'?'Java':book.title}</b>
 <svg viewBox="0 0 100 82" fill="none" stroke="currentColor" strokeWidth="1.2">
 ${i===1?html`<path strokeWidth="2" d="M24 41h48q-2 27-24 27T24 41M72 44q20-4 7 10l-10 3M16 68q30 13 66 0M44 34C19 12 64 19 52 1M55 34Q46 25 65 15"/>`:
 i%3===2?Array.from({length:10},(_,k)=>html`<ellipse key=${k} cx="50" cy="41" rx="43" ry="16" transform=${'rotate('+k*18+' 50 41)'}/>`):
 i%3===0?Array.from({length:11},(_,k)=>html`<path key=${k} d=${'M0 '+(19+k*5)+' Q24 '+(65+k*3)+' 52 '+(23+k*5)+' T100 '+(19+k*5)}/>`):
 html`<circle cx="50" cy="40" r="27" fill="currentColor"/>${Array.from({length:7},(_,k)=>html`<ellipse key=${k} cx="50" cy="43" rx=${34+k*4} ry=${9+k*3} transform="rotate(-25 50 43)"/>`)}`}
 </svg></div>`
}
function App(){
 const [session,set]=state(JSON.parse(sessionStorage.folio||'null'))
 const [signup,toggle]=state(false),[msg,say]=state(''),[data,load]=state(null)
 const [route,go]=state(location.hash.slice(1)||'Catalog'),[query,search]=state(''),[cat,filter]=state('')
 const [editor,edit]=state(null)
 const [only,available]=state(false),[sorted,sort]=state(false),[status,choose]=state('All'),[busy,lock]=state(false)
 useEffect(()=>{if(msg&&session){const timer=setTimeout(()=>say(''),4500);return ()=>clearTimeout(timer)}},[msg,session])
 const admin=session?.user.role==='LIBRARIAN'
 function login(s){search('');filter('');available(false);choose('All');toggle(false);edit(null);sessionStorage.folio=JSON.stringify(s);set(s);load(null);location.hash='Catalog';say('')}
 async function api(path,body,method=body?'POST':'GET'){
  const r=await fetch('/api/'+path,{method,headers:{'Content-Type':'application/json',...(session?{Authorization:'Bearer '+session.token}:{})},body:JSON.stringify(body)})
  const result=await r.json().catch(()=>null)
  if(!r.ok){
   if(r.status===401&&session)login(null)
   throw Error(result?.message|| (r.status===401?'Check your email and password':'Request failed ('+r.status+')'))
  }
  return result
 }
 async function refresh(){
  const paths=['books','categories','loans','holds','notices','fines',...(admin?['admin/users','admin/reports']:[])]
  const values=await Promise.all(paths.map(p=>api(p)))
  load(Object.fromEntries(paths.map((p,i)=>[p.split('/').pop(),values[i]])))
 }
 useEffect(()=>{window.onhashchange=()=>{go(location.hash.slice(1)||'Catalog');say('');edit(null)}},[])
 useEffect(()=>{if(session)refresh().catch(e=>say(e.message))},[session,route])
 async function auth(e){
  e.preventDefault()
  const fields=Object.fromEntries(new FormData(e.target))
  try{
   if(signup)await api('auth/register',fields)
   login(await api('auth/login',{email:fields.email,password:fields.password}))
  }catch(err){say(err.message)}
 }
 if(!session)return html`<main className="login"><section><div className="welcome">${brand}<${StillLife}/></div><h1>${signup?'Join the library':'Welcome back'}</h1><p>Find a book, reserve a copy and track your loans.</p>
 <form onSubmit=${auth}>
 ${signup&&html`<input name="name" required placeholder="Full name" maxLength="80"/><select name="role"><option value="STUDENT">Student</option><option value="FACULTY">Faculty</option></select>`}
 Email address<input type="email" required name="email" placeholder="Email address"/>
 Password<input type="password" required minLength="8" maxLength="72" name="password" placeholder="Password (8+ characters)"/>
 <button>${signup?'Create account':'Sign in'}</button></form>
 <button className="link" onClick=${()=>{toggle(!signup);say('')}}>${signup?'Back to sign in':'New reader? Create an account'}</button>
 <div role="alert">${msg}</div></section></main>`
 if(!data)return html`<main>${msg||'Opening library…'} <button onClick=${()=>login(null)}>Sign out</button></main>`
 const {books,categories,loans,holds,notices,fines,users,reports}=data
 const active=holds.filter(h=>h.status==='RESERVED')
 const name=(rows,id)=>rows?.find(x=>x.id===id)?.name
 const title=id=>books.find(b=>b.id===id)?.title
 const pages=['Catalog','Reservations','Loans',...(admin?['Manage','Reports']:['Inbox'])]
 async function act(path,body={},method='POST'){
  if(busy)return;lock(true);say('');try{await api(path,method==='DELETE'?undefined:body,method);edit(null);await refresh();say('Changes saved')}
  catch(e){say(e.message)}finally{lock(false)}
 }
 const remove=path=>{if(confirm('Delete this item?'))act('admin/'+path,{},'DELETE')}
 function category(c){
  const name=prompt('Category name',c?.name||'')?.trim()
  if(name)act('admin/categories'+(c?'/'+c.id:''),{name},c?'PUT':'POST')
 }
 function save(e){
  e.preventDefault()
  const f=Object.fromEntries(new FormData(e.target))
  act('admin/books'+(editor.id?'/'+editor.id:''),{...f,copies:+f.copies,categoryId:+f.categoryId},editor.id?'PUT':'POST')
 }
 const visible=pages.includes(route)?route:'Catalog'
 const shown=books.filter(b=>(!cat||b.categoryId==cat)&&(!only||b.available>0)&&(b.title+' '+b.author).toLowerCase().includes(query.trim().toLowerCase()))
 if(sorted)shown.sort((a,b)=>a.title.localeCompare(b.title))
 const reset=()=>{filter('');search('');available(false)}
 const debts=loans.filter(l=>!l.returned&&l.fine)
 const list=[...loans].reverse().filter(l=>status==='All'||(status==='Active'&&!l.returned)||(status==='Returned'&&l.returned)||(status==='Overdue'&&!l.returned&&l.fine))
 const reload=html`<button className="link refresh" onClick=${()=>refresh().then(()=>say('Updated')).catch(e=>say(e.message))}>↻ Refresh</button>`
 return html`<header><div className="bar"><a href="#Catalog">${brand}</a><nav>${pages.map(p=>html`<a key=${p} aria-current=${visible===p?'page':undefined} className=${visible===p?'selected':''} href=${'#'+p}>${icon(p,18)}${p}</a>`)}</nav>
 <details className="profile"><summary><i>${session.user.name[0].toUpperCase()}</i><div>${session.user.name}<small>${session.user.role.toLowerCase()}</small></div>⌄</summary>
 <div className="menu"><b>${session.user.name}</b><p>${session.user.email}</p><button className="link" onClick=${()=>login(null)}>Sign out ↗</button></div></details></div></header>
 <main>${visible!=='Catalog'&&html`<div className="row"><h1>${visible}</h1>${reload}</div>`}
 ${msg&&html`<aside role="status" onClick=${()=>say('')}>${msg} <button aria-label="Dismiss">×</button></aside>`}
 ${visible==='Catalog'&&html`<div className="hero"><${StillLife}/><div className="intro"><small>Campus library</small><h1>Library catalog</h1>
 <p>Borrow for 14 days. Overdue fines are ₹5 per day.</p>
 <div className="search">${icon('search',23)}<input type="search" aria-label="Search by title or author" placeholder="Search by title or author" value=${query} onChange=${e=>search(e.target.value)}/></div></div></div>
 <div className="filters">
 <div className="chips">${[{id:'',name:'All books'},...categories].map(c=>html`<button key=${c.id} aria-pressed=${cat==c.id} onClick=${()=>filter(String(c.id))}>${c.name}</button>`)}</div>
 <select aria-label="Category" value=${cat} onChange=${e=>filter(e.target.value)}><option value="">All categories</option>${categories.map(c=>html`<option key=${c.id} value=${c.id}>${c.name}</option>`)}</select>
 <label><input type="checkbox" checked=${only} onChange=${e=>available(e.target.checked)}/> Available only</label></div>
 <div className="row tools"><strong aria-live="polite">${shown.length} ${shown.length===1?'title':'titles'}</strong>
 <button className="link" aria-pressed=${sorted} onClick=${()=>sort(!sorted)}>⇅ ${sorted?'Title A–Z':'Default order'}</button>${reload}</div>
 ${!shown.length&&html`<section><h2>No matching books</h2><button onClick=${reset}>Clear filters</button></section>`}
 <div className="shelf">${shown.map(b=>{
 const taken=active.some(h=>h.bookId===b.id&&h.memberId===session.user.id)||loans.some(l=>l.bookId===b.id&&!l.returned&&l.memberId===session.user.id)
 return html`<article key=${b.id}><${Cover} book=${b}/><div className="info">
 <small>${name(categories,b.categoryId)}</small><h3>${b.title}</h3><p>${b.author}</p>
 <span className=${b.available?'stock':'out'}>${b.available} of ${b.copies} available</span>
 <button disabled=${busy||!b.available||taken} onClick=${()=>act('holds/'+b.id)}>${icon(taken?'check':'Reservations',16)}${taken?'In your list':b.available?'Reserve':'Unavailable'}</button></div></article>`})}</div>`}
 ${route==='Reservations'&&html`<p>${active.length} awaiting collection</p>${!active.length&&html`<section><h2>No pending reservations</h2><a href="#Catalog">Browse the catalog →</a></section>`}${active.map(h=>html`<section key=${h.id}><b>${title(h.bookId)}</b><p>#${h.id} · ${h.placed} · ${admin?name(users,h.memberId)+' (ID '+h.memberId+')':'Ready for pickup'}</p>
 ${admin&&html`<button onClick=${()=>act('admin/issue/'+h.id)}>Issue book</button>`}
 <button className="link" onClick=${()=>act('holds/'+h.id,{},'DELETE')}>Cancel reservation</button></section>`)}`}
 ${route==='Loans'&&html`<p>${admin?'All borrowers':'My fines · ₹'+fines.total} · ${loans.length} loans</p>${html`<div className="chips">${['All','Active','Overdue','Returned'].map(x=>html`<button key=${x} aria-pressed=${status===x} onClick=${()=>choose(x)}>${x}${x==='Overdue'?' ('+debts.length+')':''}</button>`)}</div>`}${!list.length&&html`<section>No loans to display.</section>`}${list.map(l=>html`<section className=${l.returned?"closed":l.fine?"late":"current"} key=${l.id}><b>${title(l.bookId)} · ₹${l.fine}</b>
 <p>${admin?name(users,l.memberId)+' (#'+l.memberId+') · ':''}Issued ${l.issued} · Due ${l.due} · ${l.returned?'Returned '+l.returned:l.fine?'Overdue':'On loan'}</p>
 ${admin&&!l.returned&&html`<button onClick=${()=>act('admin/return/'+l.id)}>Return book</button>`}</section>`)}`}
 ${route==='Inbox'&&(notices.length?notices.map(n=>html`<section key=${n.id}>${n.message}</section>`):'No notifications yet.')}
 ${route==='Reports'&&admin&&html`<div className="grid">${Object.entries(reports).map(([k,v])=>html`<section key=${k}><small>${k}</small><h1>${v}</h1></section>`)}</div><h2>Members</h2>${users.map(u=>html`<section key=${u.id}>#${u.id} · ${u.name} · ${u.email} · ${u.role}</section>`)}`}
 ${route==='Manage'&&admin&&html`<button onClick=${()=>category()}>+ Category</button> <button onClick=${()=>edit({})}>+ Book</button>
 ${editor&&html`<section><form key=${editor.id||0} onSubmit=${save}><input required name="title" placeholder="Title" defaultValue=${editor.title}/><input required name="author" placeholder="Author" defaultValue=${editor.author}/>
 <select required name="categoryId" defaultValue=${editor.categoryId}>${categories.map(c=>html`<option key=${c.id} value=${c.id}>${c.name}</option>`)}</select>
 Copies<input required type="number" min="1" name="copies" defaultValue=${editor.copies||1}/><button>Save book</button></form><button className="link" onClick=${()=>edit(null)}>Close</button></section>`}
 <h2>Categories</h2>${categories.map(c=>html`<section key=${c.id}>${c.name}<button className="link" onClick=${()=>category(c)}>Rename</button><button className="link" onClick=${()=>remove('categories/'+c.id)}>Delete</button></section>`)}
 <h2>Books</h2>${books.map(b=>html`<section key=${b.id}>${b.title} · ${b.copies} copies<button className="link" onClick=${()=>{edit(b);scrollTo(0,0)}}>Edit</button><button className="link" onClick=${()=>remove('books/'+b.id)}>Delete</button></section>`)}`}
 </main>`
}
ReactDOM.createRoot(document.getElementById('app')).render(html`<${App}/>`)
