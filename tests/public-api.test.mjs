import test from "node:test";
import assert from "node:assert/strict";

const BASE_URL = process.env.API_TEST_BASE_URL || "";

const ALLOWED_PRODUCT_KEYS = new Set([
  "id",
  "name",
  "slug",
  "category",
  "brand",
  "shortDescription",
  "description",
  "images",
  "tags",
  "isWholesale",
  "isFeatured",
  "enquiryAvailable",
]);

const FORBIDDEN_KEYS = [
  "isPublished",
  "isDemo",
  "sortOrder",
  "createdAt",
  "updatedAt",
  "passwordHash",
  "email",
  "publicId",
  "categoryId",
  "brandId",
];

const ALLOWED_CATEGORY_KEYS = new Set([
  "id",
  "name",
  "nameHindi",
  "slug",
  "description",
  "icon",
  "isCore",
  "color",
]);

const ALLOWED_BRAND_KEYS = new Set([
  "id",
  "name",
  "slug",
  "description",
  "logoPlaceholder",
  "logoUrl",
  "accentColor",
]);

test("Public API contract suite requires API_TEST_BASE_URL or skips live HTTP checks", { skip: !BASE_URL }, async (t) => {
  await t.test("GET /api/public/products returns published allowlisted products with default pagination", async () => {
    const res = await fetch(`${BASE_URL}/api/public/products`);
    assert.equal(res.status, 200);
    const cacheHeader = res.headers.get("cache-control") || "";
    assert.match(cacheHeader, /public/);
    assert.match(cacheHeader, /s-maxage=60/);

    const body = await res.json();
    assert.ok(Array.isArray(body.products));
    assert.ok(body.products.length > 0 && body.products.length <= 24);
    assert.equal(body.pagination.page, 1);
    assert.equal(body.pagination.limit, 24);
    assert.ok(body.pagination.total >= body.products.length);

    for (const p of body.products) {
      for (const k of Object.keys(p)) {
        assert.ok(ALLOWED_PRODUCT_KEYS.has(k), `Unexpected product key: ${k}`);
      }
      for (const fk of FORBIDDEN_KEYS) {
        assert.equal(Object.hasOwn(p, fk), false, `Forbidden key exposed: ${fk}`);
      }
      for (const img of p.images) {
        assert.ok(img.startsWith("https://"), `Non-HTTPS image URL: ${img}`);
      }
    }
  });

  await t.test("GET /api/public/products caps limit at 50 and supports pagination", async () => {
    const res = await fetch(`${BASE_URL}/api/public/products?page=2&limit=999`);
    assert.equal(res.status, 200);
    const body = await res.json();
    assert.equal(body.pagination.page, 2);
    assert.equal(body.pagination.limit, 50);
    assert.ok(body.products.length <= 50);
  });

  await t.test("GET /api/public/products supports category, brand, featured, and search filters", async () => {
    const catRes = await fetch(`${BASE_URL}/api/public/products?category=hosiery`);
    assert.equal(catRes.status, 200);
    const catBody = await catRes.json();
    assert.ok(catBody.products.length > 0);
    for (const p of catBody.products) {
      assert.equal(p.category, "hosiery");
    }

    const qRes = await fetch(`${BASE_URL}/api/public/products?q=hosiery`);
    assert.equal(qRes.status, 200);
    const qBody = await qRes.json();
    assert.ok(qBody.products.length > 0);

    const featRes = await fetch(`${BASE_URL}/api/public/products?featured=true`);
    assert.equal(featRes.status, 200);
    const featBody = await featRes.json();
    for (const p of featBody.products) {
      assert.equal(p.isFeatured, true);
    }

    const emptyRes = await fetch(`${BASE_URL}/api/public/products?q=zzzznonexistent99999`);
    assert.equal(emptyRes.status, 200);
    const emptyBody = await emptyRes.json();
    assert.equal(emptyBody.products.length, 0);
    assert.equal(emptyBody.pagination.total, 0);
    assert.equal(emptyBody.pagination.totalPages, 0);
  });

  await t.test("GET /api/public/products rejects invalid query parameters with 400", async () => {
    const badUrls = [
      "/api/public/products?page=0",
      "/api/public/products?page=abc",
      "/api/public/products?limit=-5",
      "/api/public/products?category=BAD_SLUG!",
      "/api/public/products?brand=BAD_BRAND!",
      "/api/public/products?featured=maybe",
      `/api/public/products?q=${"a".repeat(101)}`,
    ];
    for (const path of badUrls) {
      const res = await fetch(`${BASE_URL}${path}`);
      assert.equal(res.status, 400, `Expected 400 for ${path}, got ${res.status}`);
    }
  });

  await t.test("Public APIs reject non-GET methods with 405", async () => {
    for (const ep of ["/api/public/products", "/api/public/categories", "/api/public/brands"]) {
      const res = await fetch(`${BASE_URL}${ep}`, { method: "POST" });
      assert.equal(res.status, 405, `Expected 405 for POST ${ep}`);
    }
  });

  await t.test("GET /api/public/categories returns allowlisted categories", async () => {
    const res = await fetch(`${BASE_URL}/api/public/categories`);
    assert.equal(res.status, 200);
    const body = await res.json();
    assert.ok(Array.isArray(body.categories) && body.categories.length > 0);
    for (const c of body.categories) {
      for (const k of Object.keys(c)) {
        assert.ok(ALLOWED_CATEGORY_KEYS.has(k), `Unexpected category key: ${k}`);
      }
      for (const fk of FORBIDDEN_KEYS) {
        assert.equal(Object.hasOwn(c, fk), false, `Forbidden category key: ${fk}`);
      }
    }
  });

  await t.test("GET /api/public/brands returns allowlisted brands", async () => {
    const res = await fetch(`${BASE_URL}/api/public/brands`);
    assert.equal(res.status, 200);
    const body = await res.json();
    assert.ok(Array.isArray(body.brands) && body.brands.length > 0);
    for (const b of body.brands) {
      for (const k of Object.keys(b)) {
        assert.ok(ALLOWED_BRAND_KEYS.has(k), `Unexpected brand key: ${k}`);
      }
      for (const fk of FORBIDDEN_KEYS) {
        assert.equal(Object.hasOwn(b, fk), false, `Forbidden brand key: ${fk}`);
      }
    }
  });
});
