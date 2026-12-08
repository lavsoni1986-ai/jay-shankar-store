// ============================================================
// Public Catalogue API: Categories — Jay Shankar Readymade Store
// Read-only GET endpoint reusing existing category service
// ============================================================

import { NextResponse } from "next/server";
import { getCategories } from "@/lib/db/categories";

const CACHE_HEADERS = {
  "Cache-Control": "public, max-age=60, s-maxage=60, stale-while-revalidate=300",
};

export async function GET() {
  try {
    const allCategories = await getCategories();
    const categories = allCategories.map((c) => ({
      id: c.id,
      name: c.name,
      nameHindi: c.nameHindi,
      slug: c.slug,
      description: c.description,
      icon: c.icon,
      isCore: c.isCore,
      color: c.color,
    }));

    return NextResponse.json({ categories }, { headers: CACHE_HEADERS });
  } catch (error) {
    console.error("[PUBLIC_CATEGORIES_GET_ERROR]", error);
    return NextResponse.json({ error: "Failed to fetch public categories." }, { status: 500 });
  }
}
