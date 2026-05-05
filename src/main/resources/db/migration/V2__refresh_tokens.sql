create table if not exists refresh_tokens (
    id uuid primary key,
    user_id uuid not null references users(id) on delete cascade,
    token_hash varchar(128) not null unique,
    expires_at timestamptz not null,
    revoked_at timestamptz null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create index if not exists idx_refresh_tokens_user_created_at on refresh_tokens(user_id, created_at desc);
