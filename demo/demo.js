'use strict';

// Browser-only adapter for the public demo. Nothing is sent to a server.
let products;
const quantities = new Map();

function startDemo(samples) {
  products = samples.map(([name, price, category], index) => ({
    id: index + 1, name, price, category, brand: 'Paperlane', inventory: 8
  }));
}

function demoRequest(path, method, data) {
  if (path === 'products' && method === 'GET') return products.slice();
  if (path === 'products' && method === 'POST') {
    if (!['name', 'brand', 'category'].every(key => data[key].trim()) ||
        !Number.isSafeInteger(data.inventory) || data.inventory < 0 ||
        data.inventory > 2147483647 || !(data.price > 0 && data.price < 1e12)) {
      throw new Error('Enter a name, brand, category, valid price and whole stock count.');
    }
    const item = {...data, id: products.length + 1};
    products.push(item);
    return item;
  }

  if (path.startsWith('cart/')) {
    const id = Number(path.split('/')[1]);
    const product = products.find(p => p.id === id);
    if (method === 'DELETE') quantities.delete(id);
    else if (method === 'PUT' && product && Number.isInteger(data.quantity)
             && data.quantity >= 1 && data.quantity <= product.inventory) {
      quantities.set(id, data.quantity);
    } else {
      throw new Error('Choose a quantity within the available stock.');
    }
  } else if (path !== 'cart') {
    throw new Error('Unknown demo operation.');
  }

  let totalPaise = 0;
  const lines = Array.from(quantities, ([id, quantity]) => {
    const product = products.find(p => p.id === id);
    const subtotal = Math.round(product.price * 100) * quantity;
    totalPaise += subtotal;
    return {item: {...product, stock: product.inventory}, quantity, subtotal: subtotal / 100};
  });
  return {lines, total: totalPaise / 100};
}
