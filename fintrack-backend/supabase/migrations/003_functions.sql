-- =====================================================
-- Migration: 003_functions.sql
-- Description: Database functions and triggers
-- =====================================================

-- =====================================================
-- CREATE PROFILE ON SIGNUP
-- Automatically create profile when user signs up
-- =====================================================
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO public.profiles (id, email, full_name, avatar_url)
    VALUES (
        NEW.id,
        NEW.email,
        COALESCE(NEW.raw_user_meta_data->>'full_name', NEW.raw_user_meta_data->>'name'),
        NEW.raw_user_meta_data->>'avatar_url'
    );
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Trigger on auth.users insert
CREATE OR REPLACE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- =====================================================
-- UPDATE ACCOUNT BALANCE
-- Automatically update account balance on transaction changes
-- =====================================================
CREATE OR REPLACE FUNCTION public.update_account_balance()
RETURNS TRIGGER AS $$
DECLARE
    amount_change DECIMAL(15,2);
BEGIN
    -- For INSERT
    IF TG_OP = 'INSERT' THEN
        IF NEW.account_id IS NOT NULL THEN
            amount_change := CASE 
                WHEN NEW.type = 'expense' THEN -ABS(NEW.amount)
                WHEN NEW.type = 'income' THEN ABS(NEW.amount)
                WHEN NEW.type = 'transfer' THEN -ABS(NEW.amount)
                ELSE 0
            END;
            
            UPDATE public.accounts
            SET current_balance = current_balance + amount_change
            WHERE id = NEW.account_id;
            
            -- Handle transfer destination
            IF NEW.type = 'transfer' AND NEW.to_account_id IS NOT NULL THEN
                UPDATE public.accounts
                SET current_balance = current_balance + ABS(NEW.amount)
                WHERE id = NEW.to_account_id;
            END IF;
        END IF;
        RETURN NEW;
    END IF;
    
    -- For DELETE
    IF TG_OP = 'DELETE' THEN
        IF OLD.account_id IS NOT NULL THEN
            amount_change := CASE 
                WHEN OLD.type = 'expense' THEN ABS(OLD.amount)
                WHEN OLD.type = 'income' THEN -ABS(OLD.amount)
                WHEN OLD.type = 'transfer' THEN ABS(OLD.amount)
                ELSE 0
            END;
            
            UPDATE public.accounts
            SET current_balance = current_balance + amount_change
            WHERE id = OLD.account_id;
            
            IF OLD.type = 'transfer' AND OLD.to_account_id IS NOT NULL THEN
                UPDATE public.accounts
                SET current_balance = current_balance - ABS(OLD.amount)
                WHERE id = OLD.to_account_id;
            END IF;
        END IF;
        RETURN OLD;
    END IF;
    
    -- For UPDATE
    IF TG_OP = 'UPDATE' THEN
        -- Reverse old transaction
        IF OLD.account_id IS NOT NULL THEN
            amount_change := CASE 
                WHEN OLD.type = 'expense' THEN ABS(OLD.amount)
                WHEN OLD.type = 'income' THEN -ABS(OLD.amount)
                WHEN OLD.type = 'transfer' THEN ABS(OLD.amount)
                ELSE 0
            END;
            
            UPDATE public.accounts
            SET current_balance = current_balance + amount_change
            WHERE id = OLD.account_id;
            
            IF OLD.type = 'transfer' AND OLD.to_account_id IS NOT NULL THEN
                UPDATE public.accounts
                SET current_balance = current_balance - ABS(OLD.amount)
                WHERE id = OLD.to_account_id;
            END IF;
        END IF;
        
        -- Apply new transaction
        IF NEW.account_id IS NOT NULL THEN
            amount_change := CASE 
                WHEN NEW.type = 'expense' THEN -ABS(NEW.amount)
                WHEN NEW.type = 'income' THEN ABS(NEW.amount)
                WHEN NEW.type = 'transfer' THEN -ABS(NEW.amount)
                ELSE 0
            END;
            
            UPDATE public.accounts
            SET current_balance = current_balance + amount_change
            WHERE id = NEW.account_id;
            
            IF NEW.type = 'transfer' AND NEW.to_account_id IS NOT NULL THEN
                UPDATE public.accounts
                SET current_balance = current_balance + ABS(NEW.amount)
                WHERE id = NEW.to_account_id;
            END IF;
        END IF;
        RETURN NEW;
    END IF;
    
    RETURN NULL;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE TRIGGER on_transaction_change
    AFTER INSERT OR UPDATE OR DELETE ON public.transactions
    FOR EACH ROW EXECUTE FUNCTION public.update_account_balance();

-- =====================================================
-- CALCULATE BUDGET SPENT
-- Function to calculate spent amount for a budget
-- =====================================================
CREATE OR REPLACE FUNCTION public.get_budget_spent(
    p_user_id UUID,
    p_category_id UUID,
    p_start_date DATE,
    p_end_date DATE
)
RETURNS DECIMAL(15,2) AS $$
DECLARE
    total_spent DECIMAL(15,2);
