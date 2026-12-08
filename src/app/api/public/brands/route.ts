// ============================================================
// Public Catalogue API: Brands — Jay Shankar Readymade Store
// Read-only GET endpoint reusing existing brand service
// ============================================================

import { NextResponse } from "next/server";
import { getBrands } from "@/lib/db/brands";

const CACHE_HEADERS = {
  "Cache-Control": "public, max-age=60, s-maxage=60, stale-while-revalidate=300",
};

export async function GET() {
  try {
    const allBrands = await getBrands();
    const brands = allBrands.map((b) => ({
      id: b.id,
      name: b.name,
      slug: b.slug,
      description: b.description,
      logoPlaceholder: b.logoPlaceholder,
      ...(b.logoUrl && b.logoUrl.startsWith("https://") ? { logoUrl: b.logoUrl } : {}),
      accentColor: b.accentColor,
    }));

    return NextResponse.json({ brands }, { headers: CACHE_HEADERS });
  } catch (error) {
    console.error("[PUBLIC_BRANDS_GET_ERROR]", error);
    return NextResponse.json({ error: "Failed to fetch public brands." }, { status: 500 });
  }
}
