const LOCAL_IMAGE_MAP = {
  laptops: '/images/laptops.jpg',
  'womens-bags': '/images/womens-bags.jpg',
  'womens-watches': '/images/womens-watches.jpg',
  'mens-shoes': '/images/mens-shoes.jpg',
  smartphones: '/images/smartphones.svg',
  'mobile-accessories': '/images/mobile-accessories.svg',
  'mens-watches': '/images/mens-watches.svg',
  tablets: '/images/tablets.svg',
  sunglasses: '/images/sunglasses.svg',
  'sports-accessories': '/images/sports-accessories.svg',
  'home-decoration': '/images/home-decoration.svg',
  fragrances: '/images/fragrances.svg',
};

const CATEGORY_FALLBACK_MAP = {
  'CAT-LAPTOPS': '/images/laptops.jpg',
  'CAT-PHONES': '/images/smartphones.svg',
  'CAT-ACC': '/images/mobile-accessories.svg',
  'CAT-OUTLET': '/images/smartphones.svg',
  'CAT-WATCHES': '/images/mens-watches.svg',
  'CAT-HOME': '/images/home-decoration.svg',
  'CAT-FASHION': '/images/mens-shoes.jpg',
  'CAT-FRAGRANCE': '/images/fragrances.svg',
};

const failedExternalOrigins = new Set();

function getOrigin(url) {
  if (!url || !/^https?:\/\//i.test(url)) return null;
  try {
    return new URL(url).origin;
  } catch {
    return null;
  }
}

export function getLocalFallbackImage(url, categories = []) {
  if (url) {
    const match = url.match(/\/product-images\/([^/]+)\//i);
    if (match && LOCAL_IMAGE_MAP[match[1]]) {
      return LOCAL_IMAGE_MAP[match[1]];
    }
  }
  for (const cat of categories || []) {
    if (cat?.code && CATEGORY_FALLBACK_MAP[cat.code]) {
      return CATEGORY_FALLBACK_MAP[cat.code];
    }
  }
  return null;
}

export function isOriginKnownOffline(url) {
  const origin = getOrigin(url);
  return origin ? failedExternalOrigins.has(origin) : false;
}

export function markOriginFailed(url) {
  const origin = getOrigin(url);
  if (origin) {
    failedExternalOrigins.add(origin);
  }
}
