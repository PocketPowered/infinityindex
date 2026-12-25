// Publishable catalog key. Grants no access to the host project's Data API.
export const publicKey = "ii_pub_c6aabf42b0d14d7dc7352f418b5971a3";
const lists = new Set([
  "issues",
  "characters",
  "people",
  "story_arcs",
  "volumes",
  "teams",
]);
const details = new Map(Object.entries({
  issue: "4000",
  character: "4005",
  person: "4040",
  story_arc: "4045",
  volume: "4050",
  team: "4060",
}));

function valid(resource: string, key: string, value: string) {
  const search = resource === "search";
  switch (key) {
    case "query":
      return search && !!value.trim() && value.length <= 200 &&
        !/\p{Cc}/u.test(value);
    case "resources":
      return search && details.has(value);
    case "page":
      return search && /^[1-9]\d{0,4}$/.test(value) && +value <= 10000;
    case "limit":
      return /^[1-9]\d{0,2}$/.test(value) && +value <= 100;
    case "field_list":
      return value.length <= 512 && /^[a-z_]+(,[a-z_]+)*$/.test(value);
    case "offset":
      return !search && /^\d{1,6}$/.test(value) && +value <= 100000;
    case "sort":
      return !search && value.length <= 100 &&
        /^[a-z_]+:(asc|desc)$/.test(value);
    case "filter":
      return resource === "issues" && /^volume:[1-9]\d{0,9}$/.test(value);
    default:
      return false;
  }
}

function route(url: string) {
  const request = new URL(url);
  const prefixPath = "/infinity-index/" + publicKey + "/";
  if (!request.pathname.startsWith(prefixPath)) return;
  const pathname = request.pathname.slice(prefixPath.length - 1);
  const searchParams = request.searchParams;
  if (request.search.length > 2048) return;
  const match = /^\/api\/([a-z_]+)(?:\/(\d{4})-([1-9]\d{0,9}))?$/.exec(
    pathname,
  );
  if (!match) return;
  const [, resource, prefix] = match;
  if (prefix) {
    if (details.get(resource) !== prefix || searchParams.size) return;
  } else {
    if (
      resource === "search" ? !searchParams.has("query") : !lists.has(resource)
    ) return;
    for (const [key, value] of searchParams) {
      if (
        searchParams.getAll(key).length !== 1 || !valid(resource, key, value)
      ) return;
    }
  }
  searchParams.sort();
  return { resource, path: pathname + "/?" + searchParams };
}

const unavailable = () => ({
  status: 502,
  body: "Comic catalog is unavailable.",
});
const limited = () => ({
  status: 429,
  body: "Comic catalog rate limit reached.",
});

async function fetchCatalog(path: string, secret: string) {
  const url = new URL(path, "https://comicvine.gamespot.com");
  url.searchParams.set("api_key", secret);
  url.searchParams.set("format", "json");
  try {
    const response = await fetch(url, {
      headers: {
        Accept: "application/json",
        "User-Agent":
          "InfinityIndex/2.3 (https://github.com/PocketPowered/infinityindex)",
      },
      redirect: "manual",
      signal: AbortSignal.timeout(10000),
    });
    if (response.status === 429) return limited();
    if (!response.ok) {
      console.warn("Catalog upstream HTTP status", response.status);
      return unavailable();
    }
    const body = await response.text();
    if (body.includes(secret)) return unavailable();
    switch (Number(JSON.parse(body).status_code)) {
      case 1:
        return { status: 200, body };
      case 101:
        return { status: 404, body: "Comic catalog entry not found." };
      case 104:
        return { status: 400, body: "Invalid comic catalog filter." };
      default:
        return unavailable();
    }
  } catch {
    return unavailable();
  }
}

export interface Store {
  find(hash: string): Promise<string | undefined>;
  reserve(resource: string): Promise<boolean>;
  remember(hash: string, body: string): Promise<void>;
}
type Result = { status: number; body: string };

export function catalog(store: Store, secret: string | undefined) {
  const pending = new Map<string, Promise<Result>>();
  async function load(resource: string, path: string): Promise<Result> {
    if (!secret) {
      return { status: 503, body: "Catalog configuration unavailable." };
    }
    const bytes = await crypto.subtle.digest(
      "SHA-256",
      new TextEncoder().encode(path),
    );
    const hash = Array.from(
      new Uint8Array(bytes),
      (b) => b.toString(16).padStart(2, "0"),
    ).join("");
    const cached = await store.find(hash);
    if (cached) return { status: 200, body: cached };
    if (!await store.reserve(resource)) return limited();
    const result = await fetchCatalog(path, secret);
    if (result.status === 200 && result.body.length <= 196608) {
      await store.remember(hash, result.body);
    }
    return result;
  }
  return async function handle(request: Request) {
    const origin = request.headers.get("Origin");
    const allow = "https://pocketpowered.github.io";
    if (origin && origin !== allow) {
      return new Response("Origin not allowed.", { status: 403 });
    }
    const headers = new Headers({
      "Vary": "Origin",
      "X-Content-Type-Options": "nosniff",
    });
    if (origin) headers.set("Access-Control-Allow-Origin", allow);
    if (request.method === "OPTIONS") {
      headers.set("Access-Control-Allow-Methods", "GET, OPTIONS");
      headers.set(
        "Access-Control-Allow-Headers",
        "Content-Type, Accept, Cache-Control",
      );
      return new Response(null, { status: 204, headers });
    }
    if (request.method !== "GET") {
      return new Response("GET only.", { status: 405, headers });
    }
    const parsed = route(request.url);
    if (!parsed) {
      return new Response("Invalid catalog request.", { status: 400, headers });
    }
    const { resource, path } = parsed;
    try {
      const task = pending.get(path) ?? load(resource, path);
      pending.set(path, task);
      const { status, body } = await task;
      if (status === 200) {
        headers.set("Content-Type", "application/json; charset=utf-8");
        headers.set("Cache-Control", "private, max-age=120");
      }
      return new Response(body, { status, headers });
    } catch {
      console.error("Catalog store unavailable");
      return new Response("Catalog unavailable.", { status: 503, headers });
    } finally {
      pending.delete(path);
    }
  };
}
