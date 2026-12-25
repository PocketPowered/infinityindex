-- Infinity Index owns these objects. No changes to the host app's tables or roles.
create schema infinity_index;
create table infinity_index.budget (
  resource text primary key,
  requests timestamptz[] not null default '{}'
);
-- 128 direct-mapped slots bound the cache to 24 MiB of payload. Read by full SHA-256.
create table infinity_index.cache (
  slot smallint primary key check (slot between 0 and 127),
  fingerprint text not null unique,
  expires_at timestamptz not null,
  body text not null check (octet_length(body) <= 196608)
);
alter table infinity_index.budget enable row level security;
alter table infinity_index.cache enable row level security;

create function infinity_index.reserve(p_resource text) returns boolean
language plpgsql security invoker set search_path = '' as $$
declare
  recent timestamptz[];
  t timestamptz;
begin
  insert into infinity_index.budget(resource) values (p_resource) on conflict do nothing;
  select requests into recent from infinity_index.budget where resource = p_resource for update;
  t := clock_timestamp();
  recent := array(select x from unnest(recent) x where x > t - interval '1 hour');
  if cardinality(recent) >= 180 then return false; end if;
  update infinity_index.budget set requests = array_append(recent, t) where resource = p_resource;
  return true;
end;
$$;

create function infinity_index.remember(p_hash text, p_body text) returns void
language plpgsql security invoker set search_path = '' as $$
begin
  if octet_length(p_body) > 196608 then return; end if;
  insert into infinity_index.cache(slot, fingerprint, expires_at, body)
  values (get_byte(decode(p_hash,'hex'),0) % 128, p_hash, now() + interval '10 minutes', p_body)
  on conflict (slot) do update set fingerprint = excluded.fingerprint, expires_at = excluded.expires_at, body = excluded.body;
end;
$$;
