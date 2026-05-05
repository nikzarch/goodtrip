create table if not exists users (
    id uuid primary key,
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    full_name varchar(255) not null,
    role varchar(32) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table if not exists trips (
    id uuid primary key,
    owner_id uuid not null references users(id) on delete cascade,
    status varchar(32) not null,
    request_snapshot jsonb not null,
    response_snapshot jsonb not null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create index if not exists idx_trips_owner_created_at on trips(owner_id, created_at desc);
