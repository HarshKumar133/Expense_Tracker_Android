-- =====================================================
-- Migration: 004_seed_categories.sql
-- Description: Pre-defined system categories for India
-- =====================================================

-- =====================================================
-- EXPENSE CATEGORIES
-- =====================================================
INSERT INTO public.categories (id, name, type, icon, color, is_system, keywords) VALUES

-- Food & Dining
('11111111-0001-0001-0001-000000000001', 'Food & Dining', 'expense', 'restaurant', '#FF5722', true, 
 ARRAY['swiggy', 'zomato', 'restaurant', 'cafe', 'food', 'dining', 'eat', 'lunch', 'dinner', 'breakfast']),
('11111111-0001-0001-0001-000000000002', 'Groceries', 'expense', 'shopping_basket', '#8BC34A', true,
 ARRAY['bigbasket', 'grofers', 'blinkit', 'zepto', 'dmart', 'grocery', 'supermarket', 'vegetables', 'fruits']),

-- Transportation
('11111111-0002-0001-0001-000000000001', 'Transport', 'expense', 'directions_car', '#2196F3', true,
 ARRAY['uber', 'ola', 'taxi', 'auto', 'cab', 'metro', 'bus', 'train', 'travel']),
('11111111-0002-0001-0001-000000000002', 'Fuel', 'expense', 'local_gas_station', '#FF9800', true,
 ARRAY['petrol', 'diesel', 'fuel', 'hp', 'iocl', 'bpcl', 'gas station']),

-- Shopping
('11111111-0003-0001-0001-000000000001', 'Shopping', 'expense', 'shopping_bag', '#E91E63', true,
 ARRAY['amazon', 'flipkart', 'myntra', 'ajio', 'shopping', 'mall', 'store']),
('11111111-0003-0001-0001-000000000002', 'Electronics', 'expense', 'devices', '#9C27B0', true,
 ARRAY['croma', 'reliance digital', 'electronics', 'gadget', 'phone', 'laptop']),
('11111111-0003-0001-0001-000000000003', 'Clothing', 'expense', 'checkroom', '#673AB7', true,
 ARRAY['clothes', 'fashion', 'apparel', 'dress', 'shirt', 'shoes']),

-- Bills & Utilities
('11111111-0004-0001-0001-000000000001', 'Electricity', 'expense', 'bolt', '#FFC107', true,
 ARRAY['electricity', 'power', 'bescom', 'tata power', 'adani', 'electric bill']),
('11111111-0004-0001-0001-000000000002', 'Water', 'expense', 'water_drop', '#03A9F4', true,
 ARRAY['water', 'water bill', 'bwssb', 'water supply']),
('11111111-0004-0001-0001-000000000003', 'Gas', 'expense', 'local_fire_department', '#FF9800', true,
 ARRAY['lpg', 'gas', 'indane', 'bharat gas', 'hp gas', 'cooking gas']),
('11111111-0004-0001-0001-000000000004', 'Internet & Phone', 'expense', 'wifi', '#00BCD4', true,
 ARRAY['jio', 'airtel', 'vi', 'vodafone', 'bsnl', 'wifi', 'broadband', 'mobile recharge', 'postpaid']),

-- Entertainment
('11111111-0005-0001-0001-000000000001', 'Entertainment', 'expense', 'movie', '#9C27B0', true,
 ARRAY['netflix', 'prime', 'hotstar', 'movie', 'cinema', 'pvr', 'inox', 'theater', 'concert']),
('11111111-0005-0001-0001-000000000002', 'Subscriptions', 'expense', 'subscriptions', '#7C4DFF', true,
 ARRAY['subscription', 'spotify', 'netflix', 'youtube', 'premium', 'membership']),
('11111111-0005-0001-0001-000000000003', 'Gaming', 'expense', 'sports_esports', '#4CAF50', true,
 ARRAY['game', 'gaming', 'playstation', 'xbox', 'steam', 'play store']),

-- Health & Fitness
('11111111-0006-0001-0001-000000000001', 'Healthcare', 'expense', 'local_hospital', '#F44336', true,
 ARRAY['doctor', 'hospital', 'clinic', 'medical', 'health', 'consultation', 'apollo', 'fortis']),
('11111111-0006-0001-0001-000000000002', 'Pharmacy', 'expense', 'medication', '#E91E63', true,
 ARRAY['medicine', 'pharmacy', 'pharmeasy', '1mg', 'netmeds', 'medical store', 'drugs']),
('11111111-0006-0001-0001-000000000003', 'Gym & Fitness', 'expense', 'fitness_center', '#4CAF50', true,
 ARRAY['gym', 'fitness', 'cult', 'workout', 'yoga', 'sports']),

-- Education
('11111111-0007-0001-0001-000000000001', 'Education', 'expense', 'school', '#3F51B5', true,
 ARRAY['school', 'college', 'university', 'tuition', 'course', 'udemy', 'coursera', 'unacademy', 'byju']),
('11111111-0007-0001-0001-000000000002', 'Books & Learning', 'expense', 'menu_book', '#795548', true,
 ARRAY['book', 'kindle', 'reading', 'stationery', 'study material']),

-- Home
('11111111-0008-0001-0001-000000000001', 'Rent', 'expense', 'home', '#607D8B', true,
 ARRAY['rent', 'house rent', 'apartment', 'flat rent', 'pg']),
('11111111-0008-0001-0001-000000000002', 'Home Maintenance', 'expense', 'handyman', '#795548', true,
 ARRAY['repair', 'maintenance', 'plumber', 'electrician', 'carpenter', 'cleaning']),