BEGIN
    SELECT COALESCE(SUM(ABS(amount)), 0)
    INTO total_spent
    FROM public.transactions
    WHERE user_id = p_user_id
      AND category_id = p_category_id
      AND type = 'expense'
      AND transaction_date >= p_start_date
      AND transaction_date < p_end_date + INTERVAL '1 day';
    
    RETURN total_spent;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- =====================================================
-- GET MONTHLY SUMMARY
-- Function to get spending summary for a month
-- =====================================================
CREATE OR REPLACE FUNCTION public.get_monthly_summary(
    p_user_id UUID,
    p_year INTEGER,
    p_month INTEGER
)
RETURNS TABLE (
    total_income DECIMAL(15,2),
    total_expense DECIMAL(15,2),
    net_savings DECIMAL(15,2),
    transaction_count BIGINT
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        COALESCE(SUM(CASE WHEN type = 'income' THEN ABS(amount) ELSE 0 END), 0) AS total_income,
        COALESCE(SUM(CASE WHEN type = 'expense' THEN ABS(amount) ELSE 0 END), 0) AS total_expense,
        COALESCE(SUM(CASE WHEN type = 'income' THEN ABS(amount) ELSE -ABS(amount) END), 0) AS net_savings,
        COUNT(*) AS transaction_count
    FROM public.transactions
    WHERE user_id = p_user_id
      AND EXTRACT(YEAR FROM transaction_date) = p_year
      AND EXTRACT(MONTH FROM transaction_date) = p_month
      AND type IN ('income', 'expense');
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- =====================================================
-- GET CATEGORY BREAKDOWN
-- Function to get spending by category for a period
-- =====================================================
CREATE OR REPLACE FUNCTION public.get_category_breakdown(
    p_user_id UUID,
    p_start_date DATE,
    p_end_date DATE,
    p_type TEXT DEFAULT 'expense'
)
RETURNS TABLE (
    category_id UUID,
    category_name TEXT,
    category_icon TEXT,
    category_color TEXT,
    total_amount DECIMAL(15,2),
    transaction_count BIGINT,
    percentage DECIMAL(5,2)
) AS $$
DECLARE
    grand_total DECIMAL(15,2);
BEGIN
    -- Calculate grand total first
    SELECT COALESCE(SUM(ABS(amount)), 0)
    INTO grand_total
    FROM public.transactions t
    WHERE t.user_id = p_user_id
      AND t.type = p_type
      AND t.transaction_date >= p_start_date
      AND t.transaction_date < p_end_date + INTERVAL '1 day';
    
    RETURN QUERY
    SELECT 
        c.id AS category_id,
        c.name AS category_name,
        c.icon AS category_icon,
        c.color AS category_color,
        COALESCE(SUM(ABS(t.amount)), 0) AS total_amount,
        COUNT(t.id) AS transaction_count,
        CASE 
            WHEN grand_total > 0 THEN ROUND((COALESCE(SUM(ABS(t.amount)), 0) / grand_total * 100)::NUMERIC, 2)
            ELSE 0
        END AS percentage
    FROM public.categories c
    LEFT JOIN public.transactions t ON t.category_id = c.id
        AND t.user_id = p_user_id
        AND t.type = p_type
        AND t.transaction_date >= p_start_date
        AND t.transaction_date < p_end_date + INTERVAL '1 day'
    WHERE (c.is_system = true OR c.user_id = p_user_id OR c.user_id IS NULL)
      AND c.type = p_type
    GROUP BY c.id, c.name, c.icon, c.color
    HAVING COUNT(t.id) > 0
    ORDER BY total_amount DESC;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- =====================================================
-- AUDIT LOG FUNCTION
-- Function to create audit log entries
-- =====================================================
CREATE OR REPLACE FUNCTION public.create_audit_log(
    p_action TEXT,
    p_resource_type TEXT DEFAULT NULL,
    p_resource_id UUID DEFAULT NULL,
    p_metadata JSONB DEFAULT NULL
)
RETURNS VOID AS $$
BEGIN
    INSERT INTO public.audit_logs (
        user_id,
        action,
        resource_type,
        resource_id,
        metadata
    ) VALUES (
        auth.uid(),
        p_action,
        p_resource_type,
        p_resource_id,
        p_metadata
    );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- =====================================================
-- SEARCH TRANSACTIONS
-- Full-text search function for transactions
-- =====================================================
CREATE OR REPLACE FUNCTION public.search_transactions(
    p_user_id UUID,
    p_query TEXT,
    p_limit INTEGER DEFAULT 50
)
RETURNS SETOF public.transactions AS $$
BEGIN
    RETURN QUERY
    SELECT *
    FROM public.transactions
    WHERE user_id = p_user_id
      AND (
          description ILIKE '%' || p_query || '%'
          OR merchant ILIKE '%' || p_query || '%'
          OR p_query = ANY(tags)
          OR notes ILIKE '%' || p_query || '%'
      )
    ORDER BY transaction_date DESC
    LIMIT p_limit;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;
