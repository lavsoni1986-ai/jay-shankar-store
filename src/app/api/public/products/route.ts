// ============================================================
// Public Catalogue API: Products — Jay Shankar Readymade Store
// Read-only GET endpoint with DB-level filtering & pagination
// ============================================================

import { NextRequest, NextResponse } from "next/server";
import { prisma, isDatabaseConfigured } from "@/lib/prisma";
import { products as staticProducts } from "@/data/products";
import { Prisma } from "@/generated/prisma";

const DEFAULT_LIMIT = 24;
const MAX_LIMIT = 50;
const MAX_QUERY_LEN = 100;
const SLUG_REGEX = /^[a-z0-9-]+$/;

const CACHE_HEADERS = {
  "Cache-Control": "public, max-age=60, s-maxage=60, stale-while-revalidate=300",
};

interface PublicProductDto {
  id: string;
  name: string;
  slug: string;
  category: string;
  brand?: string;
  shortDescription: string;
  description: string;
  images: string[];
  tags: string[];
  isWholesale: boolean;
  isFeatured: boolean;
  enquiryAvailable: boolean;
}

function sanitizeImageUrls(urls: string[]): string[] {
  return urls
    .map((u) => (typeof u === "string" ? u.trim() : ""))
    .filter((u) => u.startsWith("https://"));
}

function parsePositiveInt(raw: string | null, fallback: number): number | null {
  if (raw === null || raw.trim() === "") return fallback;
  if (!/^\d+$/.test(raw.trim())) return null;
  const n = Number.parseInt(raw.trim(), 10);
  return Number.isSafeInteger(n) && n >= 1 ? n : null;
}

export async function GET(request: NextRequest) {
  const { searchParams } = new URL(request.url);

  const page = parsePositiveInt(searchParams.get("page"), 1);
  if (page === null) {
    return NextResponse.json({ error: "Invalid 'page' parameter. Must be a positive integer." }, { status: 400 });
  }

  const rawLimit = parsePositiveInt(searchParams.get("limit"), DEFAULT_LIMIT);
  if (rawLimit === null) {
    return NextResponse.json({ error: "Invalid 'limit' parameter. Must be a positive integer." }, { status: 400 });
  }
  const limit = Math.min(rawLimit, MAX_LIMIT);

  const rawCategory = searchParams.get("category")?.trim() || undefined;
  if (rawCategory && (rawCategory.length > 100 || !SLUG_REGEX.test(rawCategory))) {
    return NextResponse.json({ error: "Invalid 'category' slug." }, { status: 400 });
  }

  const rawBrand = searchParams.get("brand")?.trim() || undefined;
  if (rawBrand && (rawBrand.length > 100 || !SLUG_REGEX.test(rawBrand))) {
    return NextResponse.json({ error: "Invalid 'brand' slug." }, { status: 400 });
  }

  const rawQuery = searchParams.get("q")?.trim() || undefined;
  if (rawQuery && rawQuery.length > MAX_QUERY_LEN) {
    return NextResponse.json(
      { error: `Search query 'q' exceeds maximum length of ${MAX_QUERY_LEN} characters.` },
      { status: 400 }
    );
  }

  const rawFeatured = searchParams.get("featured")?.trim().toLowerCase();
  if (rawFeatured !== undefined && rawFeatured !== "" && rawFeatured !== "true" && rawFeatured !== "false") {
    return NextResponse.json({ error: "Invalid 'featured' parameter. Expected 'true' or 'false'." }, { status: 400 });
  }
  const featuredOnly = rawFeatured === "true";

  try {
    if (isDatabaseConfigured()) {
      const where: Prisma.ProductWhereInput = {
        isPublished: true,
        ...(rawCategory ? { category: { slug: rawCategory } } : {}),
        ...(rawBrand ? { brand: { slug: rawBrand } } : {}),
        ...(featuredOnly ? { isFeatured: true } : {}),
        ...(rawQuery
          ? {
              OR: [
                { name: { contains: rawQuery, mode: "insensitive" } },
                { shortDescription: { contains: rawQuery, mode: "insensitive" } },
                { description: { contains: rawQuery, mode: "insensitive" } },
                { tags: { has: rawQuery.toLowerCase() } },
              ],
            }
          : {}),
      };

      const skip = (page - 1) * limit;

      const [total, dbProducts] = await Promise.all([
        prisma.product.count({ where }),
        prisma.product.findMany({
          where,
          select: {
            id: true,
            name: true,
            slug: true,
            shortDescription: true,
            description: true,
            tags: true,
            isWholesale: true,
            isFeatured: true,
            enquiryAvailable: true,
            category: { select: { slug: true } },
            brand: { select: { slug: true } },
            images: {
              select: { url: true, sortOrder: true },
              orderBy: { sortOrder: "asc" },
            },
          },
          orderBy: [{ sortOrder: "asc" }, { createdAt: "desc" }],
          skip,
          take: limit,
        }),
      ]);

      const products: PublicProductDto[] = dbProducts.map((p) => ({
        id: p.id,
        name: p.name,
        slug: p.slug,
        category: p.category?.slug || "",
        ...(p.brand?.slug ? { brand: p.brand.slug } : {}),
        shortDescription: p.shortDescription,
        description: p.description,
        images: sanitizeImageUrls(p.images.map((img) => img.url)),
        tags: p.tags,
        isWholesale: p.isWholesale,
        isFeatured: p.isFeatured,
        enquiryAvailable: p.enquiryAvailable,
      }));

      const totalPages = total === 0 ? 0 : Math.ceil(total / limit);

      return NextResponse.json(
        {
          products,
          pagination: {
            page,
            limit,
            total,
            totalPages,
          },
        },
        { headers: CACHE_HEADERS }
      );
    }

    // Fallback when database is not configured (e.g., local CI/build without DB)
    let filtered = staticProducts.slice();
    if (rawCategory) filtered = filtered.filter((p) => p.category === rawCategory);
    if (rawBrand) filtered = filtered.filter((p) => p.brand === rawBrand);
    if (featuredOnly) filtered = filtered.filter((p) => p.isFeatured);
    if (rawQuery) {
      const q = rawQuery.toLowerCase();
      filtered = filtered.filter(
        (p) =>
          p.name.toLowerCase().includes(q) ||
          p.shortDescription.toLowerCase().includes(q) ||
          p.description.toLowerCase().includes(q) ||
          p.tags.some((t) => t.toLowerCase().includes(q))
      );
    }

    const total = filtered.length;
    const totalPages = total === 0 ? 0 : Math.ceil(total / limit);
    const start = (page - 1) * limit;
    const products: PublicProductDto[] = filtered.slice(start, start + limit).map((p) => ({
      id: p.id,
      name: p.name,
      slug: p.slug,
      category: p.category,
      ...(p.brand ? { brand: p.brand } : {}),
      shortDescription: p.shortDescription,
      description: p.description,
      images: sanitizeImageUrls(p.images),
      tags: p.tags,
      isWholesale: p.isWholesale,
      isFeatured: p.isFeatured,
      enquiryAvailable: p.enquiryAvailable,
    }));

    return NextResponse.json(
      {
        products,
        pagination: {
          page,
          limit,
          total,
          totalPages,
        },
      },
      { headers: CACHE_HEADERS }
    );
  } catch (error) {
    console.error("[PUBLIC_PRODUCTS_GET_ERROR]", error);
    return NextResponse.json({ error: "Failed to fetch public products." }, { status: 500 });
  }
}