('11111111-0008-0001-0001-000000000003', 'Furniture', 'expense', 'chair', '#8D6E63', true,
 ARRAY['furniture', 'ikea', 'urban ladder', 'pepperfry', 'sofa', 'bed', 'table']),

-- Personal Care
('11111111-0009-0001-0001-000000000001', 'Personal Care', 'expense', 'spa', '#E91E63', true,
 ARRAY['salon', 'spa', 'haircut', 'beauty', 'grooming', 'cosmetics', 'skincare']),

-- Travel
('11111111-0010-0001-0001-000000000001', 'Travel', 'expense', 'flight', '#00BCD4', true,
 ARRAY['flight', 'hotel', 'makemytrip', 'goibibo', 'vacation', 'trip', 'airline', 'indigo', 'airasia']),
('11111111-0010-0001-0001-000000000002', 'Accommodation', 'expense', 'hotel', '#009688', true,
 ARRAY['hotel', 'oyo', 'airbnb', 'resort', 'stay', 'lodge']),

-- Insurance
('11111111-0011-0001-0001-000000000001', 'Insurance', 'expense', 'security', '#607D8B', true,
 ARRAY['insurance', 'lic', 'term', 'health insurance', 'motor insurance', 'premium']),

-- Investments (as expense when money goes out)
('11111111-0012-0001-0001-000000000001', 'Investments', 'expense', 'trending_up', '#4CAF50', true,
 ARRAY['sip', 'mutual fund', 'stock', 'investment', 'zerodha', 'groww', 'upstox']),
('11111111-0012-0001-0001-000000000002', 'Savings', 'expense', 'savings', '#8BC34A', true,
 ARRAY['savings', 'fd', 'rd', 'fixed deposit', 'recurring deposit', 'ppf', 'nps']),

-- EMI & Loans
('11111111-0013-0001-0001-000000000001', 'EMI', 'expense', 'credit_card', '#F44336', true,
 ARRAY['emi', 'loan', 'home loan', 'car loan', 'personal loan', 'bajaj', 'hdfc loan']),
('11111111-0013-0001-0001-000000000002', 'Credit Card Payment', 'expense', 'payment', '#FF5722', true,
 ARRAY['credit card', 'card payment', 'outstanding', 'bill payment']),

-- Taxes & Fees
('11111111-0014-0001-0001-000000000001', 'Taxes', 'expense', 'receipt', '#9E9E9E', true,
 ARRAY['tax', 'income tax', 'gst', 'property tax', 'tds']),
('11111111-0014-0001-0001-000000000002', 'Bank Charges', 'expense', 'account_balance', '#757575', true,
 ARRAY['bank charge', 'atm fee', 'transaction fee', 'service charge', 'annual fee']),

-- Charity & Gifts
('11111111-0015-0001-0001-000000000001', 'Gifts & Donations', 'expense', 'card_giftcard', '#FF4081', true,
 ARRAY['gift', 'donation', 'charity', 'present', 'birthday gift', 'wedding gift']),

-- Miscellaneous
('11111111-0016-0001-0001-000000000001', 'Other', 'expense', 'more_horiz', '#9E9E9E', true,
 ARRAY[]::text[]);

-- =====================================================
-- INCOME CATEGORIES
-- =====================================================
INSERT INTO public.categories (id, name, type, icon, color, is_system, keywords) VALUES

('22222222-0001-0001-0001-000000000001', 'Salary', 'income', 'payments', '#4CAF50', true,
 ARRAY['salary', 'wages', 'payroll', 'ctc', 'monthly salary']),
('22222222-0001-0001-0001-000000000002', 'Bonus', 'income', 'celebration', '#8BC34A', true,
 ARRAY['bonus', 'incentive', 'performance bonus', 'annual bonus']),
('22222222-0002-0001-0001-000000000001', 'Freelance', 'income', 'work', '#2196F3', true,
 ARRAY['freelance', 'consulting', 'contract', 'project', 'side hustle']),
('22222222-0003-0001-0001-000000000001', 'Business', 'income', 'business', '#FF9800', true,
 ARRAY['business', 'profit', 'revenue', 'sales', 'commission']),
('22222222-0004-0001-0001-000000000001', 'Investment Returns', 'income', 'trending_up', '#9C27B0', true,
 ARRAY['dividend', 'interest', 'capital gains', 'mutual fund', 'returns', 'fd interest']),
('22222222-0005-0001-0001-000000000001', 'Rental Income', 'income', 'apartment', '#607D8B', true,
 ARRAY['rent', 'rental', 'tenant', 'property income']),
('22222222-0006-0001-0001-000000000001', 'Refund', 'income', 'replay', '#00BCD4', true,
 ARRAY['refund', 'cashback', 'return', 'reversal', 'credit']),
('22222222-0007-0001-0001-000000000001', 'Gift Received', 'income', 'redeem', '#E91E63', true,
 ARRAY['gift', 'received', 'birthday', 'wedding', 'present']),
('22222222-0008-0001-0001-000000000001', 'Other Income', 'income', 'more_horiz', '#9E9E9E', true,
 ARRAY[]::text[]);

-- =====================================================
-- TRANSFER CATEGORY
-- =====================================================
INSERT INTO public.categories (id, name, type, icon, color, is_system, keywords) VALUES
('33333333-0001-0001-0001-000000000001', 'Transfer', 'transfer', 'swap_horiz', '#607D8B', true,
 ARRAY['transfer', 'move', 'between accounts']);
