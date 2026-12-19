'use strict';
const $ = id => document.getElementById(id);
const dialog = document.querySelector('dialog');
const currency = new Intl.NumberFormat('en-IN', {style:'currency',currency:'INR'});
const money = value => currency.format(value);
const samples = [
  ['Pocket journal',149.50,'Journals'],['Dotted notebook',199,'Notebooks'],
  ['Daily planner',249,'Planners'],['Sketchbook',329,'Sketchbooks'],
  ['Reading log',179,'Journals'],['Grid notebook',119,'Notebooks']
];
let csrf, catalog = [], cart = {lines:[],total:0}, busy = false;
function element(tag, text, cls) {
  const el = document.createElement(tag);
  if (text != null) el.textContent = text;
  if (cls) el.className = cls;
  return el;
}
function action(text, fn, label) {
  const button = element('button', text);
  button.onclick = () => run(fn);
  if (label) button.setAttribute('aria-label',label);
  return button;
}
async function api(path, method='GET', data) {
  const headers = {'Accept':'application/json'};
  if (data) headers['Content-Type']='application/json';
  if (method !== 'GET') headers[csrf.header]=csrf.value;
  const response = await fetch('/api/'+path,{method,headers,body:JSON.stringify(data)});
  if (response.redirected || [401,403].includes(response.status)) throw Error('Refresh the page and sign in again.');
  if (!response.ok) throw Error(response.status===409?'Stock changed. Refresh the cart.':'Check the product details and try again.');
  return response.status === 204 ? null : response.json();
}
async function run(fn) {
  if (busy) return;
  busy=true;
  $('problem').textContent='';
  try {await fn(); render();}
  catch (err) {
    (dialog.open ? $('problem') : $('status')).textContent = err.message;
  } finally {busy=false;}
}
async function change(id, quantity) {
  cart = quantity ? await api('cart/'+id,'PUT',{quantity}) : await api('cart/'+id,'DELETE');
}
function render() {
  const query=$('search').value.toLowerCase().trim();
  const visible=catalog.filter(p => [p.name,p.brand,p.category].join(' ').toLowerCase().includes(query));
  $('grid').replaceChildren();
  $('lines').replaceChildren();
  $('samples').hidden = catalog.length > 0;
  $('status').textContent = !catalog.length ? 'Add a product or start with six sample notebooks.' :
    visible.length ? visible.length+' catalog item'+(visible.length===1?'':'s') : 'No matching products.';
  for (const p of visible) {
    const card=element('article'), art=element('div',null,'art'), row=element('div',null,'row');
    art.style.setProperty('--tone',['#335164','#b85837','#45755d','#bea052','#85465d','#737299'][p.id%6]);
    const qty=cart.lines.find(l=>l.item.id===p.id)?.quantity || 0;
    const button=action(p.inventory?'Add':'Sold out',()=>change(p.id,qty+1),'Add '+p.name);
    button.disabled=qty>=p.inventory;
    row.append(element('strong',money(p.price)),button);
    card.append(art,element('small',p.brand+' · '+p.category),element('h3',p.name),
      element('p',p.inventory+' in stock'),row);
    $('grid').append(card);
  }
  if (!cart.lines.length) $('lines').append(element('p','Your cart is empty.'));
  for (const {item,quantity,subtotal} of cart.lines) {
    const line=element('div',null,'line'), controls=element('div',null,'row');
    const plus=action('+',()=>change(item.id,quantity+1),'Increase '+item.name);
    plus.disabled=quantity>=item.stock;
    controls.append(action('−',()=>change(item.id,quantity-1),'Decrease '+item.name),
      element('span',quantity),plus,action('Remove',()=>change(item.id,0),'Remove '+item.name));
    line.append(element('h3',item.name),element('p',money(subtotal)),controls);
    $('lines').append(line);
  }
  $('total').textContent=money(cart.total);
}
$('new').onclick=()=>dialog.showModal();
$('cancel').onclick=()=>dialog.close();
$('form').onsubmit=e=>{
  e.preventDefault();
  run(async()=>{
    const data=Object.fromEntries(new FormData(e.target));
    data.inventory=Number(data.inventory);
    data.price=Number(data.price);
    catalog.push(await api('products','POST',data));
    e.target.reset();
    $('search').value='';
    dialog.close();
  });
};
$('samples').onclick=()=>run(async()=>{
  for (const [name,price,category] of samples) {
    if (!catalog.some(p=>p.name===name)) catalog.push(await api('products','POST',
      {name,price,category,brand:'Paperlane',inventory:8}));
  }
});
$('search').oninput=render;
run(async()=>{[csrf,catalog,cart]=await Promise.all(['csrf','products','cart'].map(path=>api(path)));});
