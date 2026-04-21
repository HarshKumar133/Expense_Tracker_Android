-- =====================================================
-- Migration: 001_initial_schema.sql
-- Description: Core tables for FinTrack personal finance app
-- =====================================================

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- =====================================================
-- PROFILES TABLE
-- Extended user profile linked to auth.users
-- =====================================================
CREATE TABLE public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email TEXT UNIQUE,
    full_name TEXT,
    phone TEXT,
    avatar_url TEXT,
    
    -- Subscription & Settings
    subscription_tier TEXT NOT NULL DEFAULT 'free' CHECK (subscription_tier IN ('free', 'premium', 'premium_plus')),
    subscription_expires_at TIMESTAMPTZ,
    default_currency TEXT NOT NULL DEFAULT 'INR',
    
    -- App preferences
    notification_enabled BOOLEAN DEFAULT true,
    biometric_enabled BOOLEAN DEFAULT false,
    theme TEXT DEFAULT 'system' CHECK (theme IN ('light', 'dark', 'system')),
    
    -- Metadata
    onboarding_completed BOOLEAN DEFAULT false,
    last_sync_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =====================================================
-- ACCOUNTS TABLE
-- Bank accounts, credit cards, wallets, cash
-- =====================================================
CREATE TABLE public.accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    
    -- Account details
    name TEXT NOT NULL,
    type TEXT NOT NULL CHECK (type IN ('bank', 'credit_card', 'wallet', 'cash', 'investment', 'loan')),
    institution_name TEXT,
    account_number_masked TEXT, -- Last 4 digits only for security
    
    -- Balance tracking
    current_balance DECIMAL(15,2) NOT NULL DEFAULT 0,
    credit_limit DECIMAL(15,2), -- For credit cards
    currency TEXT NOT NULL DEFAULT 'INR',
    
    -- Display
    icon TEXT DEFAULT 'account_balance',
    color TEXT DEFAULT '#4CAF50',
    display_order INTEGER DEFAULT 0,
    
    -- Status
    is_active BOOLEAN DEFAULT true,
    exclude_from_totals BOOLEAN DEFAULT false,
    
    -- Metadata
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =====================================================
-- CATEGORIES TABLE
-- Expense and income categories (system + user-defined)
-- =====================================================
CREATE TABLE public.categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE, -- NULL for system categories
    
    -- Category details
    name TEXT NOT NULL,
    type TEXT NOT NULL CHECK (type IN ('expense', 'income', 'transfer')),
    parent_id UUID REFERENCES public.categories(id) ON DELETE SET NULL,
    
    -- Display
    icon TEXT NOT NULL DEFAULT 'category',
    color TEXT NOT NULL DEFAULT '#9E9E9E',
    display_order INTEGER DEFAULT 0,
    
    -- System vs Custom
    is_system BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true,
    
    -- ML categorization hints
    keywords TEXT[], -- Keywords for auto-categorization
    
    -- Metadata
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    
    -- Ensure unique category names per user
    UNIQUE NULLS NOT DISTINCT (user_id, name, type)
);

