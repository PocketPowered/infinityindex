import postgres from "npm:postgres@3.4.7";
import { catalog, type Store } from "./catalog.ts";

const sql = postgres(Deno.env.get("SUPABASE_DB_URL")!, {
  prepare: false,
  max: 1,
  idle_timeout: 5,
  connect_timeout: 3,
});
const store: Store = {
  async find(hash) {
    const [row] =
      await sql`select body from infinity_index.cache where fingerprint = ${hash} and expires_at > now()`;
    return row?.body;
  },
  async reserve(resource) {
    const [row] = await sql`select infinity_index.reserve(${resource}) as ok`;
    return row.ok;
  },
  async remember(hash, body) {
    await sql`select infinity_index.remember(${hash}, ${body})`;
  },
};
Deno.serve(catalog(store, Deno.env.get("INFINITY_INDEX_COMIC_VINE_KEY")));
