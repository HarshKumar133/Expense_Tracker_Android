# FinTrack Backend - Supabase

Personal Finance Management Platform backend using Supabase.

## Setup

### Prerequisites
- Node.js 18+
- Supabase CLI (optional for local development)
- Supabase account for production

### Quick Start (Cloud)

1. Create a new project at [supabase.com](https://supabase.com)
2. Run migrations in the SQL Editor
3. Configure Android app with project URL and anon key

### Local Development (Optional)

```bash
# Install Supabase CLI
brew install supabase/tap/supabase

# Start local instance
supabase start

# Apply migrations
supabase db reset
```

## Project Structure

```
supabase/
├── migrations/          # Database migrations
├── functions/           # Edge Functions (Deno)
├── seed-data/          # Test data
└── config.toml         # Supabase configuration
```

## Migrations

Run migrations in order via Supabase SQL Editor:

1. `001_initial_schema.sql` - Core tables (profiles, accounts, categories, transactions, budgets)
2. `002_rls_policies.sql` - Row Level Security policies
3. `003_functions.sql` - Database functions and triggers
4. `004_seed_categories.sql` - Default system categories

## Environment Variables

For Android app:
- `SUPABASE_URL` - Your project URL
- `SUPABASE_ANON_KEY` - Your anon/public key