-- =====================================================
-- TRANSACTIONS TABLE
-- All financial transactions
-- =====================================================
CREATE TABLE public.transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    
    -- Account references
    account_id UUID REFERENCES public.accounts(id) ON DELETE SET NULL,
    to_account_id UUID REFERENCES public.accounts(id) ON DELETE SET NULL, -- For transfers
    category_id UUID REFERENCES public.categories(id) ON DELETE SET NULL,
    
    -- Transaction details
    amount DECIMAL(15,2) NOT NULL CHECK (amount != 0),
    type TEXT NOT NULL CHECK (type IN ('expense', 'income', 'transfer')),
    description TEXT,
    merchant TEXT,
    
    -- Date/time
    transaction_date TIMESTAMPTZ NOT NULL,
    
    -- Additional info
    reference_number TEXT,
    receipt_url TEXT,
    tags TEXT[],
    notes TEXT,
    
    -- Location (optional)
    location_lat DECIMAL(10,7),
    location_lng DECIMAL(10,7),
    location_name TEXT,
    
    -- Recurring transaction link
    recurring_id UUID,
    is_recurring BOOLEAN DEFAULT false,
    
    -- ML categorization
    suggested_category_id UUID REFERENCES public.categories(id),
    category_confidence DECIMAL(3,2),
    
    -- Sync & source
    source TEXT DEFAULT 'manual' CHECK (source IN ('manual', 'import', 'sync', 'recurring')),
    external_id TEXT, -- For deduplication during imports
    
    -- Metadata
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Create partitions for transactions by year (for scalability)
-- This is optional for smaller datasets but recommended for scale
CREATE INDEX idx_transactions_date ON public.transactions(transaction_date DESC);
CREATE INDEX idx_transactions_user_date ON public.transactions(user_id, transaction_date DESC);
CREATE INDEX idx_transactions_category ON public.transactions(category_id);
CREATE INDEX idx_transactions_account ON public.transactions(account_id);
CREATE INDEX idx_transactions_merchant ON public.transactions(merchant);
CREATE INDEX idx_transactions_tags ON public.transactions USING GIN(tags);

-- =====================================================
-- BUDGETS TABLE
-- Budget limits per category/period
-- =====================================================
CREATE TABLE public.budgets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    category_id UUID REFERENCES public.categories(id) ON DELETE CASCADE,
    
    -- Budget details
    name TEXT, -- Optional custom name
    amount DECIMAL(15,2) NOT NULL CHECK (amount > 0),
    period TEXT NOT NULL DEFAULT 'monthly' CHECK (period IN ('weekly', 'monthly', 'quarterly', 'yearly')),
    
    -- Period (for custom date ranges)
    start_date DATE NOT NULL,
    end_date DATE,
    
    -- Rollover settings
    rollover_enabled BOOLEAN DEFAULT false,
    rollover_amount DECIMAL(15,2) DEFAULT 0,
    
    -- Alerts
    alert_threshold INTEGER DEFAULT 80 CHECK (alert_threshold BETWEEN 0 AND 100),
    alert_sent BOOLEAN DEFAULT false,
    
    -- Status
    is_active BOOLEAN DEFAULT true,
    
    -- Metadata
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    
    -- One active budget per category per user
    UNIQUE NULLS NOT DISTINCT (user_id, category_id, start_date)
);

-- =====================================================
-- RECURRING TRANSACTIONS TABLE
-- Templates for recurring transactions
-- =====================================================
CREATE TABLE public.recurring_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    
    -- Transaction template
    account_id UUID REFERENCES public.accounts(id) ON DELETE SET NULL,
    category_id UUID REFERENCES public.categories(id) ON DELETE SET NULL,
    amount DECIMAL(15,2) NOT NULL,
    type TEXT NOT NULL CHECK (type IN ('expense', 'income', 'transfer')),
    description TEXT,
    merchant TEXT,
    
    -- Schedule
    frequency TEXT NOT NULL CHECK (frequency IN ('daily', 'weekly', 'biweekly', 'monthly', 'quarterly', 'yearly')),
    day_of_month INTEGER CHECK (day_of_month BETWEEN 1 AND 31),
    day_of_week INTEGER CHECK (day_of_week BETWEEN 0 AND 6),
    next_occurrence DATE NOT NULL,
    last_created DATE,
    
    -- Settings
    is_active BOOLEAN DEFAULT true,
    auto_create BOOLEAN DEFAULT false, -- Auto-create or just remind
    end_date DATE,
    
    -- Metadata
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =====================================================
-- INVESTMENTS TABLE
-- Investment holdings (stocks, MF, FD, etc.)
-- =====================================================
CREATE TABLE public.investments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    
    -- Investment details
    name TEXT NOT NULL,
    type TEXT NOT NULL CHECK (type IN ('stock', 'mutual_fund', 'etf', 'fd', 'rd', 'bond', 'gold', 'crypto', 'ppf', 'nps', 'real_estate', 'other')),
    symbol TEXT, -- Stock/MF symbol
    exchange TEXT, -- NSE, BSE, NYSE, etc.
    
    -- Holdings
    quantity DECIMAL(15,4) NOT NULL DEFAULT 0,
    average_cost DECIMAL(15,4) NOT NULL DEFAULT 0,
    current_price DECIMAL(15,4),
    currency TEXT DEFAULT 'INR',
    
    -- For fixed income
    principal_amount DECIMAL(15,2),
    interest_rate DECIMAL(5,2),
    maturity_date DATE,
    
    -- Display
    notes TEXT,
    
    -- Metadata
    price_updated_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =====================================================
