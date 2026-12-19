-- Per-user chat organization state. This is intentionally separate from message pins.
create table if not exists public.conversation_user_settings (
    user_id uuid not null,
    conversation_id uuid not null,
    archived_at timestamptz,
    pinned_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    primary key (user_id, conversation_id),
    constraint conversation_user_settings_member_fkey
      foreign key (conversation_id, user_id)
      references public.conversation_members (conversation_id, user_id)
      on delete cascade
);

alter table public.conversation_user_settings enable row level security;

drop policy if exists "Users can read their own conversation settings" on public.conversation_user_settings;
create policy "Users can read their own conversation settings"
on public.conversation_user_settings
for select to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users can create their own conversation settings" on public.conversation_user_settings;
create policy "Users can create their own conversation settings"
on public.conversation_user_settings
for insert to authenticated
with check (
  (select auth.uid()) = user_id
  and exists (
    select 1 from public.conversation_members cm
    where cm.conversation_id = conversation_user_settings.conversation_id
      and cm.user_id = (select auth.uid())
  )
);

drop policy if exists "Users can update their own conversation settings" on public.conversation_user_settings;
create policy "Users can update their own conversation settings"
on public.conversation_user_settings
for update to authenticated
using ((select auth.uid()) = user_id)
with check (
  (select auth.uid()) = user_id
  and exists (
    select 1 from public.conversation_members cm
    where cm.conversation_id = conversation_user_settings.conversation_id
      and cm.user_id = (select auth.uid())
  )
);

grant select, insert, update, delete on public.conversation_user_settings to authenticated;
