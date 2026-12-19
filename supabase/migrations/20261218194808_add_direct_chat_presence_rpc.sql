create or replace function public.get_my_direct_chat_presence()
returns table (
  conversation_id uuid,
  peer_user_id uuid,
  is_visible boolean,
  is_online boolean,
  last_seen_at timestamptz
)
language sql
stable
security definer
set search_path = pg_catalog, public, auth
as $$
  select mine.conversation_id,
         peer.user_id,
         coalesce(p.show_online_status, false),
         coalesce(p.last_seen_at > now() - interval '2 minutes', false),
         p.last_seen_at
  from public.conversation_members mine
  join public.conversations c on c.id = mine.conversation_id and c.kind = 'direct'
  join public.conversation_members peer on peer.conversation_id = mine.conversation_id
       and peer.user_id <> mine.user_id
  left join public.user_presence p on p.user_id = peer.user_id
  where mine.user_id = auth.uid()
    and auth.uid() is not null;
$$;
revoke all on function public.get_my_direct_chat_presence() from public, anon;
grant execute on function public.get_my_direct_chat_presence() to authenticated;