-- INVESTMENT TRANSACTIONS TABLE
-- Buy/sell/dividend transactions
-- =====================================================
CREATE TABLE public.investment_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    investment_id UUID NOT NULL REFERENCES public.investments(id) ON DELETE CASCADE,
    
    -- Transaction details
    type TEXT NOT NULL CHECK (type IN ('buy', 'sell', 'dividend', 'interest', 'split', 'bonus')),
    quantity DECIMAL(15,4),
    price DECIMAL(15,4),
    amount DECIMAL(15,2) NOT NULL,
    
    transaction_date TIMESTAMPTZ NOT NULL,
    notes TEXT,
    
    -- Metadata
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =====================================================
-- GOALS TABLE
-- Savings goals
-- =====================================================
CREATE TABLE public.goals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    
    -- Goal details
    name TEXT NOT NULL,
    target_amount DECIMAL(15,2) NOT NULL CHECK (target_amount > 0),
    current_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    target_date DATE,
    
    -- Display
    icon TEXT DEFAULT 'savings',
    color TEXT DEFAULT '#FF9800',
    
    -- Status
    is_completed BOOLEAN DEFAULT false,
    completed_at TIMESTAMPTZ,
    
    -- Metadata
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =====================================================
-- NOTIFICATIONS TABLE
-- User notifications
-- =====================================================
CREATE TABLE public.notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    
    -- Notification details
    title TEXT NOT NULL,
    body TEXT NOT NULL,
    type TEXT NOT NULL CHECK (type IN ('budget_alert', 'bill_reminder', 'goal_progress', 'transaction', 'system')),
    
    -- Reference to related entity
    reference_type TEXT,
    reference_id UUID,
    
    -- Status
    is_read BOOLEAN DEFAULT false,
    read_at TIMESTAMPTZ,
    
    -- Metadata
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =====================================================
-- AUDIT LOG TABLE
-- Track important user actions
-- =====================================================
CREATE TABLE public.audit_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID REFERENCES public.profiles(id) ON DELETE SET NULL,
    
    -- Action details
    action TEXT NOT NULL,
    resource_type TEXT,
    resource_id UUID,
    
    -- Context
    ip_address INET,
    user_agent TEXT,
    metadata JSONB,
    
    -- Timestamp
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_user ON public.audit_logs(user_id, created_at DESC);

-- =====================================================
-- UPDATE TIMESTAMP FUNCTION
-- Auto-update updated_at column
-- =====================================================
CREATE OR REPLACE FUNCTION public.update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply triggers to all tables with updated_at
CREATE TRIGGER update_profiles_updated_at BEFORE UPDATE ON public.profiles
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

CREATE TRIGGER update_accounts_updated_at BEFORE UPDATE ON public.accounts
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

CREATE TRIGGER update_categories_updated_at BEFORE UPDATE ON public.categories
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

CREATE TRIGGER update_transactions_updated_at BEFORE UPDATE ON public.transactions
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

CREATE TRIGGER update_budgets_updated_at BEFORE UPDATE ON public.budgets
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

CREATE TRIGGER update_recurring_updated_at BEFORE UPDATE ON public.recurring_transactions
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

CREATE TRIGGER update_investments_updated_at BEFORE UPDATE ON public.investments
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

CREATE TRIGGER update_goals_updated_at BEFORE UPDATE ON public.goals
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();